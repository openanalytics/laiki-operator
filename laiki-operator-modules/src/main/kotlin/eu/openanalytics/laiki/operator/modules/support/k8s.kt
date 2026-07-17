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

/**
 * Utility functions for working with Kubernetes resources and timestamps.
 *
 * This object provides helper functions for common timestamp operations,
 * annotation extraction, and annotation generation for Laiki-managed resources.
 *
 * @see getLaikiLastDeployTimestamp Extract last deployment timestamp from a resource
 * @see getLaikiConfigHash Extract config hash from a resource
 * @see defaultLaikiAnnotations Generate standard Laiki annotations
 * @see now Get current time in UTC
 * @see parseTimestamp Parse Kubernetes timestamp strings
 */
object k8s {

    private val k8sMicroTime = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'.'SSSSSSXXX")

    /**
     * Parse a Kubernetes timestamp string into an OffsetDateTime.
     *
     * @param timestamp The timestamp string in standard Kubernetes format
     * @return The parsed OffsetDateTime
     */
    fun parseTimestamp(timestamp: String): OffsetDateTime {
        return OffsetDateTime.parse(timestamp)
    }

    /**
     * Parse a Kubernetes MicroTime into an OffsetDateTime.
     *
     * @param timestamp The MicroTime to parse
     * @return The parsed OffsetDateTime
     */
    fun parseTimestamp(timestamp: MicroTime): OffsetDateTime {
        return OffsetDateTime.parse(timestamp.time, k8sMicroTime)
    }

    /**
     * Get the current time in UTC, truncated to seconds.
     *
     * @return The current time as an OffsetDateTime in UTC timezone
     */
    fun now(): OffsetDateTime {
        return OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS)
    }

    /**
     * Extract the Laiki deployment timestamp annotation from a Kubernetes resource.
     *
     * @param resource The Kubernetes resource to extract the annotation from
     * @return The deployment timestamp, or null if the annotation is not present
     * @see laiki.openanalytics.eu/last-deployment-timestamp
     */
    fun getLaikiLastDeployTimestamp(resource: HasMetadata): OffsetDateTime? {
        val timestamp = resource.metadata?.annotations?.get("laiki.openanalytics.eu/last-deployment-timestamp") ?: return null
        return parseTimestamp(timestamp)
    }

    /**
     * Extract the Laiki config hash annotation from a Kubernetes resource.
     *
     * @param resource The Kubernetes resource to extract the annotation from
     * @return The config hash string, or null if the annotation is not present
     * @see laiki.openanalytics.eu/config-hash
     */
    fun getLaikiConfigHash(resource: HasMetadata): String? {
        return resource.metadata?.annotations?.get("laiki.openanalytics.eu/config-hash")
    }

    /**
     * Generate standard Laiki annotations for deployment metadata.
     *
     * This function creates the annotations that Laiki applies to deployed resources
     * to track deployment state, including the configuration hash and deployment time.
     *
     * @param deploymentTime The time of the deployment
     * @param hash The configuration hash for this deployment
     * @return A map of annotation key-value pairs
     */
    fun defaultLaikiAnnotations(deploymentTime: OffsetDateTime, hash: String): Map<String, String> {
        return mapOf(
            "laiki.openanalytics.eu/config-hash" to hash,
            "laiki.openanalytics.eu/last-deployment-timestamp" to deploymentTime.toString()
        )
    }

}

/**
 * Convert a Kubernetes resource's creation timestamp to an OffsetDateTime.
 *
 * This extension function parses the Kubernetes creationTimestamp field (in RFC3339 format)
 * and converts it to a Java Time OffsetDateTime for easier manipulation.
 *
 * @return The resource creation time as an OffsetDateTime
 * @see ObjectMeta.creationTimestamp
 */
fun ObjectMeta.creationTimestampAsOffsetDateTime(): OffsetDateTime {
    return Instant.parse(creationTimestamp).atOffset(ZoneOffset.UTC)
}
