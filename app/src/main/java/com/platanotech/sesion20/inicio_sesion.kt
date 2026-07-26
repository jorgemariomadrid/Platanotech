package com.platanotech.sesion20

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.common.api.ApiException




class inicio_sesion : AppCompatActivity() {

    lateinit var googleSignInClient:GoogleSignInClient
    val RC_SIGN_IN = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val email = findViewById<EditText>(R.id.editTextText)
        val password = findViewById<EditText>(R.id.editTextTextPassword)
        val btnLogin = findViewById<Button>(R.id.button29)
        val btnRegistro = findViewById<Button>(R.id.button3)



        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)

        val btnGoogle = findViewById<Button>(R.id.button2)
        btnGoogle.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            startActivityForResult(signInIntent, RC_SIGN_IN)
        }

        fun hashPassword(password: String): String {
            val bytes = password.toByteArray()
            val md = java.security.MessageDigest.getInstance("SHA-256")
            val digest = md.digest(bytes)
            return digest.joinToString("") { "%02x".format(it) }
        }
        //  LOGIN
        btnLogin.setOnClickListener {

            val correo = email.text.toString()
            val pass = password.text.toString()

            if (correo.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Campos vacíos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passHash = hashPassword(pass)

            val conexion = SQLite(this)
            val db = conexion.readableDatabase

            val cursor = db.rawQuery(
                "SELECT id, nombre FROM usuario WHERE correo=? AND password=?",
                arrayOf(correo, passHash)
            )

            if (cursor.moveToFirst()) {

                val userId = cursor.getInt(0)
                val nombre = cursor.getString(1)

                Toast.makeText(this, "Bienvenido $nombre", Toast.LENGTH_SHORT).show()

                val prefs = getSharedPreferences("sesion", MODE_PRIVATE)
                prefs.edit().putInt("usuario_id", userId).apply()

                startActivity(Intent(this, Principal::class.java))
                finish()

            } else {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show()
            }

            cursor.close()
        }

        //  BOTÓN REGISTRO
        btnRegistro.setOnClickListener {
            val intent = Intent(this, Registro::class.java)
            startActivity(intent)
        }

        //  AJUSTE PANTALLA
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }




    }

    fun registrarOLoginGoogle(nombre: String, correo: String) {

        val dbHelper = SQLite(this)
        val db = dbHelper.writableDatabase

        val cursor = db.rawQuery(
            "SELECT id FROM usuario WHERE correo=?",
            arrayOf(correo)
        )

        val prefs = getSharedPreferences("sesion", MODE_PRIVATE)

        if (cursor.moveToFirst()) {
            //   LOGIN
            val userId = cursor.getInt(0)
            prefs.edit().putInt("usuario_id", userId).apply()

        } else {
            //  REGISTRO AUTOMÁTICO

            val values = ContentValues().apply {
                put("nombre", nombre)
                put("telefono", "")
                put("correo", correo)
                put("municipio_residencia", "")
                put("password", "")
                put("tipo_login", "google")
            }

            val userId = db.insert("usuario", null, values)

            prefs.edit().putInt("usuario_id", userId.toInt()).apply()

            Toast.makeText(this, "Registrado con Google", Toast.LENGTH_SHORT).show()
        }

        cursor.close()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {

            val task = GoogleSignIn.getSignedInAccountFromIntent(data)

            try {
                val account = task.getResult(ApiException::class.java)

                val nombre = account.displayName
                val correo = account.email

                //  LLAMADA CLAVE
                registrarOLoginGoogle(nombre!!, correo!!)

                Toast.makeText(this, "Bienvenido $nombre", Toast.LENGTH_SHORT).show()

                startActivity(Intent(this, Principal::class.java))
                finish()

            } catch (e: ApiException) {
                Toast.makeText(this, "Error: ${e.statusCode}", Toast.LENGTH_LONG).show()
            }
        }
    }
}