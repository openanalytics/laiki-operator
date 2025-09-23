/*
 * laiki-internal
 *
 * Copyright (C) 2024-2025 Open Analytics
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

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.PropertyNamingStrategies
import com.fasterxml.jackson.databind.exc.MismatchedInputException
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import com.fasterxml.jackson.module.kotlin.MissingKotlinParameterException
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import eu.openanalytics.laiki.api.LaikiPreProcessor
import eu.openanalytics.laiki.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.api.LaikiPreProcessorConfigMetadata
import eu.openanalytics.laiki.api.LaikiResource
import eu.openanalytics.laiki.api.LaikiResourceMetadata
import eu.openanalytics.laiki.api.LaikiSource
import eu.openanalytics.laiki.api.LaikiSpec
import eu.openanalytics.laiki.api.LaikiTarget
import eu.openanalytics.laiki.api.LaikiTargetMetadata
import eu.openanalytics.laiki.api.Type
import eu.openanalytics.laiki.api.error
import eu.openanalytics.laiki.api.orThrow
import eu.openanalytics.laiki.api.success
import eu.openanalytics.laiki.api.validationError
import eu.openanalytics.laiki.internal.dto.LaikiResourceDto
import eu.openanalytics.laiki.internal.json.LaikiJsonListDeserializer
import eu.openanalytics.laiki.internal.json.LaikiJsonObjectDeserializer
import org.apache.commons.io.FileUtils
import org.apache.commons.io.filefilter.DirectoryFileFilter
import org.apache.commons.io.filefilter.RegexFileFilter
import java.io.File

class Parser(private val container: Container) {

    private val objectMapper = ObjectMapper(YAMLFactory())

    init {
        objectMapper.registerKotlinModule()
        objectMapper.setPropertyNamingStrategy(PropertyNamingStrategies.KEBAB_CASE)
        val module = SimpleModule()
        module.addDeserializer(Map::class.java, LaikiJsonObjectDeserializer())
        module.addDeserializer(List::class.java, LaikiJsonListDeserializer())
        objectMapper.registerModule(module)
        container.resources.init(container.getResourceTypes())
    }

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

    private fun readFile(file: File): Result<LaikiResourceDto> {
        val dto = try {
            objectMapper.readValue(file, LaikiResourceDto::class.java)
        } catch (e: UnrecognizedPropertyException) {
            return Result.validationError("Error parsing file: '${file.path}', found unrecognized property: ${e.propertyName}")
        } catch (e: MissingKotlinParameterException) {
            return Result.validationError("Error parsing file: '${file.path}', required property '${e.path.last().fieldName}' missing")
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

    private fun <T : LaikiResource> createResource(type: Type<T>, spec: LaikiSpec, metadata: LaikiResourceMetadata): LaikiResource {
        val factory = container.getResourceFactory(type)
        return factory(spec, metadata)
    }

    private fun parseTarget(dto: LaikiResourceDto, file: File): Result<Unit> = runCatching {
        val targetType = dto.laikiMetadata.targetType ?: return Result.error("TargetType cannot be null")
        val type = container.getTargetType(targetType) ?: return Result.error("Unknown target-type: '${targetType}'")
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

    private fun <T : LaikiTarget> createTarget(type: Type<T>, container: Container, spec: LaikiSpec, metadata: LaikiTargetMetadata): T {
        val factory = container.getTargetFactory(type)
        return factory(spec, metadata)
    }

    private fun parsePreProcessorConfig(dto: LaikiResourceDto, file: File): Result<Unit> = runCatching {
        val preProcessorName = dto.laikiMetadata.preProcessorName ?: return Result.error("PreProcessorNamecannot be null")
        val preProcessor = container.getPreProcessor(preProcessorName) ?: return Result.validationError("Unknown pre-processor-name: '${preProcessorName}'")
        if (dto.laikiMetadata.namespace != null) {
            return Result.validationError("a pre-process-config should not specify 'laiki-metadata.namespace'")
        }
        if (dto.laikiMetadata.name == null) {
            return Result.validationError("a pre-process-config must specify 'laiki-metadata.name'")
        }
        // TODO pass something to LaikiSource?
        val metadata = LaikiPreProcessorConfigMetadata(preProcessor.type, dto.laikiMetadata.name, dto.laikiMetadata.targetName, dto.laikiMetadata.targetNamespace, LaikiSource(file = file.path))
        val spec = LaikiSpec(dto.laikiSpec)
        val preProcessorConfig = createPreProcessorConfig(preProcessor.type, spec, metadata)
        container.preProcessorConfigs.add(preProcessor.type, preProcessorConfig)
        return Result.success()
    }

    private fun <T : LaikiPreProcessor<out LaikiResource>> createPreProcessorConfig(type: Type<T>, spec: LaikiSpec, metadata: LaikiPreProcessorConfigMetadata): LaikiPreProcessorConfig<T> {
        return LaikiPreProcessorConfig<T>(metadata, spec)
    }


}
