/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.libraries.yolo

import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URI

private const val TOR_HOST = "127.0.0.1"
private const val TOR_PORT = 9050

/** Address given to the Matrix SDK and to OkHttp. */
object YoloProxy {
    private val schemes = setOf("http", "https", "socks5", "socks5h")

    /**
     * The proxy selected by the user, or null to keep the system one.
     * `socks5h` lets the proxy resolve the host names, so that they do not leak through the DNS of the network.
     */
    fun url(
        mode: YoloProxyMode = YoloConfig.proxyMode.flow.value,
        custom: String = YoloConfig.customProxy.flow.value,
    ): String? = when (mode) {
        YoloProxyMode.Off -> null
        YoloProxyMode.Tor -> "socks5h://$TOR_HOST:$TOR_PORT"
        // An invalid address must not silently send the traffic directly: use a proxy which refuses everything.
        YoloProxyMode.Custom -> custom.trim().takeIf(::isValid) ?: "socks5h://$TOR_HOST:1"
    }

    fun isValid(address: String): Boolean {
        val uri = runCatching { URI(address.trim()) }.getOrNull() ?: return false
        return uri.scheme in schemes && !uri.host.isNullOrEmpty() && uri.port in 1..65_535
    }

    fun javaProxy(url: String? = url()): Proxy? {
        val uri = url?.let(::URI) ?: return null
        val isSocks = uri.scheme.startsWith("socks")
        return if (isSocks) {
            // Java resolves the names on the SOCKS side when the target address is unresolved, which is what OkHttp does.
            Proxy(Proxy.Type.SOCKS, InetSocketAddress(uri.host, uri.port))
        } else {
            Proxy(Proxy.Type.HTTP, InetSocketAddress(uri.host, uri.port))
        }
    }
}
