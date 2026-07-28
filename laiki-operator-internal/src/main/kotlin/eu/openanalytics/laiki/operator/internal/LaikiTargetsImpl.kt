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

import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiValidationException

/**
 * Internal implementation of the [LaikiTargets] interface for a specific target type.
 *
 * Manages a collection of targets of a single type, providing methods to find targets
 * by matching resource metadata. Workflows use this
 * to find correct target for a resource.
 *
 * @param T The type of targets in this collection
 */
class LaikiTargetsImpl<T : LaikiTarget>(private val targetType: String) : LaikiTargets<T> {

    private val targets = arrayListOf<T>()

    override fun getMatchingTarget(resource: LaikiResource, matchName: Boolean): T {
        // find the unique target specified by the resource
        // targetName or targetNamespace can be (both) null, as long as a unique target is found
        if (targets.isEmpty()) {
            // this should not happen
            throw LaikiInternalException("No targets defined")
        }
        val target = targets.firstOrNull { it.metadata.namespace == resource.metadata.targetNamespace && (!matchName || it.metadata.name == resource.metadata.targetName) }
        if (target == null) {
            val targetStr = targets.joinToString(", ") { "'${it.metadata.namespace}/${it.metadata.name}'" }
            throw LaikiValidationException("No target of type '${targetType}' with name '${resource.metadata.targetName}' in namespace '${resource.metadata.targetNamespace}' found (available targets: $targetStr)")
        }
        return target
    }

    override fun iterator(): Iterator<T> = targets.iterator()

    /**
     * Adds a target to this collection.
     *
     * @param target The target to add
     * @throws LaikiValidationException if a target with the same namespace and name already exists
     */
    fun add(target: T) {
        if (targets.any { it.metadata.namespace == target.metadata.namespace && it.metadata.name == target.metadata.name }) {
            throw LaikiValidationException("Target of type '${targetType}' with name '${target.metadata.name}' in namespace '${target.metadata.namespace}' already exists")
        }
        targets.add(target)
    }

}
