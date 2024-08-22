package eu.openanalytics.laiki.modules

import io.fabric8.kubernetes.client.dsl.ServerSideApplicable

fun <T> ServerSideApplicable<T>.forceServerSideApply(): T {
    return this.fieldManager("laiki.openanalytics.eu").forceConflicts().serverSideApply()
}
