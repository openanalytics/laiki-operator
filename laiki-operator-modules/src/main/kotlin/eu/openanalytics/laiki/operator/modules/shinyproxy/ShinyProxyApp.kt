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
package eu.openanalytics.laiki.operator.modules.shinyproxy

import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiResourceMetadata
import eu.openanalytics.laiki.operator.api.LaikiSpec

/**
 * Represents a Shiny application specification as a Laiki resource.
 *
 * A ShinyProxyApp describes a Shiny application to be deployed, including its
 * ID and other configuration properties. This resource is processed by the
 * ShinyProxyAppWorkflow to create configurations in ShinyProxy targets.
 *
 * @property spec The ShinyProxy application specification containing the ID and configuration
 * @property metadata The resource metadata including source location and identifiers
 * @see ShinyProxyAppWorkflow The workflow that processes ShinyProxyApp resources
 * @see ShinyProxyTarget The target type that holds ShinyProxy configurations
 */
class ShinyProxyApp(spec: LaikiSpec, metadata: LaikiResourceMetadata) : LaikiResource(metadata, spec) {

    /**
     * The unique identifier for this ShinyProxy application.
     *
     * This ID is used to identify the application in the ShinyProxy configuration
     * and must be unique within each ShinyProxy target.
     */
    private val id: String

    init {
        val s = spec.getSpec()
        id = s.getStringOrError("id")
    }

}
