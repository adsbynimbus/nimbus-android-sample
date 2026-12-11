package com.adsbynimbus.android.sample.demand

import android.view.*
import androidx.recyclerview.widget.RecyclerView
import com.adsbynimbus.*
import com.adsbynimbus.android.sample.BuildConfig
import com.adsbynimbus.android.sample.databinding.AdmobNativeAdBinding
import com.adsbynimbus.android.sample.rendering.ScreenAdLogger
import com.google.android.gms.ads.nativead.NativeAd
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
                native { content, ad ->
                    GenericNativeTemplate(context = adFrame.context, content = content, ad = ad)
                }
                demand {
                    admobNative(BuildConfig.ADMOB_NATIVE)
                }
            }.onEvent {
                screenLogger.onAdEvent(it)
            }.onError {
                screenLogger.onError(it)
            }.show(adFrame)
        }
    }

    fun reset() {
        ads.forEach { it.destroy() }
        ads.clear()
    }
}
