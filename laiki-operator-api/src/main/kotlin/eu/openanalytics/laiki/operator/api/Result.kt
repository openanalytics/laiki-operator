/*
 * laiki-operator-api
 *
 * Copyright (C) 2024-2026 Open Analytics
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
package eu.openanalytics.laiki.operator.api

/**
 * Factory function for creating a failed [Result] with a [LaikiInternalException].
 *
 * @param message The error message for the exception
 * @return A failed [Result] containing a [LaikiInternalException]
 */
fun <T> Result.Companion.error(message: String): Result<T> {
    return failure(LaikiInternalException(message))
}

/**
 * Factory function for creating a failed [Result] with a [LaikiValidationException].
 *
 * @param message The error message for the exception
 * @return A failed [Result] containing a [LaikiValidationException]
 */
fun <T> Result.Companion.validationError(message: String): Result<T> {
    return failure(LaikiValidationException(message))
}

/**
 * Factory function for creating a successful [Result] for Unit.
 *
 * @return A successful [Result] containing Unit
 */
fun Result.Companion.success(): Result<Unit> {
    return success(Unit)
}

/**
 * Throws the exception from a failed [Result] if it is not successful.
 *
 * If the result is successful, this function does nothing.
 *
 * @throws LaikiValidationException or [LaikiInternalException] if the result is failed
 */
fun <T> Result<T>.orThrow() {
    if (isFailure) {
        val e = exceptionOrNull() ?: throw LaikiInternalException("Unknown error")
        throw e
    }
}

/**
 * Throws a new exception with a custom message derived from the original exception.
 *
 * Converts the exception type while preserving the exception chain.
 *
 * @param newMessage A function that takes the original exception and returns a new message
 * @throws LaikiValidationException or [LaikiInternalException] with the new message
 */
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

/**
 * Gets the value from a successful [Result], or throws an exception with a custom message.
 *
 * @param newMessage A function that takes the original exception and returns a new message
 * @return The value from the successful result
 * @throws LaikiValidationException or [LaikiInternalException] with the new message if failed
 */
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
