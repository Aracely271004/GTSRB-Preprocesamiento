package pe.edu.unsaac.viasegura_ai

import android.content.Intent
import android.app.Activity
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import org.opencv.android.OpenCVLoader
import org.json.JSONObject


import java.util.concurrent.Executors

class MainActivity : FlutterActivity() {
    private val worker=Executors.newSingleThreadExecutor()
    private var pending:MethodChannel.Result?=null
    private var vision:Vision?=null
    private fun read(name:String)=assets.open("flutter_assets/assets/$name").use { it.readBytes() }

    override fun configureFlutterEngine(engine:FlutterEngine) {
        super.configureFlutterEngine(engine)
        engine.platformViewsController.registry.registerViewFactory("rear",RearFactory(this,worker,engine.dartExecutor.binaryMessenger) {
            vision ?: Vision(::read).also { vision=it }
        })
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.getBooleanExtra("smoke",false)) {
            worker.execute {
                try {
                    val model=Vision(::read).also { vision=it }
                    val report=smoke(model,::read)
                    filesDir.resolve("paridad.txt").writeText(report)
                    android.util.Log.i("ViaSegura",report)
                } catch(e:Exception) {
                    filesDir.resolve("paridad.txt").writeText(e.stackTraceToString())
                    android.util.Log.e("ViaSegura","Fallo de paridad",e)
                }
            }
        }
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE != 0 && intent.getBooleanExtra("fixtures",false)) {
            worker.execute {
                val file=filesDir.resolve("run.json")
                try {
                    check(OpenCVLoader.initLocal())
                    val start=System.nanoTime()
                    val model=Vision(::read).also { vision=it }
                    val report=org.json.JSONObject().put("init_ms",(System.nanoTime()-start)/1e6)
                    if(intent.getBooleanExtra("probe",false)) {
                        model.verifyArea()
                        filesDir.resolve("area.txt").writeText("INTER_AREA 96x72 -> 48x36 + 6+6 OK · "+org.opencv.core.Core.VERSION)
                    }
                    filesDir.listFiles()!!.filter { it.extension=="png" }.sortedBy { it.name }.forEach { photo ->
                        val bytes=photo.readBytes()
                        if(intent.getBooleanExtra("probe",false)) {
                            model.evaluate(bytes,filesDir.resolve("probe").resolve(photo.name))
                        }
                        repeat(3) { model.evaluate(bytes) }
                        val rows=org.json.JSONArray()
                        repeat(30) { rows.put(model.evaluate(bytes)) }
                        report.put(photo.name,rows)
                    }
                    file.writeText(report.toString())
                } catch(e:Exception) { file.writeText(e.stackTraceToString()) }
            }
        }
        MethodChannel(engine.dartExecutor.binaryMessenger,"vision").setMethodCallHandler { call,result ->
            when(call.method) {
                "permission" -> {
                    if(cameraStatus()=="ok") result.success("ok")
                    else if(permission!=null) result.error("busy","Solicitud en curso",null)
                    else {
                        permission=result
                        requestPermissions(arrayOf(android.Manifest.permission.CAMERA),93)
                    }
                }
                "settings" -> {
                    startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        android.net.Uri.parse("package:$packageName")))
                    result.success(null)
                }
                "smoke" -> execute(result) { smoke(it,::read) }
                "report" -> execute(result) {
                    val report=JSONObject(filesDir.resolve("run.json").readText())
                    report.keys().asSequence().filter { it.endsWith(".png") }.sorted().joinToString("\n") {
                        val rows=report.getJSONArray(it)
                        "$it · ${rows.length()} ejecuciones\n"+describe(rows.getJSONObject(0))
                    }
                }
                "image" -> {
                    pending=result
                    startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),77)
                }
                else -> result.notImplemented()
            }
        }
    }

    private fun describe(result:JSONObject):String {
        val boxes=result.getJSONArray("boxes")
        return (0 until boxes.length()).joinToString("\n") {
            val row=boxes.getJSONObject(it)
            "Caja ${row.getJSONArray("box")}\n${label(row)}"
        }.ifEmpty { "Sin detecciones" }
    }

    private fun execute(result:MethodChannel.Result,task:(Vision)->String) {
        worker.execute {
            val message=try {
                val model=vision ?: Vision(::read).also { vision=it }
                task(model)
            } catch(e:Exception) {
                android.util.Log.e("ViaSegura","Diagnóstico",e)
                "Error: $e"
            }
            runOnUiThread { result.success(message) }
        }
    }

    override fun onActivityResult(code:Int,status:Int,data:Intent?) {
        super.onActivityResult(code,status,data)
        if(code!=77) return
        val result=pending ?: return
        pending=null
        val uri=data?.data
        if(status!=Activity.RESULT_OK || uri==null) return result.success("Selección cancelada")
        execute(result) { model ->
            check(OpenCVLoader.initLocal())
            val bytes=contentResolver.openInputStream(uri)!!.use { it.readBytes() }
            describe(model.evaluate(bytes))
        }
    }

    private var permission:MethodChannel.Result?=null

    override fun onRequestPermissionsResult(code:Int,permissions:Array<out String>,results:IntArray) {
        super.onRequestPermissionsResult(code,permissions,results)
        if(code==93) {
            permission?.success(cameraStatus())
            permission=null
        }
    }

    private fun cameraStatus():String {
        val camera=android.Manifest.permission.CAMERA
        return when {
            checkSelfPermission(camera)==0 -> "ok"
            shouldShowRequestPermissionRationale(camera) -> "retry"
            else -> "settings"
        }
    }

    override fun onDestroy() {
        worker.execute { vision?.close() }
        worker.shutdown()
        super.onDestroy()
    }
}
