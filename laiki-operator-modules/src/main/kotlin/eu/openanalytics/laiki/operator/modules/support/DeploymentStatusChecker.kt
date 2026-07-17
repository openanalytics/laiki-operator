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
package eu.openanalytics.laiki.operator.modules.support

import eu.openanalytics.laiki.operator.modules.LaikiModules
import io.fabric8.kubernetes.api.model.apps.Deployment
import io.fabric8.kubernetes.api.model.apps.ReplicaSet
import java.time.OffsetDateTime

/**
 * Checks the rollout status of a Kubernetes Deployment.
 *
 * This class determines if a Deployment is ready, still deploying, or has failed
 * by examining the Deployment status and checking related ReplicaSets for pod failures.
 *
 * @see Deployment Kubernetes Deployment resource
 * @see ReplicaSet Kubernetes ReplicaSet resource
 */
class DeploymentStatusChecker {

    /**
     * The status result from checking a Deployment.
     *
     * @property ready Whether the Deployment has all required replicas available and ready
     * @property failed Whether the Deployment has encountered a failure
     * @property failureMessage The error message from the failure, if available
     */
    data class Status(val ready: Boolean, val failed: Boolean, val failureMessage: String? = null)

    private val replicasetStatusChecker = ReplicasetStatusChecker()

    /**
     * Check the deployment status of a Kubernetes Deployment.
     *
     * This function determines if a Deployment is ready, still deploying, or failed by:
     * 1. Checking if there are unavailable replicas in the status
     * 2. Examining the most recent ReplicaSet for container failures
     * 3. Comparing desired vs available replica counts
     *
     * @param deploymentTime The time when this deployment started (used to identify relevant ReplicaSets)
     * @param deployment The Deployment to check
     * @return A Status indicating whether the Deployment is ready, failed, or still deploying
     */
    fun check(deploymentTime: OffsetDateTime, deployment: Deployment): Status {
        if (deployment.status == null || deployment.spec?.replicas == null) {
            return Status(false, false)
        }
        if (deployment.status.unavailableReplicas != null) {
            val replicaset = getReplicaSet(deployment, deploymentTime) ?: return Status(false, false)
            val status = replicasetStatusChecker.check(replicaset)
            if (status.failed) {
                return Status(false, true, status.failureMessage)
            }
            return Status(false, false)
        }
        if (deployment.spec.replicas == deployment.status.replicas && deployment.status.replicas == deployment.status.availableReplicas) {
            return Status(true, false)
        }
        return Status(false, false)
    }


    private fun getReplicaSet(deployment: Deployment, deploymentTime: OffsetDateTime): ReplicaSet? {
        return LaikiModules.k8sClient.apps().replicaSets()
            .inNamespace(deployment.metadata.namespace)
            .withLabelSelector(deployment.spec.selector)
            .list()
            ?.items
            ?.filter { it.metadata.creationTimestampAsOffsetDateTime() >= deploymentTime }
            ?.maxByOrNull { it.metadata.creationTimestampAsOffsetDateTime() }
    }

}
