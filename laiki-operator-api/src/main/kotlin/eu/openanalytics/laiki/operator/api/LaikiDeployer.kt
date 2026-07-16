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
 * Base class for deployers that deploy targets to their final destination.
 *
 * Deployers are responsible for the actual deployment of targets (e.g., creating Kubernetes deployments,
 * pushing to ShinyProxy, etc.). Each deployer handles one specific target type.
 *
 * Subclass this to implement deployment logic for custom target types.
 *
 * @param T The type of target this deployer handles
 */
abstract class LaikiDeployer<T : LaikiTarget> {

    /**
     * Deploys a target to its destination.
     *
     * This is the main entry point for deployment logic. Implement this to define
     * how your target type is actually deployed to the runtime environment.
     *
     * @param target The target to deploy
     * @return A [Result] indicating success or failure
     */
    abstract suspend fun deploy(target: T): Result<Unit>

}
