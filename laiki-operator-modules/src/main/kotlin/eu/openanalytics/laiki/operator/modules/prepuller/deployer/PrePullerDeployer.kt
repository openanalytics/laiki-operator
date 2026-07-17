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
package eu.openanalytics.laiki.operator.modules.prepuller.deployer

import eu.openanalytics.laiki.operator.api.LaikiDeployer
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.forceServerSideApply
import eu.openanalytics.laiki.operator.modules.prepuller.targets.PrePullerTarget
import io.fabric8.kubernetes.api.model.ContainerBuilder
import io.fabric8.kubernetes.api.model.IntOrString
import io.fabric8.kubernetes.api.model.Quantity
import io.fabric8.kubernetes.api.model.apps.DaemonSetBuilder

/**
 * Deploys container image pre-pulling DaemonSets to Kubernetes.
 *
 * This deployer creates Kubernetes DaemonSets that pull container images to all
 * nodes in the cluster before the applications using those images are deployed.
 * This reduces deployment time by pulling images in advance and avoids network
 * bottlenecks during deployment.
 *
 * The PrePuller creates a DaemonSet with init containers that pull each image,
 * followed by a pause container that keeps the pod running until the next deployment.
 *
 * @see PrePullerTarget PrePullerTarget target type that holds images to pre-pull
 */
class PrePullerDeployer : LaikiDeployer<PrePullerTarget>() {

    /**
     * Deploy or update the PrePuller DaemonSet for the target.
     *
     * This function:
     * 1. Checks if there are any images to pre-pull; if not, deletes the DaemonSet
     * 2. Creates a DaemonSet with init containers for each image to pre-pull
     * 3. Includes a pause container as the main container
     * 4. Uses server-side apply to manage the resource
     *
     * The DaemonSet uses an update strategy of "100%" max unavailable to ensure
     * all nodes are updated without downtime.
     *
     * @param target The PrePuller target containing the images to pre-pull
     * @return A Result indicating success or failure
     */
    override suspend fun deploy(target: PrePullerTarget): Result<Unit> = runCatching {
        if (target.getImages().isEmpty()) {
            LaikiModules.k8sClient.apps().daemonSets().inNamespace(target.metadata.namespace).withName(target.metadata.name).delete()
            return Result.success()
        }

        // @formatter:off
        val initContainers = target.getImages().withIndex().map {  (idx, image) ->
            ContainerBuilder()
                .withName("pre-puller-$idx")
                .withImage(image)
                .withImagePullPolicy("Always")
                .withCommand("/bin/sh", "-c", "echo 'Pulling complete'")
                .withNewResources()
                .withRequests<String, Quantity>(mapOf(
                    "memory" to Quantity("10Mi"),
                    "cpu" to Quantity("0.01"))
                )
                .withLimits<String, Quantity>(mapOf(
                    "memory" to Quantity("10Mi"),
                    "cpu" to Quantity("0.01"))
                )
                .endResources()
                .withNewSecurityContext()
                .withAllowPrivilegeEscalation(false)
                .endSecurityContext()
            .build()
        }

        val daemonset = DaemonSetBuilder()
            .withNewMetadata()
                .withNamespace(target.metadata.namespace)
                .withName(target.metadata.name)
            .endMetadata()
            .withNewSpec()
                .withNewSelector()
                    .withMatchLabels<String, String>(mapOf("app" to "pre-puller"))
                .endSelector()
                .withNewUpdateStrategy()
                    .withNewRollingUpdate().withMaxUnavailable(IntOrString("100%"))
                    .endRollingUpdate()
                .endUpdateStrategy()
                .withNewTemplate()
                    .withNewMetadata()
                        .withLabels<String, String>(mapOf("app" to "pre-puller"))
                    .endMetadata()
                    .withNewSpec()
                        .withNewSecurityContext()
                            .withRunAsNonRoot(true)
                            .withRunAsUser(100)
                        .endSecurityContext()
                        .withTerminationGracePeriodSeconds(0)
                        .withInitContainers(initContainers)
                        .withContainers(ContainerBuilder()
                            .withName("pause")
                            .withImage("registry.k8s.io/pause:latest")
                            .withNewResources()
                                .withRequests<String, Quantity>(mapOf(
                                    "memory" to Quantity("10Mi"),
                                    "cpu" to Quantity("0.01"))
                                )
                                .withLimits<String, Quantity>(mapOf(
                                    "memory" to Quantity("10Mi"),
                                    "cpu" to Quantity("0.01"))
                                )
                            .endResources()
                            .withNewSecurityContext()
                                .withAllowPrivilegeEscalation(false)
                            .endSecurityContext()
                            .build())
                    .endSpec()
                .endTemplate()
            .endSpec()
            .build()
        // @formatter:on

        LaikiModules.k8sClient.apps().daemonSets().resource(daemonset).forceServerSideApply()
    }

}
