/*
 * laiki-modules
 *
 * Copyright (C) 2024-2025 Open Analytics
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
package eu.openanalytics.laiki.modules.shinyproxy

import eu.openanalytics.laiki.api.LaikiJsonObject
import eu.openanalytics.laiki.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.api.LaikiResource
import eu.openanalytics.laiki.api.LaikiSource
import eu.openanalytics.laiki.api.LaikiSpec
import eu.openanalytics.laiki.api.LaikiTarget
import eu.openanalytics.laiki.api.LaikiTargetMetadata
import eu.openanalytics.laiki.api.LaikiValidationException
import eu.openanalytics.laiki.api.assertType
import eu.openanalytics.laiki.api.laiki

class ShinyProxyTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val additionalPatches: String?
    private val baseConfig: LaikiJsonObject
    private val shinyProxyApps = arrayListOf<LaikiJsonObject>()
    private val shinyProxyIds = hashMapOf<String, LaikiSource>() // id to source

    init {
        val s = spec.getSpec()
        baseConfig = s.getObjectOrError("base-config")
        if (baseConfig.getObjectOrError("proxy")["specs"] != null) {
            throw LaikiValidationException("Property 'base-config.proxy.specs' should not be defined")
        }
        additionalPatches = s.getStringOrNull("additional-patches")
    }

    fun hasApp(id: String): Boolean {
        return shinyProxyIds[id] != null
    }

    fun addShinyProxyApp(app: LaikiJsonObject, src: LaikiSource) {
        val id = app.getStringOrError("id")
        val conflicting = shinyProxyIds[id]
        if (conflicting != null) {
            throw LaikiValidationException("ShinyProxyApp with id '$id' already exists, defined at '$conflicting'")
        }

        val res = app.toMutable()
        if (additionalPatches != null) {
            val p = laiki.createMutableJsonObject(mapOf("patches" to additionalPatches))
            res.getOrCreateList("kubernetes-authorized-pod-patches").assertType<LaikiMutableJsonObject>("object").add(p)
        }

        laiki.output.addResource(app.getStringOrError("id"), "ShinyProxyApp", metadata, src)
        shinyProxyApps.add(res)
        shinyProxyIds[id] = src
    }

    fun createConfig(): LaikiMutableJsonObject {
        val res = baseConfig.toMutable()
        res.getObjectOrError("proxy").getOrCreateList("specs").addAll(shinyProxyApps)

        return res
    }

}
