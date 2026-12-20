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
package com.svenjacobs.app.leon.core.domain.sanitizer.instagram

import com.svenjacobs.app.leon.core.domain.sanitizer.SanitizerSpec
import com.svenjacobs.app.leon.core.domain.sanitizer.catalog.InstagramShortLink
import io.kotest.matchers.shouldBe

class InstagramShortLinkTest :
    SanitizerSpec(
        InstagramShortLink,
        {
            "clean" should
                {
                    "replace a resolved short link with its target" {
                        clean(
                            "https://www.instagram.com/share/BAXNIc1oYv",
                            resolved =
                                mapOf(
                                    "https://www.instagram.com/share/BAXNIc1oYv" to
                                        "https://www.instagram.com/p/Dgg1SwnAlWK/",
                                ),
                        ) shouldBe "https://www.instagram.com/p/Dgg1SwnAlWK/"
                    }

                    "keep a short link which was not resolved" {
                        clean("https://www.instagram.com/share/BAXNIc1oYv") shouldBe
                            "https://www.instagram.com/share/BAXNIc1oYv"
                    }
                }

            "isShortLink" should
                {
                    "recognize a share link" {
                        isShortLink("https://www.instagram.com/share/BAXNIc1oYv") shouldBe true
                        isShortLink("https://instagram.com/share/BAXNIc1oYv/") shouldBe true
                    }

                    "recognize a share link with a type" {
                        isShortLink("https://www.instagram.com/share/p/BAXNIc1oYv") shouldBe true
                        isShortLink("https://www.instagram.com/share/reel/BAXNIc1oYv/") shouldBe
                            true
                    }

                    "recognize a code with a hyphen or an underscore" {
                        isShortLink("https://www.instagram.com/share/_AXN-c1oYv") shouldBe true
                    }

                    "not consider a share link without a code a short link" {
                        isShortLink("https://www.instagram.com/share/") shouldBe false
                        isShortLink("https://www.instagram.com/share/p/") shouldBe false
                        isShortLink("https://www.instagram.com/share/reel/") shouldBe false
                    }

                    "not consider other Instagram pages short links" {
                        isShortLink("https://www.instagram.com/p/Dgg1SwnAlWK/") shouldBe false
                        isShortLink("https://www.instagram.com/reel/Ceeg-VgI4yF/") shouldBe false
                    }
                }

            "shortLinkRequest" should
                {
                    "not contain the query" {
                        shortLinkRequest(
                            "https://www.instagram.com/share/BAXNIc1oYv?igsh=YmMyMTA2M2Y=",
                        ) shouldBe "https://www.instagram.com/share/BAXNIc1oYv"
                    }
                }

            "matches" should
                {
                    "match share links" {
                        matches("https://instagram.com/share/BAXNIc1oYv") shouldBe true
                        matches("https://www.instagram.com/share/BAXNIc1oYv") shouldBe true
                    }

                    "not match a lookalike host" {
                        matches("https://instagram.com.evil.com/share/BAXNIc1oYv") shouldBe false
                        matches("https://notinstagram.com/share/BAXNIc1oYv") shouldBe false
                    }

                    "not match instagram.com outside of /share/" {
                        matches("https://www.instagram.com/p/Dgg1SwnAlWK/") shouldBe false
                    }
                }
        },
    )
