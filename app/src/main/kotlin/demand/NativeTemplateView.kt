package com.adsbynimbus.android.sample.demand

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.*
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.adsbynimbus.android.sample.databinding.GenericNativeAdTemplateBinding
import com.adsbynimbus.NativeAdChoicesPosition
import com.adsbynimbus.NativeAdContent
import com.adsbynimbus.NativeAdView
import com.adsbynimbus.NativeAsset

/**
 * Sample Template for Natives Ads:
 *
 * In order to implement our own template:
 *    - Implement [NativeAdView]
 *      + Make sure to provide the corresponding View to each of the methods in [NativeAdView]
 *    - Make sure to provide the [NativeAdContent] during the construction of the custom view
 */
@SuppressLint("ViewConstructor") class NativeTemplateView @JvmOverloads constructor(
    context: Context,
    content: NativeAdContent,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr), NativeAdView<NativeTemplateView> {

    private val binding = GenericNativeAdTemplateBinding.inflate(LayoutInflater.from(context), this)
    override val mediaContainer: ViewGroup
        get() = binding.nativeAdMedia
    override val iconContainer: ImageView
        get() = binding.nativeAdIcon

    override val assetViews: Map<NativeAsset, View>
        get() = mapOf(
            NativeAsset.Headline to binding.nativeAdTitle,
            NativeAsset.Body to binding.nativeAdBody,
            NativeAsset.Advertiser to binding.nativeAdSponsoredLabel,
            NativeAsset.StarRating to binding.rateTV,
            NativeAsset.CallToAction to binding.nativeAdCallToAction,
        )

    override val adChoicesPosition: NativeAdChoicesPosition?
        get() = null

    init {
        this.binding.nativeAdTitle.text = content.headLine
        this.binding.nativeAdBody.text = content.body
        this.binding.nativeAdCallToAction.text = content.callToActionText
        this.binding.nativeAdSponsoredLabel.text = content.advertiser

        content.starRating?.let {
            this.binding.rateTV.visibility = VISIBLE
            this.binding.rateTV.rating = it.toFloat()
        } ?: run { this.binding.rateTV.visibility = INVISIBLE }

        if (content.hasIcon) {
            iconContainer.visibility = VISIBLE
        } else {
            iconContainer.visibility = INVISIBLE
        }
        content.mediaAspectRatio?.let {
            val params = this.mediaContainer.layoutParams as LayoutParams
            params.dimensionRatio = "$it"
            this.mediaContainer.layoutParams = params
        }
    }

    override val clickableViews: List<View>
        get() = listOf(binding.nativeAdTitle, binding.nativeAdBody, binding.nativeAdIcon, binding.nativeAdCallToAction)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Prevent parent wrapper from forcing MATCH_PARENT height
        layoutParams?.let {
            if (it.height == LayoutParams.MATCH_PARENT) {
                it.height = LayoutParams.WRAP_CONTENT
                layoutParams = it
            }
        }
    }
}
