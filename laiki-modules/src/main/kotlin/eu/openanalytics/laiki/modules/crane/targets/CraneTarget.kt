/*
 * laiki-modules
 *
 * Copyright (C) 2024-2025 Open Analytics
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
package eu.openanalytics.laiki.modules.crane.targets

import eu.openanalytics.laiki.api.LaikiJsonObject
import eu.openanalytics.laiki.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.api.LaikiSource
import eu.openanalytics.laiki.api.LaikiSpec
import eu.openanalytics.laiki.api.LaikiTarget
import eu.openanalytics.laiki.api.LaikiTargetMetadata
import eu.openanalytics.laiki.api.LaikiValidationException
import eu.openanalytics.laiki.api.assertType
import eu.openanalytics.laiki.api.laiki
import eu.openanalytics.laiki.modules.crane.CraneReport
import kotlin.collections.iterator

class CraneTarget(spec: LaikiSpec, metadata: LaikiTargetMetadata) : LaikiTarget(metadata, spec) {

    private val repositories: Map<String, ArrayList<LaikiJsonObject>>
    private val baseConfig: LaikiJsonObject

    init {
        val s = spec.getSpec()
        baseConfig = s.getObjectOrError("base-config")
        val app = baseConfig.getObjectOrError("app")
        repositories = app.getListOrError("repositories").assertType<LaikiJsonObject>("object").associate {
            it.getStringOrError("name") to arrayListOf()
        }
    }

    fun addReport(repository: String, report: LaikiJsonObject, src: LaikiSource) {
        val repo = repositories[repository] ?: throw LaikiValidationException("No repository '$repository' defined in Crane")
        if (repo.any { it.getStringOrError("name").equals(report.getStringOrError("name"), true) }) {
            throw LaikiValidationException("A report with name '${report.getStringOrError("name")}' already exists in repository '$repository'")
        }
        laiki.output.addResource(report.getStringOrError("name"), "CraneReport", metadata, src)
        repo.add(report)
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

    fun createConfig(): LaikiJsonObject {
        val result = baseConfig.toMutable()
        val repositoriesJson = result.getObjectOrError("app").getListOrError("repositories").assertType<LaikiMutableJsonObject>("object")

        for ((targetRepository, reports) in repositories) {
            for (repository in repositoriesJson) {
                if (repository.getStringOrError("name") == targetRepository) {
                    repository.getOrCreateList("paths").addAll(reports)
                    break
                }
            }
        }

        return result
    }

}
