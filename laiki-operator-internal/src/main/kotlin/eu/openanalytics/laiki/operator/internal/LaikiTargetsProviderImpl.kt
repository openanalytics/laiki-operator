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

import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiTargetsProvider
import eu.openanalytics.laiki.operator.api.Type

/**
 * Internal implementation of the [LaikiTargetsProvider] interface.
 *
 * Provides access to a collection of targets of a specific type by delegating to
 * the global [Targets] registry. This is used internally by workflows to retrieve
 * existing targets when they need to work with pre-existing configuration.
 *
 * @param T The type of targets provided by this provider
 * @param targets The global targets registry
 * @param type The target type to provide
 */
class LaikiTargetsProviderImpl<T : LaikiTarget>(private val targets: Targets, private val type: Type<T>) : LaikiTargetsProvider<T> {

    /**
     * Returns the collection of targets of type T, or null if no targets exist.
     *
     * @return A [LaikiTargets] collection or null if no targets of this type exist
     */
    override fun getTargets(): LaikiTargets<T>? {
        return targets.get(type)
    }

}
