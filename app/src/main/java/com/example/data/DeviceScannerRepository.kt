package com.example.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeviceScannerRepository(private val context: Context) {

  private val packageManager: PackageManager = context.packageManager

  companion object {
    private val HIGH_RISK_PERMISSIONS =
      mapOf(
        Manifest.permission.READ_SMS to "SMS",
        Manifest.permission.RECEIVE_SMS to "Receive SMS",
        Manifest.permission.READ_CALL_LOG to "Call Log",
        Manifest.permission.SYSTEM_ALERT_WINDOW to "Overlay",
        Manifest.permission.REQUEST_INSTALL_PACKAGES to "Install APKs",
        Manifest.permission.RECORD_AUDIO to "Microphone",
        Manifest.permission.CAMERA to "Camera",
        Manifest.permission.ACCESS_FINE_LOCATION to "Precise GPS",
      )
  }

  fun readDeviceInfo(): DeviceInfo {
    val brand = Build.BRAND.replaceFirstChar { it.uppercase() }
    val model = Build.MODEL
    val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
    val androidVersion = Build.VERSION.RELEASE ?: ""
    val sdkInt = Build.VERSION.SDK_INT
    val securityPatch = Build.VERSION.SECURITY_PATCH ?: ""
    val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: ""
    return DeviceInfo(
      brand = brand,
      model = model,
      manufacturer = manufacturer,
      androidVersion = androidVersion,
      sdkInt = sdkInt,
      securityPatch = securityPatch,
      abi = abi,
      isChecked = true,
    )
  }

  suspend fun scanDevice(
    watchlist: Set<String>,
    defaultPackages: Set<String>,
  ): ScanSnapshot =
    withContext(Dispatchers.IO) {
      val selfPackage = context.packageName
      val discoveredPackages = linkedMapOf<String, PackageInfo>()

      // 1. Discover all launchable apps visible via <queries> launcher intent filter
      val launcherIntent =
        Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
      val resolveInfos =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          packageManager.queryIntentActivities(
            launcherIntent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
          )
        } else {
          @Suppress("DEPRECATION")
          packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        }

      for (resolveInfo in resolveInfos) {
        val pkgName = resolveInfo.activityInfo?.packageName ?: continue
        if (pkgName == selfPackage || discoveredPackages.containsKey(pkgName)) continue
        getPackageInfoCompat(pkgName)?.let { info ->
          if (isThirdPartyApp(info.applicationInfo)) {
            discoveredPackages[pkgName] = info
          }
        }
      }

      // 2. Explicitly query every package on the watchlist (catches headless packages declared in <queries>)
      for (watchPkg in watchlist) {
        if (watchPkg == selfPackage || discoveredPackages.containsKey(watchPkg)) continue
        getPackageInfoCompat(watchPkg)?.let { info ->
          if (isThirdPartyApp(info.applicationInfo)) {
            discoveredPackages[watchPkg] = info
          }
        }
      }

      val matches = mutableListOf<SuspiciousAppMatch>()
      val userApps = mutableListOf<InstalledUserApp>()

      for ((pkgName, pkgInfo) in discoveredPackages) {
        val appInfo = pkgInfo.applicationInfo
        val label =
          appInfo?.loadLabel(packageManager)?.toString()?.takeIf { it.isNotBlank() } ?: pkgName
        val versionName = pkgInfo.versionName ?: "1.0"
        val icon = runCatching { appInfo?.loadIcon(packageManager) }.getOrNull()
        val riskyPermissions = extractRiskyPermissions(pkgInfo)
        val inWatchlist = pkgName in watchlist

        userApps.add(
          InstalledUserApp(
            packageName = pkgName,
            appName = label,
            versionName = versionName,
            isInWatchlist = inWatchlist,
            riskyPermissions = riskyPermissions,
            icon = icon,
          )
        )

        if (inWatchlist) {
          matches.add(
            SuspiciousAppMatch(
              packageName = pkgName,
              appName = label,
              versionName = versionName,
              isDefaultRule = pkgName in defaultPackages,
              riskyPermissions = riskyPermissions,
              icon = icon,
            )
          )
        }
      }

      ScanSnapshot(
        totalAppsChecked = userApps.size,
        watchlistCount = watchlist.size,
        matches = matches.sortedBy { it.packageName },
        userApps = userApps.sortedWith(compareByDescending<InstalledUserApp> { it.isInWatchlist }.thenBy { it.appName.lowercase() }),
      )
    }

  fun isPackageInstalled(packageName: String): Boolean {
    return getPackageInfoCompat(packageName) != null
  }

  private fun isThirdPartyApp(applicationInfo: ApplicationInfo?): Boolean {
    if (applicationInfo == null) return false
    return (applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0
  }

  private fun getPackageInfoCompat(packageName: String): PackageInfo? {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        packageManager.getPackageInfo(
          packageName,
          PackageManager.PackageInfoFlags.of(PackageManager.GET_PERMISSIONS.toLong()),
        )
      } else {
        @Suppress("DEPRECATION")
        packageManager.getPackageInfo(packageName, PackageManager.GET_PERMISSIONS)
      }
    } catch (_: PackageManager.NameNotFoundException) {
      null
    } catch (_: SecurityException) {
      null
    }
  }

  private fun extractRiskyPermissions(packageInfo: PackageInfo): List<String> {
    val requested = packageInfo.requestedPermissions ?: return emptyList()
    return requested.mapNotNull { HIGH_RISK_PERMISSIONS[it] }.distinct()
  }
}
