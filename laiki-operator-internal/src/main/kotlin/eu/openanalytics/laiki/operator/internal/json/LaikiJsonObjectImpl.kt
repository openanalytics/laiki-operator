/*
 * laiki-operator-internal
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
package eu.openanalytics.laiki.operator.internal.json

import eu.openanalytics.laiki.operator.api.LaikiJsonList
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.equalsFuzzyKey
import tools.jackson.databind.annotation.JsonDeserialize

/**
 * Internal implementation of the [LaikiJsonObject] interface using a Map as the backing store.
 *
 * Provides JSON object access with fuzzy key matching (case-insensitive, hyphen-insensitive)
 * for robustness against minor formatting differences in YAML specifications. This allows
 * users to reference properties with different formatting styles while maintaining flexibility.
 *
 * @param mapie The backing map of key-value pairs
 * @param path The path to this object for error messages
 */
@JsonDeserialize(using = LaikiJsonObjectDeserializer::class)
internal class LaikiJsonObjectImpl(private val mapie: Map<String, Any>, private val path: String) : Map<String, Any> by mapie, LaikiJsonObject {

    /**
     * Checks if the given key exists in this JSON object.
     *
     * Uses fuzzy key matching, so "my-key", "mykey" and "myKey" are considered equivalent.
     *
     * @param key The key to check for
     * @return true if the key exists, false otherwise
     */
    override fun containsKey(key: String): Boolean {
        return mapie.containsKey(fuzzyKey(key))
    }

    /**
     * Gets the value for the given key from this JSON object.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to look up
     * @return The value associated with the key, or null if not found
     */
    override fun get(key: String): Any? {
        return mapie[fuzzyKey(key)]
    }

    /**
     * Gets a string value for the given key, throwing an exception if not found or wrong type.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to look up
     * @return The string value
     * @throws LaikiValidationException if the property is not defined or not a string
     */
    override fun getStringOrError(key: String): String {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (n is String) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a string")
    }

    /**
     * Gets a string value for the given key, returning null if not found.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to look up
     * @return The string value or null if not found
     * @throws LaikiValidationException if the property is defined but not a string
     */
    override fun getStringOrNull(key: String): String? {
        val n = get(key) ?: return null
        if (n is String) {
            return n
        }
        throw LaikiValidationException("Optional property '${path}/$key' should be a string")
    }

    /**
     * Checks if the value for the given key is a string.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to check
     * @return true if the value is a string, false otherwise
     * @throws LaikiValidationException if the property is not defined
     */
    override fun isString(key: String): Boolean {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return n is String
    }

    /**
     * Gets a JSON object value for the given key, throwing an exception if not found or wrong type.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to look up
     * @return The [LaikiJsonObject] value
     * @throws LaikiValidationException if the property is not defined or not an object
     */
    override fun getObjectOrError(key: String): LaikiJsonObject {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (n is LaikiJsonObject) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be an object")
    }

    /**
     * Gets a JSON object value for the given key, returning null if not found.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to look up
     * @return The [LaikiJsonObject] value or null if not found
     * @throws LaikiValidationException if the property is defined but not an object
     */
    override fun getObjectOrNull(key: String): LaikiJsonObject? {
        val n = get(key) ?: return null
        if (n is LaikiJsonObject) {
            return n
        }
        throw LaikiValidationException("Optional property '${path}/$key' should be an object")
    }

    /**
     * Checks if the value for the given key is a JSON object.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to check
     * @return true if the value is a [LaikiJsonObject], false otherwise
     * @throws LaikiValidationException if the property is not defined
     */
    override fun isObject(key: String): Boolean {
        val o = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return o is LaikiJsonObject
    }

    /**
     * Gets a JSON list value for the given key, throwing an exception if not found or wrong type.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to look up
     * @return The [LaikiJsonList] value
     * @throws LaikiValidationException if the property is not defined or not a list
     */
    override fun getListOrError(key: String): LaikiJsonList<Any> {
        val list = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (list is LaikiJsonList<*>) {
            return list as LaikiJsonList<Any>
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a list")
    }

    /**
     * Checks if the value for the given key is a JSON list.
     *
     * Uses fuzzy key matching.
     *
     * @param key The key to check
     * @return true if the value is a [LaikiJsonList], false otherwise
     * @throws LaikiValidationException if the property is not defined
     */
    override fun isList(key: String): Boolean {
        val list = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return list is LaikiJsonList< *>
    }

    /**
     * Gets a boolean value for the given key, returning null if not found.
     *
     * Uses fuzzy key matching.
     *
     * Supports both boolean and string representations of booleans (true/false).
     *
     * @param key The key to look up
     * @return The boolean value or null if not found
     * @throws LaikiValidationException if the property is defined but not a boolean
     */
    override fun getBooleanOrNull(key: String): Boolean? {
        if (!containsKey(key)) {
            return null
        }
        val s = get(key) ?: return null
        if (s is String) {
            return s.lowercase().toBooleanStrictOrNull()
        }
        if (s is Boolean) {
            return s
        }
        throw LaikiValidationException("Optional property '${path}/$key' should be a boolean")
    }

    override fun getIntOrError(key: String): Int {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (n is Int) {
            return n
        }
        if (n is String) {
            if (n.toIntOrNull() != null) {
                return n.toInt()
            }
        }
        throw LaikiValidationException("Required property '${path}/$key' should be an integer")
    }

    override fun getIntOrNull(key: String): Int? {
        val n = get(key) ?: return null
        if (n is Int) {
            return n
        }
        if (n is String) {
            if (n.toIntOrNull() != null) {
                return n.toInt()
            }
        }
        throw LaikiValidationException("Optional property '${path}/$key' should be an integer")
    }

    override fun isInt(key: String): Boolean {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return n is Int
    }

    /**
     * Creates a mutable copy of this JSON object.
     *
     * Recursively converts nested objects and lists to their mutable variants.
     *
     * @return A [LaikiMutableJsonObject] containing the same data
     */
    override fun toMutable(): LaikiMutableJsonObject {
        val res = HashMap<String, Any>()
        for ((key, value) in this) {
            when (value) {
                is LaikiJsonObject -> res[key] = value.toMutable()
                is LaikiJsonList<*> -> res[key] = value.toMutable()
                else -> res[key] = value
            }
        }
        return LaikiMutableJsonObjectImpl(res, path)
    }

    /**
     * Computes a SHA-1 hash of this JSON object's content.
     *
     * @return A SHA-1 hash string
     */
    override fun hash() = yamlHash(this)

    /**
     * Returns the path to this object.
     *
     * @return The path string
     */
    override fun path() = path

    /**
     * Performs fuzzy key matching by normalizing keys (removing hyphens, converting to lowercase).
     *
     * This method allows flexible key lookup by treating "my-key", "myKey", and "mykey" as equivalent.
     * When a match is found, it returns the actual key from the backing map; otherwise, it returns
     * the queried key.
     *
     * @param key The key to find
     * @return The actual key in the backing map, or the original key if not found
     */
    fun fuzzyKey(key: String): String {
        for (field in mapie.keys) {
            if (key.equalsFuzzyKey(field)) {
                return field
            }
        }
        return key
    }

}
