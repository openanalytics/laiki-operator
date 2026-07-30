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
package eu.openanalytics.laiki.operator.modules.aws

import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiResourceMetadata
import eu.openanalytics.laiki.operator.api.LaikiSpec


/**
 * Represents an AWS ECR repository resource.
 *
 * This resource type defines an ECR repository configuration that can be
 * processed by the AWS ECR workflow.
 *
 * @param spec The ECR repository specification containing the repository name
 * @param metadata Metadata describing the resource's source and identifiers
 */
class AwsEcrRepository(spec: LaikiSpec, metadata: LaikiResourceMetadata) : LaikiResource(metadata, spec) {

    /**
     * The name of the ECR repository.
     */
    val name: String

    init {
        val s = spec.getSpec()
        name = s.getStringOrError("name")
    }

}
