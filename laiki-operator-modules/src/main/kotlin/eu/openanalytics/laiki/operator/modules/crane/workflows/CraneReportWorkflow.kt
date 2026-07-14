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

import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.modules.crane.CraneReport
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget

class CraneReportWorkflow : LaikiWorkflow<CraneReport, CraneTarget>("CraneReportWorkflow") {

    override fun process(resource: CraneReport, targets: LaikiTargets<CraneTarget>) = runCatching {
        val spec = resource.spec.getSpec()
        targets.getMatchingTarget(resource).addReport(resource.repository, spec, resource.metadata.src.copy(workflow = name))
    }

}
