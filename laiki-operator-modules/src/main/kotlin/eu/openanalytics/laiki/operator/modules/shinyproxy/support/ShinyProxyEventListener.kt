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
package eu.openanalytics.laiki.operator.modules.shinyproxy.support

import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.shinyproxy.deployers.ShinyProxyDeployer
import eu.openanalytics.laiki.operator.modules.shinyproxy.targets.ShinyProxyTarget
import eu.openanalytics.laiki.operator.modules.support.k8s
import io.fabric8.kubernetes.api.model.Event
import io.fabric8.kubernetes.api.model.ObjectReferenceBuilder
import io.fabric8.kubernetes.client.informers.ResourceEventHandler
import io.fabric8.kubernetes.client.informers.SharedIndexInformer
import kotlinx.coroutines.CompletableDeferred
import java.time.OffsetDateTime

/**
 * Listens for ShinyProxy events and tracks deployment progress.
 *
 * This class sets up a Kubernetes event listener to track the deployment status
 * of a ShinyProxy custom resource. It watches for events like instance creation
 * and readiness to determine when the deployment is complete.
 *
 * @param target The ShinyProxy target being deployed
 * @param hash The configuration hash for this deployment (used to filter events)
 * @param lastDeployment Information about any previous deployment (revision, timestamp)
 */
class ShinyProxyEventListener(target: ShinyProxyTarget, private val hash: String, lastDeployment: ShinyProxyDeployer.NewDeployment) : AutoCloseable {

    /**
     * The status of a deployment.
     *
     * @property time The time when the deployment status was determined
     * @property ready Whether the deployment is ready
     * @property failureMessage The error message if the deployment failed
     */
    data class DeploymentStatus(val time: OffsetDateTime, val ready: Boolean, val failureMessage: String? = null)

    private val deploymentTime: OffsetDateTime = lastDeployment.timestamp
    private val newRevision: Int = lastDeployment.revision
    private val instanceCreation = CompletableDeferred<OffsetDateTime>()
    private val deploymentFuture = CompletableDeferred<DeploymentStatus>()

    private val informer: SharedIndexInformer<Event>

    init {
        informer = LaikiModules.k8sClient.v1().events().inNamespace(target.metadata.namespace)
            .withInvolvedObject(
                ObjectReferenceBuilder()
                    .withKind("ShinyProxy")
                    .withApiVersion("openanalytics.eu/v1")
                    .withName(target.metadata.name).build()
            )
            .inform(EventHandler())
    }

    /**
     * Wait for the ShinyProxy instance creation event.
     *
     * @return The time when the instance was created
     */
    suspend fun awaitInstanceCreation(): OffsetDateTime {
        return instanceCreation.await()
    }

    /**
     * Wait for the deployment to complete (either successfully or with failure).
     *
     * @return The deployment status including readiness and any failure message
     */
    suspend fun awaitDeployCompleted(): DeploymentStatus {
        return deploymentFuture.await()
    }

    override fun close() {
        informer.close()
    }

    private inner class EventHandler : ResourceEventHandler<Event> {
        override fun onAdd(event: Event) {
            val eventTime = k8s.parseTimestamp(event.eventTime)
            if (event.metadata.labels.get("openanalytics.eu/sp-instance") == hash &&
                event.metadata.labels.get("openanalytics.eu/sp-instance-revision")?.toInt() == newRevision) {
                if (eventTime <= deploymentTime) {
                    // this is a new deployment of this config -> events must be newer than startTime
                    return
                }
                when (event.action) {
                    "StartingNewInstance" -> instanceCreation.complete(eventTime)
                    "InstanceReady" -> deploymentFuture.complete(DeploymentStatus(eventTime, true))
                    "StartingNewInstanceFailed" -> deploymentFuture.complete(DeploymentStatus(eventTime, false, event.message))
                }
            }
        }

        override fun onUpdate(oldObj: Event, newObj: Event) {
        }

        override fun onDelete(obj: Event, deletedFinalStateUnknown: Boolean) {
        }
    }

}
