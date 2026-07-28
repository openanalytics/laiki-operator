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

import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.Type
import eu.openanalytics.laiki.operator.api.getOrThrow
import eu.openanalytics.laiki.operator.api.orThrow
import eu.openanalytics.laiki.operator.internal.Container
import eu.openanalytics.laiki.operator.internal.PreProcessorConfigs
import eu.openanalytics.laiki.operator.internal.Resources
import eu.openanalytics.laiki.operator.internal.RuntimeContainer

/**
 * Executes pre-processors for all registered resource types.
 *
 * Applies pre-processors to each resource based on its type. Multiple pre-processors
 * can be registered for a single resource type, and they are executed in sequence,
 * with each pre-processor receiving the output of the previous one. This allows
 * for chaining of transformations and validations on resources before they are
 * processed by workflows.
 *
 * @param container The container containing pre-processor configurations
 */
class PreProcessorRunner(private val container: Container) {

    /**
     * Runs all registered pre-processors on all resources.
     *
     * For each resource type, retrieves all registered pre-processors and applies them
     * to each resource of that type. The pre-processors are executed in order, with
     * each receiving the output of the previous pre-processor. The result is a new
     * [Resources] instance containing all processed resources.
     *
     * @param resources The resources to pre-process
     * @return A [Result] containing the pre-processed resources or an error
     */
    fun run(resources: Resources, preProcessorConfigs: PreProcessorConfigs): Result<Resources> = runCatching {
        val result = Resources()
        result.init(container.getResourceTypes())
        for (resourceType in container.getResourceTypes()) {
            val preProcessedResources = runPreProcessor(resourceType, resources, preProcessorConfigs).getOrThrow()
            result.addAll(resourceType, preProcessedResources).orThrow()
        }
        return Result.success(result)
    }

    /**
     * Runs pre-processors for a specific resource type on all resources of that type.
     *
     * For each resource of the given type, applies all pre-processors registered
     * for that resource type in sequence. Each pre-processor receives the result
     * of the previous pre-processor, allowing for chained transformations. Returns
     * the final result for each resource after all pre-processors have been applied.
     *
     * @param type The resource type to pre-process
     * @param resources The resources to pre-process
     * @return A [Result] containing the pre-processed resources of type R
     */
    private fun <R : LaikiResource> runPreProcessor(type: Type<R>, resources: Resources, preProcessorConfigs: PreProcessorConfigs): Result<List<R>> = runCatching {
        val preProcessors = container.getPreProcessors(type)
        val resourcesForType = resources.get(type)

        return Result.success(resourcesForType.map {
            var result = it
            for (preProcessor in preProcessors) {
                val preProcessorConfigs = getPreProcessorConfigs(preProcessorConfigs, preProcessor.type, it)
                result = preProcessor.process(result, preProcessorConfigs).getOrThrow { e -> "Error pre-processing resource: '${it.metadata.src}' using pre-processor '${preProcessor.type.name}', error: ${e.message}" }
            }
            result
        })
    }

    /**
     * Returns all pre-processor configurations for the given pre-processor type that match
     * the given resource's metadata.
     *
     * @param preProcessorConfigs All pre-processor configs
     * @param preProcessorType The pre-processor type to get configurations for
     * @param resource The resource to check matching criteria against
     * @return A list of matching [LaikiPreProcessorConfig] instances
     */
    fun <P : LaikiPreProcessor<out LaikiResource>> getPreProcessorConfigs(preProcessorConfigs: PreProcessorConfigs, preProcessorType: Type<P>, resource: LaikiResource): List<LaikiPreProcessorConfig<P>> {
        return preProcessorConfigs.getMatchingPreProcessorConfigs(preProcessorType, resource)
    }

}
