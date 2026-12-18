package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import java.util.Locale

data class SpecItem(
    val label: String,
    val value: String,
    val isMonospace: Boolean = false
)

data class StorageMetric(
    val label: String,
    val usedText: String,
    val totalText: String,
    val freeText: String,
    val usedFraction: Float
)

data class RealDeviceInfo(
    val displayName: String,
    val manufacturer: String,
    val osVersionText: String,
    val hardwareItems: List<SpecItem>,
    val systemItems: List<SpecItem>,
    val displayItems: List<SpecItem>,
    val ramMetric: StorageMetric,
    val storageMetric: StorageMetric
) {
    fun toShareableSummary(): String = buildString {
        appendLine("ডিভাইস: $displayName")
        appendLine("প্রস্তুতকারক: $manufacturer")
        appendLine("অপারেটিং সিস্টেম: $osVersionText")
        appendLine("RAM: ${ramMetric.usedText} / ${ramMetric.totalText} ব্যবহৃত")
        appendLine("স্টোরেজ: ${storageMetric.usedText} / ${storageMetric.totalText} ব্যবহৃত")
        systemItems.firstOrNull { it.label.contains("সিকিউরিটি") }?.let {
            appendLine("${it.label}: ${it.value}")
        }
    }.trim()
}

object DeviceInfoProvider {

    fun load(context: Context): RealDeviceInfo {
        val manufacturer = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val brand = Build.BRAND.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val model = Build.MODEL
        val displayName = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model
        } else {
            "$manufacturer $model"
        }

        val securityPatch = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Build.VERSION.SECURITY_PATCH.ifBlank { "অজানা" }
        } else {
            "উপলব্ধ নয়"
        }

        val abis = Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { "অজানা" }

        val hardwareItems = listOf(
            SpecItem("প্রস্তুতকারক", manufacturer),
            SpecItem("ব্র্যান্ড", brand),
            SpecItem("মডেল", model, isMonospace = true),
            SpecItem("ডিভাইস কোড", Build.DEVICE, isMonospace = true),
            SpecItem("প্রোডাক্ট", Build.PRODUCT, isMonospace = true),
            SpecItem("বোর্ড / চিপ", Build.BOARD.ifBlank { Build.HARDWARE }, isMonospace = true),
            SpecItem("হার্ডওয়্যার", Build.HARDWARE, isMonospace = true),
            SpecItem("CPU আর্কিটেকচার", abis, isMonospace = true)
        )

        val systemItems = listOf(
            SpecItem("Android ভার্সন", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"),
            SpecItem("সিকিউরিটি প্যাচ", securityPatch, isMonospace = true),
            SpecItem("বিল্ড নম্বর", Build.DISPLAY, isMonospace = true),
            SpecItem("বিল্ড আইডি", Build.ID, isMonospace = true),
            SpecItem("বুটলোডার", Build.BOOTLOADER.ifBlank { "অজানা" }, isMonospace = true),
            SpecItem("IMEI অ্যাক্সেস নীতি", "Android 10+ থেকে সাধারণ অ্যাপের জন্য সীমাবদ্ধ (*#06# ব্যবহার করুন)")
        )

        val metrics = context.resources.displayMetrics
        val displayItems = listOf(
            SpecItem("স্ক্রিন রেজোলিউশন", "${metrics.widthPixels} × ${metrics.heightPixels} px", isMonospace = true),
            SpecItem("পিক্সেল ডেনসিটি", "${metrics.densityDpi} dpi (${String.format(Locale.US, "%.1f", metrics.density)}x)", isMonospace = true)
        )

        val ramMetric = readRamMetric(context)
        val storageMetric = readStorageMetric()

        return RealDeviceInfo(
            displayName = displayName,
            manufacturer = manufacturer,
            osVersionText = "Android ${Build.VERSION.RELEASE} • API ${Build.VERSION.SDK_INT}",
            hardwareItems = hardwareItems,
            systemItems = systemItems,
            displayItems = displayItems,
            ramMetric = ramMetric,
            storageMetric = storageMetric
        )
    }

    private fun readRamMetric(context: Context): StorageMetric {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memoryInfo)
        val total = memoryInfo.totalMem.coerceAtLeast(1L)
        val free = memoryInfo.availMem.coerceIn(0L, total)
        val used = total - free
        val fraction = (used.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
        return StorageMetric(
            label = "RAM (মেমোরি)",
            usedText = formatBytes(used),
            totalText = formatBytes(total),
            freeText = "${formatBytes(free)} খালি",
            usedFraction = fraction
        )
    }

    private fun readStorageMetric(): StorageMetric {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes.coerceAtLeast(1L)
            val free = stat.availableBytes.coerceIn(0L, total)
            val used = total - free
            val fraction = (used.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
            StorageMetric(
                label = "ইন্টারনাল স্টোরেজ",
                usedText = formatBytes(used),
                totalText = formatBytes(total),
                freeText = "${formatBytes(free)} খালি",
                usedFraction = fraction
            )
        } catch (_: Exception) {
            StorageMetric(
                label = "ইন্টারনাল স্টোরেজ",
                usedText = "—",
                totalText = "—",
                freeText = "তথ্য পাওয়া যায়নি",
                usedFraction = 0f
            )
        }
    }

    private fun formatBytes(bytes: Long): String {
        val gb = bytes / (1024.0 * 1024.0 * 1024.0)
        return if (gb >= 1.0) {
            String.format(Locale.US, "%.1f GB", gb)
        } else {
            val mb = bytes / (1024.0 * 1024.0)
            String.format(Locale.US, "%.0f MB", mb)
        }
    }
}
