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
package eu.openanalytics.laiki.operator.modules.prepuller.targets

import eu.openanalytics.laiki.operator.api.LaikiSource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetMetadata
import eu.openanalytics.laiki.operator.api.laiki

/**
 * A PrePuller target that accumulates container images to pre-pull.
 *
 * This target collects all container image names that should be pre-pulled to
 * cluster nodes. Duplicate images are automatically deduplicated.
 *
 * @property spec The PrePuller configuration template
 * @property metadata Metadata describing this target's identity and source
 * @see PrePullerDeployer Deployer that creates the DaemonSet for pre-pulling
 */
class PrePullerTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val images = hashSetOf<String>()

    /**
     * Get the set of container images to pre-pull.
     *
     * @return A set of fully qualified image names (including tags)
     */
    fun getImages(): Set<String> {
        return images
    }

    /**
     * Add a container image to be pre-pulled.
     *
     * This function adds the image to the set of images to pre-pull. If the image
     * name does not include a tag, "latest" is automatically added. The image is
     * registered as an output resource and duplicates are automatically ignored.
     *
     * @param image The container image to pre-pull (with or without tag)
     * @param src The source location of this image reference
     * @see laiki.output.addResource Register the image as an output resource
     */
    fun addImage(image: String, src: LaikiSource) {
        val fullImage = if (!image.contains(":")) {
            "$image:latest"
        } else {
            image
        }

        laiki.output.addResource(image, "Image", metadata, src)
        images.add(fullImage)
    }

}
