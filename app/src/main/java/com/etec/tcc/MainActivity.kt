package com.etec.tcc

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import com.etec.tcc.auth.AuthStore
import com.etec.tcc.auth.UserRole
import com.etec.tcc.data.StudentDirectory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val auth = AuthStore(this)
        val session = auth.getSession()
        if (session == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        when (session.role) {
            UserRole.STUDENT -> {
                startActivity(Intent(this, dashboard::class.java))
                finish()
                return
            }
            UserRole.COORDINATOR -> {
                startActivity(Intent(this, CoordinatorActivity::class.java))
                finish()
                return
            }
            UserRole.GUARDIAN -> { /* permanece */ }
        }

        val rm = session.currentStudentRm()
        val aluno = StudentDirectory.findByRm(rm)
        if (aluno == null) {
            Toast.makeText(this, R.string.erro_rm_nao_encontrado, Toast.LENGTH_SHORT).show()
            auth.logout(this)
            return
        }

        findViewById<TextView>(R.id.txtNomeAluno).text = aluno.nome
        findViewById<TextView>(R.id.txtRmAluno).text = aluno.rm
        findViewById<TextView>(R.id.txtNomeResponsavel).text = session.nome
        findViewById<TextView>(R.id.txtEmailResponsavel).text = session.email
        findViewById<TextView>(R.id.txtTelefoneResponsavel).text = "—"
        findViewById<TextView>(R.id.txtParentescoResponsavel).text =
            getString(R.string.parentesco_responsavel_app)

        val btnTrocar = findViewById<Button>(R.id.btnTrocarTurma)
        if (session.linkedRms.size > 1) {
            btnTrocar.visibility = View.VISIBLE
            btnTrocar.setOnClickListener {
                val rms = session.linkedRms
                val idx = rms.indexOf(session.selectedRm).let { if (it < 0) 0 else it }
                val next = rms[(idx + 1) % rms.size]
                auth.updateSession(session.copy(selectedRm = next))
                recreate()
            }
        } else {
            btnTrocar.visibility = View.GONE
        }

        findViewById<Button>(R.id.btmBoletimAluno).setOnClickListener {
            startActivity(Intent(this, pdfboletimActivity2::class.java))
        }
        findViewById<Button>(R.id.btnCronogramaSemanal).setOnClickListener {
            startActivity(Intent(this, CronogramaActivity::class.java))
        }

        val btnHamburger = findViewById<ImageButton>(R.id.btnHamburgerMain)
        btnHamburger.setOnClickListener { anchor ->
            val popupMenu = PopupMenu(this, anchor)
            popupMenu.menuInflater.inflate(R.menu.menu_dashboard, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_perfil -> {
                        Toast.makeText(
                            this,
                            "${session.nome} — ${getString(R.string.perfil_responsavel)}",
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
            popupMenu.show()
        }
    }
}
