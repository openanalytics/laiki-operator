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
 * Exception thrown for internal logic errors.
 *
 * Used to indicate that an internal assumption was violated
 * or an unexpected error occurred during processing.
 *
 * If the exception was caused by invalid configuration [LaikiValidationException] is used.
 *
 * @param msg The exception message
 * @param cause The underlying cause, if any
 */
class LaikiInternalException(msg: String, cause: Throwable? = null) : LaikiException(msg, cause)
