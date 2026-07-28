/*
 * laiki-operator-internal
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
package eu.openanalytics.laiki.operator.internal

import eu.openanalytics.laiki.operator.api.LaikiInternalException
import kotlin.math.max

/**
 * Renders tabular data with consistent formatting.
 *
 * @param header The column headers for the table
 * @param groupBy The column name to sort and group rows by
 */
class Table(private val header: List<String>, private val groupBy: String) {

    val rows = arrayListOf<List<String>>()

    fun addRow(row: List<String>) {
        if (row.size != header.size) {
            throw LaikiInternalException("Row has invalid size")
        }
        rows.add(row)
    }

    fun render(): String {
        val groupByIndex = header.indexOf(groupBy)
        val groupedRows = rows.sortedBy { it[groupByIndex] }
        val sizes = if (rows.isEmpty()) {
            header.indices.map { i -> header[i].length }
        } else {
            header.indices.map { i -> max(header[i].length, rows.maxOf { it[i].length }) }
        }

        return buildString {
            appendLine(header.zip(sizes).map { (column, size) -> column.padEnd(size) }.joinToString("|", "|", "|") { " $it " })
            appendLine(sizes.map { size -> "-".repeat(size) }.joinToString("|", "|", "|") { " $it " })
            for (row in groupedRows) {
                appendLine(row.zip(sizes).map { (column, size) -> column.padEnd(size) }.joinToString("|", "|", "|") { " $it " })
            }
        }
    }

}
