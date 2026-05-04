package com.etec.tcc.data

import com.etec.tcc.auth.StudentRecord

/**
 * Cadastro acadêmico local (simula base da escola). O RM é a chave pública do aluno.
 */
object StudentDirectory {

    private val students: List<StudentRecord> = listOf(
        StudentRecord(
            rm = "12345",
            nome = "João Silva",
            curso = "Desenvolvimento de Sistemas",
            periodo = "1º módulo",
        ),
        StudentRecord(
            rm = "67890",
            nome = "Maria Santos",
            curso = "Administração",
            periodo = "2º módulo",
        ),
    )

    fun findByRm(rm: String): StudentRecord? {
        val key = rm.trim()
        if (key.isEmpty()) return null
        return students.find { it.rm == key }
    }

    fun allStudents(): List<StudentRecord> = students
}
