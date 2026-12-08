package com.beatbridge

import android.Manifest
import android.content.Context
import android.content.Intent
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Before
import android.content.pm.PackageManager
import android.os.Build
import android.view.View
import android.widget.FrameLayout
import androidx.core.widget.NestedScrollView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import androidx.test.uiautomator.UiDevice
import org.junit.Assume.assumeTrue
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Automated screenshot capture for the F-Droid / Play Store listing.
 *
 * Four curated listing images are supplemented by a comprehensive settings suite:
 *   01_empty_state      – no paired devices found
 *   02_devices_found    – a few devices, none selected
 *   03_device_selected  – one device selected (checkmark + "Watching" header)
 *   04_full_list        – full realistic device list with selection
 *
 * A [FakeDeviceAdapter] swaps into the RecyclerView so screenshots look
 * realistic without needing Mockito or specific paired hardware.
 *
 * Run:  fastlane screenshots
 */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val uiDevice = UiDevice.getInstance(instrumentation)

    @get:Rule
    val permissions: GrantPermissionRule = GrantPermissionRule.grant(
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.POST_NOTIFICATIONS,
    )
    private val outputDir by lazy {
        File(context.getExternalFilesDir(null), "screenshots").also { it.mkdirs() }
    }

    @Test
    fun screenshot_01_empty_state() {
        capture(
            filename          = "01_empty_state",
            devices           = emptyList(),
            selectedAddress   = null,
        )
    }

    @Test
    fun screenshot_02_devices_found() {
        capture(
            filename        = "02_devices_found",
            devices         = listOf(
                "Car Audio BT"  to "00:1A:7D:DA:71:13",
                "JBL Charge 5"  to "E8:EE:CC:86:01:30",
                "UGREEN-40759"  to "00:02:5B:01:BE:2C",
            ),
            selectedAddress = null,
        )
    }

    @Test
    fun screenshot_03_device_selected() {
        capture(
            filename        = "03_device_selected",
            devices         = listOf(
                "Car Audio BT"  to "00:1A:7D:DA:71:13",
                "JBL Charge 5"  to "E8:EE:CC:86:01:30",
                "UGREEN-40759"  to "00:02:5B:01:BE:2C",
            ),
            selectedAddress = "00:1A:7D:DA:71:13",
            selectedName    = "Car Audio BT",
        )
    }

    @Test
    fun screenshot_04_full_list() {
        capture(
            filename        = "04_full_list",
            devices         = listOf(
                "AirPods Pro"       to "B8:D7:AF:69:CC:10",
                "Car Audio BT"      to "00:1A:7D:DA:71:13",
                "Galaxy Buds2 Pro"  to "F0:6D:8F:88:DE:20",
                "JBL Charge 5"      to "E8:EE:CC:86:01:30",
                "Sony WH-1000XM5"   to "A4:77:33:11:BB:10",
                "UGREEN-40759"      to "00:02:5B:01:BE:2C",
            ),
            selectedAddress = "A4:77:33:11:BB:10",
            selectedName    = "Sony WH-1000XM5",
        )
    }

    @Before
    fun resetFixturePreferences() {
        assertTrue("Screenshot fixtures require an Android emulator",
            Build.FINGERPRINT.startsWith("generic") || Build.FINGERPRINT.contains("emulator") ||
                Build.MODEL.contains("sdk_gphone"))
        context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun screenshot_05_any_device() {
        context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(MainActivity.PREF_ANY_DEVICE, true).commit()
        mainScreen("05_any_device")
    }

    @Test
    fun screenshot_06_launch_delay() {
        context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(MainActivity.PREF_LAUNCH_DELAY, 5).commit()
        mainScreen("06_launch_delay", R.id.slider_delay)
    }

    @Test
    fun screenshot_07_global_apps() {
        mainScreen("07_global_apps", R.id.et_app_search)
    }

    @Test
    fun screenshot_08_language_picker() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { it.findViewById<View>(R.id.language_setting).performClick() }
            assertTrue(uiDevice.wait(Until.hasObject(By.text(context.getString(R.string.system_default))), 5000))
            saveScreenshot("08_language_picker")
        }
    }

    @Test
    fun screenshot_09_per_device_apps() {
        deviceScreen("09_per_device_apps", DeviceAppsActivity::class.java)
    }

    @Test
    fun screenshot_10_ask_on_connection() {
        context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(MainActivity.PREF_DEVICE_ASK_PREFIX + fixtureAddress, true).commit()
        deviceScreen("10_ask_on_connection", DeviceAppsActivity::class.java)
    }

    @Test
    fun screenshot_11_equalizer() {
        deviceScreen("11_equalizer", DeviceEqualizerActivity::class.java)
    }

    @Test
    fun screenshot_12_whats_new() {
        ActivityScenario.launch(WhatsNewActivity::class.java).use {
            saveScreenshot("12_whats_new")
        }
    }

    private val fixtureAddress = "02:00:00:00:00:01"

    private fun deviceScreen(filename: String, activity: Class<out android.app.Activity>) {
        val intent = Intent(context, activity)
            .putExtra(DeviceAppsActivity.EXTRA_DEVICE_ADDRESS, fixtureAddress)
            .putExtra(DeviceAppsActivity.EXTRA_DEVICE_NAME, "Demo headphones")
        ActivityScenario.launch<android.app.Activity>(intent).use {
            assertTrue(uiDevice.wait(Until.hasObject(By.text("Demo headphones")), 5000))
            saveScreenshot(filename)
        }
    }

    private fun mainScreen(filename: String, scrollTo: Int? = null) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            if (scrollTo != null) {
                scenario.onActivity { activity ->
                    val view = activity.findViewById<View>(scrollTo)
                    val root = activity.findViewById<FrameLayout>(android.R.id.content)
                        .getChildAt(0) as NestedScrollView
                    val rect = android.graphics.Rect()
                    view.getDrawingRect(rect)
                    root.offsetDescendantRectToMyCoords(view, rect)
                    root.scrollTo(0, (rect.top - (120 * activity.resources.displayMetrics.density).toInt()).coerceAtLeast(0))
                }
            }
            saveScreenshot(filename)
        }
    }

    private fun saveScreenshot(filename: String) {
        uiDevice.waitForIdle()
        Thread.sleep(500)
        // Dismiss an "isn't responding" dialog from another process, and never capture one.
        uiDevice.findObject(By.res("android", "aerr_wait"))?.let {
            it.click()
            uiDevice.wait(Until.gone(By.res("android", "aerr_wait")), 5000)
        }
        assertTrue("A system error dialog covers $filename",
            !uiDevice.hasObject(By.res("android", "aerr_close")))
        val screenshot = File(outputDir, "$filename.png")
        assertTrue("Could not capture $filename", uiDevice.takeScreenshot(screenshot, 1.0f, 100))
        assertTrue("Screenshot was not written: ${screenshot.absolutePath}", screenshot.isFile)
    }

    private fun capture(
        filename: String,
        devices: List<Pair<String, String>>,
        selectedAddress: String?,
        selectedName: String? = null,
    ) {
        assumeTrue(
            "Skipped: no Bluetooth adapter (activity finishes immediately)",
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)
        )

        context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(MainActivity.PREF_SELECTED_DEVICES, setOfNotNull(selectedAddress))
            .commit()

        uiDevice.wakeUp()
        Thread.sleep(300)

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                    activity.setShowWhenLocked(true)
                    activity.setTurnScreenOn(true)
                } else {
                    @Suppress("DEPRECATION")
                    activity.window.addFlags(
                        android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                    )
                }

                val rvDevices = activity.findViewById<RecyclerView>(R.id.rv_devices)
                val tvEmpty   = activity.findViewById<View>(R.id.tv_empty)
                val tvStatus  = activity.findViewById<TextView>(R.id.tv_status)

                if (devices.isEmpty()) {
                    rvDevices.visibility = View.GONE
                    tvEmpty.visibility   = View.VISIBLE
                    tvStatus.text        = "Choose a Bluetooth device to start"
                } else {
                    tvEmpty.visibility   = View.GONE
                    rvDevices.visibility = View.VISIBLE
                    rvDevices.adapter    = FakeDeviceAdapter(devices, selectedAddress)
                    tvStatus.text = if (selectedName != null) "Watching $selectedName"
                                    else "Choose a Bluetooth device to start"
                }
            }

            Thread.sleep(700) // let layout settle
            saveScreenshot(filename)
        }
    }
}
