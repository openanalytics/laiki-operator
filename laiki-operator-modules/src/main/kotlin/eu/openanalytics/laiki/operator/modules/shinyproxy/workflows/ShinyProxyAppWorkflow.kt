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
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp
import eu.openanalytics.laiki.operator.modules.shinyproxy.targets.ShinyProxyTarget

/**
 * Workflow that processes ShinyProxyApp resources and adds them to ShinyProxy targets.
 *
 * This workflow takes ShinyProxyApp resources (which describe Shiny applications to be deployed)
 * and adds their configurations to the appropriate ShinyProxy targets. The resulting
 * configurations are then deployed by the ShinyProxyDeployer.
 *
 * @property name The unique identifier for this workflow
 * @see ShinyProxyApp ShinyProxyApp resource type
 * @see ShinyProxyTarget ShinyProxyTarget target type
 */
class ShinyProxyAppWorkflow : LaikiWorkflow<ShinyProxyApp, ShinyProxyTarget>(CT<ShinyProxyAppWorkflow>()) {

    /**
     * Process a ShinyProxyApp resource and add it to the matching ShinyProxy target.
     *
     * This function extracts the specification from the ShinyProxyApp resource and
     * adds it to the ShinyProxy target that matches the resource's target selector.
     * The application configuration is annotated with the workflow name for tracking.
     *
     * @param resource The ShinyProxyApp resource to process
     * @param targets The collection of ShinyProxy targets to add the application to
     * @return A Result indicating success or failure
     */
    override fun process(resource: ShinyProxyApp, targets: LaikiTargets<ShinyProxyTarget>) = runCatching {
        val spec = resource.spec.getSpec()
        targets.getMatchingTarget(resource).addShinyProxyApp(spec, resource.metadata.src.copy(workflow = type))
    }

}
