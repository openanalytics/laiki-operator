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

/**
 * Internal registry for storing resources organized by type.
 *
 * Provides methods for initializing resource collections, adding single or multiple resources,
 * and retrieving resources by type.
 */
class Resources() {

    private val resources = hashMapOf<Type<out LaikiResource>, ArrayList<LaikiResource>>()

    /**
     * Initializes the resource registry with the given resource types.
     *
     * Creates empty collections for each resource type to ensure they exist before
     * resources are added. This is called automatically when the parser is initialized.
     *
     * @param resourceTypes A map of resource type names to [Type] instances
     */
    fun init(resourceTypes: Map<String, Type<out LaikiResource>>) {
        for (type in resourceTypes) {
            resources[type.value] = arrayListOf()
        }
    }

    /**
     * Adds a single resource of the specified type.
     *
     * @param type The type of resource to add
     * @param resource The resource instance to add
     * @return A [Result] indicating success or an error message if the type is unknown
     */
    fun add(type: Type<out LaikiResource>, resource: LaikiResource): Result<Unit> = runCatching {
        resources[type]?.add(resource) ?: return Result.error("Unknown resource-type: '${type.name}'")
    }

    /**
     * Adds multiple resources of the specified type.
     *
     * @param type The type of resources to add
     * @param resources The list of resource instances to add
     * @return A [Result] indicating success or an error message if the type is unknown
     */
    fun addAll(type: Type<out LaikiResource>, resources: List<LaikiResource>): Result<Unit> = runCatching {
        this.resources[type]?.addAll(resources) ?: return Result.error("Unknown resource-type: '${type.name}'")
    }

    /**
     * Returns all resources of the specified type.
     *
     * @param type The resource type to retrieve
     * @return A list of resources of the specified type, or an empty list if none exist
     */
    @Suppress("UNCHECKED_CAST")
    fun <R : LaikiResource> get(type: Type<R>): List<R> {
        val resourcesForType = resources.get(type) ?: listOf<R>()
        return resourcesForType as List<R>
    }

}
