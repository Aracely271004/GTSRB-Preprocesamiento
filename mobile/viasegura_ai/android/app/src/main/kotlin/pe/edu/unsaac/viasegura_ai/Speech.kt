package pe.edu.unsaac.viasegura_ai

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.*
import android.speech.tts.*
import org.json.JSONArray
import java.util.concurrent.Executor

private const val SAMPLE="Prueba de voz local. Posible señal de alto."

class Speech(private val context:Context,private val writer:Executor,
             private val status:(String)->Unit) {
    private val main=Handler(Looper.getMainLooper())
    private val debug=context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
    private val clock get()=SystemClock.elapsedRealtime()
    private val policy=AlertPolicy { record(it) }
    private var engine:TextToSpeech?=null
    private var selected:Voice?=null
    private var pendingId:String?=null
    private var counter=0
    private var requested=0L
    private var enabled=false
    private var running=false
    private var closed=false
    private var sample=false
    private val watchdog=Runnable { failure("timeout") }

    private fun record(message:String) {
        if(!debug) return
        val line="$clock $message\n"
        writer.execute {
            runCatching {
                val file=context.filesDir.resolve("alerts94.txt")
                if(file.length()>2_000_000) file.renameTo(context.filesDir.resolve("alerts94.old"))
                file.appendText(line)
            }
        }
    }

    init {
        record("sesion config=${AlertConfig()}")
        engine=TextToSpeech(context.applicationContext) { code ->
            main.post {
                if(!closed) {
                    try {
                        val tts=checkNotNull(engine)
                        check(code==TextToSpeech.SUCCESS)
                        val local=tts.voices.orEmpty().filter {
                            it.locale.language=="es" && !it.isNetworkConnectionRequired &&
                                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features.orEmpty()
                        }.sortedWith(compareByDescending<Voice> { it.locale.country=="PE" }
                            .thenByDescending { it.quality }.thenBy { it.name })
                        val voice=local.firstOrNull { tts.setVoice(it)==TextToSpeech.SUCCESS && tts.voice==it }
                        if(voice==null) {
                            failure("sin_voz")
                        } else {
                            selected=voice
                            tts.setOnUtteranceProgressListener(listener)
                            record("voz motor=${tts.defaultEngine} nombre=${voice.name} locale=${voice.locale} red=${voice.isNetworkConnectionRequired} features=${voice.features}")
                            status("Lista · ${voice.locale.toLanguageTag()}")
                        }
                    } catch(e:Exception) { failure("inicializacion $e") }
                }
            }
        }
    }

    private val listener=object:UtteranceProgressListener() {
        override fun onStart(id:String) {
            main.post {
                if(id==pendingId) record("inicio_tts $id desde_solicitud_ms=${clock-requested}")
            }
        }
        override fun onDone(id:String) {
            main.post {
                if(id!=pendingId) return@post
                main.removeCallbacks(watchdog)
                pendingId=null
                record("fin_tts $id")
                if(sample) {
                    sample=false
                    status("Prueba finalizada")
                } else {
                    policy.finish(true)
                    pump()
                }
            }
        }
        @Deprecated("Callback de compatibilidad")
        override fun onError(id:String) { onError(id,-1) }
        override fun onError(id:String,code:Int) {
            main.post { if(id==pendingId) failure("tts $code") }
        }
    }

    private fun failure(reason:String) {
        record("fallo $reason")
        policy.finish(false)
        selected=null
        enable(false)
        status("Sin voz local disponible. Revisa las voces en español instaladas.")
    }

    fun enable(on:Boolean) {
        enabled=on && selected!=null
        cancel("sonido")
        policy.sound(enabled && running)
        record("sonido $enabled")
    }

    fun start(on:Boolean) {
        cancel("reconocimiento")
        running=on
        policy.sound(on && enabled)
        record("reconocimiento $on")
    }

    fun cancel(reason:String) {
        main.removeCallbacks(watchdog)
        if(pendingId!=null) {
            record("cancelacion $pendingId $reason")
            pendingId=null
            engine?.stop()
        }
        sample=false
        policy.reset(reason)
    }

    fun test() {
        if(!running && enabled && pendingId==null) {
            sample=true
            say(SAMPLE,"prueba")
        }
    }

    fun frame(boxes:JSONArray,ms:Double) {
        val hits=List(boxes.length()) {
            val row=boxes.getJSONObject(it)
            val box=row.getJSONArray("box")
            Hit(List(4) { i -> box.getDouble(i) },if(row.optBoolean("accepted")) row.getInt("class") else null)
        }
        record("inferencia_ms=$ms cajas=${hits.size} decisiones=${List(boxes.length()) {
            val row=boxes.getJSONObject(it)
            "${hits[it].category ?: "abstencion"}:${row.optDouble("score")}"
        }}")
        policy.update(clock,hits)
        pump()
    }

    private fun pump() {
        if(pendingId!=null || !enabled || !running) return
        val a=policy.next(clock) ?: return
        say(a.text,"track${a.track}")
    }

    private fun say(text:String,source:String) {
        val tts=engine ?: return
        val voice=selected ?: return
        try {
            if(tts.voice!=voice || voice.isNetworkConnectionRequired ||
                TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED in voice.features.orEmpty()) {
                failure("voz_invalida")
                return
            }
            val id="$source-${++counter}"
            pendingId=id
            requested=clock
            record("speak $id $text")
            val params=Bundle().apply {
                putString(TextToSpeech.Engine.KEY_FEATURE_EMBEDDED_SYNTHESIS,"true")
            }
            if(tts.speak(text,TextToSpeech.QUEUE_FLUSH,params,id)!=TextToSpeech.SUCCESS) {
                failure("speak")
            } else main.postDelayed(watchdog,12000)
        } catch(e:Exception) { failure("motor $e") }
    }

    fun close() {
        closed=true
        cancel("cierre")
        engine?.shutdown()
        engine=null
    }
}
