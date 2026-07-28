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
import eu.openanalytics.laiki.operator.modules.aws.preprocessors.ShinyProxyAppGetMostRecentTagFromEcr

/**
 * Bootstrap class for the AWS module, registering AWS-specific pre-processors.
 *
 * This module extends the Laiki operator with AWS-specific functionality,
 * specifically the ability to automatically retrieve the most recent container
 * image tag from Amazon ECR for ShinyProxy applications.
 *
 * @see LaikiModuleBootstrap
 * @see ShinyProxyAppGetMostRecentTagFromEcr
 */
class Bootstrap : LaikiModuleBootstrap {

    /**
     * Register AWS-specific pre-processors with the Laiki container.
     *
     * This method registers the ShinyProxyAppGetMostRecentTagFromEcr pre-processor
     * so that it can process ShinyProxyApp resources during the pre-processing phase.
     *
     * @param laikiContainer The Laiki container to register components with
     */
    override fun bootstrap(laikiContainer: LaikiContainer, laikiRuntimeContainer: LaikiRuntimeContainer) {
        laikiContainer.registerPreProcessor(CT(), ShinyProxyAppGetMostRecentTagFromEcr())
    }

    override fun name() = "AWS"

}
