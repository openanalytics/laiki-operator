/*
 * laiki-api
 *
 * Copyright (C) 2024 Open Analytics
 *
 * ===========================================================================
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the Apache License as published by
 * The Apache Software Foundation, either version 2 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * Apache License for more details.
 *
 * You should have received a copy of the Apache License
 * along with this program.  If not, see <http://www.apache.org/licenses/>
 */
package eu.openanalytics.laiki.api

inline fun <T> Result.Companion.error(message: String): Result<T> {
    return failure(LaikiInternalException(message))
}

inline fun <T> Result.Companion.validationError(message: String): Result<T> {
    return failure(LaikiValidationException(message))
}

inline fun Result.Companion.success(): Result<Unit> {
    return success(Unit)
}

inline fun <T> Result<T>.orThrow() {
    if (isFailure) {
        val e = exceptionOrNull() ?: throw LaikiInternalException("Unknown error")
        throw e
    }
}

inline fun <T> Result<T>.orThrow(newMessage: (Throwable) -> String) {
    if (isFailure) {
        val e = exceptionOrNull() ?: throw LaikiInternalException("Unknown error")
        when (e) {
            is LaikiValidationException -> throw LaikiValidationException(newMessage(e), e)
            is LaikiInternalException -> throw LaikiInternalException(newMessage(e), e)
            else -> throw LaikiInternalException(newMessage(e), e)
        }
    }
}

inline fun <T> Result<T>.getOrThrow(newMessage: (Throwable) -> String): T {
    if (isFailure) {
        val e = exceptionOrNull() ?: throw LaikiInternalException("Unknown error")
        when (e) {
            is LaikiValidationException -> throw LaikiValidationException(newMessage(e), e)
            is LaikiInternalException -> throw LaikiInternalException(newMessage(e), e)
            else -> throw LaikiInternalException(newMessage(e), e)
        }
    }
    return getOrThrow()
}
