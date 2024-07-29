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

import eu.openanalytics.laiki.api.LaikiTarget
import eu.openanalytics.laiki.api.LaikiValidationException
import eu.openanalytics.laiki.api.Type

class Targets(container: Container) {

    private val targets = hashMapOf<Type<out LaikiTarget>, LaikiTarget>()

    fun add(type: Type<out LaikiTarget>, target: LaikiTarget) {
        if (targets.containsKey(type)) {
            throw LaikiValidationException("Target of type '${type.name}' already exists")
        }
        targets[type] = target
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> get(targetType: Type<T>): T? {
        return targets[targetType] as T?
    }

}
