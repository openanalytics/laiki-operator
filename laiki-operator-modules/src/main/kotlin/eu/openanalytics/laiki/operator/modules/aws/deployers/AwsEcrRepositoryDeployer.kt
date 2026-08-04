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
package eu.openanalytics.laiki.operator.modules.aws.deployers

import aws.sdk.kotlin.services.ecr.EcrClient
import aws.sdk.kotlin.services.ecr.model.CreateRepositoryRequest
import aws.sdk.kotlin.services.ecr.model.DeleteLifecyclePolicyRequest
import aws.sdk.kotlin.services.ecr.model.DescribeRepositoriesRequest
import aws.sdk.kotlin.services.ecr.model.GetLifecyclePolicyRequest
import aws.sdk.kotlin.services.ecr.model.ImageTagMutability
import aws.sdk.kotlin.services.ecr.model.LifecyclePolicyNotFoundException
import aws.sdk.kotlin.services.ecr.model.ListTagsForResourceRequest
import aws.sdk.kotlin.services.ecr.model.PutImageTagMutabilityRequest
import aws.sdk.kotlin.services.ecr.model.PutLifecyclePolicyRequest
import aws.sdk.kotlin.services.ecr.model.Repository
import aws.sdk.kotlin.services.ecr.model.RepositoryNotFoundException
import aws.sdk.kotlin.services.ecr.model.Tag
import aws.sdk.kotlin.services.ecr.model.TagResourceRequest
import aws.sdk.kotlin.services.ecr.model.UntagResourceRequest
import eu.openanalytics.laiki.operator.api.LaikiDeployer
import eu.openanalytics.laiki.operator.api.LaikiInternalException
import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.modules.aws.targets.AwsEcrRepositoryTarget
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

/**
 * Deploys AWS ECR targets to Amazon ECR.
 *
 * This deployer handles the creation and management of ECR repositories,
 * including tag mutability settings, lifecycle policies, and tags.
 *
 * @see AwsEcrRepositoryTarget The target type this deployer handles
 */
class AwsEcrRepositoryDeployer : LaikiDeployer<AwsEcrRepositoryTarget>() {

    /**
     * Deploys the target's ECR repositories to AWS.
     *
     * Creates new repositories if they don't exist, or updates existing ones
     * to match the target configuration (mutability, lifecycle policy, tags).
     *
     * @param target The target containing repositories to deploy
     * @return A result indicating success or failure
     */
    override suspend fun deploy(target: AwsEcrRepositoryTarget): Result<Unit> = runCatching {
        if (target.getRepositories().isEmpty()) {
            return Result.success()
        }
        EcrClient.fromEnvironment().use { ecr ->
            for (repository in target.getRepositories()) {
                reconcileEcrRepository(ecr,
                    target,
                    repository,
                    target.getTagMutability(),
                    target.getLifecyclePolicy(),
                    mapOf()
                )
            }
        }
    }

