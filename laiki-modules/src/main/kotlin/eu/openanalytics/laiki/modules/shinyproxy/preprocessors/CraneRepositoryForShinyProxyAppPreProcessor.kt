/*
 * laiki-modules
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
package eu.openanalytics.laiki.modules.shinyproxy.preprocessors

import eu.openanalytics.laiki.api.CT
import eu.openanalytics.laiki.api.LaikiInternalException
import eu.openanalytics.laiki.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.api.LaikiPreProcessor
import eu.openanalytics.laiki.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.api.LaikiResource
import eu.openanalytics.laiki.api.LaikiSpec
import eu.openanalytics.laiki.api.LaikiTargetsProvider
import eu.openanalytics.laiki.api.assertType
import eu.openanalytics.laiki.api.laiki
import eu.openanalytics.laiki.modules.shinyproxy.ShinyProxyApp
import eu.openanalytics.laiki.modules.shinyproxy.targets.ShinyProxyTarget

class CraneRepositoryForShinyProxyAppPreProcessor(private val shinyProxyTargetsProvider: LaikiTargetsProvider<ShinyProxyTarget>) : LaikiPreProcessor<ShinyProxyApp>(CT(), "CraneRepositoryForShinyProxyAppPreProcessor"){

    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> {
        val craneSpec = resource.spec.getSpec().getObjectOrNull("crane-data-repository")
        if (craneSpec != null) {
            val result = resource.spec.getSpec().toMutable()

            val claimName = shinyProxyTargetsProvider.getTargets()?.getMatchingTarget(resource)?.spec?.getSpec()?.getObjectOrError("laiki")?.getStringOrError("crane-pvc-name") ?: throw LaikiInternalException("No claimName found")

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

            val  patch = laiki.createMutableJsonObject(mapOf("patches" to additionalPatches))
            result.getOrCreateList("kubernetes-authorized-pod-patches").assertType<LaikiMutableJsonObject>("object").add(patch)
            return Result.success(ShinyProxyApp(LaikiSpec(result), resource.metadata))
        }
        return Result.success(resource)
    }

}
