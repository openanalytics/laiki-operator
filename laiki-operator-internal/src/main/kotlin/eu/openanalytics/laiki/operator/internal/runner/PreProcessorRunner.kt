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
import eu.openanalytics.laiki.operator.api.Type
import eu.openanalytics.laiki.operator.api.getOrThrow
import eu.openanalytics.laiki.operator.api.orThrow
import eu.openanalytics.laiki.operator.internal.Container
import eu.openanalytics.laiki.operator.internal.Resources

class PreProcessorRunner(private val container: Container) {

    fun run(resources: Resources): Result<Resources> = runCatching {
        val result = Resources()
        result.init(container.getResourceTypes())
        for (resourceType in container.getResourceTypes().values) {
            val preProcessedResources = runPreProcessor(resourceType, resources).getOrThrow()
            result.addAll(resourceType, preProcessedResources).orThrow()
        }
        return Result.success(result)
    }

    private fun <R : LaikiResource> runPreProcessor(type: Type<R>, resources: Resources): Result<List<R>> = runCatching {
        val preProcessors = container.getPreProcessors(type)
        val resourcesForType = resources.get(type)

        return Result.success(resourcesForType.map {
            var result = it
            for (preProcessor in preProcessors) {
                val preProcessorConfigs = container.getPreProcessorConfigs(preProcessor.type, it)
                result = preProcessor.process(result, preProcessorConfigs).getOrThrow { e -> "Error pre-processing resource: '${it.metadata.src}' using pre-processor '${preProcessor.name}', error: ${e.message}" }
            }
            result
        })
    }

}
