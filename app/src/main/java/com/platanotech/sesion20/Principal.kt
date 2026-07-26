package com.platanotech.sesion20

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Principal : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.principal)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btn: ImageButton = findViewById(R.id.imageB1)
        btn.setOnClickListener {
            startActivity(Intent(this, RegistroDeActividadesActivity::class.java))
        }
        val btn2: ImageButton = findViewById(R.id.imageB2)
        btn2.setOnClickListener {
            startActivity(Intent(this, ControlPlagasActivity::class.java))
        }
        val btn5: ImageButton = findViewById(R.id.imageB3)
        btn5.setOnClickListener {
            startActivity(Intent(this, MaterialEducativoActivity::class.java))
        }

        val btn4: ImageButton = findViewById(R.id.imageB7)
        btn4.setOnClickListener {
            startActivity(Intent(this, MisFincasActivity::class.java))
        }

        val btn3: ImageButton = findViewById(R.id.imageB8)
        btn3.setOnClickListener {
            startActivity(Intent(this, RegistroFinca::class.java))
        }
            val btn6: ImageButton = findViewById(R.id.myVectorButton1)
            btn6.setOnClickListener {
                startActivity(Intent(this, UsuarioActivity::class.java))



        }
        val btn8: ImageButton = findViewById(R.id.imageB2)
        btn8.setOnClickListener {
            startActivity(Intent(this, ControlPlagasActivity::class.java))



        }

        val btn7: Button = findViewById(R.id.button40)
        btn7.setOnClickListener {

            val intent: Intent = Intent(this, AlertaActivity::class.java)

            startActivity(intent)

        }
        val btn9: Button = findViewById(R.id.button50)
        btn9.setOnClickListener {

            val intent: Intent = Intent(this, ConsultasActivity::class.java)

            startActivity(intent)

        }
    }
}