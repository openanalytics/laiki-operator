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

@Suppress("UNCHECKED_CAST")
inline fun <reified T> LaikiJsonList<*>.assertType(humanFriendlyType: String): LaikiJsonList<T> {
    for ((idx, element) in this.withIndex()) {
        if (element !is T) {
            throw LaikiValidationException("The list '${path()}' contains an element at index '$idx' with an invalid type, expected type is '${humanFriendlyType}'")
        }
    }
    return this as LaikiJsonList<T>
}

@Suppress("UNCHECKED_CAST")
inline fun <reified T> LaikiMutableJsonList<*>.assertType(humanFriendlyType: String): LaikiMutableJsonList<T> {
    for ((idx, element) in this.withIndex()) {
        if (element !is T) {
            throw LaikiValidationException("The list '${path()}' contains an element at index '$idx' with an invalid type, expected type is '${humanFriendlyType}'")
        }
    }
    return this as LaikiMutableJsonList<T>
}

fun String.equalsFuzzyKey(other: String): Boolean {
    val thisCanonical = this.replace("-", "").lowercase()
    val otherCanonical = other.replace("-", "").lowercase()
    return thisCanonical == otherCanonical
}
