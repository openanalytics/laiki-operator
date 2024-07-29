/*
 * laiki-modules
 *
 * Copyright (C) 2024 Open Analytics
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
package eu.openanalytics.laiki.modules.crane

import eu.openanalytics.laiki.api.LaikiResource
import eu.openanalytics.laiki.api.LaikiResourceMetadata
import eu.openanalytics.laiki.api.LaikiSpec
import eu.openanalytics.laiki.api.LaikiValidationException

class CraneReport(spec: LaikiSpec, metadata: LaikiResourceMetadata) : LaikiResource(metadata, spec) {

    val name: String
    val repository: String

    init {
        val s = spec.getSpec() ?: throw LaikiValidationException("Missing spec")
        name = s.getStringOrError("name")
        repository = s.getStringOrError("repository")
    }

}
