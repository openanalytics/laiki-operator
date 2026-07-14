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
package eu.openanalytics.laiki.operator.modules.shinyproxy.targets

import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiSource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetMetadata
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.laiki

class ShinyProxyTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val shinyProxyApps = arrayListOf<LaikiJsonObject>()
    private val shinyProxyIds = hashMapOf<String, LaikiSource>() // id to source

    init {
        val s = spec.getSpec()
        if (s.getObjectOrError("proxy")["specs"] != null) {
            throw LaikiValidationException("Property 'proxy.specs' should not be defined")
        }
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

        laiki.output.addResource(app.getStringOrError("id"), "ShinyProxyApp", metadata, src)
        shinyProxyApps.add(app)
        shinyProxyIds[id] = src
    }

    fun createConfig(): LaikiMutableJsonObject {
        val res = spec.getSpec().toMutable()
        res.getObjectOrError("proxy").getOrCreateList("specs").addAll(shinyProxyApps)

        return res
    }

}
