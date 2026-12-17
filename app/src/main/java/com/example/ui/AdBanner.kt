package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdMobBanner(canRequestAds: Boolean, modifier: Modifier = Modifier) {
  val isInspection = LocalInspectionMode.current
  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    if (!isInspection && canRequestAds) {
      val context = LocalContext.current
      AndroidView(
        factory = { viewContext ->
          AdView(viewContext).apply {
            adUnitId = viewContext.getString(com.example.R.string.admob_banner_ad_unit_id)
            setAdSize(AdSize.BANNER)
            loadAd(AdRequest.Builder().build())
          }
        },
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
      )
    }
  }
}
