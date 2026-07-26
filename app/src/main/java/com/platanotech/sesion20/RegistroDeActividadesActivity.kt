package com.platanotech.sesion20

import android.content.ContentValues
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RegistroDeActividadesActivity : AppCompatActivity() {


    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.registro_de_actividades)


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets

        }
        val btn: ImageButton = findViewById(R.id.imageB8)
        btn.setOnClickListener {
            startActivity(Intent(this, fertilizacion::class.java))


        }
        val btn2: ImageButton = findViewById(R.id.imageB7)
        btn2.setOnClickListener {
            startActivity(Intent(this, RegistroSiembraActivity::class.java))
        }
        val btn5: ImageButton = findViewById(R.id.imageB1)
        btn5.setOnClickListener {
            startActivity(Intent(this, EmbolseActivity::class.java))
        }
        val btn6: ImageButton = findViewById(R.id.imageB2)
        btn6.setOnClickListener {
            startActivity(Intent(this, OtrasActividadesActivity::class.java))
        }
        val btn9: ImageButton = findViewById(R.id.imageB9)
        btn9.setOnClickListener {
            startActivity(Intent(this, RegistroCosechaActivity::class.java))
        }
    }
}


