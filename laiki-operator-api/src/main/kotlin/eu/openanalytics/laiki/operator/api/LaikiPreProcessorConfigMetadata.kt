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
 * Metadata describing when a pre-processor configuration should be applied.
 *
 * @param preProcessorType The type of pre-processor this configuration is for
 * @param name The name of this configuration
 * @param targetName The target name this configuration applies to, or null to apply to all targets
 * @param targetNamespace The target namespace this configuration applies to, or null to apply to all target namespaces
 * @param src Information about where this configuration originated
 */
data class LaikiPreProcessorConfigMetadata(val preProcessorType: Type<out LaikiPreProcessor<out LaikiResource>>, val name: String, val targetName: String?, val targetNamespace: String?, val src: LaikiSource)
