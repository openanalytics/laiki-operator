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
 * A collection of targets of a specific type.
 *
 * Provides access to targets stored in Laiki's internal registry. Use this to find
 * existing targets by matching criteria or to iterate over all targets of a type.
 *
 * @param T The type of targets in this collection
 */
interface LaikiTargets<T : LaikiTarget> {

    /**
     * Finds a target that matches the given resource's metadata.
     *
     * Matching is performed by comparing target name and namespace with the resource's
     * metadata. The [matchName] parameter controls whether the target name must match.
     *
     * @param resource The resource to match against targets
     * @param matchName Whether to match on target name (default: true)
     * @return The matching target
     * @throws LaikiValidationException if no matching target is found
     */
    fun getMatchingTarget(resource: LaikiResource, matchName: Boolean = true): T

    /**
     * Returns an iterator over all targets in this collection.
     *
     * @return An iterator for traversing all targets
     */
    operator fun iterator(): Iterator<T>

}
