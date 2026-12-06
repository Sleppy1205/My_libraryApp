package com.example.mylibrary.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.annotation.StringRes
import com.example.mylibrary.R
import com.example.mylibrary.data.local.UserDao
import com.example.mylibrary.data.local.UsuarioEntity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

sealed interface AuthResult {
    data object Success : AuthResult
    /** [message] es un recurso de texto, para que la UI lo muestre en el idioma elegido. */
    data class Error(@param:StringRes val message: Int) : AuthResult
}

/** Contrato de cuentas locales. Los ViewModels solo conocen esta interfaz. */
interface AuthRepository {
    suspend fun register(name: String, email: String, password: String): AuthResult
    suspend fun login(email: String, password: String): AuthResult
}

/**
 * Cuentas guardadas en Room. La contraseña se guarda como hash PBKDF2WithHmacSHA256
 * (sal aleatoria de 16 bytes, 10000 iteraciones, 256 bits), nunca en claro.
 * Si la operación sale bien, abre la sesión en [settings].
 */
class RoomAuthRepository(
    private val userDao: UserDao,
    private val settings: SettingsRepository,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : AuthRepository {

    override suspend fun register(name: String, email: String, password: String): AuthResult =
        withContext(io) {
            val normalizedEmail = normalize(email)
            if (userDao.findByEmail(normalizedEmail) != null) {
                return@withContext AuthResult.Error(EMAIL_TAKEN)
            }
            val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
            val usuario = UsuarioEntity(
                nombre = name.trim(),
                email = normalizedEmail,
                passwordHash = hash(password, salt).toHex(),
                salt = salt.toHex()
            )
            val id = try {
                userDao.insertUsuario(usuario).toInt()
            } catch (e: SQLiteConstraintException) {
                // Otro registro con el mismo correo se guardó entre la búsqueda y la inserción.
                return@withContext AuthResult.Error(EMAIL_TAKEN)
            }
            settings.setSession(id, usuario.nombre, usuario.email)
            AuthResult.Success
        }

    override suspend fun login(email: String, password: String): AuthResult =
        withContext(io) {
            val usuario = userDao.findByEmail(normalize(email))
                ?: return@withContext AuthResult.Error(BAD_CREDENTIALS)
            val expected = usuario.passwordHash.hexToBytes()
            val actual = hash(password, usuario.salt.hexToBytes())
            if (!MessageDigest.isEqual(expected, actual)) {
                return@withContext AuthResult.Error(BAD_CREDENTIALS)
            }
            settings.setSession(usuario.idUsuario, usuario.nombre, usuario.email)
            AuthResult.Success
        }

    private fun normalize(email: String) = email.trim().lowercase()

    private fun hash(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray =
        ByteArray(length / 2) { i -> substring(i * 2, i * 2 + 2).toInt(16).toByte() }

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val SALT_BYTES = 16
        const val ITERATIONS = 10_000
        const val KEY_LENGTH_BITS = 256
        val EMAIL_TAKEN = R.string.error_email_taken
        val BAD_CREDENTIALS = R.string.error_bad_credentials
    }
}
