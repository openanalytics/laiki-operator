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
package eu.openanalytics.laiki.operator.internal.json

import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.SerializationFeature
import tools.jackson.dataformat.yaml.YAMLMapper
import java.math.BigInteger
import java.security.MessageDigest

/**
 * Generates a SHA-1 hash for YAML-serializable content.
 *
 * Converts the input to a canonical YAML representation (with ordered keys) and
 * computes a SHA-1 hash of the resulting string. This can be used to uniquely
 * identify configuration content that should be treated as identical if they
 * produce the same YAML representation. This is useful for caching or detecting
 * configuration changes.
 *
 * @param input The YAML-serializable object to hash
 * @return A SHA-1 hash string representation
 */
internal fun yamlHash(input: Any): String {
    val objectMapper: ObjectMapper = YAMLMapper.builder()
        .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true)
        .build()
    // first convert to map, those ordering does not happen on other types (such as the internal Laiki types)
    val asMap = objectMapper.convertValue(input, MutableMap::class.java)
    val yaml = objectMapper.writeValueAsString(asMap)

    // create SHA1 hash
    val digest = MessageDigest.getInstance("SHA-1")
    digest.reset()
    digest.update(yaml.toByteArray(Charsets.UTF_8))
    return String.format("%040x", BigInteger(1, digest.digest()))
}
