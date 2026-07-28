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
 * Bootstrap class for the PrePuller module, registering workflow and deployer for container pre-pulling.
 *
 * This module extends the Laiki operator with container image pre-pulling functionality.
 * The PrePuller creates Kubernetes DaemonSets that pull container images to cluster nodes
 * before applications are deployed, reducing deployment times and avoiding network bottlenecks.
 *
 * ## Components registered
 *
 * - **Workflow**: ShinyProxyAppToPrePullerWorkflow - Transforms ShinyProxyApp resources to PrePuller targets
 * - **Target type**: "PrePuller" - PrePuller deployment targets
 * - **Deployer**: PrePullerDeployer - Creates and manages PrePuller DaemonSets
 *
 * @see LaikiModuleBootstrap
 * @see ShinyProxyAppToPrePullerWorkflow
 * @see PrePullerDeployer
 */
class Bootstrap : LaikiModuleBootstrap {

    /**
     * Register PrePuller workflow and deployer with the Laiki container.
     *
     * This method registers all components necessary for container image pre-pulling:
     * - Workflow to process ShinyProxyApp resources and extract container images
     * - Target type for PrePuller deployments
     * - Deployer to create/manage DaemonSets for pre-pulling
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
