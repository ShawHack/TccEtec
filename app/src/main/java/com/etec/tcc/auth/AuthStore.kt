package com.etec.tcc.auth

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.etec.tcc.LoginActivity
import org.json.JSONArray
import org.json.JSONObject

class AuthStore(context: Context) {

    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSession(): SessionUser? {
        val json = prefs.getString(KEY_SESSION, null) ?: return null
        return runCatching { parseSession(JSONObject(json)) }.getOrNull()
    }

    fun saveSession(session: SessionUser) {
        prefs.edit().putString(KEY_SESSION, sessionToJson(session).toString()).apply()
    }

    fun clearSession() {
        prefs.edit().remove(KEY_SESSION).apply()
    }

    fun logout(activity: Activity) {
        clearSession()
        activity.startActivity(
            Intent(activity, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
        )
        activity.finish()
    }

    fun listUsers(): List<UserAccount> {
        val users = loadUsersFromPrefs().toMutableList()
        ensureBuiltinCoordinator(users)
        return users.toList()
    }

    private fun loadUsersFromPrefs(): List<UserAccount> {
        val raw = prefs.getString(KEY_USERS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    parseUser(arr.getJSONObject(i))?.let { add(it) }
                }
            }
        }.getOrDefault(emptyList())
    }

    /** Conta fixa da coordenação (criada automaticamente se ainda não existir). */
    private fun ensureBuiltinCoordinator(users: MutableList<UserAccount>) {
        if (users.any { it.email.equals(BUILTIN_COORDINATOR_EMAIL, ignoreCase = true) }) return
        users.add(
            UserAccount(
                email = BUILTIN_COORDINATOR_EMAIL.lowercase(),
                password = BUILTIN_COORDINATOR_PASSWORD,
                nome = "Coordenação ETEC",
                role = UserRole.COORDINATOR,
                linkedRms = emptyList(),
            ),
        )
        saveUsers(users)
    }

    private fun saveUsers(users: List<UserAccount>) {
        val arr = JSONArray()
        users.forEach { arr.put(userToJson(it)) }
        prefs.edit().putString(KEY_USERS, arr.toString()).apply()
    }

    fun findUserByEmail(email: String): UserAccount? =
        listUsers().find { it.email.equals(email.trim(), ignoreCase = true) }

    /**
     * @return mensagem de erro ou null se ok
     */
    fun register(account: UserAccount): String? {
        val email = account.email.trim().lowercase()
        if (email.isEmpty()) return "Informe o e-mail."
        if (account.password.isBlank()) return "Informe a senha."
        if (account.nome.isBlank()) return "Informe o nome."

        val users = listUsers().toMutableList()
        if (users.any { it.email.equals(email, ignoreCase = true) }) {
            return "E-mail já cadastrado."
        }

        if (account.role == UserRole.STUDENT) {
            val rm = account.linkedRms.firstOrNull()?.trim().orEmpty()
            if (rm.isEmpty()) return "Informe o RM."
            if (users.any { it.role == UserRole.STUDENT && it.linkedRms.any { r -> r == rm } }) {
                return "Este RM já possui conta de aluno."
            }
        }

        if (account.role == UserRole.GUARDIAN) {
            val rm = account.linkedRms.firstOrNull()?.trim().orEmpty()
            if (rm.isEmpty()) return "Informe o RM do aluno para vincular."
        }

        users.add(account.copy(email = email))
        saveUsers(users)
        return null
    }

    fun login(email: String, password: String): SessionUser? {
        val user = findUserByEmail(email) ?: return null
        if (user.password != password) return null
        val rm = when (user.role) {
            UserRole.COORDINATOR -> ""
            else -> user.linkedRms.firstOrNull().orEmpty()
        }
        val session = SessionUser(
            email = user.email,
            nome = user.nome,
            role = user.role,
            linkedRms = user.linkedRms,
            selectedRm = rm,
        )
        saveSession(session)
        return session
    }

    fun updateSession(session: SessionUser) {
        saveSession(session)
    }

    companion object {
        private const val PREFS_NAME = "tcc_auth_store"
        private const val KEY_USERS = "users_json"
        private const val KEY_SESSION = "session_json"

        const val BUILTIN_COORDINATOR_EMAIL = "coordenador@etec.gov.br"
        const val BUILTIN_COORDINATOR_PASSWORD = "123456"
    }
}

private fun userToJson(u: UserAccount): JSONObject =
    JSONObject().apply {
        put("email", u.email)
        put("password", u.password)
        put("nome", u.nome)
        put("role", u.role.name)
        put("linkedRms", JSONArray(u.linkedRms))
    }

private fun parseUser(o: JSONObject): UserAccount? {
    val role = UserRole.fromString(o.optString("role")) ?: return null
    val rms = mutableListOf<String>()
    val arr = o.optJSONArray("linkedRms")
    if (arr != null) {
        for (i in 0 until arr.length()) {
            rms.add(arr.optString(i))
        }
    }
    return UserAccount(
        email = o.optString("email"),
        password = o.optString("password"),
        nome = o.optString("nome"),
        role = role,
        linkedRms = rms,
    )
}

private fun sessionToJson(s: SessionUser): JSONObject =
    JSONObject().apply {
        put("email", s.email)
        put("nome", s.nome)
        put("role", s.role.name)
        put("linkedRms", JSONArray(s.linkedRms))
        put("selectedRm", s.selectedRm)
    }

private fun parseSession(o: JSONObject): SessionUser {
    val role = UserRole.fromString(o.optString("role")) ?: UserRole.STUDENT
    val rms = mutableListOf<String>()
    val arr = o.optJSONArray("linkedRms")
    if (arr != null) {
        for (i in 0 until arr.length()) {
            rms.add(arr.optString(i))
        }
    }
    return SessionUser(
        email = o.optString("email"),
        nome = o.optString("nome"),
        role = role,
        linkedRms = rms,
        selectedRm = o.optString("selectedRm"),
    )
}
