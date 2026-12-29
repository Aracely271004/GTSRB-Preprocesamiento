package pe.edu.unsaac.viasegura_ai

import android.content.Context
import android.graphics.*
import android.view.*
import android.widget.FrameLayout
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import io.flutter.plugin.common.*
import io.flutter.plugin.platform.*
import org.json.JSONArray
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import java.util.concurrent.Executor
import java.util.concurrent.atomic.AtomicBoolean

class RearFactory(private val owner:MainActivity,private val worker:Executor,private val messenger:BinaryMessenger,private val model:()->Vision):
    PlatformViewFactory(StandardMessageCodec.INSTANCE) {
    override fun create(context:Context,id:Int,args:Any?)=Rear(context,owner,worker,model,id,messenger)
}

class Rear(context:Context,private val owner:MainActivity,private val worker:Executor,
           private val model:()->Vision,id:Int,messenger:BinaryMessenger):PlatformView {
    private val root=FrameLayout(context)
    private val preview=PreviewView(context).apply {
        implementationMode=PreviewView.ImplementationMode.COMPATIBLE
        scaleType=PreviewView.ScaleType.FILL_CENTER
    }
    private val overlay=Boxes(context)
    private val channel=MethodChannel(messenger,"rear/$id")
    private val future=ProcessCameraProvider.getInstance(owner)
    private val main=ContextCompat.getMainExecutor(owner)
    private var camera:ProcessCameraProvider?=null
    private var stream:Preview?=null
    private var analysis:ImageAnalysis?=null
    private var generation=0
    private var closed=false
    private var active=false
    private var loaded=false
    private var frames=0
    private var completed=0
    private var elapsed=0.0
    private var lastStamp=0L
    private var since=System.nanoTime()
    private val busy=AtomicBoolean()

    private var voiceStatus="Buscando voz local…"
    private val speech=Speech(owner,worker) {
        voiceStatus=it
        if(!closed) channel.invokeMethod("voice",it)
    }

    init {
        root.addView(preview)
        root.addView(overlay)
        channel.setMethodCallHandler { call,result ->
            when(call.method) {
                "voiceState" -> result.success(voiceStatus)
                "sound" -> {
                    speech.enable(call.arguments==true)
                    result.success(null)
                }
                "sample" -> {
                    speech.test()
                    result.success(null)
                }
                "set" -> {
                    active=call.arguments==true
                    speech.start(active)
                    generation++
                    overlay.clear()
                    completed=0
                    elapsed=0.0
                    result.success(null)
                }
                else -> result.notImplemented()
            }
        }
        root.addOnLayoutChangeListener { _,l,t,r,b,ol,ot,or,ob ->
            if(r-l!=or-ol || b-t!=ob-ot) root.post { bind() }
        }
        future.addListener({
            if(!closed) {
                try {
                    camera=future.get()
                    bind()
                } catch(e:Exception) { errorMessage(e) }
            }
        },main)
        root.post { if(!closed) startMeter() }
    }

    private fun errorMessage(e:Throwable) {
        android.util.Log.e("ViaCamera","Camera",e)
        if(!closed) channel.invokeMethod("failure",e.message ?: "Cámara no disponible")
    }

    private fun unbind() {
        generation++
        speech.cancel("vista")
        overlay.clear()
        analysis?.clearAnalyzer()
        stream?.let { camera?.unbind(it) }
        analysis?.let { camera?.unbind(it) }
        stream=null
        analysis=null
    }

    private fun bind() {
        if(closed) return
        val provider=camera ?: return
        val viewport=preview.viewPort ?: return
        unbind()
        try {
            val rotation=preview.display.rotation
            val visible=Preview.Builder().setTargetRotation(rotation).build()
            stream=visible
            visible.setSurfaceProvider(preview.surfaceProvider)
            val analyzer=ImageAnalysis.Builder()
                .setTargetResolution(android.util.Size(640,480))
                .setTargetRotation(rotation)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            analysis=analyzer
            analyzer.setAnalyzer(main) { frame ->
                if(closed || !active || analysis!==analyzer || !busy.compareAndSet(false,true)) {
                    frame.close()
                } else {
                    val token=generation
                    worker.execute {
                        try {
                            val start=System.nanoTime()
                            val rgb=decode(frame)
                            val rows=try {
                                model().recognize(rgb,start).getJSONArray("boxes")
                            } finally { rgb.release() }
                            val ms=(System.nanoTime()-start)/1e6
                            main.execute {
                                if(token==generation && !closed) {
                                    overlay.show(rows)
                                    speech.frame(rows,ms)
                                    completed++
                                    elapsed+=ms
                                    channel.invokeMethod("hits",List(rows.length()) { label(rows.getJSONObject(it)) })
                                }
                            }
                        } catch(e:Throwable) {
                            main.execute { if(token==generation) errorMessage(e) }
                        } finally { busy.set(false) }
                    }
                }
            }
            val group=UseCaseGroup.Builder().setViewPort(viewport)
                .addUseCase(visible).addUseCase(analyzer).build()
            provider.bindToLifecycle(owner,CameraSelector.DEFAULT_BACK_CAMERA,group)
        } catch(e:Exception) { errorMessage(e) }
    }

    private fun decode(frame:ImageProxy):Mat {
        if(!loaded) {
            try { loaded=OpenCVLoader.initLocal(); check(loaded) } catch(e:Throwable) { frame.close(); throw e }
        }
        val angle=frame.imageInfo.rotationDegrees
        val crop=android.graphics.Rect(frame.cropRect)
        val bitmap=try { frame.toBitmap() } finally { frame.close() }
        val rgb=Mat()
        try {
            val part=Bitmap.createBitmap(bitmap,crop.left,crop.top,crop.width(),crop.height())
            try { Utils.bitmapToMat(part,rgb) } finally { if(part!==bitmap) part.recycle() }
            Imgproc.cvtColor(rgb,rgb,Imgproc.COLOR_RGBA2RGB)
            if(angle!=0) Core.rotate(rgb,rgb,when(angle) {
                90 -> Core.ROTATE_90_CLOCKWISE
                180 -> Core.ROTATE_180
                270 -> Core.ROTATE_90_COUNTERCLOCKWISE
                else -> error("Rotación $angle")
            })
            overlay.post {
                if(!closed) {
                    overlay.sourceWidth=if(angle%180==0) crop.width() else crop.height()
                    overlay.sourceHeight=if(angle%180==0) crop.height() else crop.width()
                }
            }
            return rgb
        } catch(e:Throwable) {
            rgb.release()
            throw e
        } finally { bitmap.recycle() }
    }

    // Count distinct preview buffers sampled at display refresh.
    private fun startMeter()=root.postOnAnimation(meter)
    private val meter=object:Runnable {
        override fun run() {
            if(closed) return
            val stamp=(preview.getChildAt(0) as? TextureView)?.surfaceTexture?.timestamp ?: 0L
            if(stamp>0 && stamp!=lastStamp) frames++
            lastStamp=stamp
            val now=System.nanoTime()
            val seconds=(now-since)/1e9
            if(seconds>=2) {
                val stats=listOf(frames/seconds,completed/seconds,if(completed>0) elapsed/completed else 0.0)
                channel.invokeMethod("stats",stats)
                android.util.Log.i("ViaCamera","fps,hz,ms=$stats active=$active")
                if(owner.applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0) {
                    val line="${System.currentTimeMillis()},${generation},${active},${frames/seconds},${completed/seconds},${stats[2]},${overlay.width},${overlay.height}\n"
                    worker.execute { owner.filesDir.resolve("live93.csv").appendText(line) }
                }
                frames=0
                completed=0
                elapsed=0.0
                since=now
            }
            root.postOnAnimation(this)
        }
    }

    override fun getView()=root
    override fun dispose() {
        closed=true
        speech.close()
        root.removeCallbacks(meter)
        channel.setMethodCallHandler(null)
        unbind()
    }
}

