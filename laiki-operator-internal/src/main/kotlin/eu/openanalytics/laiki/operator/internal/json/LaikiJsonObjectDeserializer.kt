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

import tools.jackson.core.JsonParser
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.deser.std.StdDeserializer


/**
 * Jackson deserializer that converts JSON objects to [LaikiJsonObjectImpl] instances.
 *
 * This deserializer is registered with the Jackson ObjectMapper to automatically
 * convert JSON objects from YAML parsing into Laiki's internal JSON object representation.
 * It preserves the path information during deserialization for better error reporting.
 *
 * @see LaikiJsonObjectImpl The type this deserializer creates
 * @see LaikiJsonObject The API interface this implementation follows
 */
internal class LaikiJsonObjectDeserializer : StdDeserializer<LaikiJsonObjectImpl>(LaikiJsonObjectImpl::class.java) {

    /**
     * Deserializes a JSON object into a [LaikiJsonObjectImpl] instance.
     *
     * @param jsonParser The parser to read JSON from
     * @param deserializationContext The context for deserialization
     * @return A new [LaikiJsonObjectImpl] instance
     */
    override fun deserialize(jsonParser: JsonParser, deserializationContext: DeserializationContext): LaikiJsonObjectImpl {
        val node = deserializationContext.readValue(jsonParser, object : TypeReference<LinkedHashMap<String, Any>>() {})
        return LaikiJsonObjectImpl(node, jsonParser.streamReadContext().pathAsPointer().toString())
    }

}
