package com.platanotech.sesion20

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity


class UsuarioActivity : AppCompatActivity() {

    lateinit var dbHelper: SQLite

    lateinit var etNombre: EditText
    lateinit var etTelefono: EditText
    lateinit var etCorreo: EditText
    lateinit var etMunicipio: EditText

    lateinit var etPasswordActual: EditText
    lateinit var etPasswordNueva: EditText

    lateinit var btnActualizar: Button
    lateinit var btnCambiarPassword: Button



    lateinit var imageView: ImageView
    var imagenBytes: ByteArray? = null

    lateinit var btnCerrarSesion: Button

    val seleccionarImagen = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {

            val inputStream = contentResolver.openInputStream(it)
            var bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)

            //  LEER ORIENTACIÓN DE LA IMAGEN
            val exif = androidx.exifinterface.media.ExifInterface(
                contentResolver.openInputStream(it)!!
            )

            val orientacion = exif.getAttributeInt(
                androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
                androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = android.graphics.Matrix()

            when (orientacion) {
                androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            //  ROTACIÓN
            bitmap = android.graphics.Bitmap.createBitmap(
                bitmap,
                0,
                0,
                bitmap.width,
                bitmap.height,
                matrix,
                true
            )

            // REDUCIR TAMAÑO
            val bitmapReducido = android.graphics.Bitmap.createScaledBitmap(bitmap, 300, 300, true)

            val stream = java.io.ByteArrayOutputStream()
            bitmapReducido.compress(android.graphics.Bitmap.CompressFormat.JPEG, 30, stream)

            imagenBytes = stream.toByteArray()

            imageView.setImageBitmap(bitmapReducido)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.usuario)

        dbHelper = SQLite(this)

        etNombre = findViewById(R.id.etNombre)
        etTelefono = findViewById(R.id.etTelefono)
        etCorreo = findViewById(R.id.etCorreo)
        etMunicipio = findViewById(R.id.etMunicipio)

        etPasswordActual = findViewById(R.id.etPasswordActual)
        etPasswordNueva = findViewById(R.id.etPasswordNueva)

        btnActualizar = findViewById(R.id.btnActualizar)
        btnCambiarPassword = findViewById(R.id.btnCambiarPassword)
        imageView = findViewById(R.id.imageView3)

        btnCerrarSesion = findViewById(R.id.btnCerrar_sesion)



        imageView.setOnClickListener {
            seleccionarImagen.launch("image/*")
        }

        cargarDatos()

        btnActualizar.setOnClickListener {
            actualizarDatos()
        }

        btnCambiarPassword.setOnClickListener {
            cambiarPassword()
        }

        btnCerrarSesion.setOnClickListener {
            cerrarSesion()
        }
    }

    //  Cargar datos del usuario
    private fun cargarDatos() {
        val db = dbHelper.readableDatabase
        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)

        val cursor = db.rawQuery(
            "SELECT * FROM usuario WHERE id = ?",
            arrayOf(usuarioId.toString())
        )
        if (cursor.moveToFirst()) {
            etNombre.setText(cursor.getString(1))
            etTelefono.setText(cursor.getString(2))
            etCorreo.setText(cursor.getString(3))
            etMunicipio.setText(cursor.getString(6))

            val imagen = cursor.getBlob(5)

            if (imagen != null && imagen.isNotEmpty()) {
                val bitmap = android.graphics.BitmapFactory.decodeByteArray(imagen, 0, imagen.size)

                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                } else {
                    imageView.setImageResource(R.drawable.perfil_default)
                }
            } else {
                imageView.setImageResource(R.drawable.perfil_default)
            }
        }

        cursor.close()
    }

    //  Actualizar datos
    private fun actualizarDatos() {
        val db = dbHelper.writableDatabase
        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)
        val values = ContentValues().apply {
            put("nombre", etNombre.text.toString())
            put("telefono", etTelefono.text.toString())
            put("correo", etCorreo.text.toString())
            put("municipio_residencia", etMunicipio.text.toString())


            if (imagenBytes != null && imagenBytes!!.isNotEmpty()) {
                put("imagen_p", imagenBytes)
            }
        }

        db.update("usuario", values, "id=?", arrayOf(usuarioId.toString()))

        Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show()
    }

    //  Cambiar contraseña
    private fun cambiarPassword() {

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        val usuarioId = prefs.getInt("usuario_id", -1)

        if (usuarioId == -1) {
            Toast.makeText(this, "Sesión no válida", Toast.LENGTH_SHORT).show()
            return
        }

        val passwordActualTexto = etPasswordActual.text.toString().trim()
        val passwordNuevaTexto = etPasswordNueva.text.toString().trim()

        if (passwordActualTexto.isEmpty() || passwordNuevaTexto.isEmpty()) {
            Toast.makeText(this, "Debe completar los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val db = dbHelper.readableDatabase

        val cursor = db.rawQuery(
            "SELECT password FROM usuario WHERE id = ?",
            arrayOf(usuarioId.toString())
        )

        if (cursor.moveToFirst()) {

            val passwordActualBD = cursor.getString(0)

            //  ENCRIPTAR PASSWORD INGRESADA
            val passwordActualHash = hashPassword(passwordActualTexto)

            if (passwordActualHash == passwordActualBD) {

                //  ENCRIPTAR NUEVA PASSWORD
                val passwordNuevaHash = hashPassword(passwordNuevaTexto)

                val dbUpdate = dbHelper.writableDatabase
                val values = ContentValues().apply {
                    put("password", passwordNuevaHash)
                }

                dbUpdate.update(
                    "usuario",
                    values,
                    "id=?",
                    arrayOf(usuarioId.toString())
                )

                Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show()

                // limpiar campos
                etPasswordActual.setText("")
                etPasswordNueva.setText("")

            } else {
                Toast.makeText(this, "Contraseña actual incorrecta", Toast.LENGTH_SHORT).show()
            }
        }

        cursor.close()
    }
    private fun cerrarSesion() {

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)

        //  BORRAR DATOS DE SESIÓN
        prefs.edit().clear().apply()

        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()

        //  VOLVER AL LOGIN
        val intent = Intent(this, inicio_sesion::class.java)
        startActivity(intent)
        finish()
    }

    fun hashPassword(password: String): String {
        val bytes = java.security.MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }
}