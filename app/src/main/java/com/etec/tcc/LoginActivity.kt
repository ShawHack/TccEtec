package com.etec.tcc

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.etec.tcc.auth.AuthStore

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val auth = AuthStore(this)
        if (auth.getSession() != null) {
            auth.getSession()?.let { RoleNavigator.openHome(this, it.role) }
            finish()
            return
        }

        findViewById<Button>(R.id.btnAcessar).setOnClickListener {
            val email = findViewById<EditText>(R.id.etEmail).text.toString()
            val senha = findViewById<EditText>(R.id.etSenha).text.toString()
            val session = auth.login(email, senha)
            if (session == null) {
                Toast.makeText(this, R.string.login_invalido, Toast.LENGTH_SHORT).show()
            } else {
                RoleNavigator.openHome(this, session.role)
                finish()
            }
        }

        findViewById<TextView>(R.id.txtRegistro).setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
}
