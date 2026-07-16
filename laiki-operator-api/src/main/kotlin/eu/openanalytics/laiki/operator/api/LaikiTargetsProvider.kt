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
 * Provides access to a collection of targets of a specific type.
 *
 * This interface is used internally by Laiki to retrieve target collections.
 * TargetsProvider instances are created for each target type during the workflow execution.
 *
 * @param T The type of targets provided by this provider
 */
interface LaikiTargetsProvider<T : LaikiTarget> {

    /**
     * Returns the collection of targets of type T, or null if no targets exist.
     *
     * @return A [LaikiTargets] collection or null if no targets of this type exist
     */
    fun getTargets(): LaikiTargets<T>?

}
