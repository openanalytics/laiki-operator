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

interface LaikiContainer {

    fun <T : LaikiResource> registerResourceType(name: String, type: Type<T>, factory: ResourceFactory<T>)

    fun <T : LaikiTarget> registerTargetType(name: String, type: Type<T>, factory: TargetFactory<T>)

    fun <R : LaikiResource, T : LaikiTarget> registerWorkflow(resourceType: Type<R>, targetType: Type<T>, laikiWorkflow: LaikiWorkflow<R, T>)

    fun <T : LaikiTarget> registerDeployer(type: Type<T>, deployer: LaikiDeployer<T>)

    fun <R : LaikiResource> registerPreProcessor(type: Type<R>, preProcessor: LaikiPreProcessor<R>)

    fun <T : LaikiTarget> createTargetsProvider(type: Type<T>): LaikiTargetsProvider<T>

}

inline fun <reified T : LaikiTarget> LaikiContainer.createTargetsProvider(): LaikiTargetsProvider<T> {
    return createTargetsProvider(CT())
}
