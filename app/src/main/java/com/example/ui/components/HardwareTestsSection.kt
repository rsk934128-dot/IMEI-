package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FullscreenHardwareTest
import com.example.data.HardwareTestHelper
import com.example.data.HardwareTestId
import com.example.data.HardwareTestStatus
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
import kotlinx.coroutines.launch

@Composable
fun HardwareTestsSection(
    deviceName: String,
    testResults: Map<HardwareTestId, HardwareTestStatus>,
    onMarkStatus: (HardwareTestId, HardwareTestStatus) -> Unit,
    onResetTests: () -> Unit,
    onLaunchFullscreenTest: (FullscreenHardwareTest) -> Unit,
    onShareReport: (String) -> Unit,
    onFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isTorchOn by remember { mutableStateOf(false) }
    var isPlayingSound by remember { mutableStateOf(false) }

    // Always turn off torch cleanly when leaving this tab
    DisposableEffect(context) {
        onDispose {
            if (isTorchOn) {
                HardwareTestHelper.setFlashlightEnabled(context, false)
            }
        }
    }

    val total = HardwareTestId.entries.size
    val passed = testResults.values.count { it == HardwareTestStatus.PASS }
    val failed = testResults.values.count { it == HardwareTestStatus.FAIL }
    val tested = passed + failed
    val progress = tested.toFloat() / total.toFloat()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hardware_tests_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "পুরোনো ফোন হার্ডওয়্যার টেস্ট",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "কেনার আগে প্রতিটি অংশ নিজে চালিয়ে পাস/সমস্যা চিহ্নিত করুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = "$tested/$total",
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "পাস: $passed  •  সমস্যা: $failed  •  বাকি: ${total - tested}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onShareReport(HardwareTestHelper.buildTestSummaryReport(deviceName, testResults))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_hardware_test_report_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("রিপোর্ট শেয়ার")
                        }
                        OutlinedButton(
                            onClick = onResetTests,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("reset_hardware_tests_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "রিসেট করুন",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("রিসেট")
                        }
                    }
                }
            }
        }

        items(HardwareTestId.entries, key = { it.name }) { testId ->
            val status = testResults[testId] ?: HardwareTestStatus.UNTESTED
            val icon = when (testId) {
                HardwareTestId.SCREEN_COLOR -> Icons.Filled.Palette
                HardwareTestId.TOUCH_GRID -> Icons.Filled.TouchApp
                HardwareTestId.FLASHLIGHT -> if (isTorchOn) Icons.Filled.FlashlightOff else Icons.Filled.FlashlightOn
                HardwareTestId.VIBRATION -> Icons.Filled.Vibration
                HardwareTestId.SPEAKER -> Icons.Filled.VolumeUp
            }
            val actionLabel = when (testId) {
                HardwareTestId.SCREEN_COLOR -> "স্ক্রিন খুলুন"
                HardwareTestId.TOUCH_GRID -> "গ্রিড খুলুন"
                HardwareTestId.FLASHLIGHT -> if (isTorchOn) "বন্ধ করুন" else "চালু করুন"
                HardwareTestId.VIBRATION -> "ভাইব্রেট করুন"
                HardwareTestId.SPEAKER -> if (isPlayingSound) "বাজছে..." else "সাউন্ড চালান"
            }

            HardwareTestCard(
                testId = testId,
                icon = icon,
                status = status,
                actionLabel = actionLabel,
                isActionBusy = testId == HardwareTestId.SPEAKER && isPlayingSound,
                onRunTest = {
                    when (testId) {
                        HardwareTestId.SCREEN_COLOR -> onLaunchFullscreenTest(FullscreenHardwareTest.SCREEN_COLOR)
                        HardwareTestId.TOUCH_GRID -> onLaunchFullscreenTest(FullscreenHardwareTest.TOUCH_GRID)
                        HardwareTestId.FLASHLIGHT -> {
                            val nextState = !isTorchOn
                            HardwareTestHelper.setFlashlightEnabled(context, nextState)
                                .onSuccess {
                                    isTorchOn = nextState
                                    onFeedback(if (nextState) "ফ্ল্যাশলাইট চালু হয়েছে" else "ফ্ল্যাশলাইট বন্ধ হয়েছে")
                                }
                                .onFailure { err ->
                                    onFeedback(err.message ?: "ফ্ল্যাশলাইট নিয়ন্ত্রণ করা যায়নি")
                                }
                        }
                        HardwareTestId.VIBRATION -> {
                            HardwareTestHelper.triggerTestVibration(context)
                                .onSuccess { onFeedback("ভাইব্রেশন চালানো হয়েছে—ফোনে কম্পন অনুভব করেছেন কি?") }
                                .onFailure { err -> onFeedback(err.message ?: "ভাইব্রেশন চালু করা যায়নি") }
                        }
                        HardwareTestId.SPEAKER -> {
                            if (!isPlayingSound) {
                                isPlayingSound = true
                                scope.launch {
                                    HardwareTestHelper.playSpeakerTestChime()
                                        .onFailure { onFeedback("অডিও টেস্ট টোন বাজানো যায়নি") }
                                    isPlayingSound = false
                                }
                            }
                        }
                    }
                },
                onMarkPass = { onMarkStatus(testId, HardwareTestStatus.PASS) },
                onMarkFail = { onMarkStatus(testId, HardwareTestStatus.FAIL) }
            )
        }
    }
}

