/*
 * laiki-operator-internal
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
package eu.openanalytics.laiki.operator.internal

import eu.openanalytics.laiki.operator.api.LaikiOutput
import eu.openanalytics.laiki.operator.api.LaikiSource
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetMetadata
import java.time.LocalTime
import java.time.format.DateTimeFormatter


/**
 * Internal implementation of the [LaikiOutput] interface.
 *
 * Provides functionality for logging messages with timestamps, managing stage progress,
 * and tracking resources created during workflow execution.
 *
 * @see LaikiOutput The public interface this class implements
 * @see Laiki.output Access this interface through the global Laiki instance
 */
class LaikiOutputImpl : LaikiOutput {

    /**
     * Logs an informational message for a specific target.
     *
     * @param target The target associated with this message
     * @param message The informational message to log
     */
    override fun info(target: LaikiTarget, message: String) = synchronized(this) {
        write(" ".repeat(9) + "[Target type: '${target.metadata.targetType}', namespace: '${target.metadata.namespace}', name: '${target.metadata.name}']: $message")
    }

    /**
     * Logs a general informational message.
     *
     * @param message The informational message to log
     */
    override fun info(message: String) = synchronized(this) {
        write(" ".repeat(9) + message)
    }

    /**
     * Logs a stage message indicating progress through the workflow.
     *
     * @param message The stage description
     */
    override fun stage(message: String) = synchronized(this) {
        emptyLine()
        write(message)
    }

    /**
     * Logs a fatal error message and terminates execution.
     *
     * @param message The error message to log
     */
    override fun fatal(message: String) = synchronized(this) {
        emptyLine()
        write(" ".repeat(9) + "Fatal: $message")
    }

    /**
     * Logs a fatal error message with an associated exception and terminates execution.
     *
     * @param cause The exception that caused the error
     * @param message The error message to log
     */
    override fun fatal(cause: Throwable, message: String) = synchronized(this) {
        emptyLine()
        write(" ".repeat(9) + "Fatal: $message")
        cause.printStackTrace(System.out)
    }

    /**
     * Logs a warning message.
     *
     * @param message The warning message to log
     */
    override fun warn(message: String) {
        emptyLine()
        write(" ".repeat(9) + "Warn: $message")
        emptyLine()
    }

    data class ResourceInfo(val resourceNameOrId: String, val resourceType: String, val targetMetadata: LaikiTargetMetadata, val src: LaikiSource)

    val resources = arrayListOf<ResourceInfo>()

    /**
     * Registers a resource with Laiki for tracking and reporting.
     *
     * @param resourceNameOrId The name or ID of the original resource
     * @param resourceType The type of the resource (e.g., "shiny-app", "crane-report")
     * @param metadata The metadata of the target being created
     * @param src The source information about where the resource originated
     */
    override fun addResource(resourceNameOrId: String, resourceType: String, metadata: LaikiTargetMetadata, src: LaikiSource) {
        resources.add(ResourceInfo(resourceNameOrId, resourceType, metadata, src))
    }

    internal fun printResources() {
        val table = Table(listOf("Resource Type", "Id", "Target Type", "Target Namespace", "Target Name", "Location", "Workflow"), "Resource Type")
        for (resource in resources) {
            table.addRow(listOf(resource.resourceType, resource.resourceNameOrId, resource.targetMetadata.targetType, resource.targetMetadata.namespace, resource.targetMetadata.name, resource.src.location(), resource.src.workflow ?: ""))
        }
        synchronized(this) {
            println()
            println("${" ".repeat(22)}Workflows generated ${resources.size} resources:")
            println()
            println(table.render().lines().joinToString("\n") { " ".repeat(22) + it })
        }
    }

    private fun write(message: String) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
        println("${LocalTime.now().format(formatter)} $message")
    }

    private fun emptyLine() = println()

}
