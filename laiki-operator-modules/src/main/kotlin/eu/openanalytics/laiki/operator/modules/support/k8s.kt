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

import io.fabric8.kubernetes.api.model.HasMetadata
import io.fabric8.kubernetes.api.model.MicroTime
import io.fabric8.kubernetes.api.model.ObjectMeta
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object k8s {

    private val k8sMicroTime = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'.'SSSSSSXXX")

    fun parseTimestamp(timestamp: String): OffsetDateTime {
        return OffsetDateTime.parse(timestamp)
    }

    fun parseTimestamp(timestamp: MicroTime): OffsetDateTime {
        return OffsetDateTime.parse(timestamp.time, k8sMicroTime)
    }

    fun now(): OffsetDateTime {
        return OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS)
    }

    fun getLaikiLastDeployTimestamp(resource: HasMetadata): OffsetDateTime? {
        val timestamp = resource.metadata?.annotations?.get("laiki.openanalytics.eu/last-deployment-timestamp") ?: return null
        return parseTimestamp(timestamp)
    }

    fun getLaikiConfigHash(resource: HasMetadata): String? {
        return resource.metadata?.annotations?.get("laiki.openanalytics.eu/config-hash")
    }

    fun defaultLaikiAnnotations(deploymentTime: OffsetDateTime, hash: String): Map<String, String> {
        return mapOf(
            "laiki.openanalytics.eu/config-hash" to hash,
            "laiki.openanalytics.eu/last-deployment-timestamp" to deploymentTime.toString()
        )
    }

}


fun ObjectMeta.creationTimestampAsOffsetDateTime(): OffsetDateTime {
    return Instant.parse(creationTimestamp).atOffset(ZoneOffset.UTC)
}
