package com.fridgely.app.feature.auth

import android.util.Log
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.domain.repository.AuthRepository
import com.fridgely.app.domain.repository.LoginRequest
import com.fridgely.app.domain.repository.RegisterRequest
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class FakeAuthRepository : AuthRepository {

    private data class StoredUser(
        val user: User,
        val salt: ByteArray,
        val passwordHash: ByteArray
    )

    private val mutex = Mutex()
    private val secureRandom = SecureRandom()
    private val usersByEmail = mutableMapOf<String, StoredUser>()
    private val _currentUser = MutableStateFlow<User?>(null)
    private val _users = MutableStateFlow<List<User>>(emptyList())
    private val _registrationOpen = MutableStateFlow(true)

    override val currentUser: Flow<User?> = _currentUser.asStateFlow()
    val users: Flow<List<User>> = _users.asStateFlow()
    val registrationOpen: Flow<Boolean> = _registrationOpen.asStateFlow()

    init {
        seedAdminAccount()
    }

    fun setRegistrationOpen(open: Boolean) {
        _registrationOpen.value = open
    }

    private fun seedAdminAccount() {
        val adminEmail = ADMIN_EMAIL
        val generatedPassword = generateRandomPassword()
        val salt = generateSalt()
        val hash = hashPassword(generatedPassword, salt)
        usersByEmail[adminEmail.normalizeEmail()] = StoredUser(
            user = User(
                id = ADMIN_ID,
                fullName = ADMIN_NAME,
                email = adminEmail,
                role = Role.ADMIN
            ),
            salt = salt,
            passwordHash = hash
        )
        publishUsers()
        runCatching {
            Log.i(TAG, "Hazır admin hesabı -> e-posta: $adminEmail | parola: $generatedPassword")
        }
    }

    override suspend fun register(request: RegisterRequest): AppResult<User> {
        if (!_registrationOpen.value) {
            return AppResult.Failure(
                ErrorCode.FORBIDDEN,
                mapOf(FIELD_REGISTRATION to MSG_REGISTRATION_CLOSED)
            )
        }

        val fullName = request.fullName.trim()
        val email = request.email.trim()
        val password = request.password

        val fields = mutableMapOf<String, String>()
        if (fullName.length < MIN_FULL_NAME_LENGTH) {
            fields[FIELD_FULL_NAME] = MSG_INVALID_FULL_NAME
        }
        if (!EMAIL_REGEX.matches(email)) {
            fields[FIELD_EMAIL] = MSG_INVALID_EMAIL
        }
        if (!isValidPassword(password)) {
            fields[FIELD_PASSWORD] = MSG_INVALID_PASSWORD
        }
        if (fields.isNotEmpty()) {
            return AppResult.Failure(ErrorCode.VALIDATION, fields)
        }

        delay(SIMULATED_NETWORK_DELAY_MS)

        return mutex.withLock {
            if (!_registrationOpen.value) {
                return@withLock AppResult.Failure(
                    ErrorCode.FORBIDDEN,
                    mapOf(FIELD_REGISTRATION to MSG_REGISTRATION_CLOSED)
                )
            }
            val normalizedEmail = email.normalizeEmail()
            if (usersByEmail.containsKey(normalizedEmail)) {
                return@withLock AppResult.Failure(ErrorCode.EMAIL_TAKEN)
            }

            val salt = generateSalt()
            val passwordHash = hashPassword(password, salt)
            val newUser = User(
                id = UUID.randomUUID().toString(),
                fullName = fullName,
                email = normalizedEmail,
                role = Role.USER
            )
            usersByEmail[normalizedEmail] = StoredUser(
                user = newUser,
                salt = salt,
                passwordHash = passwordHash
            )
            publishUsers()
            _currentUser.value = newUser
            AppResult.Success(newUser)
        }
    }

    override suspend fun login(request: LoginRequest): AppResult<User> {
        val email = request.email.trim()
        val password = request.password

        val fields = mutableMapOf<String, String>()
        if (!EMAIL_REGEX.matches(email)) {
            fields[FIELD_EMAIL] = MSG_INVALID_EMAIL
        }
        if (password.isBlank()) {
            fields[FIELD_PASSWORD] = MSG_EMPTY_PASSWORD
        }
        if (fields.isNotEmpty()) {
            return AppResult.Failure(ErrorCode.VALIDATION, fields)
        }

        delay(SIMULATED_NETWORK_DELAY_MS)

        return mutex.withLock {
            val stored = usersByEmail[email.normalizeEmail()]
                ?: return@withLock AppResult.Failure(ErrorCode.INVALID_CREDENTIALS)

            val candidateHash = hashPassword(password, stored.salt)
            if (!MessageDigest.isEqual(stored.passwordHash, candidateHash)) {
                return@withLock AppResult.Failure(ErrorCode.INVALID_CREDENTIALS)
            }

            _currentUser.value = stored.user
            AppResult.Success(stored.user)
        }
    }

    override suspend fun logout() {
        _currentUser.value = null
    }

    private fun isValidPassword(password: String): Boolean =
        password.length >= MIN_PASSWORD_LENGTH &&
            password.any { it.isLetter() } &&
            password.any { it.isDigit() }

    private fun generateSalt(): ByteArray =
        ByteArray(SALT_LENGTH_BYTES).also(secureRandom::nextBytes)

    private fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun generateRandomPassword(): String {
        val chars = CharArray(ADMIN_PASSWORD_LENGTH)
        // Parola kuralını (harf + rakam) her zaman sağlaması için ilk karakterleri garanti et
        chars[0] = UPPERCASE_CHARS[secureRandom.nextInt(UPPERCASE_CHARS.length)]
        chars[1] = LOWERCASE_CHARS[secureRandom.nextInt(LOWERCASE_CHARS.length)]
        chars[2] = DIGIT_CHARS[secureRandom.nextInt(DIGIT_CHARS.length)]
        for (i in 3 until chars.size) {
            chars[i] = ALL_PASSWORD_CHARS[secureRandom.nextInt(ALL_PASSWORD_CHARS.length)]
        }
        // Pozisyonları karıştır
        for (i in chars.lastIndex downTo 1) {
            val j = secureRandom.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }

    private fun publishUsers() {
        _users.value = usersByEmail.values.map { it.user }
    }

    private fun String.normalizeEmail(): String = trim().lowercase()

    companion object {
        private const val TAG = "FakeAuthRepository"
        private const val ADMIN_ID = "admin-1"
        private const val ADMIN_NAME = "Yönetici"
        private const val ADMIN_EMAIL = "admin@fridgely.app"
        private const val ADMIN_PASSWORD_LENGTH = 12

        private const val MIN_FULL_NAME_LENGTH = 2
        private const val MIN_PASSWORD_LENGTH = 8
        private const val SIMULATED_NETWORK_DELAY_MS = 400L

        private const val SALT_LENGTH_BYTES = 16
        private const val PBKDF2_ITERATIONS = 100_000
        private const val PBKDF2_KEY_LENGTH_BITS = 256
        private const val PBKDF2_ALGORITHM = "PBKDF2WithHmacSHA256"

        private const val UPPERCASE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ"
        private const val LOWERCASE_CHARS = "abcdefghijkmnopqrstuvwxyz"
        private const val DIGIT_CHARS = "23456789"
        private const val ALL_PASSWORD_CHARS = UPPERCASE_CHARS + LOWERCASE_CHARS + DIGIT_CHARS

        const val FIELD_FULL_NAME = "fullName"
        const val FIELD_EMAIL = "email"
        const val FIELD_PASSWORD = "password"
        const val FIELD_REGISTRATION = "registration"

        private const val MSG_INVALID_FULL_NAME = "Ad soyad en az 2 karakter olmalı."
        private const val MSG_INVALID_EMAIL = "Geçerli bir e-posta yaz"
        private const val MSG_INVALID_PASSWORD = "Parola en az 8 karakter olmalı, harf ve rakam içermeli."
        private const val MSG_EMPTY_PASSWORD = "Parola boş bırakılamaz."
        private const val MSG_REGISTRATION_CLOSED = "Kayıtlar şu anda kapalı."

        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        val sharedInstance: FakeAuthRepository by lazy { FakeAuthRepository() }
        val instance: AuthRepository get() = sharedInstance
    }
}
