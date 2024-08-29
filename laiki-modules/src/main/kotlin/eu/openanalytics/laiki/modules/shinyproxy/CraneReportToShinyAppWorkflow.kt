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
package eu.openanalytics.laiki.modules.shinyproxy

import eu.openanalytics.laiki.api.LaikiTargets
import eu.openanalytics.laiki.api.LaikiValidationException
import eu.openanalytics.laiki.api.LaikiWorkflow
import eu.openanalytics.laiki.modules.crane.CraneReport

class CraneReportToShinyAppWorkflow() : LaikiWorkflow<CraneReport, ShinyProxyTarget>("CraneReportToShinyAppWorkflow") {

    override fun process(resource: CraneReport, targets: LaikiTargets<ShinyProxyTarget>) = runCatching {
        val result = resource.spec.getSpec().toMutable()

        val target = targets.getMatchingTarget(resource)

        val id = "report-${resource.repository}-${resource.name}"
        if (target.hasApp(id)) {
            throw LaikiValidationException("A report with name '${resource.name}' already exists in repository '${resource.repository}'")
        }

        result.add("id", id)

        if (result.containsKey("external-url")) {
            throw LaikiValidationException("Cannot use 'external-url' property for a CraneReport")
        }

        result.add("external-url", "/reports/${resource.repository}/${resource.name}")

        target.addShinyProxyApp(result, resource)
    }

}
