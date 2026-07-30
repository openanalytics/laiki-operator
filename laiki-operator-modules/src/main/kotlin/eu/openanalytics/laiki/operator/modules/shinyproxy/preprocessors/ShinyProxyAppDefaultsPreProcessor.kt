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
import eu.openanalytics.laiki.operator.api.LaikiJsonList
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.equalsFuzzyKey
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

/**
 * Pre-processor that applies `fallback`, `override`, and `append` configurations to ShinyProxyApp resources.
 *
 * This pre-processor allows multiple pre-processor configs. These are applied in a non-determistic order,
 * with later configurations overriding earlier ones.
 *
 * Supported operations:
 * - `fallback`: Sets values only when they are not already defined in the [ShinyProxyApp] resource
 * - `override`: Unconditionally replaces existing values with new ones
 * - `append`: Adds values to existing lists or merges objects when keys don't exist
 */
class ShinyProxyAppDefaultsPreProcessor : LaikiPreProcessor<ShinyProxyApp>(CT< ShinyProxyAppDefaultsPreProcessor>()) {

    /**
     * Process a [ShinyProxyApp] resource and apply configuration defaults.
     *
     * This function processes all matching pre-processor configurations, applying their
     * fallback, override, and append settings to the resource specification. Configurations
     * are processed in a non-deterministic order, with later configurations overriding earlier ones.
     *
     * @param resource The ShinyProxyApp resource to process
     * @param preProcessorConfigs The matching pre-processor configuration objects containing the desired settings
     * @return A Result containing the transformed ShinyProxyApp with applied defaults, or an error if processing fails
     */
    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> = runCatching {
        val result = resource.spec.getSpec().toMutable()

        for (preProcessorConfig in preProcessorConfigs) {
            try {
                process(result, preProcessorConfig.spec.getSpec().toMutable())
            } catch (e: LaikiValidationException) {
                throw LaikiValidationException(e.message + ", using pre-processor-config '${preProcessorConfig.metadata.src}'")
            }
        }

        return Result.success(ShinyProxyApp(LaikiSpec(result), resource.metadata))
    }

    private fun process(resource: LaikiMutableJsonObject, spec: LaikiJsonObject) {
        val fallback = spec.getObjectOrNull("fallback")
        val override = spec.getObjectOrNull("override")
        val append = spec.getObjectOrNull("append")

        checkForDuplicateKeys(fallback?.keys ?: setOf(), append?.keys ?: setOf(), override?.keys ?: setOf())

        if (fallback != null) {
            for (key in fallback.keys) {
                if (!resource.containsKey(key)) {
                    resource.replace(key, fallback[key]!!)
                }
            }
        }
        if (override != null) {
            for (key in override.keys) {
                resource.replace(key, override[key]!!)
            }
        }
        if (append != null) {
            for (key in append.keys) {
                if (append[key] == null) {
                    continue
                }
                if (!resource.containsKey(key)) {
                    resource.replace(key, append[key]!!)
                } else {
                    val replacement = if (key.equalsFuzzyKey("kubernetes-pod-patches")) {
                        mergePatches(resource.getStringOrNull(key), append.getStringOrError(key))
                    } else if (append.isObject(key)) {
                        mergeObjects(resource.getObjectOrNull(key), append.getObjectOrError(key))
                    } else {
                        getAsList(resource, key) + getAsList(append, key)
                    }
                    resource.replace(key, replacement)
                }
            }
        }
    }

    private fun mergeObjects(object1: LaikiJsonObject?, object2: LaikiJsonObject): LaikiJsonObject {
        if (object1 == null) {
            return object2
        }
        return laiki.createMutableJsonObject(object1 + object2)
    }

    private fun mergePatches(patch1: String?, patch2: String): String {
        val patch1Parsed = if (patch1 != null) {
            laiki.parseJsonPatch(patch1)
        } else {
            listOf()
        }
        val result = patch1Parsed + laiki.parseJsonPatch(patch2)
        return laiki.writeJson(result)
    }

    private fun getAsList(data: LaikiJsonObject, key: String): LaikiJsonList<Any> {
        return if (data.isString(key)) {
            laiki.createJsonList(listOf(data.getStringOrError(key)))
        } else if (data.isList(key)) {
            data.getListOrError(key)
        } else {
            throw LaikiValidationException("Property '${data.path()}/$key' should be a string or list")
        }
    }

    private fun checkForDuplicateKeys(fallback: Set<String>, append: Set<String>, override: Set<String>) {
        for (key in fallback) {
            if (fallback.count { it.equalsFuzzyKey(key) } > 1) {
                throw LaikiValidationException("Duplicate property: '${key}' in fallback appears twice in fallback")
            }
            if (append.any { it.equalsFuzzyKey(key) }) {
                throw LaikiValidationException("Duplicate property: '${key}' in fallback also appears in append")
            }
            if (override.any { it.equalsFuzzyKey(key) }) {
                throw LaikiValidationException("Duplicate property: '${key}' in fallback also appears in override")
            }
        }

        for (key in append) {
            if (append.count { it.equalsFuzzyKey(key) } > 1) {
                throw LaikiValidationException("Duplicate property: '${key}' in append appears twice in append")
            }
            if (override.any { it.equalsFuzzyKey(key) }) {
                throw LaikiValidationException("Duplicate property: '${key}' in append also appears in override")
            }
        }

        for (key in override) {
            if (override.count { it.equalsFuzzyKey(key) } > 1) {
                throw LaikiValidationException("Duplicate property: '${key}' in override appears twice in override")
            }
        }
    }

}
