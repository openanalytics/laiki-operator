/*
 * laiki-modules
 *
 * Copyright (C) 2024 Open Analytics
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
package eu.openanalytics.laiki.modules.shinyproxy

import eu.openanalytics.laiki.api.LaikiDeployer
import eu.openanalytics.laiki.modules.LaikiModules
import io.fabric8.kubernetes.api.model.GenericKubernetesResourceBuilder

class ShinyProxyDeployer : LaikiDeployer<ShinyProxyTarget>() {

    override fun deploy(target: ShinyProxyTarget): Result<Unit> = runCatching {

        // @formatter:off
        val shinyProxy = GenericKubernetesResourceBuilder()
            .withNewMetadata()
                .withNamespace(target.metadata.namespace)
                .withName(target.metadata.name)
            .endMetadata()
            .withKind("ShinyProxy")
            .withApiVersion("openanalytics.eu/v1")
            .addToAdditionalProperties("spec", target.createConfig())
            .build()
        // @formatter:on

        LaikiModules.k8sClient.genericKubernetesResources("openanalytics.eu/v1", "ShinyProxy").resource(shinyProxy).serverSideApply()
    }

}
