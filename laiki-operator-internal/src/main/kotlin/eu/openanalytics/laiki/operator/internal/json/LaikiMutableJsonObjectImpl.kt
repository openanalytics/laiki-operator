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

internal class LaikiMutableJsonObjectImpl(private val map: HashMap<String, Any>, private val path: String) : Map<String, Any> by map, LaikiMutableJsonObject {

    private val laikiJsonObject = LaikiJsonObjectImpl(map, path)

    override fun containsKey(key: String) = laikiJsonObject.containsKey(key)

    override fun get(key: String) = laikiJsonObject.get(key)

    override fun toMutable() = laikiJsonObject.toMutable()

    override fun getStringOrError(key: String) = laikiJsonObject.getStringOrError(key)

    override fun getStringOrNull(key: String) = laikiJsonObject.getStringOrError(key)

    override fun isString(key: String): Boolean = laikiJsonObject.isString(key)

    override fun getObjectOrError(key: String): LaikiMutableJsonObject {
        val n = get(key) ?: throw LaikiValidationException("Required property '$path/$key' not defined")
        if (n is LaikiMutableJsonObject) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a string")
    }

    override fun getObjectOrNull(key: String): LaikiJsonObject? {
        val n = get(key) ?: return null
        if (n is LaikiMutableJsonObject) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a string")
    }

    override fun isObject(key: String): Boolean = laikiJsonObject.isObject(key)

    override fun getListOrError(key: String): LaikiMutableJsonList<Any> {
        val list = get(key) ?: throw LaikiValidationException("Required property '$path/$key' not defined")
        if (list is LaikiJsonList<*>) {
            return list as LaikiMutableJsonList<Any>
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a list")
    }

    override fun isList(key: String): Boolean = laikiJsonObject.isList(key)

    override fun getBooleanOrNull(key: String): Boolean? = laikiJsonObject.getBooleanOrNull(key)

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

    override fun getOrCreateObject(key: String): LaikiMutableJsonObject {
        val o = get(key)
        if (o == null) {
            val res = LaikiMutableJsonObjectImpl(hashMapOf(), path = key)
            map[key] = res
            return res
        }
        return o as LaikiMutableJsonObject
    }

    override fun add(key: String, value: Any) {
        val fuzzyKey = laikiJsonObject.fuzzyKey(key)
        if (containsKey(fuzzyKey)) {
            throw LaikiInternalException("Cannot add duplicate element with key '$key' (property '$path/$fuzzyKey' already exists)")
        }
        map[key] = value
    }

    override fun replace(key: String, value: Any) {
        map[laikiJsonObject.fuzzyKey(key)] = value
    }

    override fun hash() = yamlHash(this)
    override fun path() = path
}
