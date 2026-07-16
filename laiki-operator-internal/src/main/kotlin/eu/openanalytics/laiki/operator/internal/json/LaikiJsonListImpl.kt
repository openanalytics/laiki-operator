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
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonList

/**
 * Internal implementation of the [LaikiJsonList] interface using a List as the backing store.
 *
 * Provides JSON list access with methods for conversion to mutable variants. Use this when
 * you need to read JSON list data without modification.
 *
 * @param list The backing list of elements
 * @param path The path to this list for error messages
 */
internal class LaikiJsonListImpl<T>(private val list: List<T>, private val path: String) : List<T> by list, LaikiJsonList<T> {

    /**
     * Creates a mutable copy of this JSON list.
     *
     * Recursively converts nested objects and lists to their mutable variants.
     *
     * @return A [LaikiMutableJsonList] containing the same data
     */
    override fun toMutable(): LaikiMutableJsonList<T> {
        val res = ArrayList<T>()
        for (value in this) {
            when (value) {
                is LaikiJsonObject -> res.add(value.toMutable() as T)
                is LaikiJsonList<*> -> res.add(value.toMutable() as T)
                else -> res.add(value)
            }
        }
        return LaikiMutableJsonListImpl(res, path)
    }

    /**
     * Computes a SHA-1 hash of this JSON list's content.
     *
     * @return A SHA-1 hash string
     */
    override fun hash(): String = yamlHash(this)

    /**
     * Returns the path to this list.
     *
     * @return The path string
     */
    override fun path() = path

}
