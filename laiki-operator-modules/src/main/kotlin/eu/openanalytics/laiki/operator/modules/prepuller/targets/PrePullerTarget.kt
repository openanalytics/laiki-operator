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

class PrePullerTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val images = hashSetOf<String>()

    fun getImages(): Set<String> {
        return images
    }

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
