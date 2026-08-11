package com.example.chillflow.ui.ads

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.chillflow.LocalAdManager
import com.example.chillflow.ads.AdManager
import com.example.chillflow.ui.theme.ChillFlowTheme
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * A minimalist, ambient Native Ad component that blends with the app aesthetic.
 * Collapses to zero height if loading fails or offline to ensure no empty gaps.
 */
@Composable
fun AmbientNativeAdView(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f),
    textColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
) {
    val adManager = LocalAdManager.current
    var nativeAd by remember { mutableStateOf<NativeAd?>(null) }
    var adFailed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        adManager.loadNativeAd(
            adUnitId = AdManager.TEST_NATIVE_AD_UNIT_ID,
            onAdLoaded = { ad ->
                nativeAd = ad
            },
            onAdFailed = {
                adFailed = true
            }
        )
    }

    // Crucial: Collapse container if ad fails or hasn't loaded yet.
    AnimatedVisibility(
        visible = nativeAd != null && !adFailed,
        enter = expandVertically(),
        exit = shrinkVertically()
    ) {
        AndroidView(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(backgroundColor),
            factory = { ctx ->
                NativeAdView(ctx).apply {
                    val container = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(48, 32, 48, 32)
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                    }

                    val headline = TextView(ctx).apply {
                        id = View.generateViewId()
                        setTextColor(textColor.toArgb())
                        textSize = 14f
                        setTypeface(null, android.graphics.Typeface.BOLD)
                    }

                    val body = TextView(ctx).apply {
                        id = View.generateViewId()
                        setTextColor(textColor.copy(alpha = 0.6f).toArgb())
                        textSize = 12f
                        setPadding(0, 8, 0, 0)
                        maxLines = 2
                        ellipsize = android.text.TextUtils.TruncateAt.END
                    }

                    val adLabel = TextView(ctx).apply {
                        text = "AD"
                        setTextColor(textColor.copy(alpha = 0.4f).toArgb())
                        textSize = 10f
                        setPadding(0, 0, 0, 4)
                    }

                    container.addView(adLabel)
                    container.addView(headline)
                    container.addView(body)
                    addView(container)

                    this.headlineView = headline
                    this.bodyView = body
                }
            },
            update = { view ->
                nativeAd?.let { ad ->
                    (view.headlineView as? TextView)?.text = ad.headline
                    (view.bodyView as? TextView)?.text = ad.body
                    view.setNativeAd(ad)
                }
            }
        )
    }

    // Ensure we release the ad when the composable is disposed
    DisposableEffect(nativeAd) {
        onDispose {
            nativeAd?.destroy()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AmbientNativeAdViewPreview() {
    ChillFlowTheme {
        Box(modifier = Modifier.background(Color.Black).padding(16.dp)) {
            AmbientNativeAdView()
        }
    }
}
