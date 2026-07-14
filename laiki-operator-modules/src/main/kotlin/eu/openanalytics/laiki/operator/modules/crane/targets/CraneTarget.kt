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

class CraneTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val repositories: LaikiMutableJsonObject
    private val baseConfig: LaikiJsonObject

    init {
        val s = spec.getSpec()
        baseConfig = s.getObjectOrError("base-config")
        val app = baseConfig.getObjectOrError("app")
        repositories = app.getObjectOrError("repositories").toMutable()
    }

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

    fun addDataVolume(name: String, dataVolume: LaikiJsonObject, src: LaikiSource) {
        if (repositories.containsKey(name)) {
            throw LaikiValidationException("A repository with name '${name}' already exists")
        }
        laiki.output.addResource(name, "CraneDataVolume", metadata, src)

        repositories.add(name, dataVolume)
    }

    fun createConfig(): LaikiJsonObject {
        val result = baseConfig.toMutable()
        result.getOrCreateObject("app").replace("repositories", repositories)
        return result
    }

}
