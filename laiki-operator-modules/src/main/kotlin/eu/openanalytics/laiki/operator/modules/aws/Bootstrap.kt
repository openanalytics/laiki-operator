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
package eu.openanalytics.laiki.operator.modules.aws

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiContainer
import eu.openanalytics.laiki.operator.api.LaikiModuleBootstrap
import eu.openanalytics.laiki.operator.api.LaikiRuntimeContainer
import eu.openanalytics.laiki.operator.modules.aws.deployers.AwsEcrRepositoryDeployer
import eu.openanalytics.laiki.operator.modules.aws.targets.AwsEcrRepositoryTarget
import eu.openanalytics.laiki.operator.modules.aws.workflows.AwsEcrRepositoryWorkflow

/**
 * Bootstraps the AWS module for Laiki.
 *
 * Registers the AWS ECR resource type, target type, workflow, and deployer
 * with the Laiki container during module initialization.
 */
class Bootstrap : LaikiModuleBootstrap {

    /**
     * Registers AWS module components with the Laiki container.
     *
     * @param laikiContainer The container to register components with
     * @param laikiRuntimeContainer The runtime container for runtime state
     */
    override fun bootstrap(laikiContainer: LaikiContainer, laikiRuntimeContainer: LaikiRuntimeContainer) {
        laikiContainer.registerResourceType(CT(), ::AwsEcrRepository)
        laikiContainer.registerTargetType(CT(), ::AwsEcrRepositoryTarget)

        laikiContainer.registerWorkflow(CT(), CT(), AwsEcrRepositoryWorkflow())
        laikiContainer.registerDeployer(CT(), AwsEcrRepositoryDeployer())
    }

    override fun name() = "AWS"

}
