package com.etec.tcc

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.etec.tcc.auth.AuthStore
import com.etec.tcc.auth.UserRole

class bemvindo : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AuthStore(this).getSession()?.let { session ->
            RoleNavigator.openHome(this, session.role)
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_bemvindo)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViewById<Button>(R.id.btnEntrarConta).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        findViewById<Button>(R.id.btnAluno).setOnClickListener {
            openRegistro(UserRole.STUDENT)
        }
        findViewById<Button>(R.id.btnCoordenacao).setOnClickListener {
            openRegistro(UserRole.COORDINATOR)
        }
        findViewById<Button>(R.id.btnResponsavel).setOnClickListener {
            openRegistro(UserRole.GUARDIAN)
        }

        findViewById<TextView>(R.id.txtInscrevase).setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun openRegistro(role: UserRole) {
        startActivity(
            Intent(this, RegistroActivity::class.java).apply {
                putExtra(RegistroActivity.EXTRA_PRESET_ROLE, role.name)
            },
        )
    }
}
