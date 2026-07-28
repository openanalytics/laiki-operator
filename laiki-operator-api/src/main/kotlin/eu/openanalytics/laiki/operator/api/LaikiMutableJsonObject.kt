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