@Composable
private fun HardwareTestCard(
    testId: HardwareTestId,
    icon: ImageVector,
    status: HardwareTestStatus,
    actionLabel: String,
    isActionBusy: Boolean,
    onRunTest: () -> Unit,
    onMarkPass: () -> Unit,
    onMarkFail: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val badgeBg = when (status) {
        HardwareTestStatus.PASS -> if (isDark) StatusValidBgDark else StatusValidBgLight
        HardwareTestStatus.FAIL -> if (isDark) StatusInvalidBgDark else StatusInvalidBgLight
        HardwareTestStatus.UNTESTED -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when (status) {
        HardwareTestStatus.PASS -> if (isDark) StatusValidFgDark else StatusValidFgLight
        HardwareTestStatus.FAIL -> if (isDark) StatusInvalidFgDark else StatusInvalidFgLight
        HardwareTestStatus.UNTESTED -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hardware_test_card_${testId.name.lowercase()}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = when (status) {
                HardwareTestStatus.PASS -> StatusValidAccent.copy(alpha = 0.6f)
                HardwareTestStatus.FAIL -> StatusInvalidAccent.copy(alpha = 0.6f)
                HardwareTestStatus.UNTESTED -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = testId.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                            Text(
                                text = status.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = testId.descriptionBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRunTest,
                    enabled = !isActionBusy,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("run_test_${testId.name.lowercase()}")
                ) {
                    if (isActionBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(actionLabel, maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onMarkPass,
                    shape = RoundedCornerShape(12.dp),
                    colors = if (status == HardwareTestStatus.PASS) {
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = badgeBg,
                            contentColor = badgeFg
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    },
                    modifier = Modifier
                        .weight(0.85f)
                        .height(48.dp)
                        .testTag("mark_pass_${testId.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = StatusValidAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("পাস", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onMarkFail,
                    shape = RoundedCornerShape(12.dp),
                    colors = if (status == HardwareTestStatus.FAIL) {
                        ButtonDefaults.outlinedButtonColors(
                            containerColor = badgeBg,
                            contentColor = badgeFg
                        )
                    } else {
                        ButtonDefaults.outlinedButtonColors()
                    },
                    modifier = Modifier
                        .weight(0.9f)
                        .height(48.dp)
                        .testTag("mark_fail_${testId.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = null,
                        tint = StatusInvalidAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("সমস্যা", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun ScreenColorTestOverlay(
    onResult: (HardwareTestStatus) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val colors = remember {
        listOf(
            "লাল (Red)" to Color(0xFFFF0000),
            "সবুজ (Green)" to Color(0xFF00C853),
            "নীল (Blue)" to Color(0xFF0057FF),
            "সাদা (White)" to Color.White,
            "কালো (Black)" to Color.Black,
            "ধূসর (Gray)" to Color(0xFF808080)
        )
    }
    var index by remember { mutableIntStateOf(0) }
    val (label, activeColor) = colors[index]
    val textColor = if (activeColor == Color.White || activeColor == Color(0xFF00C853)) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(activeColor)
            .clickable { index = (index + 1) % colors.size }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("screen_color_test_overlay")
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.Black.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$label (${index + 1}/${colors.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "পরবর্তী রঙে যেতে স্ক্রিনের যেকোনো জায়গায় ট্যাপ করুন। কোনো কালো ডট বা দাগ আছে কি না দেখুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onResult(HardwareTestStatus.PASS) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("সব ঠিক (পাস)")
            }
            OutlinedButton(
                onClick = { onResult(HardwareTestStatus.FAIL) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("সমস্যা আছে")
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close_hardware_test),
                    tint = if (activeColor == Color.White) Color.White else textColor
                )
            }
        }
    }
}

@Composable
fun TouchGridTestOverlay(
    onResult: (HardwareTestStatus) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val cols = 6
    val rows = 10
    val totalCells = cols * rows
    var touchedCells by remember { mutableStateOf(emptySet<Int>()) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    fun markOffset(offset: Offset) {
        if (boxSize.width <= 0 || boxSize.height <= 0) return
        val col = ((offset.x / boxSize.width) * cols).toInt().coerceIn(0, cols - 1)
        val row = ((offset.y / boxSize.height) * rows).toInt().coerceIn(0, rows - 1)
        val idx = row * cols + col
        if (idx !in touchedCells) {
            touchedCells = touchedCells + idx
        }
    }

    val percent = (touchedCells.size * 100) / totalCells

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1B1A))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("touch_grid_test_overlay")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { boxSize = it }
                .pointerInput(Unit) {
                    detectTapGestures { offset -> markOffset(offset) }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset -> markOffset(offset) },
                        onDrag = { change, _ ->
                            change.consume()
                            markOffset(change.position)
                        }
                    )
                }
        ) {
            val cellW = size.width / cols
            val cellH = size.height / rows
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    val topLeft = Offset(c * cellW, r * cellH)
                    val cellSize = Size(cellW, cellH)
                    if (idx in touchedCells) {
                        drawRect(color = Color(0xFF10B981).copy(alpha = 0.85f), topLeft = topLeft, size = cellSize)
                    }
                    drawRect(
                        color = Color.White.copy(alpha = 0.22f),
                        topLeft = topLeft,
                        size = cellSize,
                        style = Stroke(width = 2f)
                    )
                }
            }
        }

        // Top floating status pill
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp)
        ) {
            Text(
                text = "আঙুল ঘোরান: $percent% (${touchedCells.size}/$totalCells)",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Bottom controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { onResult(HardwareTestStatus.PASS) },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("পাস")
            }
            OutlinedButton(
                onClick = { onResult(HardwareTestStatus.FAIL) },
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.65f),
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("সমস্যা")
            }
            IconButton(
                onClick = { touchedCells = emptySet() },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "গ্রিড রিসেট করুন",
                    tint = Color.White
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.cd_close_hardware_test),
                    tint = Color.White
                )
            }
        }
    }
}
