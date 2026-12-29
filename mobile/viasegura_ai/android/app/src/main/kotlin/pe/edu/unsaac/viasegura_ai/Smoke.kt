package pe.edu.unsaac.viasegura_ai

import org.json.*
import java.nio.*
import kotlin.math.abs

private fun JSONArray.floats()=FloatArray(length()) { getDouble(it).toFloat() }

fun smoke(model:Vision,read:(String)->ByteArray):String {
    fun vector(name:String):FloatArray {
        val b=ByteBuffer.wrap(read("smoke/$name")).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
        return FloatArray(b.remaining()).also { b.get(it) }
    }
    fun error(a:FloatArray,b:FloatArray):Float {
        check(a.size==b.size)
        return a.indices.maxOf { abs(a[it]-b[it]) }
    }
    fun compare(boxes:List<FloatArray>,expected:JSONArray) {
        check(boxes.size==expected.length())
        boxes.forEachIndexed { i,box ->
            val target=expected.getJSONArray(i).floats()
            check(error(box.take(4).toFloatArray(),target.take(4).toFloatArray())<=.002f)
            check(abs(box[4]-target[4])<=1e-6f)
        }
    }
    val cases=JSONArray(String(read("smoke/geometria_sintetica.json")))
    check(cases.length()==12)
    for(i in 0 until cases.length()) {
        val case=cases.getJSONObject(i)
        val g=Geometry(case.getInt("w"),case.getInt("h"))
        val boxes=case.getJSONArray("cajas_entrada")
        compare(List(boxes.length()) { g.invert(boxes.getJSONArray(it).floats()) },case.getJSONArray("cajas_esperadas"))
    }
    val expected=JSONObject(String(read("smoke/esperado.json")))
    val meta=expected.getJSONArray("detector_meta")
    val g=Geometry(meta.getInt(3),meta.getInt(4))
    val reference=vector("detector_salida_raw")
    val targets=expected.getJSONArray("detector_cajas")
    compare(detect(reference,g),targets)
    val raw=model.raw(vector("detector_entrada"))
    val boxes=detect(raw,g)
    val referenceBoxes=vector("detector_cajas_operativas").asList().chunked(5)
    check(boxes.size==referenceBoxes.size)
    val coordinates=boxes.indices.maxOf { i ->
        (0..3).maxOf { abs(boxes[i][it]-referenceBoxes[i][it]) }
    }
    val confidence=boxes.indices.maxOf { abs(boxes[it][4]-referenceBoxes[it][4]) }
    check(coordinates<=.002f && confidence<=1e-6f)
    val logits=model.logits(vector("clasificador_entrada"),2)
    val diff=error(logits,vector("clasificador_logits"))
    val predictions=logits.asList().chunked(43).map { Prediction(it.toFloatArray()) }
    val report="Geometrías 12/12 · cajas ${boxes.size} · Δ px $coordinates · Δ confianza $confidence · Δ raw ${error(raw,reference)} · Δ logits $diff · ${predictions.map { it.id to it.score }}"
    android.util.Log.i("ViaSegura",report)
    check(diff<=expected.getDouble("tolerancia_logit_fp32"))
    check(predictions.size==2 && !Prediction(FloatArray(43)).accepted)
    predictions.forEachIndexed { i,p ->
        check(p.id==expected.getJSONArray("clases").getInt(i))
        check(p.accepted==expected.getJSONArray("aceptadas").getBoolean(i))
        check(abs(p.score-expected.getJSONArray("puntuaciones").getDouble(i))<1e-5)
    }
    compare(boxes,targets)
    return "Paridad aprobada · $report"
}
