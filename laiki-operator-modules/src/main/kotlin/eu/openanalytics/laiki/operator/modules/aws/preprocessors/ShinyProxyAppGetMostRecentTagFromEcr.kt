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
package eu.openanalytics.laiki.operator.modules.aws.preprocessors

import eu.openanalytics.laiki.operator.api.CT
import eu.openanalytics.laiki.operator.api.LaikiPreProcessor
import eu.openanalytics.laiki.operator.api.LaikiPreProcessorConfig
import eu.openanalytics.laiki.operator.api.LaikiResource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.validationError
import eu.openanalytics.laiki.operator.modules.shinyproxy.ShinyProxyApp

class ShinyProxyAppGetMostRecentTagFromEcr : LaikiPreProcessor<ShinyProxyApp>(CT<ShinyProxyAppGetMostRecentTagFromEcr>(), "GetMostRecentTagFromEcr") {

    override fun process(resource: ShinyProxyApp, preProcessorConfigs: List<LaikiPreProcessorConfig<out LaikiPreProcessor<out LaikiResource>>>): Result<ShinyProxyApp> {
        val spec = resource.spec.getSpec()
        if (!spec.containsKey("container-image-most-recent-tag-from-ecr")) {
            return Result.success(resource)
        }

        if (spec.containsKey("container-image")) {
            return Result.Companion.validationError("Cannot specify both 'container-image' and 'container-image-most-recent-tag-from-ecr'")
        }

        // TODO replace stub by real logic here
        val res = spec.toMutable()
        res.add("container-image", "openanalytics/shinyproxy-shiny-renv-demo")

        return Result.success(ShinyProxyApp(LaikiSpec(res), resource.metadata))
    }

}
