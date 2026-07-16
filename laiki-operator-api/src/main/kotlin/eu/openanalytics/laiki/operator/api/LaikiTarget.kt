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
 * Base class for all targets in Laiki.
 *
 * Targets represent the end-state resources that Laiki deploys (e.g., ShinyProxy apps, Crane reports).
 * Each target has metadata describing its identity and a spec containing its configuration.
 *
 * Subclass this to define custom target types for different deployment scenarios.
 *
 * @param metadata Metadata describing the target's identity and source
 * @param spec The configuration spec for this target
 */
abstract class LaikiTarget(val metadata: LaikiTargetMetadata, val spec: LaikiSpec)