    /**
     * Creates or updates an ECR repository to match the target configuration.
     *
     * This method handles repository creation, mutability reconciliation,
     * lifecycle policy setup, and tag management.
     *
     * @param ecr The ECR client for API calls
     * @param target The target containing deployment configuration
     * @param name The repository name to create or update
     * @param tagImmutability The desired tag mutability setting
     * @param lifecyclePolicy The lifecycle policy to apply, if any
     * @param tags The tags to apply to the repository
     */
    suspend fun reconcileEcrRepository(ecr: EcrClient,
                                       target: AwsEcrRepositoryTarget,
                                       name: String,
                                       tagImmutability: ImageTagMutability,
                                       lifecyclePolicy: LaikiJsonObject?,
                                       tags: Map<String, String> = emptyMap()) {
        val existing = findRepository(ecr, name)
        if (existing == null) {
            createRepository(ecr, name, tagImmutability, lifecyclePolicy, tags)
            laiki.output.info(target, "repository $name created")
            return
        }

        val arn = existing.repositoryArn ?: throw LaikiInternalException("Existing repository '$name' has no ARN")
        var upToDate = true // whether changes were made to this repository

        // compare immutability
        if (existing.imageTagMutability != tagImmutability) {
            upToDate = false
            reconcileMutability(ecr, name, tagImmutability)
        }

        // compare tags
        val currentTags = listCurrentTags(ecr, arn)
        if (removeLastDeploymentTag(currentTags) != removeLastDeploymentTag(tags)) {
            upToDate = false
        }

        // compare lifecycle policy
        val currentLifeCyclePolicy = getLifeCyclePolicy(ecr, name)
        if (lifecyclePolicy != null) {
            if (lifecyclePolicy != currentLifeCyclePolicy) {
                reconcileLifecyclePolicy(ecr, name, lifecyclePolicy)
                upToDate = false
            }
        } else if (currentLifeCyclePolicy != null) {
            removeLifecyclePolicy(ecr, name)
        }

        // always update tags if not up to date or if deployment tag is missing
        if (!upToDate || !currentTags.containsKey("laiki.openanalytics.eu/last-deployment-timestamp")) {
            reconcileTags(ecr, arn, currentTags, tags)
        }

        if (upToDate) {
            laiki.output.info(target, "repository $name already created and up to date")
        } else {
            laiki.output.info(target, "repository $name reonciled")
        }
    }

    /**
     * Attempts to find an existing ECR repository by name.
     *
     * @param ecr The ECR client for API calls
     * @param name The repository name to find
     * @return The repository if it exists, or null if not found
     */
    private suspend fun findRepository(ecr: EcrClient, name: String): Repository? {
        try {
            val response = ecr.describeRepositories(
                DescribeRepositoriesRequest { repositoryNames = listOf(name) }
            )
            return response.repositories?.firstOrNull()
        } catch (_: RepositoryNotFoundException) {
            return null
        }
    }

    /**
     * Creates a new ECR repository with the specified configuration.
     *
     * @param ecr The ECR client for API calls
     * @param name The repository name to create
     * @param tagImmutability The tag mutability setting
     * @param lifecyclePolicy The lifecycle policy to apply, if any
     * @param tags The tags to apply to the repository
     * @return The ARN of the created repository
     */
    private suspend fun createRepository(ecr: EcrClient, name: String, tagImmutability: ImageTagMutability, lifecyclePolicy: LaikiJsonObject?, tags: Map<String, String>): String {
        val desiredTags = tags.toMutableMap()
        desiredTags["laiki.openanalytics.eu/last-deployment-timestamp"] = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS).toString()
        val response = ecr.createRepository(CreateRepositoryRequest {
            this.repositoryName = name
            this.imageTagMutability = tagImmutability
            this.tags = convertTags(desiredTags)
        })

        val arn = response.repository?.repositoryArn ?: throw LaikiInternalException("New repository '$name' has no ARN")

        if (lifecyclePolicy != null) {
            reconcileLifecyclePolicy(ecr, name, lifecyclePolicy)
        }

