package com.platanotech.sesion20

import android.app.DatePickerDialog
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayOutputStream
import java.util.Calendar

class EmbolseActivity : AppCompatActivity() {

    lateinit var txtfecha: EditText

    lateinit var edtValor: EditText
    lateinit var edtPlantas: EditText
    lateinit var edtNotas: EditText
    lateinit var btnGuardar: Button

    lateinit var imagen: ImageView
    lateinit var btnFoto: Button

    lateinit var edtDistintivo: EditText
    lateinit var txtFechaCosecha: EditText

    // SPINNER FINCA
    lateinit var spinnerFinca: Spinner
    var listaIds = ArrayList<Int>()
    var listaNombres = ArrayList<String>()

    var imagenBytes: ByteArray? = null

    val getAction =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            if (bitmap != null) {
                imagen.setImageBitmap(bitmap)
                imagenBytes = convertirImagenBytes(bitmap)
            }
        }

    val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            getAction.launch(null)
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    val galeriaLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            imagen.setImageURI(uri)
            val bitmap = MediaStore.Images.Media.getBitmap(this.contentResolver, uri)
            imagenBytes = convertirImagenBytes(bitmap)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.embolse)

        txtfecha = findViewById(R.id.txtpeso)

        edtValor = findViewById(R.id.ediit_text_1)
        edtPlantas = findViewById(R.id.myspinner)
        edtNotas = findViewById(R.id.edit_text_40)

        btnGuardar = findViewById(R.id.button8)
        btnFoto = findViewById(R.id.capture)

        spinnerFinca = findViewById(R.id.spinnerFinca)

        edtDistintivo = findViewById(R.id.edtDistintivo)
        txtFechaCosecha = findViewById(R.id.txtFechaCosecha)

        imagen = ImageView(this)

        // NUEVO DATEPICKER
        txtfecha.setOnClickListener {
            mostrarDatePicker(txtfecha)
        }

        txtFechaCosecha.setOnClickListener {
            mostrarDatePicker(txtFechaCosecha)
        }

        btnFoto.setOnClickListener {
            mostrarOpciones()
        }

        btnGuardar.setOnClickListener {
            guardarDatos()
        }

        cargarFincas()
    }

    //  FUNCIÓN DATEPICKER MODERNO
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

    //  CARGAR FINCAS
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
            R.layout.spinner_item,
            listaNombres
        )

        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerFinca.adapter = adapter

        cursor.close()
        db.close()
    }

    fun tomar_foto() {
        requestPermission.launch(android.Manifest.permission.CAMERA)
    }

    fun abrir_galeria() {
        galeriaLauncher.launch("image/*")
    }

    fun mostrarOpciones() {
        val opciones = arrayOf("Tomar foto", "Elegir de galería")

        val builder = AlertDialog.Builder(this)
        builder.setTitle("Seleccionar opción")

        builder.setItems(opciones) { _, which ->
            when (which) {
                0 -> tomar_foto()
                1 -> abrir_galeria()
            }
        }

        builder.show()
    }

    fun convertirImagenBytes(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        return stream.toByteArray()
    }

    //  GUARDAR
    fun guardarDatos() {

        val valor = edtValor.text.toString()
        val plantas = edtPlantas.text.toString()
        val fecha = txtfecha.text.toString()
        val notas = edtNotas.text.toString()
        val distintivo = edtDistintivo.text.toString()
        val fechaCosecha = txtFechaCosecha.text.toString()

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)

        if (usuarioId == -1) {
            Toast.makeText(this, "Error: usuario no logueado", Toast.LENGTH_SHORT).show()
            return
        }

        if (valor.isEmpty() || plantas.isEmpty() || fecha.isEmpty() || distintivo.isEmpty() || fechaCosecha.isEmpty()) {
            Toast.makeText(this, "Complete los campos", Toast.LENGTH_SHORT).show()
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
        registro.put("valor", valor.toIntOrNull() ?: 0)
        registro.put("plantas", plantas.toIntOrNull() ?: 0)
        registro.put("fecha", fecha)
        registro.put("notas", notas)
        registro.put("distintivo", distintivo)
        registro.put("fecha_cosecha", fechaCosecha)
        registro.put("usuario_id", usuarioId)

        if (imagenBytes != null) {
            registro.put("imagen", imagenBytes)
        }

        val resultado = db.insert("embolse", null, registro)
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
        edtPlantas.setText("")
        txtfecha.setText("")
        edtNotas.setText("")
        imagen.setImageDrawable(null)
        imagenBytes = null
        edtDistintivo.setText("")
        txtFechaCosecha.setText("")
    }
}
