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
package eu.openanalytics.laiki.operator.internal.runner

import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.Type
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.api.orThrow
import eu.openanalytics.laiki.operator.internal.Container
import eu.openanalytics.laiki.operator.internal.Resources
import eu.openanalytics.laiki.operator.internal.Targets

class WorkflowRunner(private val container: Container) {

    fun run(resources: Resources, targets: Targets) = runCatching {
        for (resourceType in container.getResourceTypes()) {
            for (targetType in container.getTargetTypes()) {
                runWorkflow(resourceType.value, targetType.key, targetType.value, container, resources, targets).orThrow()
            }
        }
    }

    private fun <R : LaikiResource, T : LaikiTarget> runWorkflow(resourceType: Type<R>,
                                                                 targetTypeName: String,
                                                                 targetType: Type<T>,
                                                                 container: Container,
                                                                 resources: Resources,
                                                                 targets: Targets) = runCatching {

        for (workflow in container.getWorkflows(resourceType, targetType)) {
            val resourcesForType = resources.get(resourceType)
            val laikiTargets = targets.get(targetType)
            if (laikiTargets == null) {
                laiki.output.warn("No targets found for target type '${targetTypeName}', ignoring workflow '${workflow.name}'")
                continue
            }
            for (resource in resourcesForType) {
                workflow.process(resource, laikiTargets).orThrow { "Error processing resource defined at: '${resource.metadata.src.location()}' using workflow: '${workflow.name}', error: ${it.message}" }
            }
        }
    }

}
