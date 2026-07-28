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
 * Mutable JSON list interface that extends [LaikiJsonList] and List<T>.
 *
 * Provides all the read operations of [LaikiJsonList] plus methods for modifying
 * the list. Use this when you need to add elements to a JSON list.
 *
 * @param T The type of elements in the list
 * @see LaikiMutableJsonListImpl Internal implementation
 * @see LaikiJsonList For immutable JSON lists
 */
interface LaikiMutableJsonList<T> : LaikiJsonList<T>, List<T> {

    /**
     * Adds an element to the end of this list.
     *
     * @param element The element to add
     */
    fun add(element: T)

    /**
     * Adds all elements from a list to the end of this list.
     *
     * @param elements The elements to add
     */
    fun addAll(elements: List<T>)

}
