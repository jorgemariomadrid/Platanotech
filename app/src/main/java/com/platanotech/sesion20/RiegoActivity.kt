package com.platanotech.sesion20

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class RiegoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.riego)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btnWeb: Button = findViewById(R.id.button4)

        btnWeb.setOnClickListener {

            val url =
                "https://wikifarmer.com/library/es/article/necesidades-de-agua-de-los-platanos-y-sistemas-de-riego"   // página que quieres abrir
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))

            startActivity(intent)

        }
    }
}