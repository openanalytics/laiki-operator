/*
 * laiki-internal
 *
 * Copyright (C) 2024-2025 Open Analytics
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
package eu.openanalytics.laiki.internal

import eu.openanalytics.laiki.api.LaikiInternalException
import eu.openanalytics.laiki.api.LaikiResource
import eu.openanalytics.laiki.api.LaikiTarget
import eu.openanalytics.laiki.api.LaikiTargets
import eu.openanalytics.laiki.api.LaikiValidationException

class LaikiTargetsImpl<T : LaikiTarget>(private val targetType: String) : LaikiTargets<T> {

    private val targets = arrayListOf<T>()

    override fun getMatchingTarget(resource: LaikiResource): T {
        // find the unique target specified by the resource
        // targetName or targetNamespace can be (both) null, as long as a unique target is found
        if (targets.isEmpty()) {
            // this should not happen
            throw LaikiInternalException("No targets defined")
        }
        if (resource.metadata.targetName == null && resource.metadata.targetNamespace == null) {
            if (targets.size > 1) {
                val targetStr = targets.joinToString(", ") { "'${it.metadata.namespace}/${it.metadata.name}'" }
                throw LaikiValidationException("Found multiple targets of type '${targetType}', but resource does not specify 'laiki-metadata.target-namespace' or 'laiki-metadata.target-name' (available targets: $targetStr) ")
            } else {
                return targets.first()
            }
        } else if (resource.metadata.targetName == null) {
            val targetsInNamespace = targets.filter { it.metadata.namespace == resource.metadata.targetNamespace }
            if (targetsInNamespace.size > 1) {
                val targetStr = targetsInNamespace.joinToString(", ") { "'${it.metadata.name}'" }
                throw LaikiValidationException("Found multiple targets of type '${targetType}', but resource does not specify 'laiki-metadata.target-name' (available targets in namespace '${resource.metadata.targetNamespace}': $targetStr) ")
            } else if (targetsInNamespace.isEmpty()) {
                throw LaikiValidationException("No target of type '${targetType}' in namespace '${resource.metadata.targetNamespace}' found (with any name)")
            } else {
                return targetsInNamespace.first()
            }
        } else if (resource.metadata.targetNamespace == null) {
            val targetsWithName = targets.filter { it.metadata.name == resource.metadata.targetName }
            if (targetsWithName.size > 1) {
                val namespacesStr = targetsWithName.joinToString(", ") { "'${it.metadata.namespace}'" }
                throw LaikiValidationException("Found multiple targets of type '${targetType}', but resource does not specify 'laiki-metadata.target-namespace' (name '${resource.metadata.targetName}' is available in namespaces $namespacesStr) ")
            } else if (targetsWithName.isEmpty()) {
                throw LaikiValidationException("No target of type '${targetType}' with name '${resource.metadata.targetName}' found (in any namespace)")
            } else {
                return targetsWithName.first()
            }
        } else {
            val target = targets.firstOrNull { it.metadata.namespace == resource.metadata.targetNamespace && it.metadata.name == resource.metadata.targetName }
            if (target == null) {
                val targetStr = targets.joinToString(", ") { "'${it.metadata.namespace}/${it.metadata.name}'" }
                throw LaikiValidationException("No target of type '${targetType}' with name '${resource.metadata.targetName}' in namespace '${resource.metadata.targetNamespace}' found (available targets: $targetStr)")
            }
            return target
        }
    }

    override fun iterator(): Iterator<T> = targets.iterator()

    fun add(target: T) {
        if (targets.any { it.metadata.namespace == target.metadata.namespace && it.metadata.name == target.metadata.name }) {
            throw LaikiValidationException("Target of type '${targetType}' with name '${target.metadata.name}' in namespace '${target.metadata.namespace}' already exists")
        }
        targets.add(target)
    }

}
