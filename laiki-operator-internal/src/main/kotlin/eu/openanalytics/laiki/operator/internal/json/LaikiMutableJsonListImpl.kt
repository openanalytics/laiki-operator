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

import eu.openanalytics.laiki.operator.api.LaikiMutableJsonList

/**
 * Internal implementation of the [LaikiMutableJsonList] interface using an ArrayList as the backing store.
 *
 * Provides mutable JSON list operations with methods for conversion to immutable variants and hash computation.
 * Use this when you need to add or modify elements in a JSON list.
 *
 * @param list The backing list of elements
 * @param path The path to this list for error messages
 */
internal class LaikiMutableJsonListImpl<T>(private val list: ArrayList<T>, private val path: String) : List<T> by list, LaikiMutableJsonList<T> {

    private val laikiJsonList = LaikiJsonListImpl(list, path)

    /**
     * Creates an immutable copy of this JSON list.
     *
     * @return A [LaikiJsonList] containing the same data
     */
    override fun toMutable() = laikiJsonList.toMutable()

    /**
     * Computes a SHA-1 hash of this JSON list's content.
     *
     * @return A SHA-1 hash string
     */
    override fun hash() = laikiJsonList.hash()

    /**
     * Adds an element to this JSON list.
     *
     * @param element The element to add
     */
    override fun add(element: T) {
        list.add(element)
    }

    /**
     * Adds multiple elements to this JSON list.
     *
     * @param elements The elements to add
     */
    override fun addAll(elements: List<T>) {
        list.addAll(elements)
    }

    /**
     * Returns the path to this list.
     *
     * @return The path string
     */
    override fun path() = path

}
