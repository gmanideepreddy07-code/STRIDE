package app.stride.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class HealthRecordOverviewTest {
    @Test fun pagesUntilEmptyToken() = runBlocking {
        val tokens = mutableListOf<String?>()
        val result = countHealthRecords(checkAccess = {}, readPage = {
            tokens += it
            if (it == null) HealthRecordPage(100, "next") else HealthRecordPage(3, "")
        })
        assertEquals(listOf(null, "next"), tokens)
        assertEquals(HealthRecordCount(103, false), result)
    }
    @Test fun boundIsExplicit() = runBlocking {
        var calls = 0
        val result = countHealthRecords(2, {}, { HealthRecordPage(100, "${++calls}") })
        assertEquals(HealthRecordCount(200, true), result)
    }
    @Test fun emptyIsZeroRecords() = runBlocking {
        assertEquals(HealthRecordCount(0, false), countHealthRecords(checkAccess = {}, readPage = { HealthRecordPage(0, null) }))
    }
    @Test(expected = SecurityException::class) fun revocationAfterReadDiscardsResult(): Unit = runBlocking {
        var allowed = true
        countHealthRecords(checkAccess = { if (!allowed) throw SecurityException() }, readPage = {
            allowed = false
            HealthRecordPage(4, null)
        })
        Unit
    }
    @Test(expected = IllegalStateException::class) fun repeatedTokenFails(): Unit = runBlocking {
        countHealthRecords(checkAccess = {}, readPage = { HealthRecordPage(1, "same") })
        Unit
    }
}
