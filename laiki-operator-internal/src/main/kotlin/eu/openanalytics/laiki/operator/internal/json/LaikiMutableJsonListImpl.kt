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

internal class LaikiMutableJsonListImpl<T>(private val list: ArrayList<T>, private val path: String) : List<T> by list, LaikiMutableJsonList<T> {

    private val laikiJsonList = LaikiJsonListImpl(list, path)

    override fun toMutable() = laikiJsonList.toMutable()

    override fun hash() = laikiJsonList.hash()

    override fun add(element: T) {
        list.add(element)
    }

    override fun addAll(elements: List<T>) {
        list.addAll(elements)
    }

    override fun path() = path

}
