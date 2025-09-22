package eu.openanalytics.laiki.internal

import eu.openanalytics.laiki.api.LaikiInternalException
import kotlin.math.max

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
