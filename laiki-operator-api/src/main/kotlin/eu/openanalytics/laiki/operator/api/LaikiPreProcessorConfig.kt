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
 * A configuration object that specifies when a pre-processor should run.
 *
 * Pre-processor configurations allow you to control which pre-processors apply to which
 * resources based on the target name and namespace. configurations can be target-specific
 * (by specifying target name/namespace) or global (by leaving them null).
 *
 * The use of pre-processor configs is optional. A module can implement a pre-processor
 * that doesn't require configuration.
 *
 * @param T The type of pre-processor this configuration is for
 * @param metadata Metadata describing when this configuration should be applied
 * @param spec The configuration spec for this pre-processor
 */
class LaikiPreProcessorConfig<T: LaikiPreProcessor<out LaikiResource>>(val metadata: LaikiPreProcessorConfigMetadata, val spec: LaikiSpec)
