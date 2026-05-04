package com.etec.tcc

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.etec.tcc.auth.AuthStore
import com.etec.tcc.auth.UserRole
import com.etec.tcc.data.StudentDirectory

class CoordinatorActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_coordinator)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val auth = AuthStore(this)
        val session = auth.getSession()
        if (session == null || session.role != UserRole.COORDINATOR) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val listView = findViewById<ListView>(R.id.lvAlunos)
        val alunos = StudentDirectory.allStudents()
        val lines = alunos.map { "${it.rm} — ${it.nome} (${it.curso})" }
        listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, lines)
        listView.onItemClickListener = AdapterView.OnItemClickListener { _, _, position, _ ->
            val rm = alunos[position].rm
            startActivity(
                Intent(this, dashboard::class.java).apply {
                    putExtra(dashboard.EXTRA_VIEW_RM_COORDINATOR, rm)
                },
            )
        }

        findViewById<ImageButton>(R.id.btnHamburgerCoord).setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menuInflater.inflate(R.menu.menu_dashboard, popup.menu)
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_perfil -> {
                        Toast.makeText(
                            this,
                            "${session.nome} — Coordenação",
                            Toast.LENGTH_SHORT,
                        ).show()
                        true
                    }
                    R.id.menu_configuracoes -> {
                        Toast.makeText(this, R.string.menu_item_configuracoes, Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.menu_sair -> {
                        auth.logout(this)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }
}
