package com.bkgt.instaops

data class TrendItem(val title: String, val detail: String, val copy: String = "")

/**
 * Snapshot gathered on December 19, 2026 from public trend roundups
 * (SocialPilot, Chatfuel, NewEngen, Later, Metricool, SocialBee, Pallyy).
 * Trends live about 2-3 weeks: always check the little up-arrow next to a sound inside Instagram.
 */
object TrendsData {
    const val AS_OF = "December 19, 2026"

    val sounds = listOf(
        TrendItem(
            "Deck The Halls (Jazz) — Global Genius",
            "Holiday sound that peaked in early December.",
            "Deck The Halls Global Genius"
        ),
        TrendItem(
            "December Magic — Peaceful Reveries",
            "Rising in December: calm, wintry mood. Good for cozy / reset clips.",
            "December Magic Peaceful Reveries"
        ),
        TrendItem(
            "Christmas Vibes — AndrisMusic",
            "Bright, feel-good holiday track listed in early December.",
            "Christmas Vibes AndrisMusic"
        ),
        TrendItem(
            "Mambo No. 5 — Lou Bega",
            "Used for the 'Copy the Elf' trend.",
            "Mambo No. 5 Lou Bega"
        ),
        TrendItem(
            "Coming Up Roses — Harry Styles",
            "Used for the year-in-review trend 'I feel like I haven't done much this year'.",
            "Coming Up Roses Harry Styles"
        ),
        TrendItem(
            "Housewife — Tate McRae",
            "Confident, playful sound that was gaining attention in October.",
            "Housewife Tate McRae"
        ),
        TrendItem(
            "Love Me — JMSN",
            "Showed up in a mid-November viral songs list.",
            "Love Me JMSN"
        ),
    )

    val formats = listOf(
        TrendItem("\"What do you want for Christmas? Me:\"", "One beat per item, made to be screenshotted and sent. Works with a drink, an outfit or a place."),
        TrendItem("\"Copy the Elf\"", "Elf poses to an upbeat sound. Easy for a try-on or a mirror clip."),
        TrendItem("The \"I'm With You\" slow-motion moment", "Slow motion, one emotional beat, no fixed sound. One example passed 6.7M views."),
        TrendItem("\"A girl's version of GTA 6\"", "Still alive in mid-December."),
        TrendItem("\"Where did all your money go?\"", "Question on screen, then show the answer (outfits, drinks, shopping)."),
        TrendItem("\"What languages do you speak?\"", "Quick, talk-to-camera format."),
        TrendItem("Vlogmas: Day X of 24", "Daily mini-vlog series until Christmas."),
        TrendItem("Year in review: \"I feel like I haven't done much this year\"", "Feel-good recap, works for any niche, until early January."),
        TrendItem("Drink review \"10/10\"", "Evergreen US format: a cup, a rating on screen, one-line reaction. Matches your Stanley / Dr Pepper clips."),
    )

    val moments = listOf(
        TrendItem("Dec 25: Christmas Day", "US, UK and Canada. Post holiday content on the 23rd-24th, not on the day itself."),
        TrendItem("Dec 26: Boxing Day", "UK and Canada: sales and 'outfit I bought' content."),
        TrendItem("Dec 31: New Year's Eve", "Recap and 'new era' content."),
        TrendItem("Jan 1+: new year, new era", "Resolutions, 'soft launch of 2027', fresh-start looks."),
    )

    val captionFormats = TrendItem(
        "What works on captions right now",
        "Short, lowercase and a little unserious, built on formats like POV, not me, it's giving, in my ___ era, soft launch, core memory and main character. Evergreen tags (use 1-2): #trending #explorepage #reels #ootd #vibes",
    )

    val captions = listOf(
        "pov: you found the page everyone keeps sending each other 👀 link in my highlights 🔗",
        "not me romanticizing my morning drink again ☕ more in my highlights 🔗",
        "it's giving cozy girl era 🤍 link in my highlights 🔗",
        "in my holiday era 🎄✨ new stuff in my highlights",
        "main character energy, but make it december 💫 link in my highlights 🔗",
        "core memory unlocked 📸 the rest is in my highlights 🔗",
        "rating every drink i try out of 10 🥤 tell me what to try next",
        "what do you want for christmas? me: …you know where the link is 🔗",
        "soft launch of my december 🕯️ full version in my highlights 🔗",
        "ok but be honest, 10/10 or 9/10? 👇",
        "this is your sign to treat yourself today ✨ link in my highlights 🔗",
        "no thoughts, just vibes ☁️ highlights have the link",
        "plot twist: it's the best thing i've tried this week 🥤 10/10",
        "vlogmas, day whatever 🎄 link's in my highlights if you want more",
        "dear santa, i can explain 😇 link in my highlights 🔗",
        "new year, new era ✨ ready? link in my highlights 🔗",
    )
}
