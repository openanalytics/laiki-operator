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
 * Metadata describing a target's identity and source.
 *
 * @param type The type of this target
 * @param targetType The string representation of the target type
 * @param src The source file path or other identifier
 * @param name The name of this target
 * @param namespace The namespace for this target
 */
data class LaikiTargetMetadata(val type: Type<out LaikiTarget>,
                               val targetType: String,
                               val src: String,
                               val name: String,
                               val namespace: String
)
