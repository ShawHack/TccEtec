package com.etec.tcc.auth

data class StudentRecord(
    val rm: String,
    val nome: String,
    val curso: String,
    val periodo: String,
)

data class UserAccount(
    val email: String,
    val password: String,
    val nome: String,
    val role: UserRole,
    /** Para aluno: próprio RM. Para responsável: RM(s) vinculado(s) no cadastro. Coordenador: vazio. */
    val linkedRms: List<String>,
)

data class SessionUser(
    val email: String,
    val nome: String,
    val role: UserRole,
    val linkedRms: List<String>,
    /** RM do aluno em contexto (índice atual para responsável com vários vínculos). */
    val selectedRm: String,
) {
    fun currentStudentRm(): String =
        selectedRm.ifBlank { linkedRms.firstOrNull().orEmpty() }
}
