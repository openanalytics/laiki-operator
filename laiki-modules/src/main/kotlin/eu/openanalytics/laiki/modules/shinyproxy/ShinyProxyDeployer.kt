/*
 * laiki-modules
 *
 * Copyright (C) 2024 Open Analytics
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
package eu.openanalytics.laiki.modules.shinyproxy

import com.fasterxml.jackson.module.kotlin.convertValue
import eu.openanalytics.laiki.api.LaikiDeployer
import eu.openanalytics.laiki.api.LaikiInternalException
import eu.openanalytics.laiki.api.LaikiJsonObject
import eu.openanalytics.laiki.modules.LaikiModules
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceBuilder
import io.github.oshai.kotlinlogging.KotlinLogging
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset


class ShinyProxyDeployer : LaikiDeployer<ShinyProxyTarget>() {

    private val logger = KotlinLogging.logger {}

    override suspend fun deploy(target: ShinyProxyTarget): Result<Unit> = runCatching {
        val spec = target.createConfig()
        val hash = spec.hash()

        val lastDeployment = checkAlreadyDeployed(hash, spec, target)
        if (lastDeployment.deployed && lastDeployment.ready) {
            logger.info { "ShinyProxy is already deployed and ready" }
            return Result.success(Unit)
        }

        val eventListener = ShinyProxyEventListener(target, hash, lastDeployment)
        try {
            if (!lastDeployment.deployed) {
                // @formatter:off
                val shinyProxy = GenericKubernetesResourceBuilder()
                    .withNewMetadata()
                        .withNamespace(target.metadata.namespace)
                        .withName(target.metadata.name)
                        .withAnnotations<String, String>(mapOf(
                            "laiki-poc.openanalytics.eu/crane-configmap-hash" to hash,
                            "laiki-poc.openanalytics.eu/last-deployment-timestamp" to lastDeployment.timestamp.toString()
                        ))
                    .endMetadata()
                    .withKind("ShinyProxy")
                    .withApiVersion("openanalytics.eu/v1")
                    .addToAdditionalProperties("spec", spec)
                    .build()
                // @formatter:on
                logger.info { "Deploying ShinyProxy" }
                LaikiModules.k8sClient.genericKubernetesResources("openanalytics.eu/v1", "ShinyProxy").resource(shinyProxy).serverSideApply()
            } else {
                logger.info { "Resuming existing deployment" }
            }

            val creationTimeStamp = eventListener.awaitInstanceCreation()
            logger.info { "New instance is being started at $creationTimeStamp" }

            val deploymentStatus = eventListener.awaitDeployCompleted()
            if (deploymentStatus.ready) {
                logger.info { "New instance ready at ${deploymentStatus.time}" }
            } else {
                logger.info { "New instance failed to start at  ${deploymentStatus.time}, message: ${deploymentStatus.failureMessage}" }
            }
        } finally {
            eventListener.close()
        }
    }

    data class Status(val instances: List<Instance>)
    data class Instance(val hashOfSpec: String, val isLatestInstance: Boolean, val revision: Int)

    data class NewDeployment(
        val deployed: Boolean,
        val ready: Boolean,
        val revision: Int,
        val timestamp: OffsetDateTime
    )  {
        constructor() : this(false, false, 0, OffsetDateTime.now())
    }

    private fun checkAlreadyDeployed(hash: String, spec: LaikiJsonObject, target: ShinyProxyTarget): NewDeployment {
        val existingShinyProxy = LaikiModules.k8sClient
            .genericKubernetesResources("openanalytics.eu/v1", "ShinyProxy")
            .inNamespace(target.metadata.namespace)
            .withName(target.metadata.name).get() ?: return NewDeployment()
        val labels = existingShinyProxy.metadata.annotations ?: return NewDeployment()
        val oldHash = labels["laiki-poc.openanalytics.eu/crane-configmap-hash"] ?: return NewDeployment()
        val timestamp = Instant.parse(labels["laiki-poc.openanalytics.eu/last-deployment-timestamp"] ?: return NewDeployment())
        val status = existingShinyProxy.additionalProperties?.get("status") ?: return NewDeployment()
        val instances = try {
            LaikiModules.objectMapper.convertValue<Status>(status).instances
        } catch (t: Throwable) {
            throw LaikiInternalException("Error while parsing ShinyProxy status", t)
        }

        val deployed = oldHash == hash
        val latestRevision = instances.filter { it.hashOfSpec == hash }.maxByOrNull { it.revision }
        return if (latestRevision == null) {
            NewDeployment(deployed, false, 0, OffsetDateTime.now())
        } else {
            NewDeployment(deployed, latestRevision.isLatestInstance, latestRevision.revision, timestamp.atOffset(ZoneOffset.UTC))
        }
    }

}
