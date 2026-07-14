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
     * Public API
     */
    override fun <T : LaikiTarget> registerTargetType(name: String, type: Type<T>, factory: TargetFactory<T>) {
        if (targetTypes.containsKey(name)) {
            throw LaikiInternalException("Duplicate target type: '${name}'")
        }
        targetTypes[name] = type
        targetFactories[type] = factory
    }

    override fun <T : LaikiResource> registerResourceType(name: String, type: Type<T>, factory: ResourceFactory<T>) {
        if (resourceTypes.containsKey(name)) {
            throw LaikiInternalException("Duplicate resource type: '${name}'")
        }
        resourceTypes[name] = type
        resourcesFactories[type] = factory
    }

    override fun <R : LaikiResource, T : LaikiTarget> registerWorkflow(resourceType: Type<R>, targetType: Type<T>, laikiWorkflow: LaikiWorkflow<R, T>) {
        val type = Pair(resourceType, targetType)

        if (!workflows.containsKey(type)) {
            workflows[type] = arrayListOf()
        }
        workflows[type]!!.add(laikiWorkflow)
    }

    override fun <T : LaikiTarget> registerDeployer(type: Type<T>, deployer: LaikiDeployer<T>) {
        deployers[type] = deployer
    }

    override fun <R : LaikiResource> registerPreProcessor(type: Type<R>, preProcessor: LaikiPreProcessor<R>) {
        if (preProcessors.values.any { it.any { it.name == preProcessor.name } }) {
            throw LaikiInternalException("Duplicate pre-processor (based on name): '${preProcessor.name}'")
        }
        if (!preProcessors.containsKey(type)) {
            preProcessors[type] = arrayListOf()
        }
        preProcessors[type]!!.add(preProcessor)
    }

    override fun <T : LaikiTarget> createTargetsProvider(type: Type<T>): LaikiTargetsProvider<T> {
        return LaikiTargetsProviderImpl(targets, type)
    }

    /**
     * ResourceTypes
     */
    fun getResourceTypes(): Map<String, Type<out LaikiResource>> {
        return resourceTypes
    }

    fun getResourceType(type: String): Type<out LaikiResource>? {
        return resourceTypes[type]
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiResource> getResourceFactory(type: Type<T>): ResourceFactory<T> {
        val r = resourcesFactories[type] ?: throw IllegalStateException("No ResourceType '$type' found")
        return r as ResourceFactory<T>
    }

    /**
     * Workflows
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
     * Targets
     */

    fun getTargetType(type: String): Type<out LaikiTarget>? {
        return targetTypes[type]
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> getTargetFactory(type: Type<T>): TargetFactory<T> {
        return targetFactories[type] as TargetFactory<T>
    }

    fun getTargetTypes(): Map<String, Type<out LaikiTarget>> {
        return targetTypes
    }

    /**
     * Deployers
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> getDeployer(type: Type<T>): LaikiDeployer<T>? {
        return deployers[type] as LaikiDeployer<T>?
    }

    /**
     * PreProcessors
     */
    @Suppress("UNCHECKED_CAST")
    fun <R : LaikiResource> getPreProcessors(type: Type<R>): List<LaikiPreProcessor<R>> {
        if (preProcessors.containsKey(type)) {
            return preProcessors[type] as List<LaikiPreProcessor<R>>
        }
        return listOf()
    }

    fun getPreProcessor(name: String): LaikiPreProcessor<out LaikiResource>? {
        return preProcessors.values.firstNotNullOfOrNull { it.firstOrNull { it.name == name } }
    }

    fun <P : LaikiPreProcessor<out LaikiResource>> getPreProcessorConfigs(preProcessorType: Type<P>, resource: LaikiResource): List<LaikiPreProcessorConfig<P>> {
        return preProcessorConfigs.getMatchingPreProcessorConfigs(preProcessorType, resource)
    }

}
