package app.stride.domain
import org.junit.Assert.*
import org.junit.Test

class MessageDraftTest {
 @Test fun preservesMultilineContent() { assertEquals("Hello\nteam!",MessageDraft.normalize("  Hello\nteam!  ")) }
 @Test fun acceptsBoundary() { assertEquals(1000,MessageDraft.normalize("a".repeat(1000)).length) }
 @Test(expected=IllegalArgumentException::class) fun rejectsBlank() { MessageDraft.normalize(" \n\t ") }
 @Test(expected=IllegalArgumentException::class) fun rejectsOversize() { MessageDraft.normalize("a".repeat(1001)) }
}
