package pe.edu.unsaac.viasegura_ai

import kotlin.math.*

// Experimental parameters, independent of the frozen confidence thresholds.
data class AlertConfig(
    val confirmationMs:Long=450,
    val unknownMs:Long=1200,
    val minimumFrames:Int=3,
    val gapMs:Long=1400,
    val expiryMs:Long=4000,
    val repeatMs:Long=20000,
    val genericCooldownMs:Long=30000,
    val minOverlap:Double=.25,
    val priorities:Map<String,Int> = mapOf("warning" to 4,"priority" to 3,
        "restriction" to 2,"mandatory" to 1,"unknown" to 0)
)

val messages=listOf(
    "Posible límite de velocidad de veinte kilómetros por hora.",
    "Posible límite de velocidad de treinta kilómetros por hora.",
    "Posible límite de velocidad de cincuenta kilómetros por hora.",
    "Posible límite de velocidad de sesenta kilómetros por hora.",
    "Posible límite de velocidad de setenta kilómetros por hora.",
    "Posible límite de velocidad de ochenta kilómetros por hora.",
    "Posible fin del límite de ochenta kilómetros por hora.",
    "Posible límite de velocidad de cien kilómetros por hora.",
    "Posible límite de velocidad de ciento veinte kilómetros por hora.",
    "Posible prohibición de adelantar.",
    "Posible prohibición de adelantar para camiones de más de tres toneladas y media.",
    "Posible prioridad en el próximo cruce.",
    "Posible vía con prioridad.",
    "Posible señal de ceda el paso.",
    "Posible señal de alto.",
    "Posible prohibición de circulación.",
    "Posible restricción para camiones de más de tres toneladas y media.",
    "Posible entrada prohibida.",
    "Posible señal de peligro.",
    "Posible curva peligrosa a la izquierda.",
    "Posible curva peligrosa a la derecha.",
    "Posible doble curva.",
    "Posible calzada irregular.",
    "Posible calzada resbaladiza.",
    "Posible estrechamiento por la derecha.",
    "Posibles obras.",
    "Posible semáforo.",
    "Posible cruce de peatones.",
    "Posible cruce de niños.",
    "Posible cruce de ciclistas.",
    "Posible hielo o nieve.",
    "Posible cruce de animales silvestres.",
    "Posible fin de restricciones de velocidad y adelantamiento.",
    "Posible giro obligatorio a la derecha.",
    "Posible giro obligatorio a la izquierda.",
    "Posible señal de sentido recto obligatorio.",
    "Posible dirección obligatoria de frente o a la derecha.",
    "Posible dirección obligatoria de frente o a la izquierda.",
    "Posible paso obligatorio por la derecha.",
    "Posible paso obligatorio por la izquierda.",
    "Posible rotonda obligatoria.",
    "Posible fin de la prohibición de adelantar.",
    "Posible fin de la prohibición de adelantar para camiones de más de tres toneladas y media."
)

data class Hit(val rect:List<Double>,val category:Int?) {
    fun overlap(other:Hit):Double {
        fun area(r:List<Double>)=(r[2]-r[0])*(r[3]-r[1])
        fun span(i:Int)=max(0.0,min(rect[i+2],other.rect[i+2])-max(rect[i],other.rect[i]))
        val intersection=span(0)*span(1)
        return intersection/(area(rect)+area(other.rect)-intersection).coerceAtLeast(1e-9)
    }
}

data class Alert(val track:Int,val category:Int?,val first:Long,val confirmed:Long) {
    val text=category?.let { messages[it] } ?: "Posible señal de tránsito no identificada."
    val group=when(category) {
        null -> "unknown"
        in 18..31 -> "warning"
        in 11..14 -> "priority"
        in 33..40 -> "mandatory"
        else -> "restriction"
    }
}

class AlertPolicy(private val config:AlertConfig=AlertConfig(),private val log:(String)->Unit={}) {
    private class Track(val id:Int,var hit:Hit,var seen:Long) {
        var first=seen
        var count=1
        val announced=mutableMapOf<Int?,Long>()
        var expired=false
        var mutedRepeat=false
    }
    private val tracks=mutableListOf<Track>()
    private val queue=mutableListOf<Alert>()
    private var serial=0
    private var generic:Long?=null
    var current:Alert?=null
        private set
    var enabled=false
        private set

    fun sound(on:Boolean,available:Boolean=true) {
        reset(if(on) "reinicio" else "silencio")
        enabled=on && available
        if(on && !available) log("sin_voz")
    }

    fun reset(reason:String) {
        queue.forEach { log("descartada $reason $it") }
        current?.let { log("cancelada $reason $it") }
        current=null
        tracks.clear()
        queue.clear()
    }

    fun update(now:Long,hits:List<Hit>) {
        if(!enabled) return
        expire(now)
        tracks.removeAll { now-it.seen>config.gapMs }
        // Match within the same orientation. The detector orders hits by confidence.
        val free=tracks.toMutableList()
        for(hit in hits) {
            val t=free.maxByOrNull { it.hit.overlap(hit) }
            if(t==null || t.hit.overlap(hit)<config.minOverlap) {
                tracks.add(Track(++serial,hit,now))
                continue
            }
            free.remove(t)
            if(hit.category!=t.hit.category) {
                discard(t.id,"cambio")
                t.count=0
                t.first=now
                t.expired=false
            }
            t.hit=hit
            t.seen=now
            t.count++
            val duration=if(hit.category==null) config.unknownMs else config.confirmationMs
            if(t.count<config.minimumFrames || now-t.first<duration || t.expired) continue
            if(t.announced[hit.category]?.let { now-it<config.repeatMs }==true) {
                if(!t.mutedRepeat) log("descartada repetida track=${t.id}")
                t.mutedRepeat=true
                continue
            }
            if(current?.track==t.id || queue.any { it.track==t.id }) continue
            if(hit.category==null && generic?.let { now-it<config.genericCooldownMs }==true) {
                log("descartada generica_repetida track=${t.id}")
                t.expired=true
                continue
            }
            val alert=Alert(t.id,hit.category,t.first,now)
            queue.add(alert)
            log("confirmada delay_ms=${now-t.first} $alert")
        }
        free.forEach {
            discard(it.id,"ausente")
            it.count=0
            it.first=now
            it.expired=false
        }
    }

    private fun discard(id:Int,reason:String) {
        queue.removeAll {
            if(it.track==id) log("descartada $reason $it")
            it.track==id
        }
    }

    fun expire(now:Long) {
        queue.removeAll { a ->
            val track=tracks.find { it.id==a.track }
            val reason=when {
                track==null || now-track.seen>config.gapMs -> "perdida"
                now-a.confirmed>=config.expiryMs -> "caducada"
                a.category==null && generic?.let { now-it<config.genericCooldownMs }==true -> "generica_repetida"
                else -> null
            }
            if(reason!=null) {
                log("descartada $reason $a")
                track?.expired=true
            }
            reason!=null
        }
    }

    fun next(now:Long):Alert? {
        expire(now)
        if(!enabled || current!=null) return null
        val a=queue.maxByOrNull { config.priorities.getValue(it.group) } ?: return null
        queue.remove(a)
        current=a
        tracks.first { it.id==a.track }.announced[a.category]=now
        tracks.first { it.id==a.track }.mutedRepeat=false
        if(a.category==null) generic=now
        log("solicitud wait_ms=${now-a.confirmed} $a")
        return a
    }

    fun finish(success:Boolean) {
        val a=current ?: return
        current=null
        if(!success) {
            log("error_sintesis $a")
            reset("error_sintesis")
            enabled=false
        } else log("fin $a")
    }
}
