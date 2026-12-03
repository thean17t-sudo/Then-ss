package com.example.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.R

@Composable
fun AppIconImage(
  icon: Drawable?,
  appName: String,
  packageName: String,
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  val bitmap =
    remember(packageName, icon) {
      icon?.let { drawable ->
        runCatching { drawable.toBitmap(width = 96, height = 96).asImageBitmap() }.getOrNull()
      }
    }

  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = stringResource(R.string.cd_app_icon, appName),
      contentScale = ContentScale.Crop,
      modifier = modifier.size(size).clip(RoundedCornerShape(12.dp)),
    )
  } else {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        modifier
          .size(size)
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
      Icon(
        imageVector = Icons.Rounded.Android,
        contentDescription = stringResource(R.string.cd_app_icon, appName),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(size * 0.6f),
      )
    }
  }
}
