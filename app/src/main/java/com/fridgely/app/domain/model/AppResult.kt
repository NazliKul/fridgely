package com.fridgely.app.domain.model

enum class ErrorCode {
    VALIDATION, EMAIL_TAKEN, INVALID_CREDENTIALS, UNAUTHORIZED,
    FORBIDDEN, NOT_FOUND, NETWORK, UNKNOWN
}

sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(
        val code: ErrorCode,
        val fields: Map<String, String> = emptyMap()
    ) : AppResult<Nothing>
}
