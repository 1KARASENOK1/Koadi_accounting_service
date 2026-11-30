package com.example.koadiaccountingservice.data.repository

import android.content.Context
import android.util.Base64
import android.util.Log
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.koadiaccountingservice.data.local.koadiDataStore
import com.example.koadiaccountingservice.data.model.StoredUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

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
        val users = loadUsers().toMutableList()
        val index = users.indexOfFirst { it.email == normalizedEmail }
        if (index < 0) {
            return Result.failure(IllegalStateException("Неверный email или пароль"))
        }
        val user = users[index]
        if (!verifyPassword(password, user.passwordHash)) {
            return Result.failure(IllegalStateException("Неверный email или пароль"))
        }
        if (!isPbkdf2Hash(user.passwordHash)) {
            users[index] = user.copy(passwordHash = hashPassword(password))
            saveUsers(users)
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
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    try {
                        val obj = array.getJSONObject(i)
                        add(
                            StoredUser(
                                email = obj.getString("email"),
                                passwordHash = obj.getString("passwordHash"),
                            )
                        )
                    } catch (e: JSONException) {
                        Log.w(TAG, "Пропуск повреждённой записи пользователя (index=$i)", e)
                    }
                }
            }
        } catch (e: JSONException) {
            Log.e(TAG, "Не удалось разобрать список пользователей, используем пустой список", e)
            emptyList()
        }
    }

    private fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
        val hash = pbkdf2(password, salt, PBKDF2_ITERATIONS)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(hash, Base64.NO_WRAP)
        return "$PBKDF2_SCHEME$$PBKDF2_ITERATIONS$$saltB64$$hashB64"
    }

    private fun verifyPassword(password: String, stored: String): Boolean {
        if (!isPbkdf2Hash(stored)) {
            return stored == legacySha256Hex(password)
        }
        val parts = stored.split('$')
        if (parts.size != 4) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = try {
            Base64.decode(parts[2], Base64.NO_WRAP)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Некорректная соль в хеше пароля", e)
            return false
        }
        val expectedHash = try {
            Base64.decode(parts[3], Base64.NO_WRAP)
        } catch (e: IllegalArgumentException) {
            Log.w(TAG, "Некорректный хеш пароля", e)
            return false
        }
        val actualHash = pbkdf2(password, salt, iterations)
        return constantTimeEquals(expectedHash, actualHash)
    }

    private fun isPbkdf2Hash(stored: String): Boolean =
        stored.startsWith("$PBKDF2_SCHEME$")

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded
    }

    /** Только для учёток, созданных до перехода на PBKDF2. */
    private fun legacySha256Hex(password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
        }
        return diff == 0
    }

    companion object {
        private const val TAG = "AuthRepository"
        private const val PBKDF2_SCHEME = "pbkdf2_sha256"
        private const val PBKDF2_ITERATIONS = 120_000
        private const val SALT_LENGTH_BYTES = 16
        private const val KEY_LENGTH_BITS = 256

        private val SESSION_EMAIL = stringPreferencesKey("session_email")
        private val USERS_JSON = stringPreferencesKey("users_json")
    }
}