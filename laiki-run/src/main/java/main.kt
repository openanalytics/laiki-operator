package eu.openanalytics.laiki.run

import eu.openanalytics.laiki.api.laiki
import eu.openanalytics.laiki.internal.LaikiImpl

suspend fun main() {
    laiki = LaikiImpl()
    laiki.run()
}
