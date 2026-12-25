package app.stride.domain

data class TaskLink(val title:String,val place:String,val route:String,val icon:Int,val terms:String)
object Tasks {
    val all=listOf(
        TaskLink("Today and weekly goal","Today","today",0,"save track week workout streak active days rest no data xp level days run badge milestone daily face-off play round win versus call guess predict tomorrow"),
        TaskLink("The Relay","Relay","relay",14,"baton leg postcard route run kilometres km distance rest days settings friends together start cancel"),
        TaskLink("Your circle","Home","home",0,"together friends load sleep steps favourite overview"),
        TaskLink("Sleep and steps history","Health","analytics",1,"chart days average usual range walking"),
        TaskLink("Import steps or sleep","Health, Data and permissions","health/data",1,"connect sync google fitbit xp records"),
        TaskLink("Add a friend","Compare","squads",2,"friends invite username people"),
        TaskLink("Friend requests","Compare","requests",2,"friends request accept decline block invitations"),
        TaskLink("Compare friends","Compare","compete",3,"compare with a friend group share zones cardio load deep rem steps hrv sleep exercise resting pulse heart rate xp average week day month"),
        TaskLink("Challenge everyone","Compare, Challenges","challenges",3,"xp leaderboard rank steps km distance sleep complete goal earn friends group"),
        TaskLink("Start a 1-on-1 challenge","Compare, Challenges","challengeDuels",3,"friends duel invite compete"),
        TaskLink("Saved health history","Health, Data and permissions","health/saved",1,"open charts snapshot sleep steps totals"),
        TaskLink("Health permissions","Health, Data and permissions","settings/health",1,"privacy allow disconnect delete reset xp"),
        TaskLink("Account and sign-in","Profile","profile/account",4,"settings google login email profile username password sign out register"),
        TaskLink("Notifications and daily reminder","Profile","profile",8,"notification alert remind challenge"),
        TaskLink("Theme and motion","Profile","appearance",6,"change theme color colour dark light mono accessibility animations"),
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
