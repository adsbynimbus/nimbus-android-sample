package com.adsbynimbus.android.sample.demand

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.adsbynimbus.*
import com.adsbynimbus.android.sample.BuildConfig
import com.adsbynimbus.android.sample.databinding.LayoutInlineAdBinding
import com.adsbynimbus.android.sample.rendering.*
import com.adsbynimbus.extension.VungleExtension
import kotlinx.coroutines.launch

class VungleFragment : Fragment() {

    val ads = mutableListOf<Ad>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View = LayoutInlineAdBinding.inflate(inflater, container, false).apply {
        disableAllExtensions()
        Nimbus.extensions<VungleExtension>()?.enabled = true
        val item = requireArguments().getString("item") ?: ""
        val screenLogger = ScreenAdLogger(identifier = item, logView = logs)
        when (item) {
            "Vungle Banner" -> viewLifecycleOwner.lifecycleScope.launch {
                ads += Nimbus.bannerAd(item, AdSize.Banner).onEvent {
                    screenLogger.onAdEvent(it)
                }.onError {
                    screenLogger.onError(it)
                }.show(adFrame)
            }

            "Vungle MREC" -> viewLifecycleOwner.lifecycleScope.launch {
                ads += Nimbus.bannerAd(item, AdSize.Mrec).onEvent {
                    screenLogger.onAdEvent(it)
                }.onError {
                    screenLogger.onError(it)
                }.show(adFrame)
            }

            "Vungle Interstitial" -> viewLifecycleOwner.lifecycleScope.launch {
                ads += Nimbus.interstitialAd(item).onEvent {
                    screenLogger.onAdEvent(it)
                }.onError {
                    screenLogger.onError(it)
                }.show(this@VungleFragment)
            }

            "Vungle Rewarded" -> viewLifecycleOwner.lifecycleScope.launch {
                ads += Nimbus.rewardedAd(item).onEvent {
                    screenLogger.onAdEvent(it)
                }.onError {
                    screenLogger.onError(it)
                }.show(this@VungleFragment)
            }

            "Vungle Native" -> viewLifecycleOwner.lifecycleScope.launch {
                ads += Nimbus.inlineAd(item) {
                    native { content, ad ->
                        GenericNativeTemplate(
                            context = this@VungleFragment.requireContext(),
                            content = content,
                            ad = ad,
                        )
                    }
                }.onEvent {
                    screenLogger.onAdEvent(it)
                }.onError {
                    screenLogger.onError(it)
                }.show(adFrame)
            }
        }
        if (BuildConfig.VUNGLE_CONFIG_ID.isEmpty()) context?.showPropertyMissingDialog("sample_vungle_config_id")
    }.root

    override fun onDestroyView() {
        super.onDestroyView()
        ads.forEach { it.destroy() }
        VungleExtension.nativeAdViewProvider = null
    }
}
