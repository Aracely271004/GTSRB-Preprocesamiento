package pe.edu.unsaac.viasegura_ai

import ai.onnxruntime.*
import java.nio.FloatBuffer
import kotlin.math.*
import org.json.*
import org.opencv.imgcodecs.Imgcodecs
import java.security.MessageDigest
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

class Geometry(val w:Int,val h:Int) {
    private val gain=min(640.0/w,640.0/h)
    val nw=round(w*gain).toInt()
    val nh=round(h*gain).toInt()
    val x=(640-nw)/2
    val y=(640-nh)/2

    fun invert(box:FloatArray):FloatArray {
        val result=box.copyOf()
        for(i in 0..3) {
            result[i]=if(i%2==0) ((box[i]-x)/(nw.toFloat()/w)).coerceIn(0f,w.toFloat())
                else ((box[i]-y)/(nh.toFloat()/h)).coerceIn(0f,h.toFloat())
        }
        return result
    }
}

private fun overlap(a:FloatArray,b:FloatArray):Float {
    fun area(box:FloatArray)=(box[2]-box[0])*(box[3]-box[1])
    val width=max(0f,min(a[2],b[2])-max(a[0],b[0]))
    val height=max(0f,min(a[3],b[3])-max(a[1],b[1]))
    val intersection=width*height
    return intersection/(area(a)+area(b)-intersection)
}

fun detect(raw:FloatArray,g:Geometry):List<FloatArray> {
    val n=8400
    require(raw.size==5*n && raw.all { it.isFinite() })
    val selected=mutableListOf<FloatArray>()
    // Lower scores cannot suppress an operational box in descending NMS.
    for(i in (0 until n).filter { raw[4*n+it]>=0.6f }.sortedByDescending { raw[4*n+it] }) {
        val dx=raw[2*n+i]/2
        val dy=raw[3*n+i]/2
        val box=floatArrayOf(raw[i]-dx,raw[n+i]-dy,raw[i]+dx,raw[n+i]+dy,raw[4*n+i])
        if(selected.none { overlap(it,box)>0.7f }) selected.add(box)
        if(selected.size==300) break
    }
    return selected.map(g::invert)
}

class Prediction(logits:FloatArray) {
    init { require(logits.size==43 && logits.all { it.isFinite() }) }
    val id=logits.indices.maxBy { logits[it] }
    val score=1.0/logits.sumOf { exp((it.toDouble()-logits[id])/1.4622) }
    val accepted=score>=0.67
}

class Vision(read:(String)->ByteArray):AutoCloseable {
    private val env=OrtEnvironment.getEnvironment()
    private fun session(bytes:ByteArray)=OrtSession.SessionOptions().use {
        it.setIntraOpNumThreads(2)
        env.createSession(bytes,it)
    }
    private val detector=session(read("modelos/yolov8n_robusto_fp32.onnx"))
    private val classifier=session(read("modelos/ResNet18_fp32.onnx"))

    override fun close() {
        classifier.close()
        detector.close()
    }

    private fun run(model:OrtSession,data:FloatArray,size:Int,batch:Int):FloatArray {
        val shape=longArrayOf(batch.toLong(),3,size.toLong(),size.toLong())
        OnnxTensor.createTensor(env,FloatBuffer.wrap(data),shape).use { input ->
            model.run(mapOf("images" to input)).use { output ->
                val buffer=(output[0] as OnnxTensor).floatBuffer
                return FloatArray(buffer.remaining()).also { buffer.get(it) }
            }
        }
    }
    fun raw(data:FloatArray)=run(detector,data,640,1)
    fun logits(data:FloatArray,batch:Int)=run(classifier,data,48,batch)

    private fun tensor(rgb:Mat,size:Int,classification:Boolean, trace:JSONObject?=null, dump:java.io.File?=null):FloatArray {
        val scale=min(size.toDouble()/rgb.cols(),size.toDouble()/rgb.rows())
        val width=round(rgb.cols()*scale).toInt().coerceIn(1,size)
        val height=round(rgb.rows()*scale).toInt().coerceIn(1,size)
        val left=(size-width)/2
        val top=(size-height)/2
        val resized=Mat()
        val padded=Mat()
        val plane=size*size
        val bytes=ByteArray(3*plane)
        try {
            val method=when {
                !classification -> Imgproc.INTER_LINEAR
                scale<1 -> Imgproc.INTER_AREA
                else -> Imgproc.INTER_CUBIC
            }
            val target=Size(width.toDouble(),height.toDouble())
            if(classification && scale>1.0) {
                // Keep cubic overshoot until the final saturating conversion to RGB8.
                val source32=Mat()
                val result32=Mat()
                try {
                    rgb.convertTo(source32,CvType.CV_32F)
                    Imgproc.resize(source32,result32,target,0.0,0.0,method)
                    result32.convertTo(resized,CvType.CV_8U)
                } finally {
                    result32.release()
                    source32.release()
                }
            } else {
                Imgproc.resize(rgb,resized,target,0.0,0.0,method)
            }
            dump?.let {
                val raw=ByteArray(width*height*3)
                resized.get(0,0,raw)
                it.resolve("resize.rgb").writeBytes(raw)
            }
            Core.copyMakeBorder(resized,padded,top,size-height-top,left,size-width-left,
                if(classification) Core.BORDER_REPLICATE else Core.BORDER_CONSTANT,Scalar.all(114.0))
            padded.get(0,0,bytes)
            dump?.resolve("pad.rgb")?.writeBytes(bytes)
            trace?.put("rgb48",hash(bytes))
        } finally {
            resized.release()
            padded.release()
        }
        val mean=floatArrayOf(.339805f,.310865f,.322538f)
        val std=floatArrayOf(.273966f,.26329f,.27145f)
        return FloatArray(bytes.size) {
            val c=it/plane
            val pixel=(bytes[3*(it%plane)+c].toInt() and 255)/255f
            if(classification) (pixel-mean[c])/std[c] else pixel
        }
    }

