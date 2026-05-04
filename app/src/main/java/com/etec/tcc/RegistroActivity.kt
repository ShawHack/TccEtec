package com.etec.tcc

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.etec.tcc.auth.AuthStore
import com.etec.tcc.auth.UserAccount
import com.etec.tcc.auth.UserRole
import com.etec.tcc.data.StudentDirectory

class RegistroActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val rgPerfil = findViewById<RadioGroup>(R.id.rgPerfilCadastro)
        val etRm = findViewById<EditText>(R.id.etRmAluno)

        fun syncRmVisibility() {
            val coord = findViewById<RadioButton>(R.id.rbCoordenador).isChecked
            etRm.visibility = if (coord) View.GONE else View.VISIBLE
        }

        intent.getStringExtra(EXTRA_PRESET_ROLE)?.let { preset ->
            when (UserRole.fromString(preset)) {
                UserRole.STUDENT -> rgPerfil.check(R.id.rbAluno)
                UserRole.GUARDIAN -> rgPerfil.check(R.id.rbResponsavel)
                UserRole.COORDINATOR -> rgPerfil.check(R.id.rbCoordenador)
                else -> {}
            }
        }
        syncRmVisibility()
        rgPerfil.setOnCheckedChangeListener { _, _ -> syncRmVisibility() }

        findViewById<Button>(R.id.btnCadastrar).setOnClickListener {
            val nome = findViewById<EditText>(R.id.etNome).text.toString().trim()
            val email = findViewById<EditText>(R.id.etEmailRegistro).text.toString().trim()
            val senha = findViewById<EditText>(R.id.etSenhaRegistro).text.toString()
            val rmRaw = etRm.text.toString()

            val role = when (rgPerfil.checkedRadioButtonId) {
                R.id.rbAluno -> UserRole.STUDENT
                R.id.rbResponsavel -> UserRole.GUARDIAN
                R.id.rbCoordenador -> UserRole.COORDINATOR
                else -> {
                    Toast.makeText(this, R.string.cadastro_escolha_perfil, Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            val linkedRms = when (role) {
                UserRole.COORDINATOR -> emptyList()
                UserRole.STUDENT -> {
                    val rm = rmRaw.trim()
                    if (rm.isEmpty()) {
                        Toast.makeText(this, R.string.cadastro_rm_obrigatorio_aluno_resp, Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    if (rm.contains(',')) {
                        Toast.makeText(this, R.string.cadastro_rm_aluno_unico, Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    if (StudentDirectory.findByRm(rm) == null) {
                        Toast.makeText(this, R.string.cadastro_rm_nao_cadastrado_escola, Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    listOf(rm)
                }
                UserRole.GUARDIAN -> {
                    val parts = rmRaw.split(',').map { it.trim() }.filter { it.isNotEmpty() }
                    if (parts.isEmpty()) {
                        Toast.makeText(this, R.string.cadastro_rm_obrigatorio_aluno_resp, Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    val invalid = parts.filter { StudentDirectory.findByRm(it) == null }
                    if (invalid.isNotEmpty()) {
                        Toast.makeText(this, getString(R.string.cadastro_rm_invalidos_lista, invalid.joinToString()), Toast.LENGTH_LONG).show()
                        return@setOnClickListener
                    }
                    parts.distinct()
                }
            }

            val account = UserAccount(
                email = email,
                password = senha,
                nome = nome,
                role = role,
                linkedRms = linkedRms,
            )

            val erro = AuthStore(this).register(account)
            if (erro != null) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, R.string.cadastro_sucesso, Toast.LENGTH_SHORT).show()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }

        findViewById<TextView>(R.id.txtFacaLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    companion object {
        const val EXTRA_PRESET_ROLE = "extra_preset_role"
    }
}
