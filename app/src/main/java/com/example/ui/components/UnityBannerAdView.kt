package com.example.ui.components

import android.app.Activity
import android.util.Log
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.util.UnityAdsManager
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.UnityBannerSize

@Composable
fun UnityBannerAdView(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isAdLoaded by remember { mutableStateOf(false) }
    var loadErrorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (loadErrorMessage == null) {
            AndroidView(
                factory = { ctx ->
                    val frameLayout = FrameLayout(ctx).apply {
                        layoutParams = FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            FrameLayout.LayoutParams.MATCH_PARENT
                        )
                    }

                    val activity = ctx as? Activity
                    if (activity != null) {
                        try {
                            val bannerView = BannerView(
                                activity,
                                UnityAdsManager.BANNER_PLACEMENT_ID,
                                UnityBannerSize(320, 50)
                            )
                            bannerView.listener = object : BannerView.IListener {
                                override fun onBannerLoaded(bannerAdView: BannerView?) {
                                    Log.d("UnityBannerAdView", "Banner ad loaded successfully")
                                    isAdLoaded = true
                                    loadErrorMessage = null
                                }

                                override fun onBannerClick(bannerAdView: BannerView?) {
                                    Log.d("UnityBannerAdView", "Banner clicked")
                                }

                                override fun onBannerFailedToLoad(
                                    bannerAdView: BannerView?,
                                    errorInfo: BannerErrorInfo?
                                ) {
                                    val err = errorInfo?.errorMessage ?: "Failed to load banner ad"
                                    Log.e("UnityBannerAdView", "Banner ad load failed: $err")
                                    loadErrorMessage = err
                                }

                                override fun onBannerLeftApplication(bannerAdView: BannerView?) {}

                                override fun onBannerShown(bannerAdView: BannerView?) {
                                    Log.d("UnityBannerAdView", "Banner shown on screen")
                                }
                            }

                            // Add banner inside frameLayout
                            frameLayout.addView(bannerView)
                            bannerView.load()
                        } catch (e: Exception) {
                            Log.e("UnityBannerAdView", "Exception creating BannerView", e)
                            loadErrorMessage = e.localizedMessage ?: "Creation error"
                        }
                    } else {
                        loadErrorMessage = "Activity context missing"
                    }

                    frameLayout
                },
                modifier = Modifier.fillMaxSize(),
                update = {
                    // Update views if needed
                }
            )
        }

        // Overlay status if offline or failed, ensuring user continues with a beautiful placeholder
        if (!isAdLoaded || loadErrorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Banner Ad",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (loadErrorMessage != null) "[Unity Banner placeholder active]" else "Loading Sponsor Ad...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
