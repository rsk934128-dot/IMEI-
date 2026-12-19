package com.example.data

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

enum class HardwareTestId(
    val titleBn: String,
    val descriptionBn: String
) {
    SCREEN_COLOR(
        titleBn = "স্ক্রিন কালার ও ডেড পিক্সেল",
        descriptionBn = "লাল, সবুজ, নীল, সাদা, কালো ও ধূসর স্ক্রিন দেখে ডেড পিক্সেল বা বার্ন-ইন খুঁজুন।"
    ),
    TOUCH_GRID(
        titleBn = "টাচস্ক্রিন গ্রিড পরীক্ষা",
        descriptionBn = "পুরো স্ক্রিনের ঘরগুলোতে আঙুল ঘুরিয়ে কোনো ডেড টাচ জোন আছে কি না যাচাই করুন।"
    ),
    FLASHLIGHT(
        titleBn = "ফ্ল্যাশলাইট টর্চ টেস্ট",
        descriptionBn = "পেছনের LED ফ্ল্যাশ চালু ও বন্ধ করে আলো ঠিকমতো জ্বলছে কি না পরীক্ষা করুন।"
    ),
    VIBRATION(
        titleBn = "ভাইব্রেশন মোটর টেস্ট",
        descriptionBn = "৩টি ছোট কম্পন চালিয়ে ফোনের ভাইব্রেশন মোটর সচল আছে কি না দেখুন।"
    ),
    SPEAKER(
        titleBn = "স্পিকার ও অডিও টেস্ট",
        descriptionBn = "তিন-সুরের একটি পরিষ্কার টেস্ট টোন বাজিয়ে স্পিকারের শব্দ ও স্পষ্টতা যাচাই করুন।"
    )
}

enum class HardwareTestStatus(val labelBn: String) {
    UNTESTED("পরীক্ষা হয়নি"),
    PASS("পাস"),
    FAIL("সমস্যা")
}

enum class FullscreenHardwareTest {
    SCREEN_COLOR,
    TOUCH_GRID
}

object HardwareTestHelper {

    fun findFlashCameraId(context: Context): String? {
        return runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return null
            cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    fun setFlashlightEnabled(context: Context, enabled: Boolean): Result<Unit> = runCatching {
        val cameraId = findFlashCameraId(context)
            ?: throw IllegalStateException("এই ডিভাইসে ফ্ল্যাশলাইট পাওয়া যায়নি")
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        cm.setTorchMode(cameraId, enabled)
    }

    @Suppress("DEPRECATION")
    fun triggerTestVibration(context: Context): Result<Unit> = runCatching {
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                ?: throw IllegalStateException("ভাইব্রেশন সার্ভিস পাওয়া যায়নি")
            manager.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                ?: throw IllegalStateException("ভাইব্রেশন সার্ভিস পাওয়া যায়নি")
        }
        if (!vibrator.hasVibrator()) {
            throw IllegalStateException("এই ডিভাইসে ভাইব্রেশন মোটর নেই")
        }
        val pattern = longArrayOf(0, 180, 100, 180, 100, 260)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
        } else {
            vibrator.vibrate(pattern, -1)
        }
    }

    /**
     * Plays a clean synthesized 3-note chime (C5 -> E5 -> G5) via AudioTrack
     * with fade-in/fade-out envelopes so there is no pop/click.
     */
    suspend fun playSpeakerTestChime(): Result<Unit> = withContext(Dispatchers.Default) {
        runCatching {
            val sampleRate = 44100
            val notes = listOf(523.25, 659.25, 783.99) // C5, E5, G5
            val noteSamples = (sampleRate * 0.28).toInt()
            val gapSamples = (sampleRate * 0.06).toInt()
            val totalSamples = notes.size * noteSamples + (notes.size - 1) * gapSamples
            val pcm = ShortArray(totalSamples)
            val fadeSamples = (sampleRate * 0.025).toInt()

            var writeIndex = 0
            notes.forEachIndexed { idx, freq ->
                for (i in 0 until noteSamples) {
                    val env = when {
                        i < fadeSamples -> i.toDouble() / fadeSamples
                        i > noteSamples - fadeSamples -> (noteSamples - i).toDouble() / fadeSamples
                        else -> 1.0
                    }
                    val sample = sin(2.0 * PI * freq * i / sampleRate) * 0.45 * env
                    pcm[writeIndex++] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
                if (idx < notes.lastIndex) {
                    writeIndex += gapSamples
                }
            }

            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()

            val track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = ((totalSamples.toDouble() / sampleRate) * 1000).toLong() + 120L
                delay(durationMs)
            } finally {
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    fun buildTestSummaryReport(
        deviceName: String,
        results: Map<HardwareTestId, HardwareTestStatus>
    ): String = buildString {
        appendLine("পুরোনো ফোন হার্ডওয়্যার টেস্ট রিপোর্ট")
        appendLine("ডিভাইস: $deviceName")
        val passed = results.values.count { it == HardwareTestStatus.PASS }
        val failed = results.values.count { it == HardwareTestStatus.FAIL }
        val tested = passed + failed
        appendLine("সারাংশ: $tested/${HardwareTestId.entries.size} পরীক্ষিত (পাস: $passed, সমস্যা: $failed)")
        appendLine("──────────────────")
        HardwareTestId.entries.forEach { test ->
            val status = results[test] ?: HardwareTestStatus.UNTESTED
            val mark = when (status) {
                HardwareTestStatus.PASS -> "✓"
                HardwareTestStatus.FAIL -> "✕"
                HardwareTestStatus.UNTESTED -> "○"
            }
            appendLine("$mark ${test.titleBn}: ${status.labelBn}")
        }
        append("তৈরি: IMEI চেকার অ্যাপ")
    }
}
