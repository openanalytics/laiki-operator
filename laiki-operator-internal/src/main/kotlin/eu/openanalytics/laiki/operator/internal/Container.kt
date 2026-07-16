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

import eu.openanalytics.laiki.operator.api.LaikiContainer
import eu.openanalytics.laiki.operator.api.LaikiDeployer
import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetsProvider
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.api.ResourceFactory
import eu.openanalytics.laiki.operator.api.TargetFactory
import eu.openanalytics.laiki.operator.api.Type


/**
 * Internal container for managing Laiki's runtime state.
 *
 * This class holds all the runtime configuration including registered resource types,
 * target types, workflows, deployers, and pre-processors. It acts as the central registry
 * for all Laiki extensions and is populated during the bootstrap phase.
 *
 * @see LaikiContainer The public interface this class implements
 */
class Container : LaikiContainer {

    private val resourceTypes: HashMap<String, Type<out LaikiResource>> = hashMapOf()
    private val resourcesFactories: HashMap<Type<out LaikiResource>, ResourceFactory<LaikiResource>> = hashMapOf()
    private val targetTypes: HashMap<String, Type<out LaikiTarget>> = hashMapOf()
    private val targetFactories: HashMap<Type<out LaikiTarget>, TargetFactory<LaikiTarget>> = hashMapOf()

    private val workflows: HashMap<Pair<Type<out LaikiResource>, Type<out LaikiTarget>>, ArrayList<LaikiWorkflow<out LaikiResource, out LaikiTarget>>> = hashMapOf()
    private val preProcessors: HashMap<Type<out LaikiResource>, ArrayList<LaikiPreProcessor<out LaikiResource>>> = hashMapOf()
    private val deployers: HashMap<Type<out LaikiTarget>, LaikiDeployer<out LaikiTarget>> = hashMapOf()

    val resources = Resources()
    val targets = Targets()
    val preProcessorConfigs = PreProcessorConfigs()

    /**
     * Registers a new target type with the specified factory function.
     *
     *_modules_ must call this during their bootstrap phase to register the target types they provide.
     *
     * @param name The unique name for this target type
     * @param type The [Type] instance representing this target type
     * @param factory The factory function to create instances of this target type
     * @throws LaikiInternalException if a target type with the same name is already registered
     */
    override fun <T : LaikiTarget> registerTargetType(name: String, type: Type<T>, factory: TargetFactory<T>) {
        if (targetTypes.containsKey(name)) {
            throw LaikiInternalException("Duplicate target type: '${name}'")
        }
        targetTypes[name] = type
        targetFactories[type] = factory
    }

    /**
     * Registers a new resource type with the specified factory function.
     *
     * Modules must call this during their bootstrap phase to register the resource types they provide.
     *
     * @param name The unique name for this resource type
     * @param type The [Type] instance representing this resource type
     * @param factory The factory function to create instances of this resource type
     * @throws LaikiInternalException if a resource type with the same name is already registered
     */
    override fun <T : LaikiResource> registerResourceType(name: String, type: Type<T>, factory: ResourceFactory<T>) {
        if (resourceTypes.containsKey(name)) {
            throw LaikiInternalException("Duplicate resource type: '${name}'")
        }
        resourceTypes[name] = type
        resourcesFactories[type] = factory
    }

    /**
     * Registers a workflow that can process resources of a specific type with targets of another type.
     *
     * Modules must call this during their bootstrap phase to register the workflows they provide.
     * Workflows are executed during the workflow phase and create targets based on resources.
     *
     * @param resourceType The type of resources this workflow can process
     * @param targetType The type of targets this workflow can create
     * @param laikiWorkflow The workflow implementation to register
     */
    override fun <R : LaikiResource, T : LaikiTarget> registerWorkflow(resourceType: Type<R>, targetType: Type<T>, laikiWorkflow: LaikiWorkflow<R, T>) {
        val type = Pair(resourceType, targetType)

        if (!workflows.containsKey(type)) {
            workflows[type] = arrayListOf()
        }
        workflows[type]!!.add(laikiWorkflow)
    }

    /**
     * Registers a deployer for targets of the specified type.
     *
     * Modules must call this during their bootstrap phase to register the deployers they provide.
     * Deployers are invoked during the deployment phase to create actual infrastructure resources.
     *
     * @param type The target type this deployer can handle
     * @param deployer The deployer implementation to register
     */
    override fun <T : LaikiTarget> registerDeployer(type: Type<T>, deployer: LaikiDeployer<T>) {
        deployers[type] = deployer
    }

    /**
     * Registers a pre-processor for resources of the specified type.
     *
     * Modules must call this during their bootstrap phase to register the pre-processors they provide.
     * Pre-processors are invoked during the pre-processing phase to transform or validate resources
     * before workflows are executed.
     *
     * @param type The resource type this pre-processor can handle
     * @param preProcessor The pre-processor implementation to register
     * @throws LaikiInternalException if a pre-processor with the same name is already registered for any type
     */
    override fun <R : LaikiResource> registerPreProcessor(type: Type<R>, preProcessor: LaikiPreProcessor<R>) {
        if (preProcessors.values.any { it.any { it.name == preProcessor.name } }) {
            throw LaikiInternalException("Duplicate pre-processor (based on name): '${preProcessor.name}'")
        }
        if (!preProcessors.containsKey(type)) {
            preProcessors[type] = arrayListOf()
        }
        preProcessors[type]!!.add(preProcessor)
    }

