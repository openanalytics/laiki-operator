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
 * Base class for all resources in Laiki.
 *
 * Resources represent the input configuration that Laiki processes (e.g., Shiny app definitions,
 * Crane report specifications). Each resource has metadata describing its source and a spec
 * containing its configuration data.
 *
 * Subclass this to define custom resource types for different input configurations.
 *
 * @param metadata Metadata describing the resource's source and identifiers
 * @param spec The configuration spec for this resource
 */
abstract class LaikiResource(val metadata: LaikiResourceMetadata, val spec: LaikiSpec)
