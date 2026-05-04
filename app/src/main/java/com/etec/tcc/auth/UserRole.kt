package com.etec.tcc.auth

enum class UserRole {
    STUDENT,
    GUARDIAN,
    COORDINATOR;

    companion object {
        fun fromString(s: String?): UserRole? =
            entries.find { it.name == s }
    }
}
