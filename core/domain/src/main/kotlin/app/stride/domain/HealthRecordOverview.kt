package app.stride.domain

/** Counts source records, not measurements or deduplicated activity totals. */
data class HealthRecordPage(val count: Int, val nextToken: String?)
data class HealthRecordCount(val count: Int, val truncated: Boolean)

suspend fun countHealthRecords(
    maxPages: Int = 20,
    checkAccess: suspend () -> Unit,
    readPage: suspend (String?) -> HealthRecordPage,
): HealthRecordCount {
    require(maxPages > 0)
    var token: String? = null
    var count = 0
    val seen = mutableSetOf<String>()
    repeat(maxPages) {
        checkAccess()
        val page = readPage(token)
        require(page.count >= 0)
        count = Math.addExact(count, page.count)
        checkAccess()
        token = page.nextToken?.takeIf { it.isNotEmpty() }
        if (token == null) return HealthRecordCount(count, false)
        check(seen.add(token!!)) { "Repeated Health Connect page token" }
    }
    return HealthRecordCount(count, true)
}
