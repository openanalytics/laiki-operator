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
package eu.openanalytics.laiki.operator.modules.prepuller.workflows

import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.modules.prepuller.targets.PrePullerTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

class ShinyProxyAppToPrePullerWorkflow : LaikiWorkflow<ShinyProxyApp, PrePullerTarget>("ShinyProxyAppToPrePullerWorkflow") {

    override fun process(resource: ShinyProxyApp, targets: LaikiTargets<PrePullerTarget>): Result<Unit> = runCatching {
        val laikiSpec = resource.spec.getSpec()
        val image = laikiSpec.getStringOrNull("container-image") ?: return Result.success()
        if (!image.contains("#{")) {
            // assume there is only one pre puller target
            val target = targets.iterator().next()
            target.addImage(image, resource.metadata.src.copy(workflow = name))
        }
    }

}
