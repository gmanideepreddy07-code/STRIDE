package app.stride.domain

/** Limits local chat composition without making delivery or moderation claims. */
object MessageDraft {
    const val MAX_LENGTH = 1000
    fun normalize(body: String): String = body.trim().also {
        require(it.isNotEmpty()) { "Write a message first." }
        require(it.length <= MAX_LENGTH) { "Keep messages within $MAX_LENGTH characters." }
    }
}
