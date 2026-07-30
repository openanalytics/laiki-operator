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
 * Immutable JSON object interface that extends Map<String, Any>.
 *
 * Provides type-safe access to JSON object properties with helper methods for
 * extracting values with validation. Use this when you need to read JSON data
 * without modification.
 *
 * All methods throw [LaikiValidationException] when type validation fails or
 * required properties are missing.
 *
 * @see Laiki.createJsonObject Create an immutable JSON object
 * @see LaikiMutableJsonObject For mutable JSON objects
 */
interface LaikiJsonObject : Map<String, Any> {

    /**
     * Creates a mutable copy of this JSON object.
     *
     * @return A new [LaikiMutableJsonObject] containing the same data
     */
    fun toMutable(): LaikiMutableJsonObject

    /**
     * Checks if this object contains the specified key.
     *
     * @param key The key to check for
     * @return true if the key exists, false otherwise
     */
    override fun containsKey(key: String): Boolean

    /**
     * Gets the value for the specified key.
     *
     * @param key The key to look up
     * @return The value associated with the key, or null if not found
     */
    override fun get(key: String): Any?

    /**
     * Gets a string value, throwing an exception if the property is missing or not a string.
     *
     * @param key The key of the property to retrieve
     * @return The string value
     * @throws LaikiValidationException if the property is missing or not a string
     */
    fun getStringOrError(key: String): String

    /**
     * Gets a string value, returning null if the property is missing.
     *
     * @param key The key of the property to retrieve
     * @return The string value, or null if not found
     * @throws LaikiValidationException if the property exists but is not a string
     */
    fun getStringOrNull(key: String): String?

    /**
     * Checks if the specified property exists and is a string.
     *
     * @param key The key of the property to check
     * @return true if the property exists and is a string, false otherwise
     */
    fun isString(key: String): Boolean

    /**
     * Gets an object value, throwing an exception if the property is missing or not an object.
     *
     * @param key The key of the property to retrieve
     * @return The object value as a [LaikiJsonObject]
     * @throws LaikiValidationException if the property is missing or not an object
     */
    fun getObjectOrError(key: String): LaikiJsonObject

    /**
     * Gets an object value, returning null if the property is missing.
     *
     * @param key The key of the property to retrieve
     * @return The object value as a [LaikiJsonObject], or null if not found
     * @throws LaikiValidationException if the property exists but is not an object
     */
    fun getObjectOrNull(key: String): LaikiJsonObject?

    /**
     * Checks if the specified property exists and is an object.
     *
     * @param key The key of the property to check
     * @return true if the property exists and is an object, false otherwise
     */
    fun isObject(key: String): Boolean

    /**
     * Gets a list value, throwing an exception if the property is missing or not a list.
     *
     * @param key The key of the property to retrieve
     * @return The list value as a [LaikiJsonList]
     * @throws LaikiValidationException if the property is missing or not a list
     */
    fun getListOrError(key: String): LaikiJsonList<Any>

    /**
     * Checks if the specified property exists and is a list.
     *
     * @param key The key of the property to check
     * @return true if the property exists and is a list, false otherwise
     */
    fun isList(key: String): Boolean

    /**
     * Gets a boolean value, returning null if the property is missing.
     *
     * Supports both boolean values and string representations ("true"/"false").
     *
     * @param key The key of the property to retrieve
     * @return The boolean value, or null if not found
     * @throws LaikiValidationException if the property exists but is not a boolean or string
     */
    fun getBooleanOrNull(key: String): Boolean?

    /**
     * Gets an integer value, throwing an exception if the property is missing or not a integer.
     *
     * @param key The key of the property to retrieve
     * @return The string value
     * @throws LaikiValidationException if the property is missing or not a string
     */
    fun getIntOrError(key: String): Int

    /**
     * Gets an integer value, returning null if the property is missing.
     *
     * @param key The key of the property to retrieve
     * @return The string value, or null if not found
     * @throws LaikiValidationException if the property exists but is not an integer
     */
    fun getIntOrNull(key: String): Int?

    /**
     * Checks if the specified property exists and is an integer.
     *
     * @param key The key of the property to check
     * @return true if the property exists and is a string, false otherwise
     */
    fun isInt(key: String): Boolean

    /**
     * Computes a hash of this JSON object's contents.
     *
     * @return A hash string representing the object's data
     */
    fun hash(): String

    /**
     * Returns the path to this object in the larger JSON structure.
     *
     * @return A string describing the object's path
     */
    fun path(): String

}
