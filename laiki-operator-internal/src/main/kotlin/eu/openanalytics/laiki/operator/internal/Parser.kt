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

import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfigMetadata
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiResourceMetadata
import eu.openanalytics.laiki.operator.api.LaikiSource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetMetadata
import eu.openanalytics.laiki.operator.api.Type
import eu.openanalytics.laiki.operator.api.error
import eu.openanalytics.laiki.operator.api.orThrow
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.api.validationError
import eu.openanalytics.laiki.operator.internal.dto.LaikiResourceDto
import org.apache.commons.io.FileUtils
import org.apache.commons.io.filefilter.DirectoryFileFilter
import org.apache.commons.io.filefilter.RegexFileFilter
import tools.jackson.databind.exc.MismatchedInputException
import tools.jackson.databind.exc.UnrecognizedPropertyException
import java.io.File

/**
 * Parses YAML input files and populates the container with resources, targets, and pre-processor configurations.
 *
 * The parser reads YAML files from the "input" directory and extracts configuration based on
 * the metadata fields specified in each file. Files can contain one of: resources, targets, or pre-processor configurations.
 *
 * @param container The container to populate with parsed configuration
 */
class Parser(private val container: Container) {

    private val objectMapper = LaikiImpl.createObjectMapper()

    init {
        container.resources.init(container.getResourceTypes())
    }

    /**
     * Parses all YAML files in the input directory and populates the container.
     *
     * Reads files matching the pattern `*.yml` or `*.yaml`, determines their type
     * based on metadata fields, and delegates to the appropriate parsing method.
     *
     * @return A [Result] indicating success or containing error information
     */
    fun parse() = runCatching {
        val dir = File("input")
        val files = FileUtils.listFiles(dir, RegexFileFilter("^.*\\.(yml|yaml)$"), DirectoryFileFilter.DIRECTORY)

        for (file in files) {
            val dto = readFile(file).getOrThrow()
            if (dto.laikiMetadata.resourceType != null) {
                parseResource(dto, file).orThrow { "Error parsing file: '${file.path}' as resource of type: '${dto.laikiMetadata.resourceType}': ${it.message}" }
            } else if (dto.laikiMetadata.targetType != null) {
                parseTarget(dto, file).orThrow { "Error parsing file: '${file.path}' as target of type: '${dto.laikiMetadata.targetType}': ${it.message}" }
            } else if (dto.laikiMetadata.preProcessorName != null) {
                parsePreProcessorConfig(dto, file).orThrow { "Error parsing file: '${file.path}' as config of preprocessor: '${dto.laikiMetadata.preProcessorName}': ${it.message}" }
            }
        }
    }

    /**
     * Reads and parses a YAML file into a DTO.
     *
     * @param file The file to read
     * @return A [Result] containing the parsed DTO or an error message
     */
    private fun readFile(file: File): Result<LaikiResourceDto> {
        val dto = try {
            objectMapper.readValue(file, LaikiResourceDto::class.java)
        } catch (e: UnrecognizedPropertyException) {
            return Result.validationError("Error parsing file: '${file.path}', found unrecognized property: ${e.propertyName}")
        } catch (e: MismatchedInputException) {
            return Result.validationError("Error parsing file: '${file.path}', invalid input")
        }

        val count = listOf(dto.laikiMetadata.resourceType, dto.laikiMetadata.targetType, dto.laikiMetadata.preProcessorName).count { it != null }
        if (count > 1) {
            return Result.validationError("Error parsing file: '${file.path}', only one of 'target-type' 'resource-type', or 'pre-processor-name' is allowed!")
        }

        if (count == 0) {
            return Result.validationError("Error parsing file: '${file.path}', no 'target-type', 'resource-type' or 'pre-processor-name' provided!")
        }

        return Result.success(dto)
    }

    /**
     * Parses a file as a resource configuration and adds it to the container.
     *
     * @param dto The DTO containing the parsed YAML content
     * @param file The source file
     * @return A [Result] indicating success or containing error information
     */
    private fun parseResource(dto: LaikiResourceDto, file: File): Result<Unit> = runCatching {
        val resourceType = dto.laikiMetadata.resourceType ?: return Result.error("ResourceType cannot be null")
        val type = container.getResourceType(resourceType) ?: return Result.validationError("Unknown resource-type: '${resourceType}'")
        if (dto.laikiMetadata.targetName == null) {
            return Result.validationError("a resource must specify 'laiki-metadata.target-name")
        }
        if (dto.laikiMetadata.targetNamespace == null) {
            return Result.validationError("a resource must specify 'laiki-metadata.target-namespace")
        }
        val metadata = LaikiResourceMetadata(type, resourceType, dto.laikiMetadata.targetName, dto.laikiMetadata.targetNamespace, LaikiSource(file = file.path, resourceType = resourceType))
        val spec = LaikiSpec(dto.laikiSpec)
        val resource = createResource(type, spec, metadata)
        return container.resources.add(type, resource)
    }

