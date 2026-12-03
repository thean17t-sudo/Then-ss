package com.example.data

import android.graphics.drawable.Drawable

data class DeviceInfo(
  val brand: String = "",
  val model: String = "",
  val manufacturer: String = "",
  val androidVersion: String = "",
  val sdkInt: Int = 0,
  val securityPatch: String = "",
  val abi: String = "",
  val isChecked: Boolean = false,
) {
  val displayName: String
    get() = listOf(brand, model).filter { it.isNotBlank() }.joinToString(" ").trim()
}

data class WatchlistEntry(
  val packageName: String,
  val isDefault: Boolean,
)

data class SuspiciousAppMatch(
  val packageName: String,
  val appName: String,
  val versionName: String,
  val isDefaultRule: Boolean,
  val riskyPermissions: List<String>,
  val icon: Drawable?,
)

data class InstalledUserApp(
  val packageName: String,
  val appName: String,
  val versionName: String,
  val isInWatchlist: Boolean,
  val riskyPermissions: List<String>,
  val icon: Drawable?,
)

data class ScanSnapshot(
  val totalAppsChecked: Int,
  val watchlistCount: Int,
  val matches: List<SuspiciousAppMatch>,
  val userApps: List<InstalledUserApp>,
)

data class UninstallOutcome(
  val packageName: String,
  val success: Boolean,
)
