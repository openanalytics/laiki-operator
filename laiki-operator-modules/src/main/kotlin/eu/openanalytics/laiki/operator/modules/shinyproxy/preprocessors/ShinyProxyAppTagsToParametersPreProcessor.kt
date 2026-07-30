/*
 * laiki-operator-modules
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
package eu.openanalytics.laiki.operator.modules.shinyproxy.preprocessors

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.assertType
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.api.validationError
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp
import eu.openanalytics.laiki.operator.modules.shinyproxy.support.parseDockerImage

/**
 * Pre-processor that converts container tag definitions to ShinyProxy parameter configurations.
 *
 * This pre-processor transforms [ShinyProxyApp] resources that specify `container-tags` into
 * resources that use ShinyProxy parameters. It creates parameter definitions and value sets
 * that allow users to select different container tags at runtime, and injects the selected
 * tag into the container image reference.
 *
 * Users define tags as a list with `name` and `tag` properties. The pre-processor creates
 * a parameter named `tag` with the selected tag value substituted into the container image.
 */
class ShinyProxyAppTagsToParametersPreProcessor : LaikiPreProcessor<ShinyProxyApp>(CT<ShinyProxyAppTagsToParametersPreProcessor>()) {

    /**
     * Process a [ShinyProxyApp] resource and convert container tags to parameters.
     *
     * This function checks if the resource specifies `container-tags`:
     * - If not present, returns the resource unchanged
     * - If present:
     *     - Validates that `container-image` is specified without a tag
     *     - Converts tag definitions to ShinyProxy parameter configurations
     *     - Injects the parameter reference into the container image reference
     *
     * @param resource The ShinyProxyApp resource to process
     * @param preProcessorConfigs The matching pre-processor configuration objects (not used in this implementation)
     * @return A Result containing the transformed ShinyProxyApp with parameters, or an error if validation fails
     */
    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> = runCatching {
        val result = resource.spec.getSpec().toMutable()
        if (!result.containsKey("container-tags")) {
            return Result.success(resource)
        }

        if (!result.containsKey("container-image")) {
            return Result.validationError("Using container-tags requires container-image")
        }

        val parsedImage = parseDockerImage(result.getStringOrError("container-image"))
        if (parsedImage.tag != null || parsedImage.digest != null) {
            return Result.validationError("Using container-tags requires that 'container-image' does not contain a tag or digest")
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

        result.replace("parameters", parameters)
        result.replace("container-image", result.getStringOrError("container-image") + ":#{proxy.getRuntimeObject('SHINYPROXY_PARAMETERS').getValue('tag')}")

        return Result.success(ShinyProxyApp(LaikiSpec(result), resource.metadata))
    }

}
