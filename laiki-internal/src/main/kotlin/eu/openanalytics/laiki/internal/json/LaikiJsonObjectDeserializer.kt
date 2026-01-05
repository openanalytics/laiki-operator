/*
 * laiki-internal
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
package eu.openanalytics.laiki.internal.json

import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.deser.std.StdDeserializer

internal class LaikiJsonObjectDeserializer : StdDeserializer<LaikiJsonObjectImpl>(LaikiJsonObjectImpl::class.java) {

    override fun deserialize(jsonParser: JsonParser, deserializationContext: DeserializationContext): LaikiJsonObjectImpl {
        val node = jsonParser.codec.readValue(jsonParser, object : TypeReference<LinkedHashMap<String, Any>>() {})
        return LaikiJsonObjectImpl(node, jsonParser.parsingContext.pathAsPointer().toString())
    }

}
