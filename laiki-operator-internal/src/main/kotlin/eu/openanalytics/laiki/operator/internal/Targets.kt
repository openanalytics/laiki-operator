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
import eu.openanalytics.laiki.operator.api.Type

class Targets {

    private val targets = hashMapOf<Type<out LaikiTarget>, LaikiTargetsImpl<out LaikiTarget>>()

    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> add(type: Type<out LaikiTarget>, target: T) {
        var t = targets[type] as LaikiTargetsImpl<T>?
        if (t == null) {
            t = LaikiTargetsImpl(target.metadata.targetType)
            targets[type] = t
        }
        t.add(target)
    }

    @Suppress("UNCHECKED_CAST")
    fun <T : LaikiTarget> get(targetType: Type<T>): LaikiTargets<T>? {
        val t = targets[targetType] ?: return null
        return t as LaikiTargets<T>?
    }

}