    /**
     * Creates a targets provider for the specified target type.
     *
     * Workflows use this to retrieve access to existing targets of a specific type.
     *
     * @param type The target type to create a provider for
     * @return A [LaikiTargetsProvider] instance for the given type
     */
    override fun <T : LaikiTarget> createTargetsProvider(type: Type<T>): LaikiTargetsProvider<T> {
        return LaikiTargetsProviderImpl(targets, type)
    }

    /**
     * Returns all registered resource types with their names.
     *
     * @return A map from type names to [Type] instances
     */
    fun getResourceTypes(): Map<String, Type<out LaikiResource>> {
        return resourceTypes
    }

    /**
     * Returns the [Type] instance for the given resource type name.
     *
     * @param type The resource type name to look up
     * @return The [Type] instance or null if not found
     */
    fun getResourceType(type: String): Type<out LaikiResource>? {
        return resourceTypes[type]
    }

    /**
     * Returns the factory function for creating instances of the given resource type.
     *
     * @param type The resource type to get the factory for
     * @return The [ResourceFactory] function for this type
     * @throws IllegalStateException if no factory is registered for this type
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiResource> getResourceFactory(type: Type<T>): ResourceFactory<T> {
        val r = resourcesFactories[type] ?: throw IllegalStateException("No ResourceType '$type' found")
        return r as ResourceFactory<T>
    }

    /**
     * Returns all registered workflows that can process resources of the given type
     * with targets of the given type.
     *
     * @param resourceType The resource type to get workflows for
     * @param targetType The target type to get workflows for
     * @return A list of [LaikiWorkflow] instances
     */
    @Suppress("UNCHECKED_CAST")
    fun <R : LaikiResource, T : LaikiTarget> getWorkflows(resourceType: Type<R>, targetType: Type<T>): List<LaikiWorkflow<R, T>> {
        val type = Pair(resourceType, targetType)
        if (workflows.containsKey(type)) {
            return workflows[type] as List<LaikiWorkflow<R, T>>
        }
        return listOf()
    }

    /**
     * Returns the [Type] instance for the given target type name.
     *
     * @param type The target type name to look up
     * @return The [Type] instance or null if not found
     */
    fun getTargetType(type: String): Type<out LaikiTarget>? {
        return targetTypes[type]
    }

    /**
     * Returns the factory function for creating instances of the given target type.
     *
     * @param type The target type to get the factory for
     * @return The [TargetFactory] function for this type
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> getTargetFactory(type: Type<T>): TargetFactory<T> {
        return targetFactories[type] as TargetFactory<T>
    }

    /**
     * Returns all registered target types with their names.
     *
     * @return A map from type names to [Type] instances
     */
    fun getTargetTypes(): Map<String, Type<out LaikiTarget>> {
        return targetTypes
    }

    /**
     * Returns the deployer for targets of the given type.
     *
     * @param type The target type to get the deployer for
     * @return The [LaikiDeployer] instance or null if not registered
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> getDeployer(type: Type<T>): LaikiDeployer<T>? {
        return deployers[type] as LaikiDeployer<T>?
    }

    /**
     * Returns all pre-processors registered for the given resource type.
     *
     * @param type The resource type to get pre-processors for
     * @return A list of [LaikiPreProcessor] instances
     */
    @Suppress("UNCHECKED_CAST")
    fun <R : LaikiResource> getPreProcessors(type: Type<R>): List<LaikiPreProcessor<R>> {
        if (preProcessors.containsKey(type)) {
            return preProcessors[type] as List<LaikiPreProcessor<R>>
        }
        return listOf()
    }

    /**
     * Returns the pre-processor with the specified name.
     *
     * @param name The name of the pre-processor to find
     * @return A [LaikiPreProcessor] instance or null if not found
     */
    fun getPreProcessor(name: String): LaikiPreProcessor<out LaikiResource>? {
        return preProcessors.values.firstNotNullOfOrNull { it.firstOrNull { it.name == name } }
    }

    /**
     * Returns all pre-processor configurations for the given pre-processor type that match
     * the given resource's metadata.
     *
     * @param preProcessorType The pre-processor type to get configurations for
     * @param resource The resource to check matching criteria against
     * @return A list of matching [LaikiPreProcessorConfig] instances
     */
    fun <P : LaikiPreProcessor<out LaikiResource>> getPreProcessorConfigs(preProcessorType: Type<P>, resource: LaikiResource): List<LaikiPreProcessorConfig<P>> {
        return preProcessorConfigs.getMatchingPreProcessorConfigs(preProcessorType, resource)
    }

}
