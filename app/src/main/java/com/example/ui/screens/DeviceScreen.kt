package com.example.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatteryDiagnostics
import com.example.data.BatteryTempState
import com.example.data.DiagnosticsProvider
import com.example.data.FullscreenHardwareTest
import com.example.data.HardwareTestId
import com.example.data.HardwareTestStatus
import com.example.data.NetworkDiagnostics
import com.example.data.RealDeviceInfo
import com.example.data.SensorDiagnosticItem
import com.example.data.SpecItem
import com.example.data.StorageMetric
import com.example.ui.components.HardwareTestsSection
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusInvalidAccent
import com.example.ui.theme.StatusInvalidBgDark
import com.example.ui.theme.StatusInvalidBgLight
import com.example.ui.theme.StatusInvalidFgDark
import com.example.ui.theme.StatusInvalidFgLight
import com.example.ui.theme.StatusValidAccent
import com.example.ui.theme.StatusValidBgDark
import com.example.ui.theme.StatusValidBgLight
import com.example.ui.theme.StatusValidFgDark
import com.example.ui.theme.StatusValidFgLight
import com.example.ui.theme.StatusWarningAccent
import com.example.ui.theme.StatusWarningBgDark
import com.example.ui.theme.StatusWarningBgLight
import com.example.ui.theme.StatusWarningFgDark
import com.example.ui.theme.StatusWarningFgLight

