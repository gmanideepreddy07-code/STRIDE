package app.stride.domain

data class TaskLink(val title:String,val place:String,val route:String,val icon:Int,val terms:String)
object Tasks {
    val all=listOf(
        TaskLink("Import steps or sleep","Health · Import","analytics",1,"connect sync google fitbit xp records"),
        TaskLink("Add a friend","Friends · My friends","squads",2,"invite username people"),
        TaskLink("Friend requests","Friends · Requests","requests",2,"request accept decline block invitations"),
        TaskLink("Compare friends","Compare","compete",3,"compare with a friend group share zones cardio load deep rem steps hrv sleep exercise resting pulse heart rate xp average week day month"),
        TaskLink("Start a 1-on-1 challenge","Compare · Challenges","challengeDuels",3,"duel invite compete"),
        TaskLink("Group chats","Friends · Groups","groups",2,"room squad message chat"),
        TaskLink("Group challenges","Compare · Challenges","cupRooms",3,"room cup tournament team competition"),
        TaskLink("Saved health history","Health · Saved","health/saved",1,"open charts snapshot sleep steps totals"),
        TaskLink("Health permissions","Health · Access","settings/health",1,"privacy allow disconnect delete reset xp"),
        TaskLink("Account and sign-in","Profile","profile/account",4,"settings google login email profile username password sign out register"),
        TaskLink("Themes and motion","Profile","appearance",6,"change theme color colour dark light mono accessibility animations"),
        TaskLink("Reorder tabs","Profile","settings/navigation",7,"navigation order menu"),
        TaskLink("What’s new","Profile","profile/updates",8,"version update recent release"),
        TaskLink("Demo and local drafts","Profile","samples",4,"sample quest builder studio offline")
    )
    fun find(input:String):List<TaskLink> {
        val parts=input.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }
        return all.filter { t ->
            val words=(t.title+" "+t.place+" "+t.terms).lowercase()
            parts.all { it in words }
        }.sortedByDescending { t -> parts.count { it in t.title.lowercase() } }
    }
}
