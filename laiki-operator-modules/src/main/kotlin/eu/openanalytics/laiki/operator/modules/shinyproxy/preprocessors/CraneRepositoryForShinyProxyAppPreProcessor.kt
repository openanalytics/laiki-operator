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
import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.assertType
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

class CraneRepositoryForShinyProxyAppPreProcessor : LaikiPreProcessor<ShinyProxyApp>(CT<CraneRepositoryForShinyProxyAppPreProcessor>(), "CraneRepositoryForShinyProxyAppPreProcessor") {

    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> {
        val craneSpec = resource.spec.getSpec().getObjectOrNull("crane-data-repository")
        if (preProcessorConfigs.size != 1) {
            throw LaikiInternalException("This pre-processor requires exactly one matching PreProcessorConfig")
        }
        val preProcessorConfig = preProcessorConfigs.first()
        val claimName = preProcessorConfig.spec.getSpec().getStringOrError("crane-pvc-name")

        if (craneSpec != null) {
            val result = resource.spec.getSpec().toMutable()

            val readOnly = craneSpec.getBooleanOrNull("mount-read-only") ?: false
            val additionalPatches = laiki.writeJson(listOf(
                mapOf(
                    "op" to "add",
                    // TODO might override existing volumes
                    "path" to "/spec/volumes",
                    "value" to listOf(
                        mapOf(
                            "name" to "crane",
                            "persistentVolumeClaim" to mapOf(
                                "claimName" to claimName
                            )
                        )
                    )
                ),
                mapOf(
                    "op" to "add",
                    // TODO might override existing volumeMounts
                    "path" to "/spec/containers/0/volumeMounts",
                    "value" to listOf(
                        mapOf(
                            "mountPath" to "/mnt/data",
                            "name" to "crane",
                            "subPath" to result.getStringOrError("id"),
                            "readOnly" to readOnly.toString()
                        )
                    )
                )
            ))

            val patch = laiki.createMutableJsonObject(mapOf("patches" to additionalPatches))
            result.getOrCreateList("kubernetes-authorized-pod-patches").assertType<LaikiMutableJsonObject>("object").add(patch)
            return Result.success(ShinyProxyApp(LaikiSpec(result), resource.metadata))
        }
        return Result.success(resource)
    }

}