        return arn
    }

    /**
     * Updates the tag mutability setting of an existing repository.
     *
     * @param ecr The ECR client for API calls
     * @param repositoryName The name of the repository to update
     * @param desiredImmutability The desired mutability setting
     */
    private suspend fun reconcileMutability(ecr: EcrClient, repositoryName: String, desiredImmutability: ImageTagMutability) {
        ecr.putImageTagMutability(PutImageTagMutabilityRequest {
            this.repositoryName = repositoryName
            this.imageTagMutability = desiredImmutability
        })
    }

    /**
     * Updates the tags on an ECR repository to match the desired state.
     *
     * Removes tags not present in desiredTags and adds/updates tags that differ.
     * Always adds a deployment timestamp tag.
     *
     * @param ecr The ECR client for API calls
     * @param resourceArn The ARN of the repository to update
     * @param currentTags The current tags on the repository
     * @param desiredTags The tags to apply
     */
    private suspend fun reconcileTags(ecr: EcrClient, resourceArn: String, currentTags: Map<String, String>, desiredTags: Map<String, String>) {
        val keysToRemove = currentTags.keys - desiredTags.keys
        if (keysToRemove.isNotEmpty()) {
            ecr.untagResource(
                UntagResourceRequest {
                    this.resourceArn = resourceArn
                    this.tagKeys = keysToRemove.toList()
                }
            )
        }

        val desiredTags = desiredTags.toMutableMap()
        desiredTags["laiki.openanalytics.eu/last-deployment-timestamp"] = OffsetDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.SECONDS).toString()

        val toAddOrUpdate = desiredTags.filter { (key, value) -> currentTags[key] != value }
        if (toAddOrUpdate.isNotEmpty()) {
            ecr.tagResource(TagResourceRequest {
                this.resourceArn = resourceArn
                this.tags = convertTags(toAddOrUpdate)
            })
        }
    }

    /**
     * Sets or updates the lifecycle policy on an ECR repository.
     *
     * @param ecr The ECR client for API calls
     * @param name The repository name
     * @param lifecyclePolicy The lifecycle policy to apply
     */
    private suspend fun reconcileLifecyclePolicy(ecr: EcrClient, name: String, lifecyclePolicy: LaikiJsonObject) {
        ecr.putLifecyclePolicy(PutLifecyclePolicyRequest {
            this.repositoryName = name
            this.lifecyclePolicyText = laiki.writeJson(lifecyclePolicy)
        })
    }

    /**
     * Removes the lifecycle policy from an ECR repository.
     *
     * @param ecr The ECR client for API calls
     * @param name The repository name
     */
    private suspend fun removeLifecyclePolicy(ecr: EcrClient, name: String) {
        ecr.deleteLifecyclePolicy(DeleteLifecyclePolicyRequest {
            this.repositoryName = name
        })
    }

    /**
     * Retrieves the lifecycle policy from an ECR repository.
     *
     * @param ecr The ECR client for API calls
     * @param repositoryName The repository name
     * @return The lifecycle policy as a JSON object, or null if not set
     */
    private suspend fun getLifeCyclePolicy(ecr: EcrClient, repositoryName: String): LaikiJsonObject? {
        try {
            val text = ecr.getLifecyclePolicy(
                GetLifecyclePolicyRequest {
                    this.repositoryName = repositoryName
                }
            ).lifecyclePolicyText ?: return null
            return laiki.readJsonObject(text)
        } catch (_: LifecyclePolicyNotFoundException) {
            return null
        }
    }

    /**
     * Lists the current tags on an ECR resource.
     *
     * @param ecr The ECR client for API calls
     * @param resourceArn The ARN of the resource to list tags for
     * @return A map of tag keys to values
     */
    private suspend fun listCurrentTags(ecr: EcrClient, resourceArn: String): Map<String, String> {
        val response = ecr.listTagsForResource(ListTagsForResourceRequest {
            this.resourceArn = resourceArn
        })
        return convertTags(response.tags)
    }

    /**
     * Converts a map of tags to the AWS SDK Tag format.
     *
     * @param tags The map of tag keys to values
     * @return A list of Tag objects
     */
    private fun convertTags(tags: Map<String, String>): List<Tag> {
        return tags.map { (key, value) -> Tag { this.key = key; this.value = value } }
    }

    /**
     * Converts a list of AWS SDK Tag objects to a map.
     *
     * @param tags The list of Tag objects
     * @return A map of tag keys to values
     */
    private fun convertTags(tags: List<Tag>?): Map<String, String> {
        if (tags == null) {
            return emptyMap()
        }
        return tags.associate { it.key to it.value }
    }

    /**
     * Removes the deployment timestamp tag from a tag map.
     *
     * @param tags The map of tags
     * @return A copy of the tags without the deployment timestamp
     */
    private fun removeLastDeploymentTag(tags: Map<String, String>): MutableMap<String, String> {
        val newTags = tags.toMutableMap()
        newTags.remove("laiki.openanalytics.eu/last-deployment-timestamp")
        return newTags
    }

}
