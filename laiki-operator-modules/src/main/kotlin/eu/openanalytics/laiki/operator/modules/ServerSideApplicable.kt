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
package eu.openanalytics.laiki.operator.modules

import io.fabric8.kubernetes.client.dsl.ServerSideApplicable

/**
 * Applies Kubernetes resources using server-side apply with conflict resolution.
 *
 * This extension function configures the kubernetes-client to use server-side apply
 * with the field manager "laiki.openanalytics.eu" and force-conflicts mode, ensuring
 * that resource ownership is properly tracked and conflicts are resolved in favor
 * of the current configuration.
 *
 * @param T The type of Kubernetes resource being applied
 * @return The applied Kubernetes resource
 * @see ServerSideApplicable.serverSideApply
 */
fun <T> ServerSideApplicable<T>.forceServerSideApply(): T {
    return this.fieldManager("laiki.openanalytics.eu").forceConflicts().serverSideApply()
}
