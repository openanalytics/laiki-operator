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

interface LaikiMutableJsonObject : LaikiJsonObject, Map<String, Any> {

    override fun getObjectOrError(key: String): LaikiMutableJsonObject

    override fun getListOrError(key: String): LaikiMutableJsonList<Any>

    fun getOrCreateList(key: String): LaikiMutableJsonList<Any>

    fun getOrCreateObject(key: String): LaikiMutableJsonObject

    // adds entry, throws error if fuzzy key already exists
    fun add(key: String, value: Any)

    // adds or replace existing entry (checks fuzzy key)
    fun replace(key: String, value: Any)

}
