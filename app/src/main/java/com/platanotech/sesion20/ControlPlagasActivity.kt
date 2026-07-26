package com.platanotech.sesion20

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ControlPlagasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.control_plagas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val btn: ImageView = findViewById(R.id.imgFoto4)
        btn.setOnClickListener {
            startActivity(Intent(this, PicudoActivity::class.java))
        }
        val btn1: ImageView = findViewById(R.id.imgFoto2)
        btn1.setOnClickListener {
            startActivity(Intent(this, CochinillaActivity::class.java))
        }
        val btn2: ImageView = findViewById(R.id.imgFoto1)
        btn2.setOnClickListener {
            startActivity(Intent(this, NematodosActivity::class.java))
        }
        val btn3: ImageView = findViewById(R.id.imgFoto3)
        btn3.setOnClickListener {
            startActivity(Intent(this, AranarojaActivity::class.java))
        }
    }
}