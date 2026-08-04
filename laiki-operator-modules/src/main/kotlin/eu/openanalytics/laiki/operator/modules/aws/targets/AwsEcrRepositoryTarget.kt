/*
 * laiki-operator-modules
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
package eu.openanalytics.laiki.operator.modules.aws.targets

import aws.sdk.kotlin.services.ecr.model.ImageTagMutability
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiSource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetMetadata
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.laiki

/**
 * Represents an AWS ECR target configuration.
 *
 * This target holds the configuration for deploying ECR repositories,
 * including the repository name with prefix, tag mutability settings,
 * and optional lifecycle policies.
 *
 * @param spec The ECR target configuration specification
 * @param metadata Metadata describing the target's identity and source
 */
class AwsEcrRepositoryTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val prefix: String

    private val lifecyclePolicy: LaikiJsonObject?

    private val repositories = mutableSetOf<String>()

    private val tagMutability: ImageTagMutability

    init {
        val s = spec.getSpec()
        prefix = s.getStringOrNull("prefix")?.removeSuffix("/") ?: ""
        lifecyclePolicy = s.getObjectOrNull("lifecycle-policy")
        val tagMutabilityValue = s.getStringOrNull("tag-mutability")
        this@AwsEcrRepositoryTarget.tagMutability = if (tagMutabilityValue != null) {
            if (tagMutabilityValue.equals("mutable", ignoreCase = true)) {
                ImageTagMutability.Mutable
            } else if (tagMutabilityValue.equals("immutable", ignoreCase = true)) {
                ImageTagMutability.Immutable
            } else {
                throw LaikiValidationException("Invalid value for 'tag-mutability', expects 'mutable' or 'immutable'")
            }
        } else {
            ImageTagMutability.Mutable
        }
    }

    /**
     * Adds a repository name to this target's deployment list.
     *
     * @param name The repository name to add
     */
    fun addAwsEcrRepository(name: String, src: LaikiSource) {
        repositories.add(addPrefix(name))
        laiki.output.addResource(name, "AwsEcrRepository", metadata, src)
    }

    /**
     * Returns the set of repository names to deploy.
     *
     * @return A mutable set of repository names with prefix applied
     */
    fun getRepositories(): MutableSet<String> {
        return repositories
    }

    /**
     * Returns the configured lifecycle policy, if any.
     *
     * @return The lifecycle policy as a JSON object, or null if not configured
     */
    fun getLifecyclePolicy(): LaikiJsonObject? {
        return lifecyclePolicy
    }

    /**
     * Returns the configured image tag mutability setting.
     *
     * @return The tag mutability setting (Mutable or Immutable)
     */
    fun getTagMutability(): ImageTagMutability {
        return tagMutability
    }

    /**
     * Adds a prefix to the repository name if configured.
     *
     * @param name The repository name to prefix
     * @return The prefixed repository name
     */
    private fun addPrefix(name: String): String {
        return when {
            prefix.isEmpty() -> name.removePrefix("/")
            else -> prefix + "/" + name.removePrefix("/")
        }
    }

}
