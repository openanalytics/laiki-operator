/*
 * laiki-modules
 *
 * Copyright (C) 2024-2025 Open Analytics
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

import eu.openanalytics.laiki.api.CT
import eu.openanalytics.laiki.api.LaikiContainer
import eu.openanalytics.laiki.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.api.createTargetsProvider
import eu.openanalytics.laiki.modules.LaikiModules

class Bootstrap : LaikiModuleBootstrap {

    override fun bootstrap(laikiContainer: LaikiContainer) {
        laikiContainer.registerResourceType("ShinyProxyApp", CT(), ::ShinyProxyApp)
        laikiContainer.registerTargetType("ShinyProxy", CT(), ::ShinyProxyTarget)

        laikiContainer.registerWorkflow(CT(), CT(), ShinyProxyAppWorkflow())
        laikiContainer.registerWorkflow(CT(), CT(),
            CraneReportToShinyAppWorkflow(laikiContainer.createTargetsProvider())
        )

        laikiContainer.registerDeployer(CT(), ShinyProxyDeployer())
        laikiContainer.registerPreProcessor(CT(), TagsToParametersPreProcessor())
    }

    override fun close() {
        LaikiModules.close()
    }

    override fun name() = "ShinyProxy"

}
