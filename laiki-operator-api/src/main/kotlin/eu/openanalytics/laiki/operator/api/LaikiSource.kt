/*
 * laiki-operator-api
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
package eu.openanalytics.laiki.operator.api

/**
 * Describes the source location and context of a resource or target.
 *
 * Provides information about where a resource or target originated from, including the file path,
 * resource type, and workflow that processed it. This is used for logging and error reporting.
 *
 * @param file The file path where this resource originated, or null if not from a file
 * @param resourceType The type of resource, or null if not known
 * @param workflow The name of the workflow that processed this resource, or null if not processed
 */
data class LaikiSource(val file: String? = null, val resourceType: Type<out LaikiResource>? = null, val workflow: Type<out LaikiWorkflow<out LaikiResource, out LaikiTarget>>? = null) {

    /**
     * Returns a human-readable location string for this source.
     *
     * If a file is available, returns a file URL (e.g., "file:///path/to/file.yaml").
     * Otherwise, returns "unknown location".
     *
     * @return A string describing the source location
     */
    fun location(): String {
        if (file != null) {
            return "file://${file}"
        }
        return "unknown location"
    }

    /**
     * Returns a string representation of this source for debugging and logging.
     *
     * Includes the location, resource type (if available), and workflow name (if available).
     *
     * @return A string describing this source in a human-readable format
     */
    override fun toString(): String {
        var res = "location: '${location()}'"
        if (resourceType != null) {
            res += ", type: '$resourceType'"
        }
        if (workflow != null) {
            res += ", using workflow: '$workflow'"
        }
        return res
    }

}
