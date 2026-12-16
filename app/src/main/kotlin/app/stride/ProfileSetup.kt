package app.stride

internal object ProfileSetup {
    private val names = listOf("Falcon", "Otter", "Lynx", "Robin", "Panda", "Koala", "Orca", "Raven")

    // Insert only. A second device may finish onboarding between the read and insert.
    suspend fun <T:Any> ensure(read:suspend () -> T?, create:suspend (String,String) -> T):T {
        read()?.let { return it }
        repeat(4) { attempt ->
            val name = names.random()
            val suffix = java.util.UUID.randomUUID().toString().take(8)
            try {
                return create(name.lowercase()+"_"+suffix, name+" "+suffix.take(3).uppercase())
            } catch (e:OnlineFailure) {
                if(e.status != 409) throw e
                read()?.let { return it }
                if(attempt == 3) throw e
            }
        }
        error("Profile setup exhausted")
    }
}
