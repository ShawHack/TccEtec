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

class dashboard : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        val auth = AuthStore(this)
        val session = auth.getSession()
        if (session == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val viewRmExtra = intent.getStringExtra(EXTRA_VIEW_RM_COORDINATOR)
        val isCoordinatorPeek = session.role == UserRole.COORDINATOR && !viewRmExtra.isNullOrBlank()
        if (session.role == UserRole.COORDINATOR && viewRmExtra.isNullOrBlank()) {
            startActivity(Intent(this, CoordinatorActivity::class.java))
            finish()
            return
        }
        if (session.role == UserRole.GUARDIAN) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val displayRm = when {
            isCoordinatorPeek -> viewRmExtra!!.trim()
            else -> session.currentStudentRm()
        }

        if (session.role == UserRole.STUDENT && displayRm.isBlank()) {
            Toast.makeText(this, R.string.erro_sessao_rm, Toast.LENGTH_SHORT).show()
            auth.logout(this)
            return
        }

        val aluno = StudentDirectory.findByRm(displayRm)
        if (aluno == null) {
            Toast.makeText(this, R.string.erro_rm_nao_encontrado, Toast.LENGTH_SHORT).show()
            if (isCoordinatorPeek) finish()
            else auth.logout(this)
            return
        }

        findViewById<TextView>(R.id.txtNomeAluno).text = aluno.nome
        findViewById<TextView>(R.id.txtRm).text = aluno.rm
        findViewById<TextView>(R.id.txtCurso).text = aluno.curso
        findViewById<TextView>(R.id.txtPeriodo).text = aluno.periodo

        findViewById<Button>(R.id.btnTrocarEstudante).visibility = View.GONE

        findViewById<Button>(R.id.btnBoletim).setOnClickListener {
            startActivity(Intent(this, pdfboletimActivity2::class.java))
        }
        findViewById<Button>(R.id.btnCronograma).setOnClickListener {
            startActivity(Intent(this, CronogramaActivity::class.java))
        }

        val btnHamburger = findViewById<ImageButton>(R.id.btnHamburger)
        btnHamburger.setOnClickListener { anchor ->
            val popupMenu = PopupMenu(this, anchor)
            popupMenu.menuInflater.inflate(R.menu.menu_dashboard, popupMenu.menu)
            popupMenu.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_perfil -> {
                        val label = if (isCoordinatorPeek) {
                            getString(R.string.modo_coord_visualizacao, aluno.nome)
                        } else {
                            "${session.nome} — ${getString(R.string.perfil_aluno)}"
                        }
                        Toast.makeText(this, label, Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.menu_configuracoes -> {
                        Toast.makeText(this, R.string.menu_item_configuracoes, Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.menu_sair -> {
                        if (isCoordinatorPeek) finish()
                        else auth.logout(this)
                        true
                    }
                    else -> false
                }
            }
            popupMenu.show()
        }
    }

    companion object {
        const val EXTRA_VIEW_RM_COORDINATOR = "extra_view_rm_coordinator"
    }
}
