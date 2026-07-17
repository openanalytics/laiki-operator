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
package eu.openanalytics.laiki.operator.modules.crane

import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiResourceMetadata
import eu.openanalytics.laiki.operator.api.LaikiSpec

/**
 * Represents a Crane report specification as a Laiki resource.
 *
 * A CraneReport describes a report to be generated and served by Crane,
 * including the report name and the repository it belongs to. This resource
 * is processed by the CraneReportWorkflow to create the corresponding
 * configuration entries in the Crane deployment.
 *
 * @property spec The Crane report specification containing the name and repository
 * @property metadata The resource metadata including source location and identifiers
 * @see CraneReportWorkflow The workflow that processes CraneReport resources
 * @see CraneTarget The target type that holds Crane configurations
 */
class CraneReport(spec: LaikiSpec, metadata: LaikiResourceMetadata) : LaikiResource(metadata, spec) {

    /**
     * The name of the Crane report.
     *
     * This is the unique identifier for the report within its repository.
     */
    val name: String
    /**
     * The name of the Crane repository that contains this report.
     */
    val repository: String

    init {
        val s = spec.getSpec()
        name = s.getStringOrError("name")
        repository = s.getStringOrError("repository")
    }

}
