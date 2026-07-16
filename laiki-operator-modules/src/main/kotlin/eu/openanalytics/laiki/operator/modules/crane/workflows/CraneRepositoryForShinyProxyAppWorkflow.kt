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
import eu.openanalytics.laiki.operator.modules.crane.targets.CraneTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

class CraneRepositoryForShinyProxyAppWorkflow : LaikiWorkflow<ShinyProxyApp, CraneTarget>("CraneRepositoryForShinyProxyAppWorkflow") {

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
