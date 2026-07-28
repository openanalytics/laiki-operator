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
package eu.openanalytics.laiki.operator.modules.prepuller

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiContainer
import eu.openanalytics.laiki.operator.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.operator.api.LaikiRuntimeContainer
import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.prepuller.deployer.PrePullerDeployer
import eu.openanalytics.laiki.operator.modules.prepuller.targets.PrePullerTarget
import eu.openanalytics.laiki.operator.modules.prepuller.workflows.ShinyProxyAppToPrePullerWorkflow

/**
 * Bootstrap class for the PrePuller module.
 */
class Bootstrap : LaikiModuleBootstrap {

    /**
     * Register PrePuller workflow and deployer with the Laiki container.
     *
     * @param laikiContainer The Laiki container to register components with
     */
    override fun bootstrap(laikiContainer: LaikiContainer, laikiRuntimeContainer: LaikiRuntimeContainer) {
        laikiContainer.registerWorkflow(CT(), CT(), ShinyProxyAppToPrePullerWorkflow())
        laikiContainer.registerTargetType(CT(), ::PrePullerTarget)
        laikiContainer.registerDeployer(CT(), PrePullerDeployer())
    }

    /**
     * Close the Kubernetes client used by the PrePuller module.
     *
     * This method closes the shared Kubernetes client to release resources
     * when the module is being shut down.
     */
    override fun close() {
        LaikiModules.close()
    }

    override fun name() = "PrePuller"

}
