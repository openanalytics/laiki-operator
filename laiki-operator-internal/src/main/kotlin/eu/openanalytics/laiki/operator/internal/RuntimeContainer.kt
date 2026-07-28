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
import eu.openanalytics.laiki.operator.api.LaikiRuntimeContainer
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetsProvider
import eu.openanalytics.laiki.operator.api.Type

class RuntimeContainer : LaikiRuntimeContainer {

    val resources = Resources()
    val targets = Targets()
    val preProcessorConfigs = PreProcessorConfigs()

    /**
     * Creates a targets provider for the specified target type.
     *
     * Workflows use this to retrieve access to existing targets of a specific type.
     *
     * @param type The target type to create a provider for
     * @return A [LaikiTargetsProvider] instance for the given type
     */
    override fun <T : LaikiTarget> createTargetsProvider(type: Type<T>): LaikiTargetsProvider<T> {
        return LaikiTargetsProviderImpl(targets, type)
    }

    /**
     * Returns all pre-processor configurations for the given pre-processor type that match
     * the given resource's metadata.
     *
     * @param preProcessorType The pre-processor type to get configurations for
     * @param resource The resource to check matching criteria against
     * @return A list of matching [LaikiPreProcessorConfig] instances
     */
    fun <P : LaikiPreProcessor<out LaikiResource>> getPreProcessorConfigs(preProcessorType: Type<P>, resource: LaikiResource): List<LaikiPreProcessorConfig<P>> {
        return preProcessorConfigs.getMatchingPreProcessorConfigs(preProcessorType, resource)
    }

}
