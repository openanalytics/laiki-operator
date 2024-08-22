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
package eu.openanalytics.laiki.modules.crane

import eu.openanalytics.laiki.api.LaikiDeployer
import eu.openanalytics.laiki.api.success
import eu.openanalytics.laiki.modules.LaikiModules
import eu.openanalytics.laiki.modules.forceServerSideApply
import io.fabric8.kubernetes.api.model.ConfigMap
import io.fabric8.kubernetes.api.model.ConfigMapBuilder

class CraneDeployer : LaikiDeployer<CraneTarget>() {

    override suspend fun deploy(target: CraneTarget): Result<Unit> = runCatching {
        val config = target.createConfig()
        val newHash = config.hash()

        val existingConfigMap = LaikiModules.k8sClient.configMaps().inNamespace(target.metadata.namespace).withName(target.metadata.name).get()
        if (existingConfigMap != null) {
            val oldHash = existingConfigMap.metadata.labels["laiki.openanalytics.eu/crane-configmap-hash"]
            if (oldHash == newHash) {
                return Result.success()
            }
        }

        // @formatter:off
        val configMapDefinition: ConfigMap = ConfigMapBuilder()
            .withNewMetadata()
                .withNamespace(target.metadata.namespace)
                .withName(target.metadata.name)
                .withLabels<String, String>(mapOf("laiki.openanalytics.eu/crane-configmap-hash" to newHash))
            .endMetadata()
            .addToData("application.yml", LaikiModules.objectMapper.writeValueAsString(target.createConfig()))
            .build()
        // @formatter:on

        LaikiModules.k8sClient.configMaps().resource(configMapDefinition).forceServerSideApply()

        LaikiModules.k8sClient.apps().deployments().inNamespace(target.metadata.namespace).withName(target.metadata.name).rolling().restart()
    }

}
