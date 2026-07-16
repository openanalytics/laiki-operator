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
package eu.openanalytics.laiki.operator.modules.shinyproxy.support

data class ParseDockerImage(val name: String, val tag: String?, val digest: String?)

fun parseDockerImage(image: String): ParseDockerImage {
    if (image.trim().isEmpty()) {
        error("Image is empty")
    }

    // Digest
    val lastAtIndex = image.lastIndexOf('@')
    if (lastAtIndex > -1) {
        val imageName = image.substring(0, lastAtIndex)
        val digest = image.substring(lastAtIndex + 1)
        return ParseDockerImage(imageName, null, digest)
    }

    // Tag
    val lastSlashIndex = image.lastIndexOf('/')
    val lastColonIndex = image.lastIndexOf(':')

    if (lastColonIndex > lastSlashIndex) {
        val imageName = image.substring(0, lastColonIndex)
        val tag = image.substring(lastColonIndex + 1)
        return ParseDockerImage(imageName, tag, null)
    }

    return ParseDockerImage(image, null, null)
}
