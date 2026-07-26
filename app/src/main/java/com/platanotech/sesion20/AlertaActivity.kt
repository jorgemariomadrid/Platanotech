package com.platanotech.sesion20

import android.content.ContentValues
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class AlertaActivity : AppCompatActivity() {

    lateinit var contenedor: LinearLayout
    lateinit var spinnerFinca: Spinner
    lateinit var btnHistorial: Button

    var listaIds = ArrayList<Int>()
    var listaNombres = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.alerta)

        contenedor = findViewById(R.id.contenedorAlertas)
        spinnerFinca = findViewById(R.id.spinnerFincaAlertas)
        btnHistorial = findViewById(R.id.btnHistorial)

        //  BOTÓN HISTORIAL
        btnHistorial.setOnClickListener {
            startActivity(Intent(this, HistorialCosechasActivity::class.java))
        }

        cargarFincas()

        spinnerFinca.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                if (listaIds.isNotEmpty()) {
                    val fincaId = listaIds[position]
                    cargarAlertas(fincaId)
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    // CARGAR FINCAS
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
        spinnerFinca.adapter = adapter

        cursor.close()
        db.close()
    }

    //  CARGAR ALERTAS ACTIVAS
    fun cargarAlertas(fincaId: Int) {

        contenedor.removeAllViews()

        val db = SQLite(this).readableDatabase

        val cursor = db.rawQuery(
            "SELECT rowid, plantas, fecha, fecha_cosecha, distintivo FROM embolse WHERE finca_id = ? AND estado = 'activo'",
            arrayOf(fincaId.toString())
        )

        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val hoy = Calendar.getInstance().time

        while (cursor.moveToNext()) {

            val id = cursor.getInt(0)
            val plantas = cursor.getInt(1)
            val fechaEmbolse = cursor.getString(2)
            val fechaCosecha = cursor.getString(3)
            val distintivo = cursor.getString(4)

            if (fechaCosecha.isNullOrEmpty()) continue

            try {
                val fechaCosechaDate = formato.parse(fechaCosecha)

                val diferencia = fechaCosechaDate.time - hoy.time
                val dias = (diferencia / (1000 * 60 * 60 * 24)).toInt()

                if (dias <= 7) {

                    val alerta = TextView(this)

                    alerta.text = """
                        Distintivo: $distintivo
                        Plantas: $plantas
                        Fecha embolse: $fechaEmbolse
                        Fecha cosecha: $fechaCosecha
                        Días restantes: $dias
                    """.trimIndent()

                    alerta.setPadding(20, 20, 20, 20)

                    when {
                        dias <= 2 -> alerta.setBackgroundColor(Color.RED)
                        dias <= 4 -> alerta.setBackgroundColor(Color.parseColor("#FFA500"))
                        dias <= 8 -> alerta.setBackgroundColor(Color.YELLOW)
                    }

                    alerta.setTextColor(Color.BLACK)

                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    params.setMargins(0, 0, 0, 20)
                    alerta.layoutParams = params

                    alerta.setOnClickListener {

                        val builder = AlertDialog.Builder(this)
                        builder.setTitle("Completar embolse")
                        builder.setMessage("¿Marcar como cosechado?")

                        builder.setPositiveButton("Sí") { _, _ ->
                            marcarComoCompletado(id)
                        }

                        builder.setNegativeButton("Cancelar", null)
                        builder.show()
                    }

                    contenedor.addView(alerta)
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        cursor.close()
        db.close()
    }

    // MARCAR COMO COMPLETADO
    fun marcarComoCompletado(id: Int) {

        val db = SQLite(this).writableDatabase

        val values = ContentValues()
        values.put("estado", "completado")

        db.update(
            "embolse",
            values,
            "rowid = ?",
            arrayOf(id.toString())
        )

        db.close()

        Toast.makeText(this, "Embolse completado", Toast.LENGTH_SHORT).show()

        val fincaId = listaIds[spinnerFinca.selectedItemPosition]
        cargarAlertas(fincaId)
    }
}