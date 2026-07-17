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

/**
 * A ShinyProxy target that accumulates Shiny application configurations.
 *
 * This target collects all ShinyProxyApp configurations that match its selector
 * and generates a final ShinyProxy configuration with all applications in the
 * `proxy.specs` array. It validates that application IDs are unique within the target.
 *
 * @property spec The base ShinyProxy configuration template
 * @property metadata Metadata describing this target's identity and source
 * @see ShinyProxyDeployer Deployer that creates the ShinyProxy resource
 */
class ShinyProxyTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val shinyProxyApps = arrayListOf<LaikiJsonObject>()
    private val shinyProxyIds = hashMapOf<String, LaikiSource>() // id to source

    init {
        val s = spec.getSpec()
        if (s.getObjectOrError("proxy")["specs"] != null) {
            throw LaikiValidationException("Property 'proxy.specs' should not be defined")
        }
    }

    /**
     * Check if an application with the given ID already exists in this target.
     *
     * @param id The application ID to check for
     * @return true if an application with this ID exists, false otherwise
     */
    fun hasApp(id: String): Boolean {
        return shinyProxyIds[id] != null
    }

    /**
     * Add a ShinyProxy application configuration to this target.
     *
     * This function adds the application configuration to the internal list of
     * applications and validates that no other application with the same ID
     * already exists in this target.
     *
     * @param app The application configuration to add
     * @param src The source location of this application definition
     * @throws LaikiValidationException if an application with the same ID already exists
     * @see laiki.output.addResource Register the application as an output resource
     */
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

    /**
     * Create the final ShinyProxy configuration for this target.
     *
     * This function combines all accumulated ShinyProxyApp configurations into
     * the proxy.specs array of the ShinyProxy configuration. The base configuration
     * from the spec is preserved, with only the specs array populated with the
     * collected applications.
     *
     * @return The complete ShinyProxy configuration including all applications
     * @see ShinyProxyDeployer Uses this configuration for deployment
     */
    fun createConfig(): LaikiMutableJsonObject {
        val res = spec.getSpec().toMutable()
        res.getObjectOrError("proxy").getOrCreateList("specs").addAll(shinyProxyApps)

        return res
    }

}
