package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DeviceInfo
import com.example.data.SuspiciousAppMatch
import com.example.ui.ScannerUiState
import com.example.ui.components.AppIconImage
import com.example.ui.theme.MonoFontFamily

@Composable
fun ScanScreen(
  uiState: ScannerUiState,
  onCheckModel: () -> Unit,
  onScanMalware: () -> Unit,
  onRemoveMalware: () -> Unit,
  onTogglePackage: (String) -> Unit,
  onSelectAll: () -> Unit,
  onClearSelection: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize(),
  ) {
    LazyColumn(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
    ) {
      item {
        DeviceIdentityHeroCard(
          deviceInfo = uiState.deviceInfo,
          onCheckModel = onCheckModel,
        )
      }

      item {
        ScanActionRow(
          isScanning = uiState.isScanning,
          selectedCount = uiState.selectedPackages.size,
          onScanMalware = onScanMalware,
          onRemoveMalware = onRemoveMalware,
        )
      }

      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        ) {
          Text(
            text = stringResource(R.string.section_found_apps),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          AnimatedVisibility(
            visible = uiState.foundMalware.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              TextButton(
                onClick = onSelectAll,
                modifier = Modifier.testTag("select_all_button"),
              ) {
                Text(text = stringResource(R.string.select_all))
              }
              TextButton(
                onClick = onClearSelection,
                modifier = Modifier.testTag("clear_selection_button"),
              ) {
                Text(text = stringResource(R.string.clear_selection))
              }
            }
          }
        }
      }

      if (!uiState.hasScannedOnce && !uiState.isScanning) {
        item {
          ScanStatusCard(
            isCleanResult = false,
            totalChecked = uiState.totalAppsChecked,
            watchlistCount = uiState.watchlistCount,
          )
        }
      } else if (uiState.hasScannedOnce && uiState.foundMalware.isEmpty() && !uiState.isScanning) {
        item {
          ScanStatusCard(
            isCleanResult = true,
            totalChecked = uiState.totalAppsChecked,
            watchlistCount = uiState.watchlistCount,
          )
        }
      } else {
        items(
          items = uiState.foundMalware,
          key = { it.packageName },
        ) { match ->
          SuspiciousMatchCard(
            match = match,
            isSelected = match.packageName in uiState.selectedPackages,
            onToggle = { onTogglePackage(match.packageName) },
          )
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeviceIdentityHeroCard(
  deviceInfo: DeviceInfo,
  onCheckModel: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(24.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = R.drawable.img_shield_hero_1796266595677),
        contentDescription = stringResource(R.string.cd_shield_banner),
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier
            .matchParentSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    Color(0xD90A101D),
                    Color(0xEC0D182E),
                  )
              )
            )
      )

      Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth().padding(20.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF10B981).copy(alpha = 0.18f),
          ) {
            Icon(
              imageVector = Icons.Rounded.Security,
              contentDescription = null,
              tint = Color(0xFF34D399),
              modifier = Modifier.padding(10.dp).size(26.dp),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.header_title),
              style = MaterialTheme.typography.titleLarge,
              color = Color(0xFFF8FAFC),
            )
            Text(
              text = stringResource(R.string.header_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFFCBD5E1),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF0F172A).copy(alpha = 0.78f),
          border = BorderStroke(1.dp, Color(0xFF334155)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp),
          ) {
            Text(
              text =
                if (deviceInfo.isChecked) {
                  stringResource(R.string.device_model_format, deviceInfo.displayName)
                } else {
                  stringResource(R.string.device_model_unchecked)
                },
              style = MaterialTheme.typography.titleMedium,
              color = Color(0xFFF1F5F9),
              modifier = Modifier.testTag("device_model_text"),
            )
            if (deviceInfo.isChecked) {
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                InfoPill(
                  text =
                    stringResource(
                      R.string.device_os_format,
                      deviceInfo.androidVersion,
                      deviceInfo.sdkInt,
                    )
                )
                if (deviceInfo.securityPatch.isNotBlank()) {
                  InfoPill(
                    text = stringResource(R.string.device_patch_format, deviceInfo.securityPatch)
                  )
                }
                if (deviceInfo.abi.isNotBlank()) {
                  InfoPill(text = deviceInfo.abi)
                }
              }
            }
          }
        }

        FilledTonalButton(
          onClick = onCheckModel,
          shape = RoundedCornerShape(14.dp),
          colors =
            ButtonDefaults.filledTonalButtonColors(
              containerColor = Color(0xFF1E293B),
              contentColor = Color(0xFFF8FAFC),
            ),
          modifier = Modifier.fillMaxWidth().height(48.dp).testTag("check_model_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhoneAndroid,
            contentDescription = stringResource(R.string.cd_device_icon),
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.btn_check_model),
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }
  }
}

