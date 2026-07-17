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
package eu.openanalytics.laiki.operator.modules.crane.deployers

import eu.openanalytics.laiki.operator.api.LaikiDeployer
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget
import eu.openanalytics.laiki.operator.modules.forceServerSideApply
import eu.openanalytics.laiki.operator.modules.support.DeploymentStatusChecker
import eu.openanalytics.laiki.operator.modules.support.k8s
import io.fabric8.kubernetes.api.model.ConfigMap
import io.fabric8.kubernetes.api.model.ConfigMapBuilder
import kotlinx.coroutines.delay

/**
 * Deploys Crane configurations to Kubernetes as ConfigMaps.
 *
 * This deployer creates or updates a Kubernetes ConfigMap containing the
 * Crane application configuration and restarts the Crane deployment to
 * apply the new configuration.
 *
 * @see CraneTarget CraneTarget target type that holds report configurations
 */
class CraneDeployer : LaikiDeployer<CraneTarget>() {

    private val deploymentStatusChecker = DeploymentStatusChecker()

    /**
     * Deploy or update the Crane ConfigMap.
     *
     * This function:
     * 1. Checks if the configuration has already been deployed and is ready
     * 2. Creates a ConfigMap with the Crane configuration
     * 3. Restarts the Crane deployment to apply the new configuration
     * 4. Waits for the deployment to complete (up to 4 minutes)
     *
     * @param target The Crane target with configurations to deploy
     * @return A Result indicating success or failure
     */
    override suspend fun deploy(target: CraneTarget): Result<Unit> = runCatching {
        val config = target.createConfig()
        val newHash = config.hash()

        if (checkAlreadyDeployed(newHash, target)) {
            laiki.output.info(target, "already deployed and ready")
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

        laiki.output.info(target, "starting new deployment at $deploymentTime")

        LaikiModules.k8sClient.configMaps().resource(configMapDefinition).forceServerSideApply()
        LaikiModules.k8sClient.apps().deployments().inNamespace(target.metadata.namespace).withName(target.metadata.name).rolling().restart()

        for (i in 0..60) {
            delay(4_000);
            val deployment = LaikiModules.k8sClient.apps().deployments().inNamespace(target.metadata.namespace).withName(target.metadata.name).get() ?: continue
            val status = deploymentStatusChecker.check(deploymentTime, deployment)
            if (status.ready) {
                laiki.output.info(target, "new instance ready at ${k8s.now()}")
                return@runCatching
            }
            if (status.failed) {
                laiki.output.info(target, "new instance failed to start at ${k8s.now()}, message: ${status.failureMessage}")
                return@runCatching
            }
        }
    }

    /**
     * Check if the Crane configuration is already deployed with the same hash.
     *
     * This function retrieves the existing ConfigMap and compares its configuration
     * hash. If the hashes match, it also checks if the deployment is ready.
     *
     * @param newHash The new configuration hash
     * @param target The Crane target
     * @return true if already deployed and ready, false otherwise
     */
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
