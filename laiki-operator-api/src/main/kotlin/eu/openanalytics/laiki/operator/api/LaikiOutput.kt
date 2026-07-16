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
 * Provides methods for logging and registering resources during Laiki execution.
 *
 * Use this interface to log messages with different severity levels and to register
 * resources that should be tracked by Laiki. All log messages include context about
 * the source location and type of the resource being processed.
 *
 * @see Laiki.output Access this interface through the global Laiki instance
 */
interface LaikiOutput {

    /**
     * Logs an informational message for a specific target.
     *
     * @param target The target associated with this message
     * @param message The informational message to log
     */
    fun info(target: LaikiTarget, message: String)

    /**
     * Logs a general informational message.
     *
     * @param message The informational message to log
     */
    fun info(message: String)

    /**
     * Logs a stage message indicating progress through the workflow.
     *
     * Stage messages are used to show major phases of execution (e.g., "Stage 1: bootstrapping").
     *
     * @param message The stage description
     */
    fun stage(message: String)

    /**
     * Logs a fatal error message and terminates execution.
     *
     * This method should only be used for unrecoverable errors.
     *
     * @param message The error message to log
     */
    fun fatal(message: String)

    /**
     * Logs a fatal error message with an associated exception and terminates execution.
     *
     * @param cause The exception that caused the error
     * @param message The error message to log
     */
    fun fatal(cause: Throwable, message: String)

    /**
     * Logs a warning message.
     *
     * @param message The warning message to log
     */
    fun warn(message: String)

    /**
     * Registers a resource with Laiki for tracking and reporting.
     *
     * This should be called when creating new targets based on a resource to track
     * the relationship between original input and generated outputs.
     *
     * @param resourceNameOrId The name or ID of the original resource
     * @param resourceType The type of the resource (e.g., "shiny-app", "crane-report")
     * @param metadata The metadata of the target being created
     * @param src The source information about where the resource originated
     */
    fun addResource(resourceNameOrId: String, resourceType: String, metadata: LaikiTargetMetadata, src: LaikiSource)

}
