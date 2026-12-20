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

import com.svenjacobs.app.leon.core.domain.sanitizer.HostMatch
import com.svenjacobs.app.leon.core.domain.sanitizer.Match
import com.svenjacobs.app.leon.core.domain.sanitizer.Rule
import com.svenjacobs.app.leon.core.domain.sanitizer.Sanitizer
import com.svenjacobs.app.leon.core.domain.sanitizer.SanitizerId
import kotlinx.collections.immutable.persistentListOf

val Instagram =
    Sanitizer(
        id = SanitizerId("instagram"),
        name = "Instagram",
        rules = persistentListOf(Rule.RemoveParameters("bqrl|igsh|igsi|rpxt|stkn")),
        match = persistentListOf(Match(HostMatch.Domain("instagram.com"))),
    )

val InstagramShortLink =
    Sanitizer(
        id = SanitizerId("instagram_short_link"),
        name = "Instagram Short Link",
        // The share links of the Instagram app: /share/<code>, /share/p/<code> and
        // /share/reel/<code>. The lookahead keeps a bare /share/reel/ from passing as the code
        // "reel".
        rules =
            persistentListOf(
                Rule.Resolve("/share/(?:(?:p|reel)/)?(?!reel/?$)[A-Za-z0-9_-]{2,}/?"),
            ),
        match = persistentListOf(Match(HostMatch.Domain("instagram.com"), pathPrefix = "/share/")),
    )
