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
 * Wraps the configuration spec for a resource or target.
 *
 * Provides access to the JSON spec data for a resource or target. The spec is wrapped
 * in an optional since not all resources/targets require a spec.
 *
 * @param spec The underlying JSON object containing the configuration, or null if no spec exists
 */
class LaikiSpec(private val spec: LaikiJsonObject?) {

    /**
     * Returns the configuration spec as a [LaikiJsonObject].
     *
     * If no spec is defined, throws a [LaikiValidationException].
     *
     * @return The configuration spec as a [LaikiJsonObject]
     * @throws LaikiValidationException if the spec is null
     */
    fun getSpec(): LaikiJsonObject {
        if (spec == null) {
            throw LaikiValidationException("this object requires a non-empty spec")
        }
        return spec
    }

}
