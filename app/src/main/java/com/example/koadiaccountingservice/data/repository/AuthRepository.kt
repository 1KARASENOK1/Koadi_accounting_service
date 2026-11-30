package com.example.koadiaccountingservice.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.koadiaccountingservice.data.local.koadiDataStore
import com.example.koadiaccountingservice.data.model.StoredUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

class AuthRepository(private val context: Context) {

    private val dataStore = context.koadiDataStore

    val sessionEmail: Flow<String?> = dataStore.data.map { prefs ->
        prefs[SESSION_EMAIL]
    }

    suspend fun register(email: String, password: String): Result<Unit> {
        val normalizedEmail = email.trim().lowercase()
        val users = loadUsers().toMutableList()
        if (users.any { it.email == normalizedEmail }) {
            return Result.failure(IllegalStateException("Пользователь с таким email уже зарегистрирован"))
        }
        users.add(StoredUser(normalizedEmail, hashPassword(password)))
        saveUsers(users)
        return Result.success(Unit)
    }

    suspend fun login(email: String, password: String): Result<Unit> {
        val normalizedEmail = email.trim().lowercase()
        val user = loadUsers().find { it.email == normalizedEmail }
            ?: return Result.failure(IllegalStateException("Неверный email или пароль"))
        if (user.passwordHash != hashPassword(password)) {
            return Result.failure(IllegalStateException("Неверный email или пароль"))
        }
        dataStore.edit { prefs ->
            prefs[SESSION_EMAIL] = normalizedEmail
        }
        return Result.success(Unit)
    }

    suspend fun logout() {
        dataStore.edit { prefs ->
            prefs.remove(SESSION_EMAIL)
        }
    }

    suspend fun isLoggedIn(): Boolean = sessionEmail.first() != null

    private suspend fun loadUsers(): List<StoredUser> {
        val json = dataStore.data.first()[USERS_JSON] ?: return emptyList()
        return parseUsers(json)
    }

    private suspend fun saveUsers(users: List<StoredUser>) {
        val array = JSONArray()
        users.forEach { user ->
            array.put(
                JSONObject().apply {
                    put("email", user.email)
                    put("passwordHash", user.passwordHash)
                }
            )
        }
        dataStore.edit { prefs ->
            prefs[USERS_JSON] = array.toString()
        }
    }

    private fun parseUsers(json: String): List<StoredUser> {
        val array = JSONArray(json)
        return buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    StoredUser(
                        email = obj.getString("email"),
                        passwordHash = obj.getString("passwordHash"),
                    )
                )
            }
        }
    }

    private fun hashPassword(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private val SESSION_EMAIL = stringPreferencesKey("session_email")
        private val USERS_JSON = stringPreferencesKey("users_json")
    }
}