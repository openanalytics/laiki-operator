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
package eu.openanalytics.laiki.operator.modules.crane.workflows

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.modules.crane.CraneReport
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget

/**
 * Workflow that processes CraneReport resources and adds them to Crane targets.
 *
 * This workflow takes CraneReport resources (which describe reports to be generated
 * by Crane) and adds their configurations to the appropriate Crane targets. The
 * resulting configurations are then deployed by the CraneDeployer as part of the
 * Crane ConfigMap.
 *
 * @property name The unique identifier for this workflow
 * @see CraneReport CraneReport resource type
 * @see CraneTarget CraneTarget target type
 */
class CraneReportWorkflow : LaikiWorkflow<CraneReport, CraneTarget>(CT<CraneReportWorkflow>()) {

    /**
     * Process a CraneReport resource and add it to the matching Crane target.
     *
     * This function extracts the specification from the CraneReport resource and
     * adds it to the Crane target that matches the resource's target selector.
     * The report is added to the appropriate repository in the Crane configuration.
     *
     * @param resource The CraneReport resource to process
     * @param targets The collection of Crane targets to add the report to
     * @return A Result indicating success or failure
     */
    override fun process(resource: CraneReport, targets: LaikiTargets<CraneTarget>) = runCatching {
        val spec = resource.spec.getSpec()
        targets.getMatchingTarget(resource).addReport(resource.repository, spec, resource.metadata.src.copy(workflow = type))
    }

}
