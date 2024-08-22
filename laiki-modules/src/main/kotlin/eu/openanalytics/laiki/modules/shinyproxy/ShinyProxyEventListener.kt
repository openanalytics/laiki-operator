package eu.openanalytics.laiki.modules.shinyproxy

import eu.openanalytics.laiki.modules.LaikiModules
import io.fabric8.kubernetes.api.model.Event
import io.fabric8.kubernetes.api.model.ObjectReferenceBuilder
import io.fabric8.kubernetes.client.informers.ResourceEventHandler
import io.fabric8.kubernetes.client.informers.SharedIndexInformer
import kotlinx.coroutines.CompletableDeferred
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class ShinyProxyEventListener(target: ShinyProxyTarget,  private val hash: String, private val lastDeployment: ShinyProxyDeployer.NewDeployment) : AutoCloseable {

    data class DeploymentStatus(val time: OffsetDateTime, val ready: Boolean, val failureMessage: String? = null)

    private val k8sMicroTime = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'.'SSSSSSXXX")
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

    suspend fun awaitInstanceCreation(): OffsetDateTime {
        return instanceCreation.await()
    }

    suspend fun awaitDeployCompleted(): DeploymentStatus {
        return deploymentFuture.await()
    }

    override fun close() {
        informer.close()
    }

    private inner class EventHandler : ResourceEventHandler<Event> {
        override fun onAdd(event: Event) {
            val eventTime = LocalDateTime.parse(event.eventTime.time, k8sMicroTime).atOffset(ZoneOffset.UTC)
            if (event.metadata.labels.get("openanalytics.eu/sp-instance") ==  hash &&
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
