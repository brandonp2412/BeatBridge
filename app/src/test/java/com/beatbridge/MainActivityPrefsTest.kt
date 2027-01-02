package com.beatbridge

import android.Manifest
import android.os.Build
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MainActivityPrefsTest {

    @Test
    fun savedPreferenceKeys_areStableAndDistinct() {
        // Renaming any of these silently drops every user's saved settings.
        assertEquals("beatbridge_prefs", MainActivity.PREFS_NAME)
        assertEquals("selected_device_addresses", MainActivity.PREF_SELECTED_DEVICES)
        assertEquals("selected_app_packages", MainActivity.PREF_SELECTED_APPS)
        assertEquals("launch_delay_seconds", MainActivity.PREF_LAUNCH_DELAY)
        assertEquals("device_ask_", MainActivity.PREF_DEVICE_ASK_PREFIX)
        assertEquals("device_eq_", MainActivity.PREF_DEVICE_EQ_PREFIX)

        val keys = setOf(
            MainActivity.PREF_SELECTED_DEVICES,
            MainActivity.PREF_SELECTED_APPS,
            MainActivity.PREF_ANY_DEVICE,
            MainActivity.PREF_LAUNCH_DELAY,
            MainActivity.PREF_DEVICE_APPS_PREFIX,
            MainActivity.PREF_DEVICE_ASK_PREFIX,
            MainActivity.PREF_DEVICE_EQ_PREFIX,
            MainActivity.PREF_NOTIFICATION_PERMISSION_PROMPTED,
        )
        assertEquals(
            "Preference keys must be unique to avoid collisions in SharedPreferences",
            8, keys.size
        )
    }

    @Test
    fun supportedLanguageTags_coverEveryShippedLocale() {
        // Unit tests run with the app module as working directory.
        val res = File("src/main/res")
        assertTrue("res folder not found at ${res.absolutePath}", res.isDirectory)
        val legacyCodes = mapOf("in" to "id", "iw" to "he", "ji" to "yi")
        val shippedTags = res.listFiles { dir ->
            dir.isDirectory && dir.name.startsWith("values-") && File(dir, "strings.xml").isFile
        }!!.map { dir ->
            val parts = dir.name.removePrefix("values-").split("-")
            val language = legacyCodes[parts[0]] ?: parts[0]
            val region = parts.getOrNull(1)?.removePrefix("r")
            if (region == null) language else "$language-$region"
        }
        assertTrue("no translated values-* folders found", shippedTags.isNotEmpty())
        val missing = shippedTags.filterNot { it in MainActivity.SUPPORTED_LANGUAGE_TAGS }
        assertEquals("Shipped locales missing from SUPPORTED_LANGUAGE_TAGS", emptyList<String>(), missing)
        assertEquals(
            MainActivity.SUPPORTED_LANGUAGE_TAGS.size,
            MainActivity.SUPPORTED_LANGUAGE_TAGS.toSet().size,
        )
    }

    @Test
    fun android13BluetoothRequirements_doNotIncludeNotificationPermission() {
        val permissions = MainActivity.requiredBluetoothPermissions(Build.VERSION_CODES.TIRAMISU)

        assertEquals(listOf(Manifest.permission.BLUETOOTH_CONNECT), permissions)
    }

    @Test
    fun notificationPermissionPrompt_isOnlyShownOnceOnAndroid13Plus() {
        assertEquals(
            true,
            MainActivity.shouldPromptNotificationPermission(
                sdkInt = Build.VERSION_CODES.TIRAMISU,
                isGranted = false,
                wasPrompted = false,
            )
        )
        assertEquals(
            false,
            MainActivity.shouldPromptNotificationPermission(
                sdkInt = Build.VERSION_CODES.TIRAMISU,
                isGranted = false,
                wasPrompted = true,
            )
        )
        assertEquals(
            false,
            MainActivity.shouldPromptNotificationPermission(
                sdkInt = Build.VERSION_CODES.TIRAMISU,
                isGranted = true,
                wasPrompted = false,
            )
        )
        assertEquals(
            false,
            MainActivity.shouldPromptNotificationPermission(
                sdkInt = Build.VERSION_CODES.S,
                isGranted = false,
                wasPrompted = false,
            )
        )
    }

    @Test
    fun preAndroid12BluetoothRequirements_includeLegacyPermissions() {
        val permissions = MainActivity.requiredBluetoothPermissions(Build.VERSION_CODES.R)

        assertEquals(
            listOf(Manifest.permission.BLUETOOTH, Manifest.permission.BLUETOOTH_ADMIN),
            permissions
        )
    }

    @Test
    fun monitoringStartsOnlyWithPermissionAndSomethingConfigured() {
        data class Case(
            val hasBluetoothPermissions: Boolean,
            val anyDevice: Boolean,
            val selectedAddresses: Set<String>,
            val expected: Boolean,
        )
        val device = setOf("AA:BB:CC:DD:EE:FF")
        listOf(
            Case(hasBluetoothPermissions = false, anyDevice = true, selectedAddresses = device, expected = false),
            Case(hasBluetoothPermissions = true, anyDevice = false, selectedAddresses = device, expected = true),
            Case(hasBluetoothPermissions = true, anyDevice = false, selectedAddresses = emptySet(), expected = false),
        ).forEach { case ->
            assertEquals(
                case.toString(),
                case.expected,
                MainActivity.shouldMonitor(
                    hasBluetoothPermissions = case.hasBluetoothPermissions,
                    anyDevice = case.anyDevice,
                    selectedAddresses = case.selectedAddresses,
                ),
            )
        }
    }

    @Test
    fun deviceAppSelectionInheritsGlobalAppsWithoutOverride() {
        assertEquals(
            setOf("com.spotify.music"),
            MainActivity.effectiveAppSelection(
                deviceApps = null,
                globalApps = setOf("com.spotify.music"),
            )
        )
    }

    @Test
    fun explicitEmptyDeviceAppSelectionDoesNotFallBackToGlobalApps() {
        assertEquals(
            emptySet<String>(),
            MainActivity.effectiveAppSelection(
                deviceApps = emptySet(),
                globalApps = setOf("com.spotify.music"),
            )
        )
    }

    @Test
    fun appPickerDeduplicatesPackagesAndSortsNames() {
        val apps = listOf(
            MusicApp("com.example.two", "Zulu"),
            MusicApp("com.example.one", "alpha"),
            MusicApp("com.example.two", "Duplicate launcher entry"),
        )

        assertEquals(
            listOf(
                MusicApp("com.example.one", "alpha"),
                MusicApp("com.example.two", "Zulu"),
            ),
            normalizeMusicApps(apps),
        )
    }
}
