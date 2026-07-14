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

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiContainer
import eu.openanalytics.laiki.operator.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.crane.deployers.CraneDeployer
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget
import eu.openanalytics.laiki.operator.modules.crane.workflows.CraneRepositoryForShinyProxyAppWorkflow
import eu.openanalytics.laiki.operator.modules.crane.workflows.CraneReportWorkflow

class Bootstrap : LaikiModuleBootstrap {

    override fun bootstrap(laikiContainer: LaikiContainer) {
        laikiContainer.registerResourceType("CraneReport", CT(), ::CraneReport)
        laikiContainer.registerTargetType("Crane", CT(), ::CraneTarget)

        laikiContainer.registerWorkflow(CT(), CT(), CraneReportWorkflow())
        laikiContainer.registerWorkflow(CT(), CT(), CraneRepositoryForShinyProxyAppWorkflow())
        laikiContainer.registerDeployer(CT(), CraneDeployer())
    }

    override fun close() {
        LaikiModules.close()
    }

    override fun name() = "Crane"

}
