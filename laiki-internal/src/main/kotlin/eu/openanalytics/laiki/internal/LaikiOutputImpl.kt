/*
 * laiki-internal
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
package eu.openanalytics.laiki.internal

import eu.openanalytics.laiki.api.LaikiOutput
import eu.openanalytics.laiki.api.LaikiTarget
import java.time.LocalTime
import java.time.format.DateTimeFormatter


class LaikiOutputImpl : LaikiOutput {

    override fun info(target: LaikiTarget, message: String) = synchronized(this) {
        write(" ".repeat(9) + "[Target type: '${target.metadata.targetType}', namespace: '${target.metadata.namespace}', name: '${target.metadata.name}']: $message")
    }

    override fun info(message: String) = synchronized(this) {
        write(" ".repeat(9) + message)
    }

    override fun stage(message: String) = synchronized(this) {
        emptyLine()
        write(message)
    }

    override fun fatal(message: String) = synchronized(this) {
        emptyLine()
        write(" ".repeat(9) + "Fatal: $message")
    }

    override fun fatal(cause: Throwable, message: String) = synchronized(this) {
        emptyLine()
        write(" ".repeat(9) + "Fatal: $message")
        cause.printStackTrace(System.out)
    }

    override fun warn(message: String) {
        emptyLine()
        write(" ".repeat(9) + "Warn: $message")
        emptyLine()
    }

    private fun write(message: String) {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS")
        println("${LocalTime.now().format(formatter)} $message")
    }

    private fun emptyLine() = println()

}
