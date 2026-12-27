// SPDX-License-Identifier: GPL-3.0-or-later
package local.courrier.android

import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

/** Robolectric's WebView has none of the optional features. */
@Implements(className = "androidx.webkit.WebViewFeature")
class NoWebViewFeatures {
    companion object {
        @JvmStatic
        @Implementation
        fun isFeatureSupported(@Suppress("UNUSED_PARAMETER") feature: String): Boolean = false
    }
}