    /**
     * Creates a resource instance using the registered factory for the given type.
     *
     * @param type The resource type
     * @param spec The resource specification
     * @param metadata The resource metadata
     * @return The created resource instance
     */
    private fun <T : LaikiResource> createResource(type: Type<T>, spec: LaikiSpec, metadata: LaikiResourceMetadata): LaikiResource {
        val factory = container.getResourceFactory(type)
        return factory(spec, metadata)
    }

    /**
     * Parses a file as a target configuration and adds it to the container.
     *
     * @param dto The DTO containing the parsed YAML content
     * @param file The source file
     * @return A [Result] indicating success or containing error information
     */
    private fun parseTarget(dto: LaikiResourceDto, file: File): Result<Unit> = runCatching {
        val targetType = dto.laikiMetadata.targetType ?: return Result.error("TargetType cannot be null")
        val type = container.getTargetType(targetType) ?: return Result.validationError("Unknown target-type: '${targetType}'")
        val name = dto.laikiMetadata.name ?: return Result.validationError("Property 'laiki-metadata.name' missing")
        val namespace = dto.laikiMetadata.namespace ?: return Result.validationError("Property 'laiki-metadata.namespace' missing")
        val metadata = LaikiTargetMetadata(type, dto.laikiMetadata.targetType, file.path, name, namespace)
        val target = createTarget(type, container, LaikiSpec(dto.laikiSpec), metadata)
        if (dto.laikiMetadata.targetName != null) {
            return Result.validationError("a target should not specify 'laiki-metadata.target-name")
        }
        if (dto.laikiMetadata.targetNamespace != null) {
            return Result.validationError("a target should not specify 'laiki-metadata.target-namespace")
        }
        container.targets.add(type, target)
        return Result.success()
    }

    /**
     * Creates a target instance using the registered factory for the given type.
     *
     * @param type The target type
     * @param container The container for accessing factories
     * @param spec The target specification
     * @param metadata The target metadata
     * @return The created target instance
     */
    private fun <T : LaikiTarget> createTarget(type: Type<T>, container: Container, spec: LaikiSpec, metadata: LaikiTargetMetadata): T {
        val factory = container.getTargetFactory(type)
        return factory(spec, metadata)
    }

    /**
     * Parses a file as a pre-processor configuration and adds it to the container.
     *
     * @param dto The DTO containing the parsed YAML content
     * @param file The source file
     * @return A [Result] indicating success or containing error information
     */
    private fun parsePreProcessorConfig(dto: LaikiResourceDto, file: File): Result<Unit> = runCatching {
        val preProcessorName = dto.laikiMetadata.preProcessorName ?: return Result.error("PreProcessorName cannot be null")
        val preProcessor = container.getPreProcessor(preProcessorName) ?: return Result.validationError("Unknown pre-processor-name: '${preProcessorName}'")
        if (dto.laikiMetadata.namespace != null) {
            return Result.validationError("a pre-processor-config should not specify 'laiki-metadata.namespace'")
        }
        if (dto.laikiMetadata.name == null) {
            return Result.validationError("a pre-processor-config must specify 'laiki-metadata.name'")
        }
        // TODO pass something to LaikiSource?
        val metadata = LaikiPreProcessorConfigMetadata(preProcessor.type, dto.laikiMetadata.name, dto.laikiMetadata.targetName, dto.laikiMetadata.targetNamespace, LaikiSource(file = file.path))
        val spec = LaikiSpec(dto.laikiSpec)
        val preProcessorConfig = createPreProcessorConfig(preProcessor.type, spec, metadata)
        container.preProcessorConfigs.add(preProcessor.type, preProcessorConfig)
        return Result.success()
    }

    /**
     * Creates a pre-processor configuration instance.
     *
     * @param type The pre-processor type
     * @param spec The configuration specification
     * @param metadata The configuration metadata
     * @return The created configuration instance
     */
    private fun <T : LaikiPreProcessor<out LaikiResource>> createPreProcessorConfig(type: Type<T>, spec: LaikiSpec, metadata: LaikiPreProcessorConfigMetadata): LaikiPreProcessorConfig<T> {
        return LaikiPreProcessorConfig<T>(metadata, spec)
    }


}
