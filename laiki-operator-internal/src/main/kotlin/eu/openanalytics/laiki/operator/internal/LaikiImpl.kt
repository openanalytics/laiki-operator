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
import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.PropertyNamingStrategies
import tools.jackson.databind.module.SimpleModule
import tools.jackson.dataformat.yaml.YAMLMapper
import tools.jackson.module.kotlin.kotlinModule
import tools.jackson.module.kotlin.readValue
import java.util.*

class LaikiImpl : Laiki {

    private val objectMapper = createObjectMapper()

    override fun createJsonObject(data: Map<String, Any>): LaikiJsonObject {
        return LaikiJsonObjectImpl(data, "runtime")
    }

    override fun <T> createJsonList(data: List<T>): LaikiJsonList<T> {
        return LaikiJsonListImpl(data, "runtime")
    }

    override fun createMutableJsonObject(data: Map<String, Any>): LaikiMutableJsonObject {
        return LaikiMutableJsonObjectImpl(HashMap(data), "runtime")
    }

    override fun <T> createMutableJsonList(data: List<T>): LaikiMutableJsonList<T> {
        return LaikiMutableJsonListImpl(ArrayList(data), "runtime")
    }

    override fun parseJsonPatch(json: String): LaikiJsonList<LaikiJsonObject> {
        return objectMapper.readValue<List<Map<String, String>>>(json) as LaikiJsonList<LaikiJsonObject>
    }

    override fun writeJson(data: Any): String {
        return objectMapper.writeValueAsString(data)
    }

    override suspend fun run() {
        laiki.output.stage("Stage 1: bootstrapping modules")
        val moduleBootstraps = ServiceLoader.load(LaikiModuleBootstrap::class.java)
            .stream().map { it.get() }.toList()

        try {
            val container = Container()

            if (moduleBootstraps.isEmpty()) {
                laiki.output.fatal("No modules found")
                return
            }

            for (b in moduleBootstraps) {
                laiki.output.info("Bootstrapping module '${b.name()}'")
                b.bootstrap(container)
            }

            val parser = Parser(container)
            val preProcessorRunner = PreProcessorRunner(container)
            val workflowRunner = WorkflowRunner(container)
            val deployRunner = DeployerRunner(container)
            laiki.output.stage("Stage 2: collecting and parsing input")
            parser.parse().orThrow()

            laiki.output.stage("Stage 3: executing pre-processors")
            val resources = preProcessorRunner.run(container.resources).getOrThrow()

            laiki.output.stage("Stage 4: executing workflows")
            workflowRunner.run(resources, container.targets).orThrow()

            outputImpl.printResources()
            laiki.output.stage("Stage 5: deploying resources")
            deployRunner.run(container.targets).orThrow()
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

    companion object {

        fun createObjectMapper(): ObjectMapper {
            val module = SimpleModule()
            module.addDeserializer(Map::class.java, LaikiJsonObjectDeserializer())
            module.addDeserializer(List::class.java, LaikiJsonListDeserializer())

            return YAMLMapper.builder()
                .addModule(kotlinModule())
                .propertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
                .addModule(module)
                .build();
        }

    }

}
