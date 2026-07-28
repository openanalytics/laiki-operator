/*
 * laiki-operator-api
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
package eu.openanalytics.laiki.operator.api

/**
 * Interface for bootstrapping Laiki modules during startup.
 *
 * Modules implement this interface to register their functionality with Laiki.
 * The bootstrap method receives a [LaikiContainer] that can be used to register
 * resource types, target types, workflows, deployers, and pre-processors.
 *
 * @see LaikiContainer Registration point for module functionality
 */
interface LaikiModuleBootstrap {

    /**
     * Bootstraps the module by registering its functionality with Laiki.
     *
     * This is called during Laiki startup, before resource parsing begins.
     * Use the container to register all types, workflows, and deployers
     * that this module provides.
     *
     * @param laikiContainer The container to register components with
     */
    fun bootstrap(laikiContainer: LaikiContainer, laikiRuntimeContainer: LaikiRuntimeContainer)

    /**
     * Closes the module and releases any resources.
     *
     * This is called during Laiki shutdown to allow modules to clean up.
     * The default implementation does nothing.
     */
    fun close() {}

    /**
     * Returns the name of this module.
     *
     * @return The module name, used for logging
     */
    fun name(): String

}
