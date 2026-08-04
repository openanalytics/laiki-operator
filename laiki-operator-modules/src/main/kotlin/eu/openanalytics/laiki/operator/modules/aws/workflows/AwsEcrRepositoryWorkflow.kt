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
package eu.openanalytics.laiki.operator.modules.aws.workflows

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiTargets
import eu.openanalytics.laiki.operator.api.LaikiWorkflow
import eu.openanalytics.laiki.operator.modules.aws.AwsEcrRepository
import eu.openanalytics.laiki.operator.modules.aws.targets.AwsEcrRepositoryTarget

/**
 * Workflow that processes AWS ECR repository resources and adds them to a target.
 *
 * This workflow takes [AwsEcrRepository] resources and adds them to
 * [AwsEcrRepositoryTarget] objects for deployment.
 *
 * @see AwsEcrRepository The resource type this workflow processes
 * @see AwsEcrRepositoryTarget The target type this workflow creates
 */
class AwsEcrRepositoryWorkflow : LaikiWorkflow<AwsEcrRepository, AwsEcrRepositoryTarget>(CT<AwsEcrRepositoryWorkflow>()) {

    /**
     * Processes an ECR repository resource and adds it to the appropriate target.
     *
     * @param resource The ECR repository resource to process
     * @param targets The target collection to add the repository to
     * @return A result indicating success or failure
     */
    override fun process(resource: AwsEcrRepository, targets: LaikiTargets<AwsEcrRepositoryTarget>) = runCatching {
        targets.getMatchingTarget(resource).addAwsEcrRepository(resource.name, resource.metadata.src.copy(workflow = type))
    }

}
