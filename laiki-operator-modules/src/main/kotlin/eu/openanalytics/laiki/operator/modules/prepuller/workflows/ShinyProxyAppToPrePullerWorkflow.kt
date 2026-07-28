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

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.modules.prepuller.targets.PrePullerTarget
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

/**
 * Workflow that extracts container images from ShinyProxyApp resources to pre-pull.
 *
 * This workflow processes ShinyProxyApp resources and extracts the container images
 * specified in the `container-image` property. These images are then added to
 * PrePuller targets to be pulled to cluster nodes before deployment.
 *
 * If the image name does not include a tag, "latest" is automatically added.
 *
 * @property name The unique identifier for this workflow
 * @see ShinyProxyApp ShinyProxyApp resource type
 * @see PrePullerTarget PrePullerTarget target type
 */
class ShinyProxyAppToPrePullerWorkflow : LaikiWorkflow<ShinyProxyApp, PrePullerTarget>(CT<ShinyProxyAppToPrePullerWorkflow>()) {

    /**
     * Process a ShinyProxyApp resource and extract its container image for pre-pulling.
     *
     * This function:
     * 1. Extracts the container image from the ShinyProxyApp configuration
     * 2. If the image is specified and does not contain template variables (#{...}),
     *    adds it to the PrePuller target
     * 3. If no PrePuller target is found or no container-image is specified, does nothing
     *
     * @param resource The ShinyProxyApp resource to process
     * @param targets The PrePuller targets to add the image to
     * @return A Result indicating success (always succeeds, even if no image is extracted)
     */
    override fun process(resource: ShinyProxyApp, targets: LaikiTargets<PrePullerTarget>): Result<Unit> = runCatching {
        val laikiSpec = resource.spec.getSpec()
        val image = laikiSpec.getStringOrNull("container-image") ?: return Result.success()
        if (!image.contains("#{")) {
            // assume there is only one pre puller target
            val target = targets.iterator().next()
            target.addImage(image, resource.metadata.src.copy(workflow = type))
        }
    }

}
