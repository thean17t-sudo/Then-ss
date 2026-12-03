package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.watchlistDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "suspicious_watchlist")

class WatchlistRepository(private val context: Context) {

  companion object {
    val DEFAULT_SUSPICIOUS_PACKAGES: Set<String> =
      setOf(
        "com.example.fakebank",
        "com.example.spyware",
      )

    private val CUSTOM_PACKAGES_KEY = stringSetPreferencesKey("custom_suspicious_packages")
    private val PACKAGE_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z0-9_]+)+$")
  }

  val customPackagesFlow: Flow<Set<String>> =
    context.watchlistDataStore.data.map { prefs ->
      prefs[CUSTOM_PACKAGES_KEY] ?: emptySet()
    }

  val allEntriesFlow: Flow<List<WatchlistEntry>> =
    customPackagesFlow.map { customSet ->
      val combined = (DEFAULT_SUSPICIOUS_PACKAGES + customSet).sorted()
      combined.map { pkg ->
        WatchlistEntry(
          packageName = pkg,
          isDefault = pkg in DEFAULT_SUSPICIOUS_PACKAGES,
        )
      }
    }

  fun parsePackageLines(rawInput: String): List<String> {
    return rawInput
      .lineSequence()
      .map { it.trim() }
      .filter { it.isNotEmpty() && !it.startsWith("#") }
      .map { it.removePrefix("package:").trim() }
      .filter { PACKAGE_REGEX.matches(it) }
      .distinct()
      .toList()
  }

  suspend fun addPackages(rawInput: String): Int {
    val parsed = parsePackageLines(rawInput)
    if (parsed.isEmpty()) return 0

    var addedCount = 0
    context.watchlistDataStore.edit { prefs ->
      val current = prefs[CUSTOM_PACKAGES_KEY] ?: emptySet()
      val newItems = parsed.filterNot { it in current || it in DEFAULT_SUSPICIOUS_PACKAGES }
      addedCount = newItems.size
      if (newItems.isNotEmpty()) {
        prefs[CUSTOM_PACKAGES_KEY] = current + newItems
      }
    }
    return addedCount
  }

  suspend fun addSinglePackage(packageName: String): Boolean {
    val clean = packageName.trim()
    if (!PACKAGE_REGEX.matches(clean)) return false
    var added = false
    context.watchlistDataStore.edit { prefs ->
      val current = prefs[CUSTOM_PACKAGES_KEY] ?: emptySet()
      if (clean !in current && clean !in DEFAULT_SUSPICIOUS_PACKAGES) {
        prefs[CUSTOM_PACKAGES_KEY] = current + clean
        added = true
      }
    }
    return added
  }

  suspend fun removeCustomPackage(packageName: String) {
    if (packageName in DEFAULT_SUSPICIOUS_PACKAGES) return
    context.watchlistDataStore.edit { prefs ->
      val current = prefs[CUSTOM_PACKAGES_KEY] ?: emptySet()
      prefs[CUSTOM_PACKAGES_KEY] = current - packageName
    }
  }

  fun formatExportText(entries: List<WatchlistEntry>): String {
    val header =
      "# Thean Scan - Suspicious Packages Watchlist\n" +
        "# One package name per line\n"
    return header + entries.joinToString("\n") { it.packageName } + "\n"
  }
}
