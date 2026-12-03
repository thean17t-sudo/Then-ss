package com.example.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.PlaylistAddCheck
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.ConfirmUninstallDialog
import com.example.ui.components.SelectPackageFirstDialog
import com.example.ui.components.UninstallResultsDialog
import com.example.ui.screens.AppsAuditScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.WatchlistScreen

@Composable
fun MainScreen(
  viewModel: ScannerViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  val invalidMsg = stringResource(R.string.watchlist_invalid_msg)
  val exportedMsg = stringResource(R.string.watchlist_exported_msg)
  val addedTemplate = context.getString(R.string.watchlist_added_msg)
  val flaggedMsg = stringResource(R.string.btn_already_flagged)

  // Handle back press on secondary tabs to return cleanly to the Scan home screen
  BackHandler(enabled = uiState.currentTab != AppTab.SCAN) {
    viewModel.selectTab(AppTab.SCAN)
  }

  // System uninstall launcher (Intent.ACTION_DELETE)
  val uninstallLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.StartActivityForResult(),
    ) {
      uiState.activeUninstallPackage?.let { pkg ->
        viewModel.onSystemUninstallFinished(pkg)
      }
    }

  LaunchedEffect(uiState.activeUninstallPackage) {
    val pkg = uiState.activeUninstallPackage ?: return@LaunchedEffect
    val uninstallIntent =
      Intent(Intent.ACTION_DELETE, Uri.parse("package:$pkg")).apply {
        putExtra(Intent.EXTRA_RETURN_RESULT, true)
      }
    uninstallLauncher.launch(uninstallIntent)
  }

  // Storage Access Framework launchers for importing/exporting suspicious_packages.txt
  val importTxtLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
      if (uri != null) {
        viewModel.importWatchlistFromUri(
          uri = uri,
          successFormatter = { count -> String.format(addedTemplate, count) },
          invalidMessage = invalidMsg,
        )
      }
    }

  val exportTxtLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri ->
      if (uri != null) {
        viewModel.exportWatchlistToUri(uri = uri, exportedMessage = exportedMsg)
      }
    }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    viewModel.clearSnackbar()
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(windowInsets = WindowInsets.navigationBars) {
            NavigationBarItem(
              selected = uiState.currentTab == AppTab.SCAN,
              onClick = { viewModel.selectTab(AppTab.SCAN) },
              icon = {
                Icon(
                  imageVector =
                    if (uiState.currentTab == AppTab.SCAN) {
                      Icons.Rounded.Shield
                    } else {
                      Icons.Outlined.Shield
                    },
                  contentDescription = stringResource(R.string.nav_scan),
                )
              },
              label = { Text(text = stringResource(R.string.nav_scan)) },
              modifier = Modifier.testTag("nav_tab_scan"),
            )
            NavigationBarItem(
              selected = uiState.currentTab == AppTab.WATCHLIST,
              onClick = { viewModel.selectTab(AppTab.WATCHLIST) },
              icon = {
                Icon(
                  imageVector =
                    if (uiState.currentTab == AppTab.WATCHLIST) {
                      Icons.Rounded.PlaylistAddCheck
                    } else {
                      Icons.Outlined.PlaylistAddCheck
                    },
                  contentDescription = stringResource(R.string.nav_watchlist),
                )
              },
              label = { Text(text = stringResource(R.string.nav_watchlist)) },
              modifier = Modifier.testTag("nav_tab_watchlist"),
            )
            NavigationBarItem(
              selected = uiState.currentTab == AppTab.APPS,
              onClick = { viewModel.selectTab(AppTab.APPS) },
              icon = {
                Icon(
                  imageVector =
                    if (uiState.currentTab == AppTab.APPS) {
                      Icons.Rounded.Apps
                    } else {
                      Icons.Outlined.Apps
                    },
                  contentDescription = stringResource(R.string.nav_apps),
                )
              },
              label = { Text(text = stringResource(R.string.nav_apps)) },
              modifier = Modifier.testTag("nav_tab_apps"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            NavigationRailItem(
              selected = uiState.currentTab == AppTab.SCAN,
              onClick = { viewModel.selectTab(AppTab.SCAN) },
              icon = {
                Icon(
                  imageVector =
                    if (uiState.currentTab == AppTab.SCAN) {
                      Icons.Rounded.Shield
                    } else {
                      Icons.Outlined.Shield
                    },
                  contentDescription = stringResource(R.string.nav_scan),
                )
              },
              label = { Text(text = stringResource(R.string.nav_scan)) },
              modifier = Modifier.testTag("nav_rail_scan"),
            )
            NavigationRailItem(
              selected = uiState.currentTab == AppTab.WATCHLIST,
              onClick = { viewModel.selectTab(AppTab.WATCHLIST) },
              icon = {
                Icon(
                  imageVector =
                    if (uiState.currentTab == AppTab.WATCHLIST) {
                      Icons.Rounded.PlaylistAddCheck
                    } else {
                      Icons.Outlined.PlaylistAddCheck
                    },
                  contentDescription = stringResource(R.string.nav_watchlist),
                )
              },
              label = { Text(text = stringResource(R.string.nav_watchlist)) },
              modifier = Modifier.testTag("nav_rail_watchlist"),
            )
            NavigationRailItem(
              selected = uiState.currentTab == AppTab.APPS,
              onClick = { viewModel.selectTab(AppTab.APPS) },
              icon = {
                Icon(
                  imageVector =
                    if (uiState.currentTab == AppTab.APPS) {
                      Icons.Rounded.Apps
                    } else {
                      Icons.Outlined.Apps
                    },
                  contentDescription = stringResource(R.string.nav_apps),
                )
              },
              label = { Text(text = stringResource(R.string.nav_apps)) },
              modifier = Modifier.testTag("nav_rail_apps"),
            )
          }
        }

        when (uiState.currentTab) {
          AppTab.SCAN -> {
            ScanScreen(
              uiState = uiState,
              onCheckModel = viewModel::checkPhoneModel,
              onScanMalware = viewModel::scanMalware,
              onRemoveMalware = viewModel::requestRemoveMalware,
              onTogglePackage = viewModel::togglePackageSelection,
              onSelectAll = viewModel::selectAllFound,
              onClearSelection = viewModel::clearSelection,
              modifier = Modifier.weight(1f),
            )
          }

          AppTab.WATCHLIST -> {
            WatchlistScreen(
              entries = uiState.watchlistEntries,
              onAddPackages = { raw ->
                viewModel.addWatchlistPackages(
                  rawInput = raw,
                  successFormatter = { count -> String.format(addedTemplate, count) },
                  invalidMessage = invalidMsg,
                )
              },
              onRemoveCustomPackage = viewModel::removeCustomWatchlistPackage,
              onImportTxt = { importTxtLauncher.launch(arrayOf("text/plain", "text/*")) },
              onExportTxt = { exportTxtLauncher.launch("suspicious_packages.txt") },
              modifier = Modifier.weight(1f),
            )
          }

          AppTab.APPS -> {
            AppsAuditScreen(
              apps = uiState.installedUserApps,
              searchQuery = uiState.appsSearchQuery,
              onSearchQueryChange = viewModel::updateAppsSearchQuery,
              onRefresh = viewModel::scanMalware,
              onFlagPackage = { pkg ->
                viewModel.flagAppInWatchlist(packageName = pkg, message = flaggedMsg)
              },
              onOpenAppInfo = { pkg ->
                val settingsIntent =
                  Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:$pkg"),
                  )
                context.startActivity(settingsIntent)
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }

  if (uiState.showSelectFirstDialog) {
    SelectPackageFirstDialog(onDismiss = viewModel::dismissSelectFirstDialog)
  }

  if (uiState.pendingConfirmPackages.isNotEmpty()) {
    ConfirmUninstallDialog(
      packages = uiState.pendingConfirmPackages,
      onConfirm = viewModel::confirmStartUninstallQueue,
      onCancel = viewModel::cancelConfirmUninstall,
    )
  }

  uiState.finishedUninstallResults?.let { outcomes ->
    UninstallResultsDialog(
      outcomes = outcomes,
      onDismiss = viewModel::dismissUninstallResults,
    )
  }
}
