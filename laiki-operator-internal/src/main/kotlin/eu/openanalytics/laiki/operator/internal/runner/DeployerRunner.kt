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

class DeployerRunner(private val container: Container) {

    suspend fun run(targets: Targets) = runCatching {
        for (type in container.getTargetTypes().values) {
            deploy(type, container, targets).orThrow()
        }
    }

    private suspend fun <T : LaikiTarget> deploy(type: Type<T>, container: Container, targets: Targets): Result<Unit> = runCatching {
        val laikiTargets = targets.get(type) ?: return Result.success()
        val deployer = container.getDeployer(type) ?: return Result.error("No deployer for target type '${type.name}")
        for (target in laikiTargets) {
            deployer.deploy(target).orThrow { "Error deploying target for type: '${type.name}': ${it.message}" }
        }
    }

}
