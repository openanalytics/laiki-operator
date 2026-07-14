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

interface LaikiJsonObject : Map<String, Any> {

    fun toMutable(): LaikiMutableJsonObject

    override fun containsKey(key: String): Boolean
    override fun get(key: String): Any?

    fun getStringOrError(key: String): String
    fun getStringOrNull(key: String): String?
    fun isString(key: String): Boolean

    fun getObjectOrError(key: String): LaikiJsonObject
    fun getObjectOrNull(key: String): LaikiJsonObject?
    fun isObject(key: String): Boolean

    fun getListOrError(key: String): LaikiJsonList<Any>
    fun isList(key: String): Boolean

    fun getBooleanOrNull(key: String): Boolean?

    fun hash(): String

    fun path(): String

}
