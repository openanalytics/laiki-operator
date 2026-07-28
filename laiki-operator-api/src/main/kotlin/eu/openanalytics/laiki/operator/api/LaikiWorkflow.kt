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
 * Base class for workflows that process resources and create/update targets.
 *
 * Workflows are the core processing logic in Laiki. They receive resources (e.g., Shiny app definitions)
 * and create or update targets (e.g., deployment configurations) based on the resource data.
 *
 * Subclass this to implement custom workflow logic for specific resource types.
 *
 * @param name The unique identifier for this workflow, used for logging and debugging
 * @param R The type of resources this workflow processes
 * @param T The type of targets this workflow creates or updates
 */
abstract class LaikiWorkflow<R : LaikiResource, T : LaikiTarget>(val type: Type<out LaikiWorkflow<out LaikiResource, out LaikiTarget>>) {

    /**
     * Processes a resource and creates or updates targets accordingly.
     *
     * This is the main entry point for workflow logic. Implement this to define
     * how your workflow transforms the input resource into one or more targets.
     *
     * @param resource The resource to process
     * @param targets The target collection to add targets to
     * @return A [Result] indicating success or failure
     */
    abstract fun process(resource: R, targets: LaikiTargets<T>): Result<Unit>

}
