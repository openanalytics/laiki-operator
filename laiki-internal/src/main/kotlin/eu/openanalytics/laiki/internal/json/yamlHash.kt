/*
 * laiki-internal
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
package eu.openanalytics.laiki.internal.json

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.math.BigInteger
import java.security.MessageDigest

internal fun yamlHash(input: Any): String {
    val objectMapper = ObjectMapper(YAMLFactory())
    objectMapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true)
    // first convert to map, those ordering does not happen on other types (such as the internal Laiki types)
    val asMap = objectMapper.convertValue(input, MutableMap::class.java)
    val yaml = objectMapper.writeValueAsString(asMap)

    // create SHA1 hash
    val digest = MessageDigest.getInstance("SHA-1")
    digest.reset()
    digest.update(yaml.toByteArray(Charsets.UTF_8))
    return String.format("%040x", BigInteger(1, digest.digest()))
}
