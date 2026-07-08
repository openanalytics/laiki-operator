/*
 * laiki-modules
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
package eu.openanalytics.laiki.modules.shinyproxy.preprocessors

import com.fasterxml.jackson.databind.JsonNode
import eu.openanalytics.laiki.api.CT
import eu.openanalytics.laiki.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.api.LaikiPreProcessor
import eu.openanalytics.laiki.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.api.LaikiResource
import eu.openanalytics.laiki.api.LaikiSpec
import eu.openanalytics.laiki.api.assertType
import eu.openanalytics.laiki.api.error
import eu.openanalytics.laiki.api.laiki
import eu.openanalytics.laiki.modules.LaikiModules
import eu.openanalytics.laiki.modules.shinyproxy.ShinyProxyApp

class ShinyProxyAppTagsToParametersPreProcessor : LaikiPreProcessor<ShinyProxyApp>(CT<ShinyProxyAppTagsToParametersPreProcessor>(), "TagsToParametersPreProcessor") {

    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> = runCatching {
        val result = resource.spec.getSpec().toMutable()
        if (!result.containsKey("container-tags")) {
            return Result.success(resource)
        }

        if (!result.containsKey("container-image")) {
            return Result.error("Using container-tags requires container-image")
        }

        if (result.getStringOrError("container-image").contains(":")) {
            return Result.error("Using container-tags requires that 'container-image' does not contain a tag")
        }

        val containerTags = result.getObjectOrError("container-tags")
        val tags = containerTags.getListOrError("tags").assertType<LaikiMutableJsonObject>("object")
        val values = tags.map { it.getStringOrError("tag") }
        val valueNames = tags.map {
            mapOf("value" to it.getStringOrError("tag"), "name" to it.getStringOrError("name"))
        }
        val definition = hashMapOf(
            "id" to "tag",
            "display-name" to "Version",
            "value-names" to valueNames
        )
        val defaultTag = containerTags.getStringOrNull("default-tag")
        if (defaultTag != null) {
            definition["default-value"] = defaultTag
        }

        val parameters = if (result.containsKey("parameters")) {
            val existingParameters = result.getObjectOrError("parameters")
            existingParameters.getListOrError("definitions").assertType<LaikiMutableJsonObject>("object").add(laiki.createMutableJsonObject(definition))
            val valueSets = existingParameters.getListOrError("value-sets").assertType<LaikiMutableJsonObject>("object")
            valueSets.forEach {
                it.getObjectOrError("values").add("tag", values)
            }
            existingParameters

        } else {
            mapOf(
                "definitions" to listOf(definition),
                "value-sets" to listOf(
                    mapOf(
                        "values" to mapOf(
                            "tag" to listOf(values)
                        )
                    )
                )
            )
        }

        result.replace("parameters", LaikiModules.objectMapper.convertValue(parameters, JsonNode::class.java))
        result.replace("container-image", result.getStringOrError("container-image") + ":#{proxy.getRuntimeObject('SHINYPROXY_PARAMETERS').getValue('tag')}")

        return Result.success(ShinyProxyApp(LaikiSpec(result), resource.metadata))
    }

}
