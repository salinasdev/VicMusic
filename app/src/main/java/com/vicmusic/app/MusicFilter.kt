package com.vicmusic.app

internal object MusicFilter {
    private val unwanted = Regex("""(?i)\b(full (concert|album|show|set|performance)|concert (full|complete)|concierto (completo|íntegro)|álbum completo|album completo|dj set|megamix|medley|compilation|recopilaci[oó]n|greatest hits|official (music )?video|music video|video oficial|videoclip|video clip|live (at|from|in)|en directo|en vivo|interview|entrevista|reaction|reacci[oó]n|podcast|documentary|documental|karaoke|1 hour|10 hours|nonstop|non-stop)\b""")
    fun titleAllowed(title:String)=title.isNotBlank() && !unwanted.containsMatchIn(title)
    fun accept(t:Track)=t.durationSeconds in 60L..600L && titleAllowed(t.title)
}
