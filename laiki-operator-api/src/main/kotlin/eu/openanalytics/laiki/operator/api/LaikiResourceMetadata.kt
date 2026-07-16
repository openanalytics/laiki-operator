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
 * Metadata describing a resource's identity and source.
 *
 * @param type The type of this resource
 * @param resourceType The string representation of the resource type
 * @param targetName The name of the target this resource maps to
 * @param targetNamespace The namespace of the target this resource maps to
 * @param src Information about where this resource originated
 */
data class LaikiResourceMetadata(val type: Type<out LaikiResource>, val resourceType: String, val targetName: String, val targetNamespace: String, val src: LaikiSource)
