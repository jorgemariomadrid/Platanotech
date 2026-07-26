package com.platanotech.sesion20

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import java.util.*

import org.osmdroid.config.Configuration
import org.osmdroid.views.MapView
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker

class RegistroFinca : AppCompatActivity() {

    lateinit var nombreFinca: EditText
    lateinit var area: EditText
    lateinit var nplantas: EditText
    lateinit var direccion: EditText

    lateinit var fusedLocationClient: FusedLocationProviderClient
    lateinit var map: MapView

    var ubicacionTexto: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //  Configuración de intancia de OpenStreetMap
        Configuration.getInstance().load(
            applicationContext,
            getSharedPreferences("osmdroid", MODE_PRIVATE)
        )

        setContentView(R.layout.activity_registrofinca)

        nombreFinca = findViewById(R.id.edit_text_4)
        area = findViewById(R.id.edit_text_2)
        nplantas = findViewById(R.id.edit_text_3)
        direccion = findViewById(R.id.edit_text_5)

        map = findViewById(R.id.map)
        map.setMultiTouchControls(true)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }

    fun obtenerUbicacionClick(view: View) {

        Toast.makeText(this, "Obteniendo ubicación...", Toast.LENGTH_SHORT).show()

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )
            return
        }

        //  PRIMER INTENTO
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { location ->

            if (location != null) {
                mostrarUbicacion(location.latitude, location.longitude)
            } else {
                // si  FALLÓ → usar método alterno
                obtenerUbicacionForzada()
            }
        }
    }

    @RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
    fun obtenerUbicacionForzada() {

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000
        ).build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {

                val location = result.lastLocation

                if (location != null) {
                    mostrarUbicacion(location.latitude, location.longitude)
                    fusedLocationClient.removeLocationUpdates(this)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            mainLooper
        )
    }

    fun mostrarUbicacion(lat: Double, lon: Double) {

        val punto = GeoPoint(lat, lon)

        map.controller.setZoom(15.0)
        map.controller.setCenter(punto)

        val marcador = Marker(map)
        marcador.position = punto
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        marcador.title = "Mi finca"

        map.overlays.clear()
        map.overlays.add(marcador)
        map.invalidate()

        val geocoder = Geocoder(this, Locale.getDefault())
        val direcciones = geocoder.getFromLocation(lat, lon, 1)

        ubicacionTexto = if (direcciones != null && direcciones.isNotEmpty()) {
            direcciones[0].getAddressLine(0)
        } else {
            "Lat: $lat, Lon: $lon"
        }

        Toast.makeText(this, "Ubicación obtenida", Toast.LENGTH_SHORT).show()
    }

    fun existeFinca(nombre: String, usuarioId: Int): Boolean {

        val con = SQLite(this)
        val bd = con.readableDatabase

        val cursor = bd.rawQuery(
            "SELECT id FROM fincas WHERE nombre = ? AND usuario_id = ?",
            arrayOf(nombre, usuarioId.toString())
        )

        val existe = cursor.moveToFirst()

        cursor.close()
        bd.close()

        return existe
    }

    fun insertar(view: View) {

        val nombreText = nombreFinca.text.toString().trim()

        //  OBTENER USUARIO PRIMERO
        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)

        if (usuarioId == -1) {
            Toast.makeText(this, "Error: usuario no logueado", Toast.LENGTH_SHORT).show()
            return
        }

        //  VALIDAR DUPLICADO POR USUARIO
        if (existeFinca(nombreText, usuarioId)) {
            Toast.makeText(this, "Ya existe una finca con ese nombre", Toast.LENGTH_SHORT).show()
            return
        }

        if (ubicacionTexto.isEmpty()) {
            Toast.makeText(this, "Debe obtener la ubicación primero", Toast.LENGTH_SHORT).show()
            return
        }

        val con = SQLite(this)
        val bd = con.writableDatabase

        val registro = ContentValues()
        registro.put("nombre", nombreText)
        registro.put("area", area.text.toString())
        registro.put("ubicacion", ubicacionTexto)
        registro.put("nplantas", nplantas.text.toString())
        registro.put("direccion", direccion.text.toString())
        registro.put("usuario_id", usuarioId)

        val resultado = bd.insert("fincas", null, registro)

        if (resultado != -1L) {
            Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
            limpiarCampos()
        } else {
            Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show()
        }

        bd.close()
    }
    fun limpiarCampos() {

        nombreFinca.setText("")
        area.setText("")
        nplantas.setText("")
        direccion.setText("")

        //  Limpiar ubicación guardada
        ubicacionTexto = ""

        //  Limpiar mapa
        map.overlays.clear()
        map.invalidate()

        //  Opcional: volver a posición inicial (zoom general)
        map.controller.setZoom(5.0)

        //  Enfocar primer campo
        nombreFinca.requestFocus()
    }
}