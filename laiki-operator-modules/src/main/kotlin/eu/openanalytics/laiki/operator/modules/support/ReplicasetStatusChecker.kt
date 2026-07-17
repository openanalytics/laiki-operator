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
import io.fabric8.kubernetes.api.model.apps.ReplicaSet

/**
 * Checks the health status of a Kubernetes ReplicaSet.
 *
 * This class inspects the pods managed by a ReplicaSet to determine if any
 * containers have failed. It examines container status information, particularly
 * looking at restart counts and last state termination messages to detect failures.
 *
 * @see ReplicaSet Kubernetes ReplicaSet resource
 */
class ReplicasetStatusChecker {

    /**
     * The status result from checking a ReplicaSet.
     *
     * @property failed Whether any container in the ReplicaSet has failed
     * @property failureMessage The error message from the failed container, if available
     */
    data class Status(val failed: Boolean, val failureMessage: String? = null)

    /**
     * Check the health status of a ReplicaSet.
     *
     * This function lists all pods managed by the ReplicaSet and examines their
     * container status. A container is considered failed if:
     * - It has not become ready
     * - It has restarted at least once
     *
     * @param replicaset The ReplicaSet to check
     * @return A Status indicating whether a failure was detected and the failure message if applicable
     */
    fun check(replicaset: ReplicaSet): Status {
        val pods = LaikiModules.k8sClient.pods()
            .inNamespace(replicaset.metadata.namespace)
            .withLabelSelector(replicaset.spec.selector)
            .list()
            .items ?: return Status(false)

        for (pod in pods) {
            if (pod.status.containerStatuses.isEmpty()) {
                // no container status yet
                continue
            }
            for (container in pod.status.containerStatuses) {
                if (!container.ready && container.restartCount >= 1) {
                    // container has failed
                    val msg = container.lastState?.terminated?.message ?: "Unknown error"
                    return Status(true, msg)
                }
            }
        }
        return Status(false)
    }

}
