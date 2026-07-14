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

data class LaikiSource(val file: String? = null, val resourceType: String? = null, val workflow: String? = null) {

    fun location(): String {
        if (file != null) {
            return "file://${file}"
        }
        return "unknown location"
    }

    override fun toString(): String {
        var res = "location: '${location()}'"
        if (resourceType != null) {
            res += ", type: '$resourceType'"
        }
        if (workflow != null) {
            res += ", using workflow: '$workflow'"
        }
        return res
    }

}
