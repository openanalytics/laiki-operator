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
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

/**
 * Workflow that adds Crane data volume configurations to Crane targets.
 *
 * This workflow processes ShinyProxyApp resources that specify a `crane-data-repository`
 * property and adds the corresponding data volume configuration to the Crane target.
 * This allows Crane reports to access data volumes mounted in the Crane deployment.
 *
 * @property name The unique identifier for this workflow
 * @see ShinyProxyApp ShinyProxyApp resource type
 * @see CraneTarget CraneTarget target type
 */
class CraneRepositoryForShinyProxyAppWorkflow : LaikiWorkflow<ShinyProxyApp, CraneTarget>(CT<CraneRepositoryForShinyProxyAppWorkflow>()) {

    /**
     * Process a ShinyProxyApp resource with a Crane data repository configuration.
     *
     * This function extracts the `crane-data-repository` configuration from the
     * ShinyProxyApp and adds it as a data volume to the Crane target. It validates
     * that the data volume configuration includes both write-access and read-access
     * properties.
     *
     * @param resource The ShinyProxyApp resource to process
     * @param targets The Crane targets to add the data volume to
     * @return A Result indicating success or failure
     */
    override fun process(resource: ShinyProxyApp, targets: LaikiTargets<CraneTarget>) = runCatching {
        val dataVolume = resource.spec.getSpec().getObjectOrNull("crane-data-repository")
        if (dataVolume != null) {
            dataVolume.getObjectOrError("write-access")
            dataVolume.getObjectOrError("read-access")
            targets.getMatchingTarget(resource, false)
                .addDataVolume(
                    resource.spec.getSpec().getStringOrError("id"),
                    dataVolume,
                    resource.metadata.src.copy(workflow = name))
        }
    }

}
