package com.example.data

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import java.util.Locale

enum class BatteryTempState(val labelBn: String) {
    COOL("ঠান্ডা"),
    NORMAL("স্বাভাবিক"),
    WARM("হালকা গরম"),
    HOT("অতিরিক্ত গরম")
}

data class BatteryDiagnostics(
    val levelPercent: Int,
    val statusText: String,
    val isCharging: Boolean,
    val plugSourceText: String,
    val temperatureCelsius: Float,
    val tempState: BatteryTempState,
    val healthText: String,
    val voltageVolts: Float,
    val technology: String
)

data class NetworkDiagnostics(
    val isConnected: Boolean,
    val transportType: String,
    val isValidated: Boolean,
    val isMetered: Boolean,
    val isVpnActive: Boolean,
    val downBandwidthMbps: Int?,
    val upBandwidthMbps: Int?
)

data class SensorDiagnosticItem(
    val name: String,
    val vendor: String,
    val typeLabelBn: String,
    val powerMa: Float,
    val maxRange: Float
)

data class DiagnosticsSnapshot(
    val androidId: String,
    val battery: BatteryDiagnostics,
    val network: NetworkDiagnostics,
    val sensors: List<SensorDiagnosticItem>
)

object DiagnosticsProvider {

    fun loadAll(context: Context): DiagnosticsSnapshot {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        return DiagnosticsSnapshot(
            androidId = readAndroidId(context),
            battery = parseBatteryIntent(batteryIntent),
            network = readNetworkDiagnostics(context),
            sensors = readSensors(context)
        )
    }

