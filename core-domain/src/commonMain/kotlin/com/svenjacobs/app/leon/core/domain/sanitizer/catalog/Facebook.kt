/*
 * Léon - The URL Cleaner
 * Copyright (C) 2026 Sven Jacobs
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package com.svenjacobs.app.leon.core.domain.sanitizer.catalog

import com.svenjacobs.app.leon.core.domain.sanitizer.Decode
import com.svenjacobs.app.leon.core.domain.sanitizer.HostMatch
import com.svenjacobs.app.leon.core.domain.sanitizer.Match
import com.svenjacobs.app.leon.core.domain.sanitizer.Rule
import com.svenjacobs.app.leon.core.domain.sanitizer.Sanitizer
import com.svenjacobs.app.leon.core.domain.sanitizer.SanitizerId
import com.svenjacobs.app.leon.core.domain.sanitizer.Source
import kotlinx.collections.immutable.persistentListOf

val FacebookAnalytics =
    Sanitizer(
        id = SanitizerId("facebook"),
        name = "Facebook Analytics",
        rules = persistentListOf(Rule.RemoveParameters("(?:fb_|fbclid|sfnsn|cHash).*")),
    )

val Facebook =
    Sanitizer(
        id = SanitizerId("facebook_com"),
        name = "Facebook.com",
        // Everything but the parameters which identify the content: "story_fbid" and "id" a post,
        // "v" a video (/watch/), "fbid" a photo (/photo/) and "set" an album (/media/set/).
        rules =
            persistentListOf(
                Rule.RemoveParameters("fbid|id|set|story_fbid|v", negate = true),
            ),
        match = persistentListOf(Match(HostMatch.Pattern("(?:m\\.)?facebook\\.com"))),
    )

val FacebookRedirect =
    Sanitizer(
        id = SanitizerId("facebook_redirect"),
        name = "Facebook Redirect",
        // Facebook interstitials such as /l.php (outgoing link warning) and /flx/warn/ (external
        // link warning) hide the actual target, percent-encoded, in the "u" parameter. Once
        // extracted, FacebookAnalytics strips the fbclid it carries.
        rules =
            persistentListOf(
                Rule.Follow(Source.Parameter("u"), persistentListOf(Decode.PercentDecode)),
            ),
        match =
            persistentListOf(
                Match(HostMatch.Subdomains("facebook.com"), pathPrefix = "/l.php"),
                Match(HostMatch.Subdomains("facebook.com"), pathPrefix = "/flx/warn"),
            ),
    )

val FacebookShortLink =
    Sanitizer(
        id = SanitizerId("facebook_short_link"),
        name = "Facebook Short Link",
        // The share links of the Facebook app: /share/<code>, or /share/<type>/<code> with a single
        // letter for the type, such as "r" for a reel, "v" for a video and "p" for a post. A code
        // is never a single character, which keeps a bare /share/r/ from passing as the code "r".
        rules = persistentListOf(Rule.Resolve("/share/(?:[a-z]/)?[A-Za-z0-9_-]{2,}/?")),
        match =
            persistentListOf(
                Match(HostMatch.Pattern("(?:m\\.)?facebook\\.com"), pathPrefix = "/share/"),
            ),
    )