    // Debug control for the reduction path, outside timed iterations.
    fun verifyArea() {
        val sample=Mat(72,96,CvType.CV_8UC3)
        val reduced=Mat()
        val padded=Mat()
        try {
            val source=ByteArray(72*96*3) { (it*37+it/29).toByte() }
            sample.put(0,0,source)
            Imgproc.resize(sample,reduced,Size(48.0,36.0),0.0,0.0,Imgproc.INTER_AREA)
            Core.copyMakeBorder(reduced,padded,6,6,0,0,Core.BORDER_REPLICATE)
            val expected=ByteArray(48*48*3)
            padded.get(0,0,expected)
            val trace=JSONObject()
            tensor(sample,48,true,trace)
            check(trace.getString("rgb48")==hash(expected))
        } finally {
            padded.release()
            reduced.release()
            sample.release()
        }
    }

    private fun hash(bytes:ByteArray)=MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it) }

    fun evaluate(bytes:ByteArray, probe:java.io.File?=null):JSONObject {
        val start=System.nanoTime()
        val encoded=MatOfByte(*bytes)
        val rgb=try { Imgcodecs.imdecode(encoded,Imgcodecs.IMREAD_COLOR) } finally { encoded.release() }
        try {
            require(!rgb.empty())
            Imgproc.cvtColor(rgb,rgb,Imgproc.COLOR_BGR2RGB)
            return recognize(rgb,start,probe)
        } finally { rgb.release() }
    }

    fun recognize(rgb:Mat,start:Long,probe:java.io.File?=null):JSONObject {
            val g=Geometry(rgb.cols(),rgb.rows())
            val input=tensor(rgb,640,false)
            val ready=System.nanoTime()
            val output=raw(input)
            val endDetector=System.nanoTime()
            val boxes=detect(output,g)
            val rows=JSONArray()
            var classifierNs=0L
            for(box in boxes) {
                val mx=(box[2].toDouble()-box[0])*.1
                val my=(box[3].toDouble()-box[1])*.1
                val left=max(0,floor(box[0]-mx).toInt())
                val top=max(0,floor(box[1]-my).toInt())
                val right=min(g.w,ceil(box[2]+mx).toInt())
                val bottom=min(g.h,ceil(box[3]+my).toInt())
                val row=JSONObject().put("box",JSONArray(box)).put("roi",JSONArray(listOf(left,top,right,bottom)))
                rows.put(row)
                if(right<=left || bottom<=top) continue
                val roi=rgb.submat(top,bottom,left,right)
                val data=try {
                    val pixels=ByteArray(roi.rows()*roi.cols()*3)
                    roi.get(0,0,pixels)
                    row.put("rgb",hash(pixels))
                    val folder=probe?.resolve(rows.length().toString())
                    folder?.mkdirs()
                    folder?.resolve("crop.rgb")?.writeBytes(pixels)
                    tensor(roi,48,true,row,folder).also { floats ->
                        if(folder!=null) {
                            val buffer=java.nio.ByteBuffer.allocate(floats.size*4).order(java.nio.ByteOrder.LITTLE_ENDIAN)
                            buffer.asFloatBuffer().put(floats)
                            folder.resolve("tensor.f32").writeBytes(buffer.array())
                        }
                    }
                } finally { roi.release() }
                val before=System.nanoTime()
                val z=logits(data,1)
                classifierNs+=System.nanoTime()-before
                val p=Prediction(z)
                row.put("logits",JSONArray(z)).put("class",p.id).put("score",p.score).put("accepted",p.accepted)
            }
            val end=System.nanoTime()
            return JSONObject().put("boxes",rows).put("pre",(ready-start)/1e6)
                .put("det",(endDetector-ready)/1e6).put("post",(end-endDetector-classifierNs)/1e6)
                .put("cls",classifierNs/1e6).put("total",(end-start)/1e6)
    }
}
