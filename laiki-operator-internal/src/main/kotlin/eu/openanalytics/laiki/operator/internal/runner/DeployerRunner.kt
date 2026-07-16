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
package eu.openanalytics.laiki.operator.internal.runner

import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.Type
import eu.openanalytics.laiki.operator.api.error
import eu.openanalytics.laiki.operator.api.orThrow
import eu.openanalytics.laiki.operator.api.success
import eu.openanalytics.laiki.operator.internal.Container
import eu.openanalytics.laiki.operator.internal.Targets

/**
 * Executes deployers for all registered target types.
 *
 * Deploys all targets of each registered target type by invoking the corresponding
 * deployer. This is the final step in the Laiki workflow, where all generated
 * targets are actually deployed to their destinations (e.g., Kubernetes, cloud infrastructure).
 *
 * @param container The container containing deployer configurations
 */
class DeployerRunner(private val container: Container) {

    /**
     * Runs deployers for all target types.
     *
     * Iterates through all target types and invokes the registered deployer
     * for each target of that type. This is the final step in the Laiki workflow.
     *
     * @param targets The targets registry containing all created targets
     * @return A [Result] indicating success or containing error information
     */
    suspend fun run(targets: Targets) = runCatching {
        for (type in container.getTargetTypes().values) {
            deploy(type, container, targets).orThrow()
        }
    }

    /**
     * Deploys all targets of a specific type.
     *
     * Retrieves the deployer for the given target type and invokes it for each
     * target of that type. Deployers are responsible for creating actual infrastructure
     * resources based on the target definitions.
     *
     * @param type The target type to deploy
     * @param container The container for accessing deployers and targets
     * @param targets The targets registry containing all created targets
     * @return A [Result] indicating success or containing error information
     */
    private suspend fun <T : LaikiTarget> deploy(type: Type<T>, container: Container, targets: Targets): Result<Unit> = runCatching {
        val laikiTargets = targets.get(type) ?: return Result.success()
        val deployer = container.getDeployer(type) ?: return Result.error("No deployer for target type '${type.name}")
        for (target in laikiTargets) {
            deployer.deploy(target).orThrow { "Error deploying target for type: '${type.name}': ${it.message}" }
        }
    }

}
