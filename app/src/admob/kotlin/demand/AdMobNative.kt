package com.adsbynimbus.android.sample.demand

import android.view.*
import androidx.recyclerview.widget.RecyclerView
import com.adsbynimbus.*
import com.adsbynimbus.android.sample.BuildConfig
import com.adsbynimbus.android.sample.rendering.ScreenAdLogger
import com.adsbynimbus.request.AdMobNativeAdOptions
import com.google.android.libraries.ads.mobile.sdk.common.AdChoicesPlacement
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * These only differ by the type of AdMob NativeAd class.
 */
object AdMobNative {
    var ads = mutableListOf<Ad>()

    fun show(adFrame: ViewGroup, logs: RecyclerView, item: String, scope: CoroutineScope) {

        scope.launch {
            val screenLogger = ScreenAdLogger(identifier = item, logView = logs)
            ads += Nimbus.inlineAd(item) {
                native()
                demand {
                    admobNative(
                        adUnitId = BuildConfig.ADMOB_NATIVE,
                        nativeAdOptions = AdMobNativeAdOptions(
                            disableImageLoading = false,
                            mediaAspectRatio = NativeAd.NativeMediaAspectRatio.SQUARE,
                            preferredAdChoicesPosition = AdChoicesPlacement.TOP_RIGHT,
                        ),
                    )
                }
            }.onEvent {
                screenLogger.onAdEvent(it)
            }.onError {
                screenLogger.onError(it)
            }.show(adFrame) { content ->
                NativeTemplateView(
                    context = adFrame.context,
                    content = content,
                )
            }
        }
    }

    fun reset() {
        ads.forEach { it.destroy() }
        ads.clear()
    }
}
