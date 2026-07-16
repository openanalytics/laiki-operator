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
 * A type descriptor for Kubernetes-style type references.
 *
 * Used to reference types by their fully qualified class name.
 *
 * @param name The fully qualified class name of the type
 */
data class Type<T>(val name: String)

/**
 * Creates a [Type] instance for the reified type parameter.
 *
 * This is a convenience function for creating type references without
 * needing to explicitly specify the type when the compiler can infer it.
 *
 * @return A [Type] instance for the reified type T
 */
// short for CreateType
inline fun <reified T> CT(): Type<T> {
    return Type(T::class.java.name)
}
