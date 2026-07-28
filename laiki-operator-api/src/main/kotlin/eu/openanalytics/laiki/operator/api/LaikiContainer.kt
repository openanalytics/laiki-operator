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

typealias ResourceFactory<T> = (LaikiSpec, LaikiResourceMetadata) -> T
typealias TargetFactory<T> = (LaikiSpec, LaikiTargetMetadata) -> T

/**
 * Container storing all types created by modules.
 *
 * Once registered by a module, these are used internally by Laiki during its operation.
 *
 * @see [LaikiRuntimeContainer] for storing objects corresponding to user configuration.
 */
interface LaikiContainer {

    /**
     * Registers a new resource type with the specified factory function.
     *
     * Modules must call this during their bootstrap phase to register the resource types they provide.
     *
     * @param type The [Type] instance representing this resource type
     * @param factory The factory function to create instances of this resource type
     * @throws LaikiInternalException if a resource type with the same name is already registered
     */
    fun <T : LaikiResource> registerResourceType(type: Type<T>, factory: ResourceFactory<T>)

    /**
     * Registers a new target type with the specified factory function.
     *
     * Modules must call this during their bootstrap phase to register the target types they provide.
     *
     * @param type The [Type] instance representing this target type
     * @param factory The factory function to create instances of this target type
     * @throws LaikiInternalException if a target type with the same name is already registered
     */
    fun <T : LaikiTarget> registerTargetType(type: Type<T>, factory: TargetFactory<T>)

    /**
     * Registers a workflow that can process resources of a specific type and add these to a target.
     *
     * Modules must call this during their bootstrap phase to register the workflows they provide.
     *
     * @param resourceType The type of resources this workflow can process
     * @param targetType The type of targets to which this workflow adds its resources
     * @param laikiWorkflow The workflow implementation to register
     */
    fun <R : LaikiResource, T : LaikiTarget> registerWorkflow(resourceType: Type<R>, targetType: Type<T>, laikiWorkflow: LaikiWorkflow<R, T>)

    /**
     * Registers a deployer for targets of the specified type.
     *
     * Modules must call this during their bootstrap phase to register the deployers they provide.
     * Deployers are invoked during the deployment phase to create actual infrastructure resources.
     *
     * @param type The target type this deployer can handle
     * @param deployer The deployer implementation to register
     */
    fun <T : LaikiTarget> registerDeployer(type: Type<T>, deployer: LaikiDeployer<T>)

    /**
     * Registers a pre-processor for resources of the specified type.
     *
     * Modules must call this during their bootstrap phase to register the pre-processors they provide.
     * Pre-processors are invoked during the pre-processing phase to transform resources before workflows
     * are executed.
     *
     * @param type The resource type this pre-processor can handle
     * @param preProcessor The pre-processor implementation to register
     * @throws LaikiInternalException if a pre-processor with the same name is already registered for any type
     */
    fun <R : LaikiResource> registerPreProcessor(type: Type<R>, preProcessor: LaikiPreProcessor<R>)

}
