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
import tools.jackson.databind.annotation.JsonDeserialize

@JsonDeserialize(using = LaikiJsonObjectDeserializer::class)
internal class LaikiJsonObjectImpl(private val mapie: Map<String, Any>, private val path: String) : Map<String, Any> by mapie, LaikiJsonObject {

    override fun containsKey(key: String): Boolean {
        return mapie.containsKey(fuzzyKey(key))
    }

    override fun get(key: String): Any? {
        return mapie[fuzzyKey(key)]
    }

    override fun getStringOrError(key: String): String {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (n is String) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a string")
    }

    override fun getStringOrNull(key: String): String? {
        val n = get(key) ?: return null
        if (n is String) {
            return n
        }
        throw LaikiValidationException("Optional property '${path}/$key' should be a string")
    }

    override fun isString(key: String): Boolean {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return n is String
    }

    override fun getObjectOrError(key: String): LaikiJsonObject {
        val n = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (n is LaikiJsonObject) {
            return n
        }
        throw LaikiValidationException("Required property '${path}/$key' should be an object")
    }

    override fun getObjectOrNull(key: String): LaikiJsonObject? {
        val n = get(key) ?: return null
        if (n is LaikiJsonObject) {
            return n
        }
        throw LaikiValidationException("Optional property '${path}/$key' should be an object")
    }

    override fun isObject(key: String): Boolean {
        val o = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return o is LaikiJsonObject
    }

    override fun getListOrError(key: String): LaikiJsonList<Any> {
        val list = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        if (list is LaikiJsonList<*>) {
            return list as LaikiJsonList<Any>
        }
        throw LaikiValidationException("Required property '${path}/$key' should be a list")
    }

    override fun isList(key: String): Boolean {
        val list = get(key) ?: throw LaikiValidationException("Required property '${path}/$key' not defined")
        return list is LaikiJsonList<*>
    }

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

    override fun hash() = yamlHash(this)
    override fun path() = path

    fun fuzzyKey(key: String): String {
        val cname = key.replace("-", "").lowercase()
        for (field in mapie.keys) {
            if (field.replace("-", "").lowercase() == cname) {
                return field
            }
        }
        return key
    }

}
