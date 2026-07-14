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
package eu.openanalytics.laiki.operator.modules.shinyproxy.workflows

import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiTargetsProvider
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.modules.crane.CraneReport
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.targets.ShinyProxyTarget

class CraneReportToShinyAppWorkflow(private val craneTargetsProvider: LaikiTargetsProvider<CraneTarget>) : LaikiWorkflow<CraneReport, ShinyProxyTarget>("CraneReportToShinyAppWorkflow") {

    override fun process(resource: CraneReport, targets: LaikiTargets<ShinyProxyTarget>) = runCatching {
        val result = resource.spec.getSpec().toMutable()

        val shinyProxyTarget = targets.getMatchingTarget(resource, false)
        val craneTarget = craneTargetsProvider.getTargets()?.getMatchingTarget(resource) ?: throw LaikiValidationException(
            "No Crane target found"
        )

        val id = "report-${resource.repository}-${resource.name}"
        if (shinyProxyTarget.hasApp(id)) {
            throw LaikiValidationException("A report with name '${resource.name}' already exists in repository '${resource.repository}'")
        }

        result.add("id", id)

        if (result.containsKey("external-url")) {
            throw LaikiValidationException("Cannot use 'external-url' property for a CraneReport")
        }

        val url = craneTarget.getUrlToReport(resource)
        result.add("external-url", url)

        shinyProxyTarget.addShinyProxyApp(result, resource.metadata.src.copy(workflow = name))
    }

}
