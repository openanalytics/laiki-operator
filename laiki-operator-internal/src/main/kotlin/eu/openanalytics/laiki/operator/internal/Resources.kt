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
package eu.openanalytics.laiki.operator.internal

import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.Type
import eu.openanalytics.laiki.operator.api.error

class Resources() {

    private val resources = hashMapOf<Type<out LaikiResource>, ArrayList<LaikiResource>>()

    fun init(resourceTypes: Map<String, Type<out LaikiResource>>) {
        for (type in resourceTypes) {
            resources[type.value] = arrayListOf()
        }
    }

    fun add(type: Type<out LaikiResource>, resource: LaikiResource): Result<Unit> = runCatching {
        resources[type]?.add(resource) ?: return Result.error("Unknown resource-type: '${type.name}'")
    }

    fun addAll(type: Type<out LaikiResource>, resources: List<LaikiResource>): Result<Unit> = runCatching {
        this.resources[type]?.addAll(resources) ?: return Result.error("Unknown resource-type: '${type.name}'")
    }

    @Suppress("UNCHECKED_CAST")
    fun <R : LaikiResource> get(type: Type<R>): List<R> {
        val resourcesForType = resources.get(type) ?: listOf<R>()
        return resourcesForType as List<R>
    }

}
