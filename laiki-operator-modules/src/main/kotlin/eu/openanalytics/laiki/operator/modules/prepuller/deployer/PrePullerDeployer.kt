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

class PrePullerDeployer : LaikiDeployer<PrePullerTarget>() {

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
