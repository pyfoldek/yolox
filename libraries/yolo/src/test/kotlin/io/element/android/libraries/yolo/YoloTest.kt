/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.google.common.truth.Truth.assertThat
import org.junit.After
import org.junit.Test
import java.net.InetSocketAddress
import java.net.Proxy

private class FakeStorage(val values: MutableMap<String, String> = mutableMapOf()) : YoloStorage {
    override fun read(key: String) = values[key]
    override fun write(key: String, value: String) {
        values[key] = value
    }
}

class YoloTest {
    @After
    fun tearDown() = YoloConfig.init(FakeStorage())

    @Test
    fun `settings are written and read back`() {
        val storage = FakeStorage()
        YoloConfig.init(storage)
        YoloConfig.color.value = YoloColor.Teal
        YoloConfig.ghostMode.value = true
        YoloConfig.setRoomHidden("!a:x.org", true)
        YoloConfig.setRoomHidden("!b:x.org", true)
        YoloConfig.setRoomHidden("!a:x.org", false)
        YoloConfig.init(FakeStorage())
        assertThat(YoloConfig.ghostMode.value).isFalse()
        YoloConfig.init(storage)
        assertThat(YoloConfig.color.value).isEqualTo(YoloColor.Teal)
        assertThat(YoloConfig.ghostMode.flow.value).isTrue()
        assertThat(YoloConfig.hiddenRooms.value).containsExactly("!b:x.org")
    }

    @Test
    fun `unknown stored value gives the default`() {
        YoloConfig.init(FakeStorage(mutableMapOf("density" to "Tiny", "clean_links" to "maybe")))
        assertThat(YoloConfig.density.value).isEqualTo(YoloDensity.Large)
        assertThat(YoloConfig.cleanLinks.value).isTrue()
    }

    @Test
    fun `only a hidden room hides its notification`() {
        YoloConfig.init(FakeStorage())
        YoloConfig.setRoomHidden("!a:x.org", true)
        assertThat(YoloConfig.mustHideNotification("!a:x.org")).isTrue()
        assertThat(YoloConfig.mustHideNotification("!b:x.org")).isFalse()
        YoloConfig.hideNotificationText.value = true
        assertThat(YoloConfig.mustHideNotification("!b:x.org")).isTrue()
    }

    @Test
    fun `trackers are removed from links`() {
        val cases = mapOf(
            "https://a.org/p?utm_source=x&id=5&fbclid=1#top" to "https://a.org/p?id=5#top",
            "https://a.org/p?utm_source=x" to "https://a.org/p",
            "https://youtu.be/abc?si=zzz&t=10" to "https://youtu.be/abc?t=10",
            "https://a.org/?si=1&t=2" to "https://a.org/?si=1&t=2",
            "https://notx.com/?s=1" to "https://notx.com/?s=1",
            "https://matrix.to/#/!r:x.org?via=x.org&utm_a=1" to "https://matrix.to/#/!r:x.org?via=x.org&utm_a=1",
            "matrix:r/a?utm_source=1" to "matrix:r/a?utm_source=1",
        )
        cases.forEach { (dirty, clean) -> assertThat(YoloLinks.clean(dirty)).isEqualTo(clean) }
        assertThat(YoloLinks.cleanText("см. (https://a.org/?utm_medium=q) и [т](https://b.org/?yclid=1&z=2)"))
            .isEqualTo("см. (https://a.org/) и [т](https://b.org/?z=2)")
    }

    @Test
    fun `proxy never falls back to a direct connection`() {
        assertThat(YoloProxy.url(YoloProxyMode.Off, "")).isNull()
        assertThat(YoloProxy.url(YoloProxyMode.Tor, "")).isEqualTo("socks5h://127.0.0.1:9050")
        assertThat(YoloProxy.url(YoloProxyMode.Custom, " http://10.0.0.2:8080 ")).isEqualTo("http://10.0.0.2:8080")
        assertThat(YoloProxy.url(YoloProxyMode.Custom, "garbage")).isEqualTo("socks5h://127.0.0.1:1")
        val proxy = YoloProxy.javaProxy("socks5h://127.0.0.1:9050")!!
        assertThat(proxy.type()).isEqualTo(Proxy.Type.SOCKS)
        assertThat((proxy.address() as InetSocketAddress).port).isEqualTo(9050)
    }

    @Test
    fun `every palette is readable`() {
        YoloColor.entries.mapNotNull { it.seed }.forEach { seed ->
            listOf(true, false).forEach { dark ->
                val s = yoloColorScheme(seed, dark)
                listOf(
                    s.onSurface to s.surface,
                    s.onSurface to s.surfaceContainer,
                    s.onSurface to s.primaryContainer,
                    s.onSurfaceVariant to s.surfaceContainer,
                    s.onSurfaceVariant to s.primaryContainer,
                    s.primary to s.surface,
                    s.onPrimary to s.primary,
                    s.onPrimaryContainer to s.primaryContainer,
                    s.onSecondaryContainer to s.secondaryContainer,
                ).forEach { (text, background) -> assertThat(contrast(text, background)).isAtLeast(4.5f) }
            }
        }
    }

    private fun contrast(a: Color, b: Color): Float {
        val light = maxOf(a.luminance(), b.luminance())
        val dark = minOf(a.luminance(), b.luminance())
        return (light + 0.05f) / (dark + 0.05f)
    }
}
