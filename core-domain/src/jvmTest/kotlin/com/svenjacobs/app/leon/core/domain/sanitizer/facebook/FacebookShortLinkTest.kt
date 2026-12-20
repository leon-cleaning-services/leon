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
package com.svenjacobs.app.leon.core.domain.sanitizer.facebook

import com.svenjacobs.app.leon.core.domain.sanitizer.SanitizerSpec
import com.svenjacobs.app.leon.core.domain.sanitizer.catalog.FacebookShortLink
import io.kotest.matchers.shouldBe

class FacebookShortLinkTest :
    SanitizerSpec(
        FacebookShortLink,
        {
            "clean" should
                {
                    "replace a resolved short link with its target" {
                        clean(
                            "https://www.facebook.com/share/r/1EvKXLh5Ep/",
                            resolved =
                                mapOf(
                                    "https://www.facebook.com/share/r/1EvKXLh5Ep/" to
                                        "https://www.facebook.com/reel/1443665690804917/",
                                ),
                        ) shouldBe "https://www.facebook.com/reel/1443665690804917/"
                    }

                    "keep a short link which was not resolved" {
                        clean("https://www.facebook.com/share/r/1EvKXLh5Ep/") shouldBe
                            "https://www.facebook.com/share/r/1EvKXLh5Ep/"
                    }
                }

            "isShortLink" should
                {
                    "recognize a share link with a type" {
                        isShortLink("https://www.facebook.com/share/r/1EvKXLh5Ep/") shouldBe true
                        isShortLink("https://www.facebook.com/share/v/1EvKXLh5Ep/") shouldBe true
                        isShortLink("https://www.facebook.com/share/p/1EvKXLh5Ep") shouldBe true
                    }

                    "recognize a share link without a type" {
                        isShortLink("https://www.facebook.com/share/1EvKXLh5Ep/") shouldBe true
                    }

                    "recognize a share link on m.facebook.com" {
                        isShortLink("https://m.facebook.com/share/r/1EvKXLh5Ep/") shouldBe true
                    }

                    "not consider a share link without a code a short link" {
                        isShortLink("https://www.facebook.com/share/") shouldBe false
                        isShortLink("https://www.facebook.com/share/r/") shouldBe false
                    }

                    "not consider other Facebook pages short links" {
                        isShortLink("https://www.facebook.com/reel/1443665690804917/") shouldBe
                            false
                        isShortLink("https://www.facebook.com/sharer/sharer.php") shouldBe false
                    }
                }

            "shortLinkRequest" should
                {
                    "not contain the query" {
                        shortLinkRequest(
                            "https://www.facebook.com/share/r/1EvKXLh5Ep/?mibextid=wwXIfr",
                        ) shouldBe "https://www.facebook.com/share/r/1EvKXLh5Ep/"
                    }
                }

            "matches" should
                {
                    "match share links" {
                        matches("https://facebook.com/share/r/1EvKXLh5Ep/") shouldBe true
                        matches("https://www.facebook.com/share/r/1EvKXLh5Ep/") shouldBe true
                        matches("https://m.facebook.com/share/r/1EvKXLh5Ep/") shouldBe true
                    }

                    "not match a lookalike host" {
                        matches("https://facebook.com.evil.com/share/r/1EvKXLh5Ep/") shouldBe false
                        matches("https://notfacebook.com/share/r/1EvKXLh5Ep/") shouldBe false
                    }

                    "not match facebook.com outside of /share/" {
                        matches("https://www.facebook.com/reel/1443665690804917/") shouldBe false
                    }
                }
        },
    )
