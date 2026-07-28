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

import eu.openanalytics.laiki.operator.api.LaikiJsonList
import tools.jackson.core.JsonParser
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.deser.std.StdDeserializer

/**
 * Jackson deserializer that converts JSON arrays to [LaikiJsonListImpl] instances.
 *
 * This deserializer is registered with the Jackson ObjectMapper to automatically
 * convert JSON arrays from YAML parsing into Laiki's internal JSON list representation.
 * It preserves the path information during deserialization for better error reporting.
 *
 * @see LaikiJsonListImpl The type this deserializer creates
 */
internal class LaikiJsonListDeserializer : StdDeserializer<List<Any>>(List::class.java) {

    /**
     * Deserializes a JSON list into a [LaikiJsonListImpl] instance.
     *
     * @param jsonParser The parser to read JSON from
     * @param deserializationContext The context for deserialization
     * @return A new [LaikiJsonListImpl] instance
     */
    override fun deserialize(jsonParser: JsonParser, deserializationContext: DeserializationContext): LaikiJsonList<Any> {
        val node = deserializationContext.readValue(jsonParser, object : TypeReference<ArrayList<Any>>() {})
        return LaikiJsonListImpl(node, jsonParser.streamReadContext().pathAsPointer().toString())
    }

}
