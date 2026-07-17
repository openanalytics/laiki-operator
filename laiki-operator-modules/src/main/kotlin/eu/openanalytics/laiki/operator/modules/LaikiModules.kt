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
package eu.openanalytics.laiki.operator.modules

import io.fabric8.kubernetes.client.KubernetesClient
import io.fabric8.kubernetes.client.KubernetesClientBuilder
import tools.jackson.dataformat.yaml.YAMLMapper
import tools.jackson.module.kotlin.kotlinModule

/**
 * Global singleton providing shared infrastructure for the Laiki operator modules.
 *
 * This object provides access to common infrastructure components used throughout
 * all Laiki operator modules, including the Kubernetes client and YAML processing
 * utilities.
 *
 * ## Components
 *
 * - **k8sClient**: Shared Kubernetes client instance for cluster operations
 * - **objectMapper**: YAML mapper configured for Kotlin serialization
 *
 * ## Usage
 *
 * Modules use this singleton to access the Kubernetes cluster and process configuration
 * data. The singleton is lazily initialized and should be closed on shutdown via [close].
 *
 * @see k8sClient The Kubernetes client instance
 * @see objectMapper YAML mapper for configuration processing
 */
object LaikiModules {

    private val lazyK8sClient = lazy { KubernetesClientBuilder().build() }

    /**
     * The shared Kubernetes client instance.
     *
     * This client is used by modules to interact with the Kubernetes cluster for
     * operations like creating resources, querying status, and watching events.
     *
     * @see io.fabric8.kubernetes.client.KubernetesClient
     */
    val k8sClient: KubernetesClient by lazyK8sClient

    /**
     * Closes the Kubernetes client and releases associated resources.
     *
     * This method should be called during application shutdown to properly
     * close the Kubernetes client connection and free up resources.
     */
    fun close() {
        if (lazyK8sClient.isInitialized()) {
            k8sClient.close()
        }
    }

    /**
     * YAML mapper configured for Kotlin serialization.
     *
     * This mapper is used throughout the modules to parse and generate YAML
     * configuration files. It is pre-configured with the Kotlin module for
     * proper Kotlin-specific serialization behavior.
     *
     * @see YAMLMapper
     */
    val objectMapper: YAMLMapper = YAMLMapper.builder().addModule(kotlinModule()).build()

}
