package pe.edu.unsaac.viasegura_ai

// GTSRB ClassId 0..42, signnames.csv.
val signs=listOf(
    "Máx. 20 km/h","Máx. 30 km/h","Máx. 50 km/h","Máx. 60 km/h","Máx. 70 km/h",
    "Máx. 80 km/h","Fin del límite de 80","Máx. 100 km/h","Máx. 120 km/h",
    "Prohibido adelantar","Prohibido adelantar para camiones > 3,5 t",
    "Prioridad en el próximo cruce","Vía con prioridad","Ceda el paso","Pare",
    "Circulación prohibida","Prohibido el paso a camiones > 3,5 t","Entrada prohibida",
    "Peligro general","Curva a la izquierda","Curva a la derecha","Doble curva",
    "Calzada irregular","Calzada resbaladiza","Estrechamiento por la derecha",
    "Obras","Semáforo","Peatones","Cruce de niños","Cruce de ciclistas",
    "Hielo o nieve","Animales silvestres","Fin de restricciones de velocidad y adelantamiento",
    "Giro obligatorio a la derecha","Giro obligatorio a la izquierda","Solo de frente",
    "De frente o a la derecha","De frente o a la izquierda","Pasar por la derecha",
    "Pasar por la izquierda","Rotonda obligatoria","Fin de prohibición de adelantar",
    "Fin de prohibición de adelantar para camiones > 3,5 t"
)

fun label(row:org.json.JSONObject):String {
    if(!row.has("class")) return "ROI vacía"
    val name=if(row.getBoolean("accepted")) signs[row.getInt("class")] else "Abstención"
    return "$name · %.2f %%".format(row.getDouble("score")*100)
}