@Composable
fun DeviceScreen(
    deviceInfo: RealDeviceInfo?,
    hardwareTestResults: Map<HardwareTestId, HardwareTestStatus>,
    onMarkHardwareTest: (HardwareTestId, HardwareTestStatus) -> Unit,
    onResetHardwareTests: () -> Unit,
    onLaunchFullscreenTest: (FullscreenHardwareTest) -> Unit,
    onFeedback: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onCopySummaryClick: (String) -> Unit,
    onCopyText: (label: String, value: String, feedback: String) -> Unit,
    onOpenSettingsClick: () -> Unit,
    onShareText: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (deviceInfo == null) return

    val context = LocalContext.current
    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0: System & ID, 1: Hardware Tests, 2: Battery & Network, 3: Sensors
    var diagnostics by remember { mutableStateOf(DiagnosticsProvider.loadAll(context)) }

    // Live battery updates via ACTION_BATTERY_CHANGED broadcast
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val updatedBattery = DiagnosticsProvider.parseBatteryIntent(intent)
                diagnostics = diagnostics.copy(battery = updatedBattery)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(receiver, filter)
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
                // Safe no-op if already unregistered
            }
        }
    }

    fun refreshAll() {
        diagnostics = DiagnosticsProvider.loadAll(context)
        onRefreshClick()
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            // Section Switcher Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("device_tab_system"),
                    label = { Text("সিস্টেম ও ID", maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                )
                FilterChip(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("device_tab_hardware_tests"),
                    label = { Text("হার্ডওয়্যার টেস্ট", maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                )
                FilterChip(
                    selected = selectedSection == 2,
                    onClick = { selectedSection = 2 },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("device_tab_diagnostics"),
                    label = { Text("ব্যাটারি/নেট", maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                )
                FilterChip(
                    selected = selectedSection == 3,
                    onClick = { selectedSection = 3 },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("device_tab_sensors"),
                    label = {
                        Text(
                            "সেন্সর (${diagnostics.sensors.size})",
                            maxLines = 1,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                )
            }

            when (selectedSection) {
                0 -> SystemAndIdSection(
                    deviceInfo = deviceInfo,
                    androidId = diagnostics.androidId,
                    onRefreshAll = ::refreshAll,
                    onCopySummaryClick = onCopySummaryClick,
                    onCopyAndroidId = {
                        onCopyText("Android ID", diagnostics.androidId, "Android ID কপি করা হয়েছে")
                    },
                    onOpenSettingsClick = onOpenSettingsClick
                )
                1 -> HardwareTestsSection(
                    deviceName = deviceInfo.displayName,
                    testResults = hardwareTestResults,
                    onMarkStatus = onMarkHardwareTest,
                    onResetTests = onResetHardwareTests,
                    onLaunchFullscreenTest = onLaunchFullscreenTest,
                    onShareReport = onShareText,
                    onFeedback = onFeedback
                )
                2 -> BatteryAndNetworkSection(
                    battery = diagnostics.battery,
                    network = diagnostics.network,
                    onRefreshAll = ::refreshAll
                )
                3 -> SensorsSection(
                    sensors = diagnostics.sensors,
                    onRefreshAll = ::refreshAll
                )
            }
        }
    }
}

@Composable
private fun SystemAndIdSection(
    deviceInfo: RealDeviceInfo,
    androidId: String,
    onRefreshAll: () -> Unit,
    onCopySummaryClick: (String) -> Unit,
    onCopyAndroidId: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = deviceInfo.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = deviceInfo.osVersionText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = onRefreshAll,
                            modifier = Modifier.testTag("refresh_device_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "তথ্য রিফ্রেশ করুন",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onCopySummaryClick(deviceInfo.toShareableSummary()) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("copy_device_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_code),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("তথ্য কপি", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = onOpenSettingsClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("device_about_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("About ফোন", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Read-only Android ID Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("android_id_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Fingerprint,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Android ID",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "শুধু দেখার জন্য",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = androidId,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onCopyAndroidId,
                            modifier = Modifier.testTag("copy_android_id_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_code),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Android ID হলো প্রতিটি অ্যাপের জন্য আলাদা সফটওয়্যার আইডি—এটি IMEI নয় এবং এই অ্যাপ এটি পরিবর্তন করে না।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Memory & Storage
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "মেমোরি ও স্টোরেজ",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    MetricProgressRow(deviceInfo.ramMetric)
                    MetricProgressRow(deviceInfo.storageMetric)
                }
            }
        }

        item {
            SpecGroupCard(
                title = "হার্ডওয়্যার তথ্য",
                icon = Icons.Filled.Memory,
                items = deviceInfo.hardwareItems
            )
        }

        item {
            SpecGroupCard(
                title = "Android ও নিরাপত্তা",
                icon = Icons.Filled.Security,
                items = deviceInfo.systemItems
            )
        }

        item {
            SpecGroupCard(
                title = "ডিসপ্লে",
                icon = Icons.Filled.Smartphone,
                items = deviceInfo.displayItems
            )
        }
    }
}

@Composable
private fun BatteryAndNetworkSection(
    battery: BatteryDiagnostics,
    network: NetworkDiagnostics,
    onRefreshAll: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val tempBg = when (battery.tempState) {
        BatteryTempState.HOT -> if (isDark) StatusInvalidBgDark else StatusInvalidBgLight
        BatteryTempState.WARM -> if (isDark) StatusWarningBgDark else StatusWarningBgLight
        else -> if (isDark) StatusValidBgDark else StatusValidBgLight
    }
    val tempFg = when (battery.tempState) {
        BatteryTempState.HOT -> if (isDark) StatusInvalidFgDark else StatusInvalidFgLight
        BatteryTempState.WARM -> if (isDark) StatusWarningFgDark else StatusWarningFgLight
        else -> if (isDark) StatusValidFgDark else StatusValidFgLight
    }
    val tempAccent = when (battery.tempState) {
        BatteryTempState.HOT -> StatusInvalidAccent
        BatteryTempState.WARM -> StatusWarningAccent
        else -> StatusValidAccent
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Battery Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("battery_diagnostics_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (battery.isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ব্যাটারি ডায়াগনস্টিক",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${battery.statusText} • ${battery.plugSourceText}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (battery.levelPercent >= 0) "${battery.levelPercent}%" else "—",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (battery.levelPercent.coerceAtLeast(0)) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = when {
                            battery.levelPercent in 0..15 -> StatusInvalidAccent
                            battery.isCharging -> StatusValidAccent
                            else -> MaterialTheme.colorScheme.primary
                        },
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Temperature Highlight Strip
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = tempBg
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Thermostat,
                                    contentDescription = null,
                                    tint = tempAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ব্যাটারির তাপমাত্রা",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = tempFg
                                )
                            }
                            Text(
                                text = "${DiagnosticsProvider.formatDecimal(battery.temperatureCelsius)}°C (${battery.tempState.labelBn})",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = tempFg
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val batteryItems = listOf(
                        SpecItem("ব্যাটারি হেলথ", battery.healthText),
                        SpecItem("ভোল্টেজ", "${DiagnosticsProvider.formatDecimal(battery.voltageVolts, 2)} V", isMonospace = true),
                        SpecItem("প্রযুক্তি (Technology)", battery.technology, isMonospace = true),
                        SpecItem("চার্জিং সোর্স", battery.plugSourceText)
                    )
                    batteryItems.forEachIndexed { index, spec ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        SpecKeyValueRow(spec)
                    }
                }
            }
        }

        // Network Diagnostics Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("network_diagnostics_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (network.isConnected) MaterialTheme.colorScheme.secondaryContainer
                                    else MaterialTheme.colorScheme.errorContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    !network.isConnected -> Icons.Filled.WifiOff
                                    network.transportType.contains("Wi-Fi") -> Icons.Filled.Wifi
                                    else -> Icons.Filled.CellTower
                                },
                                contentDescription = null,
                                tint = if (network.isConnected) {
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onErrorContainer
                                },
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "নেটওয়ার্ক ধরন ও স্ট্যাটাস",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = network.transportType,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (network.isConnected) StatusValidAccent else StatusInvalidAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = onRefreshAll) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "নেটওয়ার্ক তথ্য রিফ্রেশ করুন"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    val netItems = listOf(
                        SpecItem("সংযোগ অবস্থা", if (network.isConnected) "সংযুক্ত" else "অফলাইন"),
                        SpecItem("ইন্টারনেট যাচাইকৃত", if (network.isValidated) "হ্যাঁ (সক্রিয়)" else "না / সীমিত"),
                        SpecItem("ডেটা ধরন", if (network.isMetered) "মিটার্ড (সীমিত ডেটা)" else "আনমিটার্ড"),
                        SpecItem("VPN সক্রিয়", if (network.isVpnActive) "হ্যাঁ" else "না"),
                        SpecItem(
                            "আনুমানিক ডাউনলিংক",
                            network.downBandwidthMbps?.let { "$it Mbps" } ?: "উপলব্ধ নয়",
                            isMonospace = true
                        ),
                        SpecItem(
                            "আনুমানিক আপলিংক",
                            network.upBandwidthMbps?.let { "$it Mbps" } ?: "উপলব্ধ নয়",
                            isMonospace = true
                        )
                    )
                    netItems.forEachIndexed { index, spec ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        SpecKeyValueRow(spec)
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorsSection(
    sensors: List<SensorDiagnosticItem>,
    onRefreshAll: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("sensors_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sensors,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "মোট ${sensors.size}টি হার্ডওয়্যার সেন্সর শনাক্ত হয়েছে",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "কোনো অতিরিক্ত পারমিশন ছাড়াই ডিভাইসের আসল সেন্সর তালিকা।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    IconButton(onClick = onRefreshAll) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "সেন্সর তালিকা রিফ্রেশ করুন",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        if (sensors.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "এই ডিভাইসে কোনো সেন্সর তথ্য পাওয়া যায়নি।",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(sensors) { sensor ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Sensors,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = sensor.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${sensor.typeLabelBn} • ${sensor.vendor}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "বিদ্যুৎ খরচ: ${DiagnosticsProvider.formatDecimal(sensor.powerMa, 2)} mA • রেঞ্জ: ${DiagnosticsProvider.formatDecimal(sensor.maxRange, 1)}",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricProgressRow(metric: StorageMetric) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = metric.label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "${metric.usedText} / ${metric.totalText}",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LinearProgressIndicator(
            progress = { metric.usedFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round
        )
        Text(
            text = metric.freeText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SpecGroupCard(
    title: String,
    icon: ImageVector,
    items: List<SpecItem>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            items.forEachIndexed { index, spec ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                SpecKeyValueRow(spec)
            }
        }
    }
}

@Composable
private fun SpecKeyValueRow(spec: SpecItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = spec.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = spec.value,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = if (spec.isMonospace) JetBrainsMonoFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.58f)
        )
    }
}
