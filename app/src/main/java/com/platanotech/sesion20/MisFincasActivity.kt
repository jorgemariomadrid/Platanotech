package com.platanotech.sesion20

import android.location.Geocoder
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.views.MapView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker

class MisFincasActivity : AppCompatActivity() {

    lateinit var spinnerFinca: Spinner
    lateinit var txtArea: TextView
    lateinit var txtPlantas: TextView
    lateinit var txtDireccion: TextView
    lateinit var map: MapView

    var listaIds = ArrayList<Int>()
    var listaNombres = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        setContentView(R.layout.mis_fincas)

        spinnerFinca = findViewById(R.id.spinnerFinca)
        txtArea = findViewById(R.id.txtArea)
        txtPlantas = findViewById(R.id.txtPlantas)
        txtDireccion = findViewById(R.id.txtDireccion)
        map = findViewById(R.id.map)

        map.setMultiTouchControls(true)

        cargarFincas()

        //  EVENTO DEL SPINNER
        spinnerFinca.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {

                val idFinca = listaIds[position]
                cargarDatosFinca(idFinca)
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    fun cargarFincas() {

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)

        if (usuarioId == -1) {
            Toast.makeText(this, "Sesión no encontrada", Toast.LENGTH_SHORT).show()
            return
        }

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

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listaNombres)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFinca.adapter = adapter

        cursor.close()
        db.close()
    }
    //  CARGAR DATOS DE LA FINCA
    fun cargarDatosFinca(id: Int) {

        val db = SQLite(this).readableDatabase

        val cursor = db.rawQuery(
            "SELECT area, nplantas, direccion, ubicacion FROM fincas WHERE id = ?",
            arrayOf(id.toString())
        )

        if (cursor.moveToFirst()) {

            val area = cursor.getString(0)
            val plantas = cursor.getString(1)
            val direccion = cursor.getString(2)
            val ubicacion = cursor.getString(3)

            txtArea.text = "Área: $area ha"
            txtPlantas.text = "Plantas: $plantas"
            txtDireccion.text = "Dirección: $direccion"

            // Mostrar en mapa
            try {
                val geocoder = Geocoder(this)
                val direcciones = geocoder.getFromLocationName(ubicacion, 1)

                if (direcciones != null && direcciones.isNotEmpty()) {

                    val lat = direcciones[0].latitude
                    val lon = direcciones[0].longitude

                    val punto = GeoPoint(lat, lon)

                    map.controller.setZoom(15.0)
                    map.controller.setCenter(punto)

                    val marcador = Marker(map)
                    marcador.position = punto
                    marcador.title = "Finca"

                    map.overlays.clear()
                    map.overlays.add(marcador)
                    map.invalidate()

                } else {
                    Toast.makeText(this, "No se pudo ubicar la dirección", Toast.LENGTH_SHORT)
                        .show()
                }

            } catch (e: Exception) {
                Toast.makeText(this, "Error obteniendo ubicación", Toast.LENGTH_SHORT).show()
            }


        }

        cursor.close()
        db.close()
    }


}


