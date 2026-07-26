package com.platanotech.sesion20

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class HistorialCosechasActivity : AppCompatActivity() {

    lateinit var spinner: Spinner
    lateinit var contenedor: LinearLayout

    var listaIds = ArrayList<Int>()
    var listaNombres = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.historial_cosechas)

        spinner = findViewById(R.id.spinnerHistorial)
        contenedor = findViewById(R.id.contenedorHistorial)

        cargarFincas()

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (listaIds.isNotEmpty()) {
                    cargarHistorial(listaIds[position])
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    fun cargarFincas() {

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)


        val db = SQLite(this).readableDatabase
        val cursor = db.rawQuery(
            "SELECT id, nombre FROM fincas WHERE usuario_id=?",
            arrayOf(usuarioId.toString())
        )

        listaIds.clear()
        listaNombres.clear()

        while (cursor.moveToNext()) {
            listaIds.add(cursor.getInt(0))
            listaNombres.add(cursor.getString(1))
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listaNombres
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        cursor.close()
        db.close()
    }

    fun cargarHistorial(fincaId: Int) {

        contenedor.removeAllViews()

        val db = SQLite(this).readableDatabase

        val cursor = db.rawQuery(
            "SELECT plantas, fecha, fecha_cosecha, distintivo FROM embolse WHERE finca_id = ? AND estado = 'completado'",
            arrayOf(fincaId.toString())
        )

        while (cursor.moveToNext()) {

            val plantas = cursor.getInt(0)
            val fecha = cursor.getString(1)
            val fechaCosecha = cursor.getString(2)
            val distintivo = cursor.getString(3)

            val item = TextView(this)

            item.text = """
                Distintivo: $distintivo
                Plantas: $plantas
                Fecha embolse: $fecha
                Fecha cosecha: $fechaCosecha
            """.trimIndent()

            item.setPadding(20, 20, 20, 20)
            item.setBackgroundColor(Color.parseColor("#C8E6C9")) // verde suave
            item.setTextColor(Color.BLACK)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, 20)

            item.layoutParams = params

            contenedor.addView(item)
        }

        cursor.close()
        db.close()
    }
}