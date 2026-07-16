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

import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.Type

/**
 * Internal registry for storing pre-processor configurations.
 *
 * Provides functionality for adding configurations and retrieving configurations that match
 * a specific resource based on namespace and name criteria. This is used to determine which
 * pre-processors should be applied to each resource during the pre-processing phase.
 */
class PreProcessorConfigs {

    private val preProcessorConfigs = hashMapOf<Type<out LaikiPreProcessor<out LaikiResource>>, ArrayList<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>>()

    /**
     * Adds a pre-processor configuration to the registry.
     *
     * @param type The pre-processor type
     * @param laikiPreProcessorConfig The configuration to add
     */
    fun <T : LaikiPreProcessor<out LaikiResource>> add(type: Type<out LaikiPreProcessor<out LaikiResource>>, laikiPreProcessorConfig: LaikiPreProcessorConfig<T>) {
        var t = preProcessorConfigs[type]
        if (t == null) {
            t = arrayListOf()
            preProcessorConfigs[type] = t
        }
        t.add(laikiPreProcessorConfig)
    }

    /**
     * Returns all pre-processor configurations of the given type that match the given resource.
     *
     * Matching is performed based on the configuration's target name and namespace criteria:
     * - If both targetName and targetNamespace are null, the configuration matches all resources
     * - If only targetNamespace is set, it must match the resource's target namespace
     * - If only targetName is set, it must match the resource's target name
     * - If both are set, both must match
     *
     * @param type The pre-processor type to get configurations for
     * @param resource The resource to check matching criteria against
     * @return A list of matching [LaikiPreProcessorConfig] instances
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiPreProcessor<out LaikiResource>> getMatchingPreProcessorConfigs(type: Type<out LaikiPreProcessor<out LaikiResource>>, resource: LaikiResource): List<LaikiPreProcessorConfig<T>> {
        val result = arrayListOf<LaikiPreProcessorConfig<T>>()

        if (preProcessorConfigs.get(type) == null) {
            return result
        }
        val preProcessorConfigsOfType = preProcessorConfigs.get(type) as List<LaikiPreProcessorConfig<T>> ?: return result
        for (preProcessorConfig in preProcessorConfigsOfType) {
            if (preProcessorConfig.metadata.targetName == null && preProcessorConfig.metadata.targetNamespace == null) {
                result.add(preProcessorConfig)
            } else if (preProcessorConfig.metadata.targetName == null
                && preProcessorConfig.metadata.targetNamespace != null
                && preProcessorConfig.metadata.targetNamespace == resource.metadata.targetNamespace) {
                result.add(preProcessorConfig)
            } else if (preProcessorConfig.metadata.targetName != null
                && preProcessorConfig.metadata.targetNamespace == null
                && preProcessorConfig.metadata.targetName == resource.metadata.targetName) {
                result.add(preProcessorConfig)
            } else if (preProcessorConfig.metadata.targetName != null
                && preProcessorConfig.metadata.targetNamespace != null
                && preProcessorConfig.metadata.targetName == resource.metadata.targetName
                && preProcessorConfig.metadata.targetNamespace == resource.metadata.targetNamespace) {
                result.add(preProcessorConfig)
            }
        }

        return result
    }

}
