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

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiRuntimeContainer
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.modules.crane.CraneReport
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.targets.ShinyProxyTarget

/**
 * Workflow that converts CraneReport resources into ShinyProxy applications.
 *
 * This workflow enables Crane reports to be served through ShinyProxy by creating
 * ShinyProxyApp configurations that point to the Crane report URLs. The workflow
 * validates that the Crane target is available and that the report doesn't already
 * exist in the target repository.
 *
 * @property laikiRuntimeContainer RuntimeContainer to find Crane targets
 * @see CraneReport CraneReport resource type
 * @see ShinyProxyTarget ShinyProxyTarget target type (output)
 */
class CraneReportToShinyAppWorkflow(private val laikiRuntimeContainer: LaikiRuntimeContainer) : LaikiWorkflow<CraneReport, ShinyProxyTarget>(CT<CraneReportToShinyAppWorkflow>()) {

    /**
     * Convert a CraneReport resource to a ShinyProxy application configuration.
     *
     * This function:
     * 1. Verifies that the Crane target is available
     * 2. Validates that the report doesn't already exist in the target repository
     * 3. Generates a unique ID for the report
     * 4. Constructs the URL path to the report from the Crane target
     * 5. Adds the report as a ShinyProxy app configuration to the ShinyProxy target
     *
     * The resulting configuration is a ShinyProxy app that links to the Crane report
     * through the ShinyProxy interface.
     *
     * @param resource The CraneReport resource to convert
     * @param targets The ShinyProxy target to add the report configuration to
     * @return A Result indicating success or failure with a validation error
     */
    override fun process(resource: CraneReport, targets: LaikiTargets<ShinyProxyTarget>): Result<Unit> = runCatching {
        val result = resource.spec.getSpec().toMutable()

        if (result.getBooleanOrNull("add-to-shinyproxy") != true) {
            return Result.success(Unit)
        }

        val shinyProxyTarget = targets.getMatchingTarget(resource, false)
        val craneTarget = laikiRuntimeContainer.getTargets(CT<CraneTarget>())?.getMatchingTarget(resource) ?: throw LaikiValidationException(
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

        shinyProxyTarget.addShinyProxyApp(result, resource.metadata.src.copy(workflow = type))
    }

}
