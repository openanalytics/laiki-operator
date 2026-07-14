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
package eu.openanalytics.laiki.operator.modules.shinyproxy.deployers

import eu.openanalytics.laiki.operator.api.LaikiDeployer
import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.shinyproxy.support.ShinyProxyEventListener
import eu.openanalytics.laiki.operator.modules.shinyproxy.targets.ShinyProxyTarget
import eu.openanalytics.laiki.operator.modules.support.k8s
import io.fabric8.kubernetes.api.model.GenericKubernetesResource
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceBuilder
import tools.jackson.module.kotlin.convertValue
import java.time.OffsetDateTime

class ShinyProxyDeployer : LaikiDeployer<ShinyProxyTarget>() {

    override suspend fun deploy(target: ShinyProxyTarget): Result<Unit> = runCatching {
        val spec = target.createConfig()
        val hash = spec.hash()

        val lastDeployment = checkAlreadyDeployed(hash, spec, target)
        if (lastDeployment.deployed && lastDeployment.ready) {
            laiki.output.info(target, "already deployed and ready")
            return Result.success(Unit)
        }

        val eventListener = ShinyProxyEventListener(target, hash, lastDeployment)
        try {
            // @formatter:off
            val shinyProxy = GenericKubernetesResourceBuilder()
                .withNewMetadata()
                    .withNamespace(target.metadata.namespace)
                    .withName(target.metadata.name)
                    .withAnnotations<String, String>(k8s.defaultLaikiAnnotations(lastDeployment.timestamp, hash))
                .endMetadata()
                .withKind("ShinyProxy")
                .withApiVersion("openanalytics.eu/v1")
                .addToAdditionalProperties("spec", spec)
                .build()
            // @formatter:on
            createOrUpdate(shinyProxy)

            val creationTimeStamp = eventListener.awaitInstanceCreation()
            laiki.output.info(target, "starting new instance at $creationTimeStamp")

            val deploymentStatus = eventListener.awaitDeployCompleted()
            if (deploymentStatus.ready) {
                laiki.output.info(target, "new instance ready at ${deploymentStatus.time}")
            } else {
                laiki.output.info(target, "new instance failed to start at  ${deploymentStatus.time}, message: ${deploymentStatus.failureMessage}")
            }
        } finally {
            eventListener.close()
        }
    }

    private fun createOrUpdate(shinyProxy: GenericKubernetesResource) {
        val shinyProxyClient = LaikiModules.k8sClient.genericKubernetesResources("openanalytics.eu/v1", "ShinyProxy")
        val resource = shinyProxyClient.resource(shinyProxy).get()
        if (resource == null) {
            shinyProxyClient.resource(shinyProxy).create()
        } else {
            shinyProxyClient.resource(shinyProxy).update()
        }
    }

    data class Status(val instances: List<Instance>)
    data class Instance(val hashOfSpec: String, val isLatestInstance: Boolean, val revision: Int)

    data class NewDeployment(
        val deployed: Boolean,
        val ready: Boolean,
        val revision: Int,
        val timestamp: OffsetDateTime
    ) {
        constructor() : this(false, false, 0, k8s.now())
    }

    private fun checkAlreadyDeployed(hash: String, spec: LaikiJsonObject, target: ShinyProxyTarget): NewDeployment {
        val existingShinyProxy = LaikiModules.k8sClient
            .genericKubernetesResources("openanalytics.eu/v1", "ShinyProxy")
            .inNamespace(target.metadata.namespace)
            .withName(target.metadata.name).get() ?: return NewDeployment()
        val oldHash = k8s.getLaikiConfigHash(existingShinyProxy) ?: return NewDeployment()
        val timestamp = k8s.getLaikiLastDeployTimestamp(existingShinyProxy) ?: return NewDeployment()
        val status = existingShinyProxy.additionalProperties?.get("status") ?: return NewDeployment()
        val instances = try {
            LaikiModules.objectMapper.convertValue<Status>(status).instances
        } catch (t: Throwable) {
            throw LaikiInternalException("Error while parsing ShinyProxy status", t)
        }

        val deployed = oldHash == hash
        val latestRevision = instances.filter { it.hashOfSpec == hash }.maxByOrNull { it.revision }
        return if (latestRevision == null) {
            NewDeployment(deployed, false, 0, k8s.now())
        } else {
            NewDeployment(deployed, latestRevision.isLatestInstance, latestRevision.revision, timestamp)
        }
    }

}
