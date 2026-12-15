package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdaptiveAdBanner(
  adUnitId: String,
  modifier: Modifier = Modifier,
) {
  val isInspection = LocalInspectionMode.current
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .testTag("ad_banner_container"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    if (isInspection) {
      Box(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Adaptive Ad Banner",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    } else {
      BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        val context = LocalContext.current
        val lifecycleOwner = LocalLifecycleOwner.current
        val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val adSize =
          remember(adWidthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidthDp)
          }

        val adView =
          remember(adUnitId, adSize) {
            AdView(context).apply {
              this.adUnitId = adUnitId
              setAdSize(adSize)
              loadAd(AdRequest.Builder().build())
            }
          }

        DisposableEffect(lifecycleOwner, adView) {
          val observer = LifecycleEventObserver { _, event ->
            when (event) {
              Lifecycle.Event.ON_RESUME -> adView.resume()
              Lifecycle.Event.ON_PAUSE -> adView.pause()
              else -> Unit
            }
          }
          lifecycleOwner.lifecycle.addObserver(observer)
          onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
          }
        }

        val bannerHeightDp = adSize.height.coerceAtLeast(50).dp
        key(adView) {
          AndroidView(
            factory = { adView },
            modifier = Modifier.fillMaxWidth().height(bannerHeightDp),
          )
        }
      }
    }
  }
}
