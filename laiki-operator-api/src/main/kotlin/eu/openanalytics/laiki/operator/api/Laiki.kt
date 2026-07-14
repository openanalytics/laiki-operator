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

interface Laiki {

    fun createJsonObject(data: Map<String, Any>): LaikiJsonObject

    fun <T> createJsonList(data: List<T>): LaikiJsonList<T>

    fun createMutableJsonObject(data: Map<String, Any>): LaikiMutableJsonObject

    fun <T> createMutableJsonList(data: List<T>): LaikiMutableJsonList<T>

    fun parseJsonPatch(json: String): LaikiJsonList<LaikiJsonObject>

    fun writeJson(data: Any): String

    suspend fun run()

    val output: LaikiOutput

}

lateinit var laiki: Laiki
