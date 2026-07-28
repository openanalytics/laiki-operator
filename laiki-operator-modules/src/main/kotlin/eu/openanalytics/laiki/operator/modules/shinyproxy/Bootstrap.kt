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
package eu.openanalytics.laiki.operator.modules.shinyproxy

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiContainer
import eu.openanalytics.laiki.operator.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.operator.api.LaikiRuntimeContainer
import eu.openanalytics.laiki.operator.api.createTargetsProvider
import eu.openanalytics.laiki.operator.modules.LaikiModules
import eu.openanalytics.laiki.operator.modules.shinyproxy.deployers.ShinyProxyDeployer
import eu.openanalytics.laiki.operator.modules.shinyproxy.preprocessors.CraneRepositoryForShinyProxyAppPreProcessor
import eu.openanalytics.laiki.operator.modules.shinyproxy.preprocessors.ShinyProxyAppDefaultsPreProcessor
import eu.openanalytics.laiki.operator.modules.shinyproxy.preprocessors.ShinyProxyAppTagsToParametersPreProcessor
import eu.openanalytics.laiki.operator.modules.shinyproxy.targets.ShinyProxyTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.workflows.CraneReportToShinyAppWorkflow
import eu.openanalytics.laiki.operator.modules.shinyproxy.workflows.ShinyProxyAppWorkflow

/**
 * Bootstrap class for the ShinyProxy module, registering resources, workflows, deployers, and pre-processors.
 *
 * This module provides the core ShinyProxy functionality for the Laiki operator:
 * - ShinyProxyApp resource type for application definitions
- ShinyProxy target type for deployment configurations
 * - Workflows to process applications and convert Crane reports
 * - Deployer to create ShinyProxy custom resources in Kubernetes
 * - Pre-processors for tags, defaults, and Crane repository support
 *
 * ## Components registered
 *
 * - **Resource type**: "ShinyProxyApp" - Shiny application specifications
 * - **Target type**: "ShinyProxy" - ShinyProxy deployment targets
 * - **Workflow**: ShinyProxyAppWorkflow - Processes ShinyProxyApp resources
 * - **Workflow**: CraneReportToShinyAppWorkflow - Converts Crane reports to ShinyProxy apps
 * - **Deployer**: ShinyProxyDeployer - Deploys ShinyProxy configurations
 * - **Pre-processor**: ShinyProxyAppTagsToParametersPreProcessor - Converts tags to parameters
 * - **Pre-processor**: ShinyProxyAppDefaultsPreProcessor - Applies default values
 * - **Pre-processor**: CraneRepositoryForShinyProxyAppPreProcessor - Handles Crane data volumes
 *
 * @see LaikiModuleBootstrap
 * @see ShinyProxyApp ShinyProxyApp resource type
 * @see ShinyProxyTarget ShinyProxyTarget target type
 * @see ShinyProxyDeployer
 */
class Bootstrap : LaikiModuleBootstrap {

    /**
     * Register ShinyProxy resources, workflows, deployers, and pre-processors with the Laiki container.
     *
     * This method registers all components necessary for ShinyProxy functionality:
     * - Resource and target types for ShinyProxy applications
     * - Workflows to process applications and convert Crane reports
     * - Deployer to create ShinyProxy resources in Kubernetes
     * - Pre-processors for configuration transformation
     *
     * @param laikiContainer The Laiki container to register components with
     */
    override fun bootstrap(laikiContainer: LaikiContainer, laikiRuntimeContainer: LaikiRuntimeContainer) {
        laikiContainer.registerResourceType(CT(), ::ShinyProxyApp)
        laikiContainer.registerTargetType(CT(), ::ShinyProxyTarget)

        laikiContainer.registerWorkflow(CT(), CT(), ShinyProxyAppWorkflow())
        laikiContainer.registerWorkflow(CT(), CT(),
            CraneReportToShinyAppWorkflow(laikiRuntimeContainer.createTargetsProvider())
        )

        laikiContainer.registerDeployer(CT(), ShinyProxyDeployer())
        laikiContainer.registerPreProcessor(CT(), ShinyProxyAppTagsToParametersPreProcessor())
        laikiContainer.registerPreProcessor(CT(), ShinyProxyAppDefaultsPreProcessor())
        laikiContainer.registerPreProcessor(CT(), CraneRepositoryForShinyProxyAppPreProcessor())
    }

    /**
     * Close the Kubernetes client used by the ShinyProxy module.
     *
     * This method closes the shared Kubernetes client to release resources
     * when the module is being shut down.
     */
    override fun close() {
        LaikiModules.close()
    }

    override fun name() = "ShinyProxy"

}
