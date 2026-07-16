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

import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiJsonList
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonList
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiValidationException

/**
 * Internal implementation of the [LaikiMutableJsonObject] interface using a HashMap as the backing store.
 *
 * Provides mutable JSON object operations with fuzzy key matching for consistency with
 * the immutable variant. This implementation allows adding, replacing, and modifying
 * properties while maintaining the same fuzzy key matching behavior.
 *
 * @param map The backing map of key-value pairs
 * @param path The path to this object for error messages
 */
internal class LaikiMutableJsonObjectImpl(private val map: HashMap<String, Any>, private val path: String) : Map<String, Any> by map, LaikiMutableJsonObject {

    private val laikiJsonObject = LaikiJsonObjectImpl(map, path)

    /**
     * Checks if the given key exists in this JSON object.
     *
     * @param key The key to check for
     * @return true if the key exists, false otherwise
     */
    override fun containsKey(key: String) = laikiJsonObject.containsKey(key)

    /**
     * Gets the value for the given key from this JSON object.
     *
     * @param key The key to look up
     * @return The value associated with the key, or null if not found
     */
    override fun get(key: String) = laikiJsonObject.get(key)

    /**
     * Creates a mutable copy of this JSON object.
     *
     * @return A [LaikiMutableJsonObject] containing the same data
     */
    override fun toMutable() = laikiJsonObject.toMutable()

    /**
     * Gets a string value for the given key, throwing an exception if not found or wrong type.
     *
     * @param key The key to look up
     * @return The string value
     * @throws LaikiValidationException if the property is not defined or not a string
     */
    override fun getStringOrError(key: String) = laikiJsonObject.getStringOrError(key)

    /**
     * Gets a string value for the given key, returning null if not found.
     *
     * @param key The key to look up
     * @return The string value or null if not found
     * @throws LaikiValidationException if the property is defined but not a string
     */
    override fun getStringOrNull(key: String) = laikiJsonObject.getStringOrNull(key)

    /**
     * Checks if the value for the given key is a string.
     *
     * @param key The key to check
     * @return true if the value is a string, false otherwise
     */
    override fun isString(key: String): Boolean = laikiJsonObject.isString(key)

    /**
     * Gets a JSON object value for the given key, throwing an exception if not found or wrong type.
     *
     * @param key The key to look up
     * @return The [LaikiMutableJsonObject] value
     * @throws LaikiValidationException if the property is not defined or not an object
     */
    override fun getObjectOrError(key: String): LaikiMutableJsonObject {
        val n = get(key) ?: throw LaikiValidationException("Required property '$path/$key' not defined")
        if (n is LaikiMutableJsonObject) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a string")
    }

    /**
     * Gets a JSON object value for the given key, returning null if not found.
     *
     * @param key The key to look up
     * @return The [LaikiJsonObject] value or null if not found
     * @throws LaikiValidationException if the property is defined but not an object
     */
    override fun getObjectOrNull(key: String): LaikiJsonObject? {
        val n = get(key) ?: return null
        if (n is LaikiMutableJsonObject) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a string")
    }

    /**
     * Checks if the value for the given key is a JSON object.
     *
     * @param key The key to check
     * @return true if the value is a [LaikiJsonObject], false otherwise
     */
    override fun isObject(key: String): Boolean = laikiJsonObject.isObject(key)

    /**
     * Gets a JSON list value for the given key, throwing an exception if not found or wrong type.
     *
     * @param key The key to look up
     * @return The [LaikiMutableJsonList] value
     * @throws LaikiValidationException if the property is not defined or not a list
     */
    override fun getListOrError(key: String): LaikiMutableJsonList<Any> {
        val list = get(key) ?: throw LaikiValidationException("Required property '$path/$key' not defined")
        if (list is LaikiJsonList<*>) {
            return list as LaikiMutableJsonList<Any>
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a list")
    }

    /**
     * Checks if the value for the given key is a JSON list.
     *
     * @param key The key to check
     * @return true if the value is a [LaikiJsonList], false otherwise
     */
    override fun isList(key: String): Boolean = laikiJsonObject.isList(key)

    /**
     * Gets a boolean value for the given key, returning null if not found.
     *
     * @param key The key to look up
     * @return The boolean value or null if not found
     */
    override fun getBooleanOrNull(key: String): Boolean? = laikiJsonObject.getBooleanOrNull(key)

    /**
     * Gets or creates a list value for the given key.
     *
     * If the key doesn't exist, creates a new empty list. If it exists but is not
     * a list, throws an exception.
     *
     * @param key The key to get or create
     * @return The existing or newly created [LaikiMutableJsonList]
     */
    override fun getOrCreateList(key: String): LaikiMutableJsonList<Any> {
        val list = get(key)
        if (list == null) {
            val res = LaikiMutableJsonListImpl<Any>(arrayListOf(), key)
            map[key] = res
            return res
        }
        if (list !is LaikiMutableJsonList<*>) {
            throw LaikiValidationException("Optional property '${path}/$key' should be a list")
        }
        return list as LaikiMutableJsonList<Any>
    }

    /**
     * Gets or creates an object value for the given key.
     *
     * If the key doesn't exist, creates a new empty object.
     *
     * @param key The key to get or create
     * @return The existing or newly created [LaikiMutableJsonObject]
     */
    override fun getOrCreateObject(key: String): LaikiMutableJsonObject {
        val o = get(key)
        if (o == null) {
            val res = LaikiMutableJsonObjectImpl(hashMapOf(), path = key)
            map[key] = res
            return res
        }
        return o as LaikiMutableJsonObject
    }

    /**
     * Adds a new key-value pair to this JSON object.
     *
     * @param key The key to add
     * @param value The value to associate with the key
     * @throws LaikiInternalException if the key already exists
     */
    override fun add(key: String, value: Any) {
        val fuzzyKey = laikiJsonObject.fuzzyKey(key)
        if (containsKey(fuzzyKey)) {
            throw LaikiInternalException("Cannot add duplicate element with key '$key' (property '$path/$fuzzyKey' already exists)")
        }
        map[key] = value
    }

    /**
     * Replaces the value for an existing key in this JSON object.
     *
     * Uses fuzzy key matching to find the key.
     *
     * @param key The key to replace
     * @param value The new value
     */
    override fun replace(key: String, value: Any) {
        map[laikiJsonObject.fuzzyKey(key)] = value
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
}
