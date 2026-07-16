/*
 * laiki-operator-internal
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
package eu.openanalytics.laiki.operator.internal.dto

/**
 * Internal DTO representing the metadata section of a Laiki configuration.
 *
 * This class defines which section of the configuration will be processed:
 * - If resourceType is set, the file is parsed as a resource
 * - If targetType is set, the file is parsed as a target
 * - If preProcessorName is set, the file is parsed as a pre-processor configuration
 * Only one of these fields should be set in a single file.
 *
 * @param resourceType The type of resource to create, or null if creating a target or pre-processor config
 * @param targetType The type of target to create, or null if creating a resource or pre-processor config
 * @param preProcessorName The name of the pre-processor to configure, or null if creating a resource or target
 * @param name The name of the target or pre-processor configuration
 * @param namespace The namespace of the target or pre-processor configuration
 * @param targetName The target name specified in the resource metadata
 * @param targetNamespace The target namespace specified in the resource metadata
 */
internal data class LaikiMetadataDto(val resourceType: String?,
                                     val targetType: String?,
                                     val preProcessorName: String?,
                                     val name: String?,
                                     val namespace: String?,
                                     val targetName: String?,
                                     val targetNamespace: String?)
