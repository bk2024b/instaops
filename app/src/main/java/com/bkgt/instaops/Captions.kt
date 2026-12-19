package com.bkgt.instaops

object Captions {
    private val hooks = listOf(
        "POV: you finally found the page everyone keeps talking about 👀",
        "Not everyone gets to see this side of my day ✨",
        "Be honest, how many times did you watch this? 😂",
        "Day in my life, but make it cinematic 🎬",
        "Tell me you're new here without telling me you're new here",
        "This one took way too many takes 😅",
        "Your daily dose of main character energy 💫",
        "Wait for the end, you'll see why 👇",
    )

    private val bodies = listOf(
        "New content is live and I'm so excited to share it with you.",
        "I've been working on something special and today's the day.",
        "Behind the scenes of my week. You asked, so here it is.",
        "Small moments, big mood. Save this for later.",
        "Thank you for all the love on the last reel, it means a lot.",
        "Posting more of this if you want it. Let me know in the comments.",
        "Trying something new this week. Tell me what you think.",
        "If you're here, you're early. Stay a while.",
    )

    private val ctas = listOf(
        "Link is in my story highlights 🔗 (tap the highlight at the top of my profile)",
        "Everything's in the highlight called LINK on my profile 👆",
        "Tap my highlights to get the link 💌",
        "Want more? The link is waiting in my highlights ⬆️",
        "New drop in my highlights, go check it out 🔥",
        "Don't forget to open my highlights for the link 🔗",
        "The link you're looking for is in my highlights 👀",
        "Check my highlights, link's pinned there ✨",
    )

    private val tags = listOf(
        "#reels #explore #fyp #viral #lifestyle",
        "#reelsinstagram #trending #modellife #ootd #dayinmylife",
        "#instagood #reelitfeel #explorepage #style #mood",
        "#newpost #reelsviral #contentcreator #aesthetic #vibes",
        "#foryou #trendingreels #creator #photoshoot #lifestyleblogger",
    )

    /** Returns [count] different captions (use one per account to avoid identical posts). */
    fun generate(count: Int = 3, withTags: Boolean = true): List<String> {
        val h = hooks.shuffled()
        val b = bodies.shuffled()
        val c = ctas.shuffled()
        val t = tags.shuffled()
        return List(count) { i ->
            buildString {
                append(h[i % h.size]).append("\n\n")
                append(b[i % b.size]).append("\n\n")
                append(c[i % c.size])
                if (withTags) append("\n\n").append(t[i % t.size])
            }
        }
    }
}
