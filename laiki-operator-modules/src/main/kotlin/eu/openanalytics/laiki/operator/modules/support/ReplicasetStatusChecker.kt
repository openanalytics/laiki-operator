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

class ReplicasetStatusChecker {

    data class Status(val failed: Boolean, val failureMessage: String? = null)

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
