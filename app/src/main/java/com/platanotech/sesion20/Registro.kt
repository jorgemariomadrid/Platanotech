package com.platanotech.sesion20

import android.widget.EditText
import android.view.View
import android.widget.Toast
import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.security.MessageDigest

class Registro : AppCompatActivity() {

    lateinit var nombre: EditText
    lateinit var telefono: EditText
    lateinit var correo: EditText
    lateinit var municipio_residencia: EditText

    lateinit var password: EditText

    lateinit var confirmarPassword: EditText



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        val con = SQLite(this)
        val bd = con.writableDatabase
        bd.close()

        nombre = findViewById(R.id.edit_text_8)
        telefono = findViewById(R.id.edit_text_2)
        correo = findViewById(R.id.edit_text_4)
        municipio_residencia = findViewById(R.id.edit_text_1)
        password = findViewById(R.id.editTextTextPassword)
        confirmarPassword = findViewById(R.id.editText_confirmar_password)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btn: Button = findViewById(R.id.button5)
        btn.setOnClickListener {

            val intent: Intent = Intent(this, inicio_sesion::class.java)
            startActivity(intent)
        }

    }



    fun hashPassword(password: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())

        return bytes.joinToString("") {
            "%02x".format(it)
        }
    }

    fun existeCorreo(correo: String): Boolean {

        val con = SQLite(this)
        val bd = con.readableDatabase

        val cursor = bd.rawQuery(
            "SELECT id FROM usuario WHERE LOWER(correo) = LOWER(?)",
            arrayOf(correo)
        )

        val existe = cursor.moveToFirst()

        cursor.close()
        bd.close()

        return existe
    }

    fun insertar_R(view: View) {

        val con = SQLite(this)
        val bd = con.writableDatabase

        val nombreText = nombre.text.toString().trim()
        val telefonoText = telefono.text.toString().trim()
        val correoText = correo.text.toString().trim()
        val municipioText = municipio_residencia.text.toString().trim()
        val passwordText = password.text.toString().trim()
        val confirmarPasswordText = confirmarPassword.text.toString().trim()

        //  VALIDAR CAMPOS VACÍOS
        if (nombreText.isEmpty() || telefonoText.isEmpty() || correoText.isEmpty()
            || municipioText.isEmpty() || passwordText.isEmpty() || confirmarPasswordText.isEmpty()) {

            Toast.makeText(this, "Debe completar todos los campos", Toast.LENGTH_SHORT).show()
            return
        }
        //  VALIDAR CONTRASEÑAS
        if (passwordText != confirmarPasswordText) {
            confirmarPassword.error = "Las contraseñas no coinciden"
            confirmarPassword.requestFocus()
            return
        }
        //  VALIDAR CONTRASEÑAS IGUALES
        if (passwordText != confirmarPasswordText) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
            return
        }

        //  VALIDAR LONGITUD (opcional pero recomendado)
        if (passwordText.length < 6) {
            Toast.makeText(this, "La contraseña debe tener mínimo 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        //  VALIDAR CORREO DUPLICADO
        if (existeCorreo(correoText)) {
            Toast.makeText(this, "Este correo ya está registrado", Toast.LENGTH_SHORT).show()
            return
        }
        val passwordHash = hashPassword(passwordText)
        val registro = ContentValues()
        registro.put("nombre", nombreText)
        registro.put("telefono", telefonoText)
        registro.put("correo", correoText)
        registro.put("municipio_residencia", municipioText)
        registro.put("password", passwordHash)

        val resultado = bd.insert("usuario", null, registro)

        if (resultado != -1L) {

            Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()

            nombre.setText("")
            telefono.setText("")
            correo.setText("")
            municipio_residencia.setText("")
            password.setText("")
            confirmarPassword.setText("")

            nombre.requestFocus()

        } else {
            Toast.makeText(this, "Error al registrar", Toast.LENGTH_SHORT).show()
        }

        bd.close()
    }
}
