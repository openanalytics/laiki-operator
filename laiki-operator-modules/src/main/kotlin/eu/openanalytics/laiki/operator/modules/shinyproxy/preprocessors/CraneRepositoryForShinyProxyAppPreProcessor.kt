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

/**
 * Pre-processor that mounts a Crane repository in ShinyProxy applications.
 *
 * This pre-processor transforms ShinyProxyApp resources that specify a `crane-data-repository`
 * to mount a PersistentVolumeClaim containing Crane report data. It adds `volume` and `volumeMount`
 * configurations to the Kubernetes pod specification, making the Crane data available at
 * `/mnt/data` within the container.
 *
 * Users configure this by defining a `crane-data-repository` in their ShinyProxyApp spec
 * and ensuring a matching PreProcessorConfig references a Crane PVC name. The data is
 * mounted read-only or read-write based on the `mount-read-only` property.
 */
class CraneRepositoryForShinyProxyAppPreProcessor : LaikiPreProcessor<ShinyProxyApp>(CT<CraneRepositoryForShinyProxyAppPreProcessor>()) {

    /**
     * Process a ShinyProxyApp resource and add Crane data repository access.
     *
     * This function checks if the resource specifies `crane-data-repository`:
     * - If not present, returns the resource unchanged
     * - If present:
     *    - Validates that exactly one matching pre-processor configuration exists
     *    - Adds Kubernetes pod patches to mount the Crane PVC at `/mnt/data`
     *
     * @param resource The ShinyProxyApp resource to process
     * @param preProcessorConfigs The matching pre-processor configuration objects; must contain exactly one config with the Crane PVC name
     * @return A Result containing the transformed ShinyProxyApp with volume mounts, or an error if validation fails
     */
    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> {
        val craneSpec = resource.spec.getSpec().getObjectOrNull("crane-data-repository") ?: return Result.success(resource)
        if (preProcessorConfigs.size != 1) {
            throw LaikiInternalException("This pre-processor requires exactly one matching PreProcessorConfig, found ${preProcessorConfigs.size} configs, required for ShinyProxyApp with id ${resource.spec.getSpec().getStringOrNull("id")}")
        }
        val preProcessorConfig = preProcessorConfigs.first()
        val claimName = preProcessorConfig.spec.getSpec().getStringOrError("crane-pvc-name")

        val result = resource.spec.getSpec().toMutable()

        val readOnly = craneSpec.getBooleanOrNull("mount-read-only") ?: false

        // TODO once #37249 is released, remove this check
        val containsVolumes = result.getStringOrNull("kubernetes-pod-patches")?.contains("/spec/volumes") == true || result.containsKey("container-volumes")
        val additionalPatches = if (containsVolumes) {
            listOf(
                mapOf(
                    "op" to "add",
                    "path" to "/spec/volumes/-",
                    "value" to mapOf(
                        "name" to "crane",
                        "persistentVolumeClaim" to mapOf(
                            "claimName" to claimName
                        )
                    )
                ),
                mapOf(
                    "op" to "add",
                    "path" to "/spec/containers/0/volumeMounts/-",
                    "value" to mapOf(
                        "mountPath" to "/mnt/data",
                        "name" to "crane",
                        "subPath" to result.getStringOrError("id"),
                        "readOnly" to readOnly.toString()
                    )
                )
            )
        } else {
            listOf(
                mapOf(
                    "op" to "add",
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
            )
        }

        val patch = laiki.createMutableJsonObject(mapOf("patches" to laiki.writeJson(additionalPatches)))
        result.getOrCreateList("kubernetes-authorized-pod-patches").assertType<LaikiMutableJsonObject>("object").add(patch)
        return Result.success(ShinyProxyApp(LaikiSpec(result), resource.metadata))
    }

}