private class Boxes(context:Context):View(context) {
    var sourceWidth=1
    var sourceHeight=1
    private val density=resources.displayMetrics.density
    private val paint=Paint(Paint.ANTI_ALIAS_FLAG)
    private var rows=JSONArray()
    fun clear() { removeCallbacks(expire); show(JSONArray()) }
    private val expire=Runnable { rows=JSONArray(); invalidate() }
    fun show(next:JSONArray) {
        removeCallbacks(expire)
        rows=next
        if(rows.length()>0) postDelayed(expire,1100)
        invalidate()
    }
    override fun onDraw(canvas:Canvas) {
        val sx=width.toFloat()/sourceWidth
        val sy=height.toFloat()/sourceHeight
        for(i in 0 until rows.length()) {
            val row=rows.getJSONObject(i)
            val b=row.getJSONArray("box")
            val rect=RectF(b.getDouble(0).toFloat()*sx,b.getDouble(1).toFloat()*sy,
                b.getDouble(2).toFloat()*sx,b.getDouble(3).toFloat()*sy)
            paint.color=if(row.optBoolean("accepted")) 0xff60ffd1.toInt() else 0xffffbc57.toInt()
            paint.style=Paint.Style.STROKE
            paint.strokeWidth=2*density
            canvas.drawRoundRect(rect,5*density,5*density,paint)
            paint.style=Paint.Style.FILL
            paint.textSize=13*density
            val title=label(row)
            val w=minOf(width.toFloat(),paint.measureText(title)+12*density)
            val x=rect.left.coerceIn(0f,width-w)
            val y=maxOf(24*density,rect.top)
            canvas.drawRoundRect(x,y-24*density,x+w,y,5*density,5*density,paint)
            paint.color=Color.BLACK
            canvas.drawText(title,x+5*density,y-7*density,paint)
        }
    }
}
