/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

/** Removes the parameters used to follow people from the links. */
object YoloLinks {
    private val everywhere = setOf(
        "fbclid", "gclid", "gclsrc", "dclid", "gbraid", "wbraid", "yclid", "ysclid", "msclkid", "twclid", "ttclid",
        "igshid", "igsh", "mc_cid", "mc_eid", "_openstat", "vero_id", "oly_anon_id", "oly_enc_id", "mkt_tok",
        "_hsenc", "_hsmi", "srsltid",
    )
    private val byHost = mapOf(
        "youtube.com" to setOf("si", "pp", "feature"),
        "youtu.be" to setOf("si", "feature"),
        "spotify.com" to setOf("si", "context"),
        "x.com" to setOf("s", "t", "ref_src"),
        "twitter.com" to setOf("s", "t", "ref_src"),
        "tiktok.com" to setOf("_t", "_r", "is_from_webapp", "sender_device"),
        "aliexpress.com" to setOf("spm", "scm", "algo_pvid"),
    )
    private val webLink = Regex("""https?://[^\s<>"')\]]+""", RegexOption.IGNORE_CASE)

    fun cleanText(text: String): String = webLink.replace(text) { clean(it.value) }

    fun clean(url: String): String {
        if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) return url
        val queryStart = url.indexOf('?')
        val fragmentStart = url.indexOf('#').let { if (it == -1) url.length else it }
        // matrix.to links have their parameters inside the fragment: they are left as they are
        if (queryStart == -1 || queryStart > fragmentStart) return url
        val host = url.substringAfter("://").substringBefore('/').substringBefore('?').substringAfterLast('@').substringBefore(':').lowercase()
        val hostParameters = byHost.entries.firstOrNull { host == it.key || host.endsWith("." + it.key) }?.value.orEmpty()
        val parameters = url.substring(queryStart + 1, fragmentStart).split('&')
        val kept = parameters.filterNot { parameter ->
            val name = parameter.substringBefore('=').lowercase()
            name.startsWith("utm_") || name in everywhere || name in hostParameters
        }
        if (kept.size == parameters.size) return url
        val query = if (kept.isEmpty()) "" else kept.joinToString(separator = "&", prefix = "?")
        return url.substring(0, queryStart) + query + url.substring(fragmentStart)
    }
}
