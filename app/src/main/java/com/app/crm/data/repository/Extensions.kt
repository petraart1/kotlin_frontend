package com.app.crm.data.repository

import com.app.crm.domain.model.Result

suspend fun <T> safeCall(block: suspend () -> Result<T>): Result<T> {
    return try {
        block()
    } catch (e: Exception) {
        Result.Error(e.message ?: "Неизвестная ошибка")
    }
}