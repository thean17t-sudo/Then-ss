package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceInfo
import com.example.data.DeviceScannerRepository
import com.example.data.InstalledUserApp
import com.example.data.SuspiciousAppMatch
import com.example.data.UninstallOutcome
import com.example.data.WatchlistEntry
import com.example.data.WatchlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab {
  SCAN,
  WATCHLIST,
  APPS,
}

data class ScannerUiState(
  val currentTab: AppTab = AppTab.SCAN,
  val deviceInfo: DeviceInfo = DeviceInfo(),
  val isScanning: Boolean = false,
  val hasScannedOnce: Boolean = false,
  val totalAppsChecked: Int = 0,
  val watchlistCount: Int = WatchlistRepository.DEFAULT_SUSPICIOUS_PACKAGES.size,
  val foundMalware: List<SuspiciousAppMatch> = emptyList(),
  val selectedPackages: Set<String> = emptySet(),
  val installedUserApps: List<InstalledUserApp> = emptyList(),
  val watchlistEntries: List<WatchlistEntry> = emptyList(),
  val appsSearchQuery: String = "",
  val showSelectFirstDialog: Boolean = false,
  val pendingConfirmPackages: List<String> = emptyList(),
  val activeUninstallPackage: String? = null,
  val remainingUninstallQueue: List<String> = emptyList(),
  val accumulatedOutcomes: List<UninstallOutcome> = emptyList(),
  val finishedUninstallResults: List<UninstallOutcome>? = null,
  val snackbarMessage: String? = null,
)

class ScannerViewModel(application: Application) : AndroidViewModel(application) {

  private val watchlistRepo = WatchlistRepository(application.applicationContext)
  private val scannerRepo = DeviceScannerRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(ScannerUiState())
  val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      watchlistRepo.allEntriesFlow.collect { entries ->
        _uiState.update { state ->
          state.copy(
            watchlistEntries = entries,
            watchlistCount = entries.size,
          )
        }
        // Keep installed apps flags synced if we already scanned
        if (_uiState.value.hasScannedOnce) {
          refreshAppsWatchlistStatus(entries.map { it.packageName }.toSet())
        }
      }
    }
    // Load installed apps count quietly for the Apps tab
    viewModelScope.launch {
      val entries = watchlistRepo.allEntriesFlow.first()
      val snapshot =
        scannerRepo.scanDevice(
          watchlist = entries.map { it.packageName }.toSet(),
          defaultPackages = WatchlistRepository.DEFAULT_SUSPICIOUS_PACKAGES,
        )
      _uiState.update {
        it.copy(
          installedUserApps = snapshot.userApps,
          totalAppsChecked = snapshot.totalAppsChecked,
        )
      }
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(currentTab = tab) }
  }

  fun checkPhoneModel() {
    val info = scannerRepo.readDeviceInfo()
    _uiState.update { it.copy(deviceInfo = info) }
  }

  fun scanMalware() {
    if (_uiState.value.isScanning) return
    viewModelScope.launch {
      val currentDevice =
        if (_uiState.value.deviceInfo.isChecked) {
          _uiState.value.deviceInfo
        } else {
          scannerRepo.readDeviceInfo()
        }
      _uiState.update {
        it.copy(
          isScanning = true,
          deviceInfo = currentDevice,
        )
      }
      val entries = watchlistRepo.allEntriesFlow.first()
      val watchlistSet = entries.map { it.packageName }.toSet()
      val snapshot =
        scannerRepo.scanDevice(
          watchlist = watchlistSet,
          defaultPackages = WatchlistRepository.DEFAULT_SUSPICIOUS_PACKAGES,
        )
      _uiState.update {
        it.copy(
          isScanning = false,
          hasScannedOnce = true,
          totalAppsChecked = snapshot.totalAppsChecked,
          watchlistCount = snapshot.watchlistCount,
          foundMalware = snapshot.matches,
          // Auto-select all detected malware packages, matching Python self.listbox.select_set(0, tk.END)
          selectedPackages = snapshot.matches.map { match -> match.packageName }.toSet(),
          installedUserApps = snapshot.userApps,
        )
      }
    }
  }

  fun togglePackageSelection(packageName: String) {
    _uiState.update { state ->
      val next =
        if (packageName in state.selectedPackages) {
          state.selectedPackages - packageName
        } else {
          state.selectedPackages + packageName
        }
      state.copy(selectedPackages = next)
    }
  }

  fun selectAllFound() {
    _uiState.update { state ->
      state.copy(selectedPackages = state.foundMalware.map { it.packageName }.toSet())
    }
  }

  fun clearSelection() {
    _uiState.update { it.copy(selectedPackages = emptySet()) }
  }

  fun requestRemoveMalware() {
    val selected =
      _uiState.value.foundMalware
        .map { it.packageName }
        .filter { it in _uiState.value.selectedPackages }
    if (selected.isEmpty()) {
      _uiState.update { it.copy(showSelectFirstDialog = true) }
    } else {
      _uiState.update { it.copy(pendingConfirmPackages = selected) }
    }
  }

  fun dismissSelectFirstDialog() {
    _uiState.update { it.copy(showSelectFirstDialog = false) }
  }

  fun cancelConfirmUninstall() {
    _uiState.update { it.copy(pendingConfirmPackages = emptyList()) }
  }

  fun confirmStartUninstallQueue() {
    val packages = _uiState.value.pendingConfirmPackages
    if (packages.isEmpty()) return
    val first = packages.first()
    val rest = packages.drop(1)
    _uiState.update {
      it.copy(
        pendingConfirmPackages = emptyList(),
        activeUninstallPackage = first,
        remainingUninstallQueue = rest,
        accumulatedOutcomes = emptyList(),
      )
    }
  }

  fun onSystemUninstallFinished(packageName: String) {
    val removed = !scannerRepo.isPackageInstalled(packageName)
    val outcome = UninstallOutcome(packageName = packageName, success = removed)
    val state = _uiState.value
    val updatedOutcomes = state.accumulatedOutcomes + outcome
    val nextQueue = state.remainingUninstallQueue

    if (nextQueue.isNotEmpty()) {
      _uiState.update {
        it.copy(
          activeUninstallPackage = nextQueue.first(),
          remainingUninstallQueue = nextQueue.drop(1),
          accumulatedOutcomes = updatedOutcomes,
        )
      }
    } else {
      _uiState.update {
        it.copy(
          activeUninstallPackage = null,
          remainingUninstallQueue = emptyList(),
          accumulatedOutcomes = emptyList(),
          finishedUninstallResults = updatedOutcomes,
        )
      }
      // Re-scan automatically after uninstall queue completes (matches Python self.scan_malware())
      scanMalware()
    }
  }

  fun dismissUninstallResults() {
    _uiState.update { it.copy(finishedUninstallResults = null) }
  }

  fun addWatchlistPackages(
    rawInput: String,
    successFormatter: (Int) -> String,
    invalidMessage: String,
  ) {
    viewModelScope.launch {
      val added = watchlistRepo.addPackages(rawInput)
      _uiState.update {
        it.copy(
          snackbarMessage = if (added > 0) successFormatter(added) else invalidMessage,
        )
      }
    }
  }

  fun flagAppInWatchlist(packageName: String, message: String) {
    viewModelScope.launch {
      val added = watchlistRepo.addSinglePackage(packageName)
      if (added) {
        _uiState.update { it.copy(snackbarMessage = message) }
      }
    }
  }

  fun removeCustomWatchlistPackage(packageName: String) {
    viewModelScope.launch {
      watchlistRepo.removeCustomPackage(packageName)
    }
  }

  fun importWatchlistFromUri(
    uri: Uri,
    successFormatter: (Int) -> String,
    invalidMessage: String,
  ) {
    viewModelScope.launch {
      val content =
        withContext(Dispatchers.IO) {
          runCatching {
            getApplication<Application>().contentResolver.openInputStream(uri)?.bufferedReader()?.use {
              it.readText()
            }
          }.getOrNull()
        }
      if (content != null) {
        val added = watchlistRepo.addPackages(content)
        _uiState.update {
          it.copy(snackbarMessage = if (added > 0) successFormatter(added) else invalidMessage)
        }
      } else {
        _uiState.update { it.copy(snackbarMessage = invalidMessage) }
      }
    }
  }

  fun exportWatchlistToUri(uri: Uri, exportedMessage: String) {
    viewModelScope.launch {
      val text = watchlistRepo.formatExportText(_uiState.value.watchlistEntries)
      val ok =
        withContext(Dispatchers.IO) {
          runCatching {
            getApplication<Application>().contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
              it.write(text)
            }
            true
          }.getOrDefault(false)
        }
      if (ok) {
        _uiState.update { it.copy(snackbarMessage = exportedMessage) }
      }
    }
  }

  fun updateAppsSearchQuery(query: String) {
    _uiState.update { it.copy(appsSearchQuery = query) }
  }

  fun clearSnackbar() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  private fun refreshAppsWatchlistStatus(watchlistSet: Set<String>) {
    _uiState.update { state ->
      val updatedApps =
        state.installedUserApps.map { app ->
          app.copy(isInWatchlist = app.packageName in watchlistSet)
        }
      val updatedMatches =
        state.foundMalware.filter { it.packageName in watchlistSet }
      state.copy(
        installedUserApps = updatedApps,
        foundMalware = updatedMatches,
        selectedPackages = state.selectedPackages.intersect(updatedMatches.map { it.packageName }.toSet()),
      )
    }
  }
}
