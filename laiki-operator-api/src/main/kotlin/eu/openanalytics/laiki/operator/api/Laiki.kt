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
 * The main Laiki API interface that provides access to all core functionality.
 *
 * Users interact with Laiki through this interface to create JSON structures, parse JSON patches,
 * write JSON data, and execute the main workflow via [run].
 *
 * @see laiki Global access to the Laiki instance
 */
interface Laiki {

    /**
     * Creates an immutable JSON object from a map of data.
     *
     * @param data The map containing key-value pairs for the JSON object
     * @return A [LaikiJsonObject] instance wrapping the provided data
     */
    fun createJsonObject(data: Map<String, Any>): LaikiJsonObject

    /**
     * Creates an immutable JSON list from a list of elements.
     *
     * @param data The list containing elements for the JSON list
     * @return A [LaikiJsonList] instance wrapping the provided data
     */
    fun <T> createJsonList(data: List<T>): LaikiJsonList<T>

    /**
     * Creates a mutable JSON object from a map of data.
     *
     * @param data The map containing key-value pairs for the JSON object
     * @return A [LaikiMutableJsonObject] instance wrapping the provided data
     */
    fun createMutableJsonObject(data: Map<String, Any>): LaikiMutableJsonObject

    /**
     * Creates a mutable JSON list from a list of elements.
     *
     * @param data The list containing elements for the JSON list
     * @return A [LaikiMutableJsonList] instance wrapping the provided data
     */
    fun <T> createMutableJsonList(data: List<T>): LaikiMutableJsonList<T>

    /**
     * Parses a JSON patch string into a list of JSON objects.
     *
     * @param json The JSON patch string to parse
     * @return A [LaikiJsonList] containing [LaikiJsonObject] elements representing the patch operations
     */
    fun parseJsonPatch(json: String): LaikiJsonList<LaikiJsonObject>

    /**
     * Serializes any data object to a YAML string.
     *
     * @param data The object to serialize to YAML
     * @return A YAML string representation of the provided data
     */
    fun writeYaml(data: Any): String

    /**
     * Serializes any data object to a JSON string.
     *
     * @param data The object to serialize to JSON
     * @return A JSON string representation of the provided data
     */
    fun writeJson(data: Any): String

    /**
     * Parses a JSON string into a JSON object.
     *
     * @param data The JSON string to parse
     * @return A [LaikiJsonObject] containing the parsed data
     */
    fun readJsonObject(data: String): LaikiJsonObject

    /**
     * Executes the main Laiki workflow: parsing input, preprocessing resources,
     * running workflows, and deploying targets.
     *
     * This is the main entry point for Laiki operation. It orchestrates the
     * complete lifecycle from reading configuration to deploying resources.
     */
    suspend fun run()

    /**
     * Provides access to the output interface for logging and resource registration.
     *
     * Use this to log messages, stage progress, and register resources during workflow execution.
     */
    val output: LaikiOutput

}

/**
 * Global singleton instance of the [Laiki] interface.
 *
 * Access this instance to use Laiki's functionality from anywhere in your code.
 * The instance is initialized by the runtime and should not be created manually.
 */
lateinit var laiki: Laiki
