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
package eu.openanalytics.laiki.operator.modules.crane.targets

import eu.openanalytics.laiki.operator.api.LaikiJsonObject
import eu.openanalytics.laiki.operator.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.operator.api.LaikiSource
import eu.openanalytics.laiki.operator.api.LaikiSpec
import eu.openanalytics.laiki.operator.api.LaikiTarget
import eu.openanalytics.laiki.operator.api.LaikiTargetMetadata
import eu.openanalytics.laiki.operator.api.LaikiValidationException
import eu.openanalytics.laiki.operator.api.laiki
import eu.openanalytics.laiki.operator.modules.crane.CraneReport

/**
 * A Crane target that accumulates Crane report configurations.
 *
 * This target collects all Crane report configurations that match its selector
 * and generates a final Crane configuration with all repositories and reports.
 * It validates that report names are unique within each repository.
 *
 * @property spec The base Crane configuration template
 * @property metadata Metadata describing this target's identity and source
 * @see CraneDeployer Deployer that creates the ConfigMap for Crane
 */
class CraneTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val repositories: LaikiMutableJsonObject
    private val baseConfig: LaikiJsonObject

    init {
        val s = spec.getSpec()
        baseConfig = s.getObjectOrError("base-config")
        val app = baseConfig.getObjectOrError("app")
        repositories = app.getObjectOrError("repositories").toMutable()
    }

    /**
     * Add a Crane report to a specific repository.
     *
     * This function adds the report configuration to the specified repository
     * and validates that no report with the same name already exists in that repository.
     *
     * @param repository The repository to add the report to
     * @param report The report configuration to add
     * @param src The source location of this report definition
     * @throws LaikiValidationException if no repository with this name exists or if a report with the same name already exists
     * @see laiki.output.addResource Register the report as an output resource
     */
    fun addReport(repository: String, report: LaikiJsonObject, src: LaikiSource) {
        val repo = repositories.getObjectOrNull(repository)?.toMutable() ?: throw LaikiValidationException("No repository '$repository' defined in Crane")
        val paths = repo.getOrCreateObject("paths")
        if (paths.containsKey(report.getStringOrError("name"))) {
            throw LaikiValidationException("A report with name '${report.getStringOrError("name")}' already exists in repository '$repository'")
        }

        laiki.output.addResource(report.getStringOrError("name"), "CraneReport", metadata, src)

        paths.add(report.getStringOrError("name"), report)
        repo.replace("paths", paths)
        repositories.replace(repository, repo)
    }

    /**
     * Get the URL path to a Crane report.
     *
     * This function constructs the URL path that can be used to access the
     * Crane report after deployment. It respects the server context path
     * if configured.
     *
     * @param craneReport The CraneReport to get the URL for
     * @return The URL path to the report (e.g., "/mycontext/myrepo/myreport")
     */
    fun getUrlToReport(craneReport: CraneReport): String {
        // TODO support base-url?
        val contextPath = baseConfig.getObjectOrNull("server")?.getObjectOrNull("servlet")?.getStringOrNull("context-path")

        val url = if (contextPath != null) {
            "$contextPath/"
        } else {
            "/"
        }

        return url + craneReport.repository + "/" + craneReport.name
    }

    /**
     * Add a data volume configuration to the Crane target.
     *
     * This function adds a data volume that can be used by Crane reports.
     * The data volume configuration includes access control settings.
     *
     * @param name The name of the data volume
     * @param dataVolume The data volume configuration
     * @param src The source location of this data volume definition
     * @throws LaikiValidationException if a repository with this name already exists
     * @see laiki.output.addResource Register the data volume as an output resource
     */
    fun addDataVolume(name: String, dataVolume: LaikiJsonObject, src: LaikiSource) {
        if (repositories.containsKey(name)) {
            throw LaikiValidationException("A repository with name '${name}' already exists")
        }
        laiki.output.addResource(name, "CraneDataVolume", metadata, src)

        repositories.add(name, dataVolume)
    }

    /**
     * Create the final Crane configuration for this target.
     *
     * This function combines all accumulated repository and report configurations
     * into the final Crane configuration. The base configuration is preserved,
     * with only the repositories section populated with the collected data.
     *
     * @return The complete Crane configuration including all repositories and reports
     * @see CraneDeployer Uses this configuration for deployment
     */
    fun createConfig(): LaikiJsonObject {
        val result = baseConfig.toMutable()
        result.getOrCreateObject("app").replace("repositories", repositories)
        return result
    }

}
