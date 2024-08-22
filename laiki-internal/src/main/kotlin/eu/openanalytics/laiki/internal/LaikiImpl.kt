/*
 * laiki-internal
 *
 * Copyright (C) 2024 Open Analytics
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
package eu.openanalytics.laiki.internal

import eu.openanalytics.laiki.api.Laiki
import eu.openanalytics.laiki.api.LaikiInternalException
import eu.openanalytics.laiki.api.LaikiJsonList
import eu.openanalytics.laiki.api.LaikiJsonObject
import eu.openanalytics.laiki.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.api.LaikiMutableJsonList
import eu.openanalytics.laiki.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.api.LaikiValidationException
import eu.openanalytics.laiki.api.laiki
import eu.openanalytics.laiki.api.orThrow
import eu.openanalytics.laiki.internal.json.LaikiJsonListImpl
import eu.openanalytics.laiki.internal.json.LaikiJsonObjectImpl
import eu.openanalytics.laiki.internal.json.LaikiMutableJsonListImpl
import eu.openanalytics.laiki.internal.json.LaikiMutableJsonObjectImpl
import eu.openanalytics.laiki.internal.runner.DeployerRunner
import eu.openanalytics.laiki.internal.runner.PreProcessorRunner
import eu.openanalytics.laiki.internal.runner.WorkflowRunner
import io.github.oshai.kotlinlogging.KotlinLogging
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

class LaikiImpl : Laiki {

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

    override suspend fun run() {
        val logger = KotlinLogging.logger {}
        val container = Container()

        logger.info { "Stage 1: bootstrapping modules" }
        val moduleBootstraps = ServiceLoader.load(LaikiModuleBootstrap::class.java)
            .stream().map { it.get() }.toList()

        if (moduleBootstraps.isEmpty()) {
            logger.error { "No modules found" }
            return
        }

        for (b in moduleBootstraps) {
            logger.info { "Bootstrapping module '${b.name()}'" }
            b.bootstrap(container)
        }

        val parser = Parser(container)
        val preProcessorRunner = PreProcessorRunner(container)
        val workflowRunner = WorkflowRunner(container)
        val deployRunner = DeployerRunner(container)

        try {
            logger.info { "Stage 2: collecting and parsing input" }
            parser.parse().orThrow()

            logger.info { "Stage 3: executing pre-processors" }
            val resources = preProcessorRunner.run(parser.resources).getOrThrow()

            logger.info { "Stage 4: executing workflows" }
            workflowRunner.run(resources, parser.targets).orThrow()

            logger.info { "Stage 5: deploying resources" }
            deployRunner.run(parser.targets).orThrow()
        } catch (e: LaikiValidationException) {
            logger.error { "Error with input: ${e.message}" }
        } catch (e: LaikiInternalException) {
            logger.error(e) { "An internal error occurred in Laiki: ${e.message}" }
        } catch (e: Throwable) {
            logger.error(e) { "Something went wrong in Laiki: ${e.message}" }
        } finally {
            logger.info { "Stage 6: closing modules" }
            for (b in moduleBootstraps) {
                b.close()
            }
        }
    }

}
