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
package eu.openanalytics.laiki.modules.crane

import eu.openanalytics.laiki.api.LaikiDeployer
import eu.openanalytics.laiki.api.success
import eu.openanalytics.laiki.modules.LaikiModules
import eu.openanalytics.laiki.modules.forceServerSideApply
import eu.openanalytics.laiki.modules.support.DeploymentStatusChecker
import eu.openanalytics.laiki.modules.support.k8s
import io.fabric8.kubernetes.api.model.ConfigMap
import io.fabric8.kubernetes.api.model.ConfigMapBuilder
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.delay

class CraneDeployer : LaikiDeployer<CraneTarget>() {

    private val deploymentStatusChecker = DeploymentStatusChecker()
    private val logger = KotlinLogging.logger {}

    override suspend fun deploy(target: CraneTarget): Result<Unit> = runCatching {
        val config = target.createConfig()
        val newHash = config.hash()

        if (checkAlreadyDeployed(newHash, target)) {
            logger.info { "Crane is already deployed and ready" }
            return Result.success()
        }

        val deploymentTime = k8s.now()
        // @formatter:off
        val configMapDefinition: ConfigMap = ConfigMapBuilder()
            .withNewMetadata()
                .withNamespace(target.metadata.namespace)
                .withName(target.metadata.name)
                .withAnnotations<String, String>(k8s.defaultLaikiAnnotations(deploymentTime, newHash))
            .endMetadata()
            .addToData("application.yml", LaikiModules.objectMapper.writeValueAsString(target.createConfig()))
            .build()
        // @formatter:on

        LaikiModules.k8sClient.configMaps().resource(configMapDefinition).forceServerSideApply()

        LaikiModules.k8sClient.apps().deployments().inNamespace(target.metadata.namespace).withName(target.metadata.name).rolling().restart()

        for (i in 0..60) {
            delay(4_000);
            val deployment = LaikiModules.k8sClient.apps().deployments().inNamespace(target.metadata.namespace).withName(target.metadata.name).get() ?: continue
            val status = deploymentStatusChecker.check(deploymentTime, deployment)
            if (status.ready) {
                logger.info { "New instance ready at ${k8s.now()}" }
                return@runCatching
            }
            if (status.failed) {
                logger.info { "New instance failed to start at ${k8s.now()}, message: ${status.failureMessage}" }
                return@runCatching
            }
        }
    }

    private fun checkAlreadyDeployed(newHash: String, target: CraneTarget): Boolean {
        val existingConfigMap = LaikiModules.k8sClient.configMaps().inNamespace(target.metadata.namespace).withName(target.metadata.name).get() ?: return false
        val oldHash = k8s.getLaikiConfigHash(existingConfigMap) ?: return false
        if (oldHash != newHash) {
            return false
        }
        val deploymentTime = k8s.getLaikiLastDeployTimestamp(existingConfigMap) ?: return false
        val deployment = LaikiModules.k8sClient.apps().deployments().inNamespace(target.metadata.namespace).withName(target.metadata.name).get()
        return deploymentStatusChecker.check(deploymentTime, deployment).ready
    }

}
