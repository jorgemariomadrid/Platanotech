package com.platanotech.sesion20

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.*

class ConsultasActivity : AppCompatActivity() {

    lateinit var spinnerFinca: Spinner
    lateinit var spinnerActividad: Spinner
    lateinit var fechaInicio: EditText
    lateinit var fechaFin: EditText
    lateinit var txtResultado: TextView

    var listaIds = ArrayList<Int>()
    var listaNombres = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.consultas)

        spinnerFinca = findViewById(R.id.spinnerFinca)
        spinnerActividad = findViewById(R.id.spinnerActividad)
        fechaInicio = findViewById(R.id.fechaInicio)
        fechaFin = findViewById(R.id.fechaFin)
        txtResultado = findViewById(R.id.txtResultado)

        cargarFincas()
        cargarActividades()

        //  DATEPICKERS
        fechaInicio.setOnClickListener {
            mostrarDatePicker(fechaInicio)
        }

        fechaFin.setOnClickListener {
            mostrarDatePicker(fechaFin)
        }
    }

    //  SPINNER FINCAS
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

        cursor.close()
        db.close()

        //  VALIDACIÓN: NO HAY FINCAS
        if (listaIds.isEmpty()) {

            // Mostrar mensaje en pantalla
            txtResultado.text = "⚠️ No hay fincas registradas"

            // Desactivar spinner para evitar errores
            spinnerFinca.isEnabled = false

            // limpiar el spinner
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listOf("Sin datos"))
            spinnerFinca.adapter = adapter

        } else {

            // Cargar  el spinner
            val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaNombres)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerFinca.adapter = adapter

            spinnerFinca.isEnabled = true
        }
    }

    // SPINNER ACTIVIDADES
    fun cargarActividades() {
        val actividades = listOf(
            "fertilizacion",
            "siembra",
            "cosecha",
            "embolse",
            "plateo",
            "desguasque",
            "deshoje"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, actividades)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerActividad.adapter = adapter
    }

    // FUNCIÓN DATEPICKER
    fun mostrarDatePicker(editText: EditText) {

        val calendario = Calendar.getInstance()
        val year = calendario.get(Calendar.YEAR)
        val month = calendario.get(Calendar.MONTH)
        val day = calendario.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(this, { _, y, m, d ->

            val mes = String.format("%02d", m + 1)
            val dia = String.format("%02d", d)

            val fechaFormateada = "$y-$mes-$dia"
            editText.setText(fechaFormateada)

        }, year, month, day)

        datePicker.show()
    }

    //  CONSULTA
    fun consulta(view: View) {

        if (listaIds.isEmpty()) {
            Toast.makeText(this, "No hay fincas", Toast.LENGTH_SHORT).show()
            return
        }

        val fincaId = listaIds[spinnerFinca.selectedItemPosition]
        val actividad = spinnerActividad.selectedItem.toString()
        val fInicio = fechaInicio.text.toString()
        val fFin = fechaFin.text.toString()

        if (fInicio.isEmpty() || fFin.isEmpty()) {
            Toast.makeText(this, "Ingrese fechas", Toast.LENGTH_SHORT).show()
            return
        }

        val db = SQLite(this).readableDatabase

        try {
            var query: String
            var args: Array<String>

            when (actividad) {

                "fertilizacion" -> {
                    query = """
            SELECT 
                IFNULL(SUM(valor),0),
                IFNULL(SUM(plantas),0)
            FROM fertilizacion
            WHERE finca_id = ?
            AND fecha BETWEEN ? AND ?
        """
                    args = arrayOf(fincaId.toString(), fInicio, fFin)
                }

                "siembra" -> {
                    query = """
            SELECT 
                IFNULL(SUM(valor),0),
                IFNULL(SUM(plantas),0)
            FROM siembra
            WHERE finca_id = ?
            AND fecha BETWEEN ? AND ?
        """
                    args = arrayOf(fincaId.toString(), fInicio, fFin)
                }

                "cosecha" -> {
                    query = """
        SELECT 
            IFNULL(SUM(valor),0),
            IFNULL(SUM(plantas),0),
            IFNULL(SUM(peso),0)
        FROM cosecha
        WHERE finca_id = ?
        AND fecha BETWEEN ? AND ?
    """
                    args = arrayOf(fincaId.toString(), fInicio, fFin)
                }

                "embolse" -> {
                    query = """
            SELECT 
                IFNULL(SUM(valor),0),
                IFNULL(SUM(plantas),0)
            FROM embolse
            WHERE finca_id = ?
            AND fecha BETWEEN ? AND ?
        """
                    args = arrayOf(fincaId.toString(), fInicio, fFin)
                }

                else -> {
                    query = """
            SELECT 
                IFNULL(SUM(valor),0),
                IFNULL(SUM(plantas),0)
            FROM otras_actividades
            WHERE finca_id = ?
            AND tipo = ?
            AND fecha BETWEEN ? AND ?
        """
                    args = arrayOf(fincaId.toString(), actividad, fInicio, fFin)
                }
            }
            val textoPlantas = when (actividad) {
                "fertilizacion" -> "Plantas fertilizadas"
                "siembra" -> "Plantas sembradas"
                "embolse" -> "Plantas embolsadas"
                "plateo" -> "Plantas plateadas"
                "cosecha" -> "Plantas cosechadas"
                "desguasque" -> "Plantas desguasqueadas"
                "deshoje" -> "Plantas deshojadas"
                else -> "Plantas intervenidas"
            }
            val cursor = db.rawQuery(query, args)

            if (cursor.moveToFirst()) {
                val totalValor = cursor.getInt(0)
                val totalPlantas = cursor.getInt(1)

                // peso
                val totalPeso = if (actividad == "cosecha") cursor.getDouble(2) else 0.0

                val formato = NumberFormat.getCurrencyInstance(Locale("es", "CO"))

                txtResultado.text = if (actividad == "cosecha") {
                    """
💰 Valor Total: ${formato.format(totalValor)}
🌱 $textoPlantas: $totalPlantas
⚖️ Peso total: ${"%.2f".format(totalPeso)} kg
""".trimIndent()
                } else {
                    """
💰 Valor Total: ${formato.format(totalValor)}
🌱 $textoPlantas: $totalPlantas
""".trimIndent()
                }
            }
            cursor.close()

        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }

        db.close()
    }
}