    @SuppressLint("HardwareIds")
    fun readAndroidId(context: Context): String {
        return try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
                ?.ifBlank { "উপলব্ধ নয়" }
                ?: "উপলব্ধ নয়"
        } catch (_: Exception) {
            "উপলব্ধ নয়"
        }
    }

    fun parseBatteryIntent(intent: Intent?): BatteryDiagnostics {
        if (intent == null) {
            return BatteryDiagnostics(
                levelPercent = -1,
                statusText = "তথ্য পাওয়া যায়নি",
                isCharging = false,
                plugSourceText = "অজানা",
                temperatureCelsius = 0f,
                tempState = BatteryTempState.NORMAL,
                healthText = "অজানা",
                voltageVolts = 0f,
                technology = "অজানা"
            )
        }

        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else -1

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "চার্জিং হচ্ছে"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "ডিসচার্জ হচ্ছে"
            BatteryManager.BATTERY_STATUS_FULL -> "পূর্ণ চার্জ (১০০%)"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "চার্জ হচ্ছে না"
            else -> "অজানা"
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val plugSource = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC চার্জার"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB কেবল"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "ওয়্যারলেস চার্জার"
            BatteryManager.BATTERY_PLUGGED_DOCK -> "ডক চার্জার"
            else -> "ব্যাটারি মোড"
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val tempC = tempTenths / 10f
        val tempState = when {
            tempC <= 18f && tempC > 0f -> BatteryTempState.COOL
            tempC >= 42f -> BatteryTempState.HOT
            tempC >= 37f -> BatteryTempState.WARM
            else -> BatteryTempState.NORMAL
        }

        val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_UNKNOWN)
        val healthText = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "ভালো (Good)"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "অতিরিক্ত গরম"
            BatteryManager.BATTERY_HEALTH_DEAD -> "নষ্ট / দুর্বল"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "ওভার ভোল্টেজ"
            BatteryManager.BATTERY_HEALTH_COLD -> "অতিরিক্ত ঠান্ডা"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "ত্রুটিপূর্ণ"
            else -> "অজানা"
        }

        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val voltageV = voltageMv / 1000f
        val tech = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.ifBlank { "অজানা" } ?: "অজানা"

        return BatteryDiagnostics(
            levelPercent = percent,
            statusText = statusText,
            isCharging = isCharging,
            plugSourceText = plugSource,
            temperatureCelsius = tempC,
            tempState = tempState,
            healthText = healthText,
            voltageVolts = voltageV,
            technology = tech
        )
    }

    fun readNetworkDiagnostics(context: Context): NetworkDiagnostics {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return offlineNetwork()
            val activeNetwork = cm.activeNetwork ?: return offlineNetwork()
            val caps = cm.getNetworkCapabilities(activeNetwork) ?: return offlineNetwork()

            val isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            val transport = when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "মোবাইল ডেটা (Cellular)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ইথারনেট (LAN)"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> "ব্লুটুথ টেদারিং"
                isVpn -> "VPN সংযোগ"
                else -> "অন্যান্য সংযোগ"
            }

            val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            val isMetered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            val downMbps = (caps.linkDownstreamBandwidthKbps / 1000).takeIf { it > 0 }
            val upMbps = (caps.linkUpstreamBandwidthKbps / 1000).takeIf { it > 0 }

            NetworkDiagnostics(
                isConnected = true,
                transportType = transport,
                isValidated = isValidated,
                isMetered = isMetered,
                isVpnActive = isVpn,
                downBandwidthMbps = downMbps,
                upBandwidthMbps = upMbps
            )
        } catch (_: Exception) {
            offlineNetwork()
        }
    }

    fun readSensors(context: Context): List<SensorDiagnosticItem> {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return emptyList()
        return manager.getSensorList(Sensor.TYPE_ALL).map { sensor ->
            SensorDiagnosticItem(
                name = sensor.name,
                vendor = sensor.vendor.ifBlank { "অজানা ভেন্ডর" },
                typeLabelBn = sensorTypeLabel(sensor.type),
                powerMa = sensor.power,
                maxRange = sensor.maximumRange
            )
        }.sortedBy { it.typeLabelBn }
    }

    private fun offlineNetwork() = NetworkDiagnostics(
        isConnected = false,
        transportType = "অফলাইন / সংযোগ নেই",
        isValidated = false,
        isMetered = false,
        isVpnActive = false,
        downBandwidthMbps = null,
        upBandwidthMbps = null
    )

    private fun sensorTypeLabel(type: Int): String = when (type) {
        Sensor.TYPE_ACCELEROMETER -> "অ্যাক্সেলরোমিটার"
        Sensor.TYPE_GYROSCOPE -> "জাইরোস্কোপ"
        Sensor.TYPE_MAGNETIC_FIELD -> "ম্যাগনেটোমিটার (কম্পাস)"
        Sensor.TYPE_LIGHT -> "লাইট সেন্সর"
        Sensor.TYPE_PROXIMITY -> "প্রক্সিমিটি সেন্সর"
        Sensor.TYPE_PRESSURE -> "ব্যারোমিটার (বায়ুচাপ)"
        Sensor.TYPE_AMBIENT_TEMPERATURE -> "পরিবেশের তাপমাত্রা"
        Sensor.TYPE_RELATIVE_HUMIDITY -> "আর্দ্রতা সেন্সর"
        Sensor.TYPE_GRAVITY -> "গ্র্যাভিটি সেন্সর"
        Sensor.TYPE_LINEAR_ACCELERATION -> "লিনিয়ার অ্যাক্সিলারেশন"
        Sensor.TYPE_ROTATION_VECTOR -> "রোটেশন ভেক্টর"
        Sensor.TYPE_STEP_COUNTER -> "পদক্ষেপ গণক (Step Counter)"
        Sensor.TYPE_STEP_DETECTOR -> "স্টেপ ডিটেক্টর"
        Sensor.TYPE_HEART_RATE -> "হার্ট রেট"
        Sensor.TYPE_GAME_ROTATION_VECTOR -> "গেম রোটেশন ভেক্টর"
        Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "জিওম্যাগনেটিক রোটেশন"
        Sensor.TYPE_SIGNIFICANT_MOTION -> "সিগনিফিক্যান্ট মোশন"
        else -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && type == Sensor.TYPE_ACCELEROMETER_UNCALIBRATED) {
            "আনক্যালিব্রেটেড অ্যাক্সেলরোমিটার"
        } else {
            "অন্যান্য সেন্সর"
        }
    }

    fun formatDecimal(value: Float, decimals: Int = 1): String =
        String.format(Locale.US, "%.${decimals}f", value)
}
