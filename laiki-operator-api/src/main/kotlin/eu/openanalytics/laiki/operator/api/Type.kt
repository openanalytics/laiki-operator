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
 * A type descriptor for type references.
 *
 * Used to make the code as statically typed as possible (during compile time).
 * The name is used inside configuration files.
 * During parsing of the configuration files, the correct [Type] is associated.
 *
 * @param name The simple class name of the type
 */
data class Type<T>(val name: String)

/**
 * Creates a [Type] instance for the reified type parameter.
 *
 * CT is short for CreateType.
 * This is a convenience function for creating type references without
 * needing to explicitly specify the type when the compiler can infer it.
 *
 * @return A [Type] instance for the reified type T
 */
inline fun <reified T> CT(): Type<T> {
    return Type(T::class.java.simpleName)
}
