package com.fridgely.app.data.repository

import com.fridgely.app.data.local.AppSettingsDao
import com.fridgely.app.data.local.AppSettingsEntity
import com.fridgely.app.data.local.SessionStore
import com.fridgely.app.data.local.UserDao
import com.fridgely.app.data.local.UserEntity
import com.fridgely.app.data.local.toDomain
import com.fridgely.app.domain.model.AppResult
import com.fridgely.app.domain.model.ErrorCode
import com.fridgely.app.domain.model.Role
import com.fridgely.app.domain.model.User
import com.fridgely.app.domain.repository.AuthRepository
import com.fridgely.app.domain.repository.LoginRequest
import com.fridgely.app.domain.repository.RegisterRequest
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

class AuthRepositoryImpl(
    private val userDao: UserDao,
    private val settingsDao: AppSettingsDao,
    private val sessionStore: SessionStore,
    private val validationMessages: ValidationMessages,
    private val adminBootstrapComplete: Deferred<Unit>
) : AuthRepository {
    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<User?> = sessionStore.currentUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeById(id).map { it?.toDomain() }
    }

    override suspend fun register(request: RegisterRequest): AppResult<User> {
        return try {
            adminBootstrapComplete.await()
            val settings = settingsDao.get() ?: AppSettingsEntity()
            if (!settings.registrationOpen) return AppResult.Failure(ErrorCode.FORBIDDEN)

            val fullName = request.fullName.trim()
            val email = normalizeEmail(request.email)
            val validation = validateCredentials(fullName, email, request.password)
            if (validation.isNotEmpty()) return AppResult.Failure(ErrorCode.VALIDATION, validation)

            val passwordCredentials = withContext(Dispatchers.Default) {
                PasswordHasher.hash(request.password)
            }
            val user = UserEntity(
                id = UUID.randomUUID().toString(),
                fullName = fullName,
                email = email,
                role = Role.USER.name,
                passwordHash = passwordCredentials.hash,
                passwordSalt = passwordCredentials.salt
            )
            if (userDao.insert(user) == -1L) return AppResult.Failure(ErrorCode.EMAIL_TAKEN)
            sessionStore.setCurrentUserId(user.id)
            AppResult.Success(user.toDomain())
        } catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            AppResult.Failure(ErrorCode.UNKNOWN)
        }
    }

    override suspend fun login(request: LoginRequest): AppResult<User> {
        return try {
            adminBootstrapComplete.await()
            val email = normalizeEmail(request.email)
            val validation = linkedMapOf<String, String>()
            if (!isValidEmail(email)) validation["email"] = validationMessages.email()
            if (!isValidPassword(request.password)) validation["password"] = validationMessages.password()
            if (validation.isNotEmpty()) return AppResult.Failure(ErrorCode.VALIDATION, validation)

            val user = userDao.findByEmail(email)
                ?: return AppResult.Failure(ErrorCode.INVALID_CREDENTIALS)
            val credentials = PasswordCredentials(user.passwordHash, user.passwordSalt)
            val validPassword = withContext(Dispatchers.Default) {
                PasswordHasher.verifies(request.password, credentials)
            }
            if (!validPassword) return AppResult.Failure(ErrorCode.INVALID_CREDENTIALS)
            sessionStore.setCurrentUserId(user.id)
            AppResult.Success(user.toDomain())
        } catch (exception: Exception) {
            if (exception is kotlinx.coroutines.CancellationException) throw exception
            AppResult.Failure(ErrorCode.UNKNOWN)
        }
    }

    override suspend fun logout() {
        sessionStore.clear()
    }

    suspend fun createInitialAdmin(fullName: String, email: String, password: String) {
        val normalizedName = fullName.trim()
        val normalizedEmail = normalizeEmail(email)
        if (normalizedName.length < 2 || !isValidEmail(normalizedEmail) || !isValidPassword(password)) return
        if (userDao.findByEmail(normalizedEmail) != null) return

        val credentials = withContext(Dispatchers.Default) { PasswordHasher.hash(password) }
        userDao.insert(
            UserEntity(
                id = UUID.randomUUID().toString(),
                fullName = normalizedName,
                email = normalizedEmail,
                role = Role.ADMIN.name,
                passwordHash = credentials.hash,
                passwordSalt = credentials.salt
            )
        )
    }

    private fun validateCredentials(
        fullName: String,
        email: String,
        password: String
    ): Map<String, String> = buildMap {
        if (fullName.length < 2) put("fullName", validationMessages.fullName())
        if (!isValidEmail(email)) put("email", validationMessages.email())
        if (!isValidPassword(password)) put("password", validationMessages.password())
    }

    private fun normalizeEmail(email: String) = email.trim().lowercase(Locale.ROOT)

    private fun isValidEmail(email: String): Boolean =
        email.length <= 254 &&
            !email.contains("..") &&
            EMAIL_PATTERN.matches(email) &&
            email.substringBefore('@').let { !it.startsWith('.') && !it.endsWith('.') }

    private fun isValidPassword(password: String): Boolean =
        password.length >= 8 && password.any(Char::isLetter) && password.any(Char::isDigit)

    private companion object {
        val EMAIL_PATTERN = Regex("^[A-Za-z0-9._%+-]+@(?:[A-Za-z0-9-]+\\.)+[A-Za-z]{2,63}$")
    }
}