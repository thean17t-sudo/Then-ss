package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DeviceScannerRepository
import com.example.data.WatchlistRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Thean Scan", appName)
  }

  @Test
  fun `watchlist repository parses package lines and ignores comments`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = WatchlistRepository(context)
    val parsed =
      repo.parsePackageLines(
        """
        # Comment line
        com.example.badapp
        package:com.test.spy
        not_a_valid_pkg
        com.example.badapp
        """.trimIndent()
      )
    assertEquals(listOf("com.example.badapp", "com.test.spy"), parsed)
  }

  @Test
  fun `device scanner reads device info and runs scan`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val scanner = DeviceScannerRepository(context)
    val deviceInfo = scanner.readDeviceInfo()
    assertTrue(deviceInfo.isChecked)
    val snapshot =
      scanner.scanDevice(
        watchlist = WatchlistRepository.DEFAULT_SUSPICIOUS_PACKAGES,
        defaultPackages = WatchlistRepository.DEFAULT_SUSPICIOUS_PACKAGES,
      )
    assertEquals(2, snapshot.watchlistCount)
  }
}
