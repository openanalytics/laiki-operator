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

import eu.openanalytics.laiki.api.Laiki
import eu.openanalytics.laiki.api.LaikiJsonList
import eu.openanalytics.laiki.api.LaikiJsonObject
import eu.openanalytics.laiki.api.LaikiMutableJsonList
import eu.openanalytics.laiki.api.LaikiMutableJsonObject
import eu.openanalytics.laiki.internal.json.LaikiJsonListImpl
import eu.openanalytics.laiki.internal.json.LaikiJsonObjectImpl
import eu.openanalytics.laiki.internal.json.LaikiMutableJsonListImpl
import eu.openanalytics.laiki.internal.json.LaikiMutableJsonObjectImpl

class LaikiImpl : Laiki {

    override fun createJsonObject(data: Map<String, Any>): LaikiJsonObject {
        return LaikiJsonObjectImpl(data, "runtime")
    }

    override fun <T> createJsonList(data: List<T>): LaikiJsonList<T> {
        return LaikiJsonListImpl(data, "runtime")
    }

    override fun createMutableJsonObject(data: Map<String, Any>): LaikiMutableJsonObject {
        return LaikiMutableJsonObjectImpl(HashMap(data), "runtime")
    }

    override fun <T> createMutableJsonList(data: List<T>): LaikiMutableJsonList<T> {
        return LaikiMutableJsonListImpl(ArrayList(data), "runtime")
    }

}
