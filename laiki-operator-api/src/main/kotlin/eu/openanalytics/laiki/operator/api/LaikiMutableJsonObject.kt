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

/**
 * Mutable JSON object interface that extends [LaikiJsonObject] and Map<String, Any>.
 *
 * Provides all the read operations of [LaikiJsonObject] plus methods for modifying
 * the object. Use this when you need to update or add properties to a JSON object.
 *
 * @see LaikiMutableJsonObjectImpl Internal implementation
 * @see LaikiJsonObject For immutable JSON objects
 */
interface LaikiMutableJsonObject : LaikiJsonObject, Map<String, Any> {

    override fun getObjectOrError(key: String): LaikiMutableJsonObject

    override fun getListOrError(key: String): LaikiMutableJsonList<Any>

    /**
     * Gets or creates a list property for the specified key.
     *
     * If the property exists and is a list, returns it. If it doesn't exist,
     * creates a new empty list, stores it, and returns it.
     *
     * @param key The key for the list
     * @return The existing or newly created list as a [LaikiMutableJsonList]
     */
    fun getOrCreateList(key: String): LaikiMutableJsonList<Any>

    /**
     * Gets or creates an object property for the specified key.
     *
     * If the property exists and is an object, returns it. If it doesn't exist,
     * creates a new empty object, stores it, and returns it.
     *
     * @param key The key for the object
     * @return The existing or newly created object as a [LaikiMutableJsonObject]
     */
    fun getOrCreateObject(key: String): LaikiMutableJsonObject

    /**
     * Adds a new key-value pair to this object.
     *
     * @param key The key to add
     * @param value The value to associate with the key
     * @throws LaikiInternalException if the key already exists (fuzzy matching)
     */
    fun add(key: String, value: Any)

    /**
     * Replaces an existing key-value pair or adds a new one.
     *
     * @param key The key to replace or add
     * @param value The new value to associate with the key
     */
    fun replace(key: String, value: Any)

}
