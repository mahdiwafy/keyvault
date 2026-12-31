package com.mahdiwafy.keyvault.feature.team

import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.team_wafy_whoami_text

object AboutTeamCatalog {
    const val NAME = "Wafy"
    const val FLAG = "🇮🇩"
    val about = Res.string.team_wafy_whoami_text

    val socialNetworks = listOf(
        AboutTeamSocialLink(AboutTeamSocialId.GITHUB, "GitHub", "mahdiwafy", "https://github.com/mahdiwafy/"),
        AboutTeamSocialLink(AboutTeamSocialId.MASTODON, "Mastodon", "mahdiwafy", "https://mastodon.social/@mahdiwafy"),
        AboutTeamSocialLink(AboutTeamSocialId.INSTAGRAM, "Instagram", "mahdiwafy", "https://instagram.com/mahdiwafy/"),
    )
}

enum class AboutTeamSocialId { GITHUB, MASTODON, INSTAGRAM }

data class AboutTeamSocialLink(
    val id: AboutTeamSocialId,
    val title: String,
    val username: String,
    val url: String,
)
