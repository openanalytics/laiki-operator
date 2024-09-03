package eu.openanalytics.laiki.api

data class LaikiSource(val file: String? = null, val resourceType: String? = null, val workflow: String? = null) {

    fun location(): String {
        if (file != null) {
            return "file://${file}"
        }
        return "unknown location"
    }

    override fun toString(): String {
        var res = "location: '${location()}'"
        if (resourceType != null) {
            res += ", type: '$resourceType'"
        }
        if (workflow != null) {
            res += ", using workflow: '$workflow'"
        }
        return res
    }

}
