package com.platanotech.sesion20

import android.annotation.SuppressLint
import android.content.ContentValues
import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ArrayAdapter
import android.widget.*
import androidx.activity.enableEdgeToEdge
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayOutputStream
import java.util.Calendar



class OtrasActividadesActivity : AppCompatActivity() {


var txtResultado: TextView? = null
    var txtfecha: EditText? = null
    var dpfecha: DatePicker? = null

    lateinit var edtValor: EditText
    lateinit var edtNotas: EditText
    lateinit var btnGuardar: Button
    lateinit var spinner: Spinner
    lateinit var edtPlantas: EditText

    lateinit var spinnerFinca: Spinner


    lateinit var imagen: ImageView
    lateinit var btnFoto: Button



    // SPINNER FINCA

    var listaIds = ArrayList<Int>()
    var listaNombres = ArrayList<String>()

    var imagenBytes: ByteArray? = null

    // 📸 Cámara
    val getAction =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            if (bitmap != null) {
                imagen.setImageBitmap(bitmap)
                imagenBytes = convertirImagenBytes(bitmap)
            }
        }

    //  Permiso cámara
    val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            getAction.launch(null)
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    //  Galería
    val galeriaLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imagen.setImageURI(uri)
            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            imagenBytes = convertirImagenBytes(bitmap)
        }
    }

    @SuppressLint("MissingInflatedId")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.otras_actividades)

        txtfecha = findViewById(R.id.txtpeso)
        dpfecha = findViewById(R.id.dpfecha)
        txtResultado = findViewById(R.id.txtResultado)

        edtValor = findViewById(R.id.ediit_text_1)
        edtNotas = findViewById(R.id.edit_text_40)
        btnGuardar = findViewById(R.id.button8)
        spinner = findViewById(R.id.myspinner)
        edtPlantas = findViewById(R.id.myspinner2)
        btnFoto = findViewById(R.id.capture)
        spinnerFinca = findViewById(R.id.spinnerFinca)
        cargarFincas()
        //  ver la imagen
        imagen = ImageView(this)


        //  NUEVO DATEPICKER
        txtfecha?.setOnClickListener {
            mostrarDatePicker(txtfecha)

        }



        //  Spinner
        val items = listOf( "plateo", "deshoje", "desguasque")
        val adapter = ArrayAdapter(this, R.layout.caracteristicas_spinner, items)
        adapter.setDropDownViewResource(R.layout.dropdown_spinner)
        spinner.adapter = adapter

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, position: Int, id: Long) {
                val selectedItem = items[position]
                Toast.makeText(this@OtrasActividadesActivity, selectedItem, Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        //  Botón foto
        btnFoto.setOnClickListener {
            mostrarOpciones()
        }

        //  Guardar
        btnGuardar.setOnClickListener {
            guardarDatos()

            cargarFincas()
        }
    }

    //  FUNCIÓN DATEPICKER MODERNO
    fun mostrarDatePicker(editText: EditText?) {

        val calendario = Calendar.getInstance()
        val year = calendario.get(Calendar.YEAR)
        val month = calendario.get(Calendar.MONTH)
        val day = calendario.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(this, { _, y, m, d ->

            val mes = String.format("%02d", m + 1)
            val dia = String.format("%02d", d)

            val fechaFormateada = "$y-$mes-$dia"
            editText?.setText(fechaFormateada)

        }, year, month, day)

        datePicker.show()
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

        if (cursor.moveToFirst()) {
            do {
                listaIds.add(cursor.getInt(0))
                listaNombres.add(cursor.getString(1))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        //  SI NO HAY DATOS
        if (listaIds.isEmpty()) {

            txtResultado?.text = "⚠️ No hay fincas registradas"

            // Cargar spinner con mensaje
            val adapter = ArrayAdapter(
                this,
                R.layout.caracteristicas_spinner,   // 👈 CAMBIO AQUÍ
                listaNombres
            )

            adapter.setDropDownViewResource(R.layout.dropdown_spinner) // 👈 igual que el otro

            spinnerFinca.adapter = adapter

            spinnerFinca.isEnabled = false

        } else {

            val adapter = ArrayAdapter(
                this,
                R.layout.caracteristicas_spinner,
                listaNombres
            )
            adapter.setDropDownViewResource(R.layout.dropdown_spinner)
            spinnerFinca.adapter = adapter

            spinnerFinca.isEnabled = true

            // Limpiar mensaje si ya hay datos
            txtResultado?.text = ""
        }
    }
    //  Cámara
    fun tomar_foto() {
        requestPermission.launch(android.Manifest.permission.CAMERA)
    }

    //  Galería
    fun abrir_galeria() {
        galeriaLauncher.launch("image/*")
    }

    // Opciones
    fun mostrarOpciones() {
        val opciones = arrayOf("Tomar foto", "Elegir de galería")
        AlertDialog.Builder(this)
            .setTitle("Seleccionar opción")
            .setItems(opciones) { _, which ->
                when (which) {
                    0 -> tomar_foto()
                    1 -> abrir_galeria()
                }
            }
            .show()
    }

    // Convertir imagen
    fun convertirImagenBytes(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        return stream.toByteArray()
    }

    //  Guardar datos
    fun guardarDatos() {

        val valor = edtValor.text.toString()
        val tipoActividad = spinner.selectedItem.toString()
        val fecha = txtfecha?.text.toString()
        val notas = edtNotas.text.toString()
        val plantas = edtPlantas.text.toString()

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)

        if (usuarioId == -1) {
            Toast.makeText(this, "Error: usuario no logueado", Toast.LENGTH_SHORT).show()
            return
        }

        val valorInt = valor.toIntOrNull()

        if (valorInt == null) {
            Toast.makeText(this, "Ingrese un número válido", Toast.LENGTH_SHORT).show()
            return
        }

        if (tipoActividad.isEmpty()) {
            Toast.makeText(this, "Seleccione una actividad", Toast.LENGTH_SHORT).show()
            return
        }

        if (fecha.isEmpty()) {
            Toast.makeText(this, "Seleccione una fecha", Toast.LENGTH_SHORT).show()
            return
        }
        if (listaIds.isEmpty()) {
            Toast.makeText(this, "No hay fincas registradas", Toast.LENGTH_SHORT).show()
            return
        }

        val fincaId = listaIds[spinnerFinca.selectedItemPosition]

        val db = SQLite(this).writableDatabase

        val registro = ContentValues()
        registro.put("finca_id", fincaId)
        registro.put("valor", valorInt)
        registro.put("plantas", plantas.toIntOrNull() ?: 0)
        registro.put("tipo", tipoActividad)
        registro.put("fecha", fecha)
        registro.put("notas", notas)
        registro.put("usuario_id", usuarioId)

        if (imagenBytes != null) {
            registro.put("imagen", imagenBytes)
        }

        val resultado = db.insert("otras_actividades", null, registro)
        db.close()

        if (resultado != -1L) {
            Toast.makeText(this, "Registro guardado", Toast.LENGTH_SHORT).show()
            limpiarCampos()
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show()
        }
    }

    fun limpiarCampos() {
        edtValor.setText("")
        edtNotas.setText("")
        txtfecha?.setText("")
        spinner.setSelection(0)
        imagen.setImageDrawable(null)
        imagenBytes = null
    }
}