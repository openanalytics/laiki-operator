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

import eu.openanalytics.laiki.operator.api.Laiki
import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiJsonList
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonList
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiOutput
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.api.orThrow
import eu.openanalytics.laiki.operator.internal.json.LaikiJsonListDeserializer
import eu.openanalytics.laiki.operator.internal.json.LaikiJsonListImpl
import eu.openanalytics.laiki.operator.internal.json.LaikiJsonObjectDeserializer
import eu.openanalytics.laiki.operator.internal.json.LaikiJsonObjectImpl
import eu.openanalytics.laiki.operator.internal.json.LaikiMutableJsonListImpl
import eu.openanalytics.laiki.operator.internal.json.LaikiMutableJsonObjectImpl
import eu.openanalytics.laiki.operator.internal.runner.DeployerRunner
import eu.openanalytics.laiki.operator.internal.runner.PreProcessorRunner
import eu.openanalytics.laiki.operator.internal.runner.WorkflowRunner
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.module.SimpleModule
import tools.jackson.dataformat.yaml.YAMLMapper
import tools.jackson.module.kotlin.kotlinModule
import tools.jackson.module.kotlin.readValue
import java.util.*

/**
 * Internal implementation of the [Laiki] interface.
 *
 * This class provides the core functionality for Laiki's operation, including JSON object creation,
 * workflow execution, and module management. It serves as the bridge between the public API and
 * internal implementation details.
 *
 * @see Laiki The public interface this class implements
 */
class LaikiImpl : Laiki {

    val objectMapper: YAMLMapper
    val jsonMapper: JsonMapper

    /**
     * Creates an immutable JSON object from the provided data.
     *
     * @param data The map containing key-value pairs for the JSON object
     * @return A [LaikiJsonObject] instance wrapping the provided data
     */
    override fun createJsonObject(data: Map<String, Any>): LaikiJsonObject {
        return LaikiJsonObjectImpl(data, "runtime")
    }

    /**
     * Creates an immutable JSON list from the provided data.
     *
     * @param data The list containing elements for the JSON list
     * @return A [LaikiJsonList] instance wrapping the provided data
     */
    override fun <T> createJsonList(data: List<T>): LaikiJsonList<T> {
        return LaikiJsonListImpl(data, "runtime")
    }

    /**
     * Creates a mutable JSON object from the provided data.
     *
     * @param data The map containing key-value pairs for the JSON object
     * @return A [LaikiMutableJsonObject] instance wrapping the provided data
     */
    override fun createMutableJsonObject(data: Map<String, Any>): LaikiMutableJsonObject {
        return LaikiMutableJsonObjectImpl(HashMap(data), "runtime")
    }

    /**
     * Creates a mutable JSON list from the provided data.
     *
     * @param data The list containing elements for the JSON list
     * @return A [LaikiMutableJsonList] instance wrapping the provided data
     */
    override fun <T> createMutableJsonList(data: List<T>): LaikiMutableJsonList<T> {
        return LaikiMutableJsonListImpl(ArrayList(data), "runtime")
    }

    /**
     * Parses a JSON patch string into a list of JSON objects.
     *
     * @param json The JSON patch string to parse
     * @return A [LaikiJsonList] containing [LaikiJsonObject] elements representing the patch operations
     */
    override fun parseJsonPatch(json: String): LaikiJsonList<LaikiJsonObject> {
        return objectMapper.readValue<List<Map<String, String>>>(json) as LaikiJsonList<LaikiJsonObject>
    }

    /**
     * Serializes the given data object to a YAML string.
     *
     * @param data The object to serialize to YAML
     * @return A YAML string representation of the provided data
     */
    override fun writeYaml(data: Any): String {
        return objectMapper.writeValueAsString(data)
    }

    /**
     * Serializes the given data object to a JSON string.
     *
     * @param data The object to serialize to JSON
     * @return A JSON string representation of the provided data
     */
    override fun writeJson(data: Any): String {
        return jsonMapper.writeValueAsString(data)
    }

    /**
     * Parses a JSON string into a JSON object.
     *
     * @param data The JSON string to parse
     * @return A [LaikiJsonObject] containing the parsed data
     */
    override fun readJsonObject(data: String): LaikiJsonObject {
        return jsonMapper.readValue<LaikiJsonObjectImpl>(data)
    }

    /**
     * Executes the main Laiki workflow: parsing input, preprocessing resources,
     * running workflows, and deploying targets.
     *
     * This is the main entry point for Laiki operation. It orchestrates the
     * complete lifecycle from reading configuration to deploying resources.
     */
    override suspend fun run() {
        laiki.output.stage("Stage 1: bootstrapping modules")
        val moduleBootstraps = ServiceLoader.load(LaikiModuleBootstrap::class.java)
            .stream().map { it.get() }.toList()

        try {
            val container = Container()
            val runtimeContainer = RuntimeContainer()

            if (moduleBootstraps.isEmpty()) {
                laiki.output.fatal("No modules found")
                return
            }

            for (b in moduleBootstraps) {
                laiki.output.info("Bootstrapping module '${b.name()}'")
                b.bootstrap(container, runtimeContainer)
            }

            runtimeContainer.resources.init(container.getResourceTypes())
            val parser = Parser(container, runtimeContainer, objectMapper)
            val preProcessorRunner = PreProcessorRunner(container)
            val workflowRunner = WorkflowRunner(container)
            val deployRunner = DeployerRunner(container)
            laiki.output.stage("Stage 2: collecting and parsing input")
            parser.parse().orThrow()

            laiki.output.stage("Stage 3: executing pre-processors")
            val resources = preProcessorRunner.run(runtimeContainer.resources, runtimeContainer.preProcessorConfigs).getOrThrow()

            laiki.output.stage("Stage 4: executing workflows")
            workflowRunner.run(resources, runtimeContainer.targets).orThrow()

            outputImpl.printResources()
            laiki.output.stage("Stage 5: deploying resources")
            deployRunner.run(runtimeContainer.targets).orThrow()
        } catch (e: LaikiValidationException) {
            laiki.output.fatal("Error with input: ${e.message}")
        } catch (e: LaikiInternalException) {
            laiki.output.fatal(e, "An internal error occurred in Laiki: ${e.message}")
        } catch (e: Throwable) {
            laiki.output.fatal(e, "Something went wrong in Laiki: ${e.message}")
        } finally {
            laiki.output.stage("Stage 6: shutting down")
            for (b in moduleBootstraps) {
                b.close()
            }
        }
    }

    val outputImpl = LaikiOutputImpl()
    override val output: LaikiOutput = outputImpl

    init {
        val module = SimpleModule()
        module.addDeserializer(Map::class.java, LaikiJsonObjectDeserializer())
        module.addDeserializer(List::class.java, LaikiJsonListDeserializer())

        objectMapper = YAMLMapper.builder()
            .addModule(kotlinModule())
            .propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
            .addModule(module)
            .build();

        jsonMapper = JsonMapper.builder()
            .addModule(kotlinModule())
            .propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
            .addModule(module)
            .build();

    }
}