@Composable
private fun InfoPill(text: String) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = Color(0xFF1E293B),
  ) {
    Text(
      text = text,
      fontFamily = MonoFontFamily,
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFF93C5FD),
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun ScanActionRow(
  isScanning: Boolean,
  selectedCount: Int,
  onScanMalware: () -> Unit,
  onRemoveMalware: () -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Button(
      onClick = onScanMalware,
      enabled = !isScanning,
      shape = RoundedCornerShape(16.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.secondary,
          contentColor = MaterialTheme.colorScheme.onSecondary,
        ),
      modifier = Modifier.weight(1f).height(54.dp).testTag("scan_malware_button"),
    ) {
      if (isScanning) {
        CircularProgressIndicator(
          strokeWidth = 2.5.dp,
          color = MaterialTheme.colorScheme.onSecondary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = stringResource(R.string.btn_scanning),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      } else {
        Icon(
          imageVector = Icons.Rounded.Radar,
          contentDescription = stringResource(R.string.cd_scan_icon),
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.btn_scan_malware),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Button(
      onClick = onRemoveMalware,
      shape = RoundedCornerShape(16.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
      modifier = Modifier.weight(1f).height(54.dp).testTag("remove_malware_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.DeleteSweep,
        contentDescription = stringResource(R.string.cd_remove_icon),
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text =
          if (selectedCount > 0) {
            stringResource(R.string.btn_remove_count, selectedCount)
          } else {
            stringResource(R.string.btn_remove_malware)
          },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ScanStatusCard(
  isCleanResult: Boolean,
  totalChecked: Int,
  watchlistCount: Int,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isCleanResult) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
          } else {
            MaterialTheme.colorScheme.surfaceContainer
          }
      ),
    border =
      BorderStroke(
        width = 1.dp,
        color =
          if (isCleanResult) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
          } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
          },
      ),
    modifier = Modifier.fillMaxWidth().testTag("scan_status_card"),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxWidth().padding(24.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(18.dp),
        color =
          if (isCleanResult) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
          } else {
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)
          },
      ) {
        Icon(
          imageVector =
            if (isCleanResult) Icons.Rounded.VerifiedUser else Icons.Rounded.Radar,
          contentDescription = null,
          tint =
            if (isCleanResult) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.secondary
            },
          modifier = Modifier.padding(14.dp).size(36.dp),
        )
      }

      Text(
        text =
          if (isCleanResult) {
            stringResource(R.string.no_malware_found)
          } else {
            stringResource(R.string.scan_prompt_title)
          },
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text =
          if (isCleanResult) {
            stringResource(R.string.scan_summary_format, totalChecked, watchlistCount)
          } else {
            stringResource(R.string.scan_prompt_body)
          },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SuspiciousMatchCard(
  match: SuspiciousAppMatch,
  isSelected: Boolean,
  onToggle: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isSelected) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.36f)
          } else {
            MaterialTheme.colorScheme.surfaceContainer
          }
      ),
    border =
      BorderStroke(
        width = if (isSelected) 1.5.dp else 1.dp,
        color =
          if (isSelected) {
            MaterialTheme.colorScheme.error
          } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
          },
      ),
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onToggle)
        .testTag("malware_match_card_${match.packageName}"),
  ) {
    Row(
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxWidth().padding(14.dp),
    ) {
      AppIconImage(
        icon = match.icon,
        appName = match.appName,
        packageName = match.packageName,
      )

      Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.weight(1f),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.BugReport,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = match.appName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Text(
          text = match.packageName,
          fontFamily = MonoFontFamily,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.error,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.errorContainer,
          ) {
            Text(
              text =
                if (match.isDefaultRule) {
                  stringResource(R.string.badge_default_rule)
                } else {
                  stringResource(R.string.badge_custom_rule)
                },
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }

          Surface(
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
          ) {
            Text(
              text = "v${match.versionName}",
              fontFamily = MonoFontFamily,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
          }
        }

        if (match.riskyPermissions.isNotEmpty()) {
          Text(
            text =
              stringResource(
                R.string.risky_perms_label,
                match.riskyPermissions.joinToString(", "),
              ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Checkbox(
        checked = isSelected,
        onCheckedChange = { onToggle() },
        colors =
          CheckboxDefaults.colors(
            checkedColor = MaterialTheme.colorScheme.error,
            checkmarkColor = MaterialTheme.colorScheme.onError,
          ),
        modifier = Modifier.testTag("malware_checkbox_${match.packageName}"),
      )
    }
  }
}
