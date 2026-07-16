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
 * Base class for pre-processors that transform resources before workflows process them.
 *
 * Pre-processors allow users to modify or validate resources before the main workflow executes.
 * Each pre-processor is registered for a specific resource type and receives configuration
 * objects that specify when it should run (by target name/namespace).
 *
 * Subclass this to implement custom pre-processing logic for specific resource types.
 *
 * @param R The type of resources this pre-processor handles
 * @param type The type descriptor for this pre-processor class
 * @param name The unique identifier for this pre-processor, used for logging and error reporting
 */
abstract class LaikiPreProcessor<R : LaikiResource>(val type: Type<out LaikiPreProcessor<out LaikiResource>>, val name: String) {

    /**
     * Processes a resource and returns a transformed version.
     *
     * This is the main entry point for pre-processing logic. Implement this to define
     * how your pre-processor transforms the input resource.
     *
     * @param resource The resource to pre-process
     * @param preProcessorConfigs The pre-processor configuration objects that matched this resource
     * @return A [Result] containing the transformed resource, or a failure with an error message
     */
    abstract fun process(resource: R, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<R>

}
