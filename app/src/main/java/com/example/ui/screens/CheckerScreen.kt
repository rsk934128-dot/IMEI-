package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BoxMatchReport
import com.example.data.ImeiAnalysisResult
import com.example.ui.CheckerMode
import com.example.ui.HistoryEntry
import com.example.ui.MainUiState
import com.example.ui.components.BoxMatchSection
import com.example.ui.components.HeroBanner
import com.example.ui.components.ImeiLocationDiagramCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SegmentCdColor
import com.example.ui.theme.SegmentCdInvalidColor
import com.example.ui.theme.SegmentSnrColor
import com.example.ui.theme.SegmentTacColor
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
fun CheckerScreen(
    uiState: MainUiState,
    onImeiChange: (String) -> Unit,
    onAnalyzeClick: () -> Unit,
    onPasteClick: () -> Unit,
    onClearClick: () -> Unit,
    onDialUssdClick: () -> Unit,
    onCopyUssdClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onCopyImeiClick: (String) -> Unit,
    onHistoryClick: (String) -> Unit,
    onToggleLuhnMath: () -> Unit,
    onOpenGuideClick: () -> Unit,
    onSaveToRecordClick: (imei1: String, imei2: String) -> Unit,
    onSelectMode: (CheckerMode) -> Unit,
    onMatchPhone1Change: (String) -> Unit,
    onMatchPhone2Change: (String) -> Unit,
    onMatchBox1Change: (String) -> Unit,
    onMatchBox2Change: (String) -> Unit,
    onPasteMatchField: ((String) -> Unit) -> Unit,
    onScanImeiClick: () -> Unit,
    onPickGalleryImeiClick: () -> Unit,
    onScanMatchField: ((String) -> Unit) -> Unit,
    onPickGalleryForBox: () -> Unit,
    onShareSingleReportCard: (ImeiAnalysisResult) -> Unit,
    onShareBoxReportCard: (BoxMatchReport) -> Unit,
    onClearBoxMatch: () -> Unit,
    onRunBoxMatch: () -> Unit,
    onCopyReport: (String) -> Unit,
    onShareReport: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Switcher: Single IMEI vs Box & Dual-SIM Match
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = uiState.checkerMode == CheckerMode.SINGLE,
                        onClick = { onSelectMode(CheckerMode.SINGLE) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("checker_mode_single"),
                        label = { Text("একক যাচাই", maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    FilterChip(
                        selected = uiState.checkerMode == CheckerMode.BOX_MATCH,
                        onClick = { onSelectMode(CheckerMode.BOX_MATCH) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("checker_mode_box_match"),
                        label = { Text("বক্স/ডুয়াল-সিম ম্যাচ", maxLines = 1) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.CompareArrows,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }

            if (uiState.checkerMode == CheckerMode.SINGLE) {
                item {
                    HeroBanner(onDialUssdClick = onDialUssdClick)
                }

                item {
                    NoticeBannerCard(onOpenGuideClick = onOpenGuideClick)
                }

                item {
                    QuickCheckActionsRow(
                        onCopyUssdClick = onCopyUssdClick,
                        onOpenSettingsClick = onOpenSettingsClick
                    )
                }

                item {
                    ImeiInputCard(
                        value = uiState.imeiInput,
                        onValueChange = onImeiChange,
                        onPasteClick = onPasteClick,
                        onScanClick = onScanImeiClick,
                        onPickGalleryClick = onPickGalleryImeiClick,
                        onClearClick = onClearClick,
                        onAnalyzeClick = {
                            keyboardController?.hide()
                            onAnalyzeClick()
                        }
                    )
                }

                if (uiState.history.isNotEmpty()) {
                    item {
                        HistoryStrip(
                            entries = uiState.history,
                            onSelect = onHistoryClick
                        )
                    }
                }

                item {
                    AnimatedVisibility(
                        visible = uiState.analysisResult != null,
                        enter = fadeIn(spring()) + expandVertically(spring()),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        uiState.analysisResult?.let { result ->
                            AnalysisResultCard(
                                result = result,
                                showLuhnMath = uiState.showLuhnMath,
                                onToggleLuhnMath = onToggleLuhnMath,
                                onCopyImei = onCopyImeiClick,
                                onShareImageCard = { onShareSingleReportCard(result) },
                                onSaveToRecord = { digits -> onSaveToRecordClick(digits, "") }
                            )
                        }
                    }
                    if (uiState.analysisResult == null) {
                        EmptyValidatorHintCard()
                    }
                }

                item {
                    ImeiLocationDiagramCard()
                }
            } else {
                item {
                    BoxMatchSection(
                        phoneImei1 = uiState.matchPhone1,
                        phoneImei2 = uiState.matchPhone2,
                        boxImei1 = uiState.matchBox1,
                        boxImei2 = uiState.matchBox2,
                        report = uiState.matchReport,
                        onPhoneImei1Change = onMatchPhone1Change,
                        onPhoneImei2Change = onMatchPhone2Change,
                        onBoxImei1Change = onMatchBox1Change,
                        onBoxImei2Change = onMatchBox2Change,
                        onPasteField = onPasteMatchField,
                        onScanField = onScanMatchField,
                        onPickBoxPhotoClick = onPickGalleryForBox,
                        onClearAll = onClearBoxMatch,
                        onCompareClick = onRunBoxMatch,
                        onCopyReport = onCopyReport,
                        onShareReport = onShareReport,
                        onShareReportCard = onShareBoxReportCard,
                        onSavePairToRecord = onSaveToRecordClick
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticeBannerCard(onOpenGuideClick: () -> Unit) {
    val isDark = isSystemInDarkTheme()
    val bg = if (isDark) StatusWarningBgDark else StatusWarningBgLight
    val fg = if (isDark) StatusWarningFgDark else StatusWarningFgLight

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenGuideClick)
            .testTag("imei_policy_notice_card"),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, StatusWarningAccent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(StatusWarningAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.GppBad,
                    contentDescription = null,
                    tint = StatusWarningAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "APK দিয়ে IMEI পরিবর্তন করা যায় না",
                    style = MaterialTheme.typography.titleSmall,
                    color = fg,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Android নিরাপত্তা ও আইনে এটি নিষিদ্ধ। বিস্তারিত কারণ ও বৈধভাবে চেক করার নিয়ম জানতে ট্যাপ করুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = fg.copy(alpha = 0.9f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun QuickCheckActionsRow(
    onCopyUssdClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onCopyUssdClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("copy_ussd_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_code),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "*#06# কপি",
                style = MaterialTheme.typography.labelLarge
            )
        }
        OutlinedButton(
            onClick = onOpenSettingsClick,
            modifier = Modifier
                .weight(1f)
                .height(52.dp)
                .testTag("open_about_settings_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "ফোন সেটিংস",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun ImeiInputCard(
    value: String,
    onValueChange: (String) -> Unit,
    onPasteClick: () -> Unit,
    onScanClick: () -> Unit,
    onPickGalleryClick: () -> Unit,
    onClearClick: () -> Unit,
    onAnalyzeClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "১৫-ডিজিট IMEI যাচাইকারী",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (value.length == 15) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = "${value.length}/15",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = if (value.length == 15) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "বক্স, রসিদ বা *#06# থেকে প্রাপ্ত ১৫ ডিজিটের নম্বর লিখুন:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("imei_input_field"),
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.6.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                placeholder = {
                    Text(
                        text = "000000000000000",
                        fontFamily = JetBrainsMonoFontFamily,
                        letterSpacing = 1.5.sp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { onAnalyzeClick() }),
                trailingIcon = {
                    if (value.isNotEmpty()) {
                        IconButton(
                            onClick = onClearClick,
                            modifier = Modifier.testTag("clear_imei_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_clear_input),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        IconButton(
                            onClick = onPasteClick,
                            modifier = Modifier.testTag("paste_imei_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentPaste,
                                contentDescription = stringResource(R.string.cd_paste_imei),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onScanClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("scan_imei_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = stringResource(R.string.cd_scan_barcode),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("বারকোড স্ক্যান", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                Button(
                    onClick = onAnalyzeClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("analyze_imei_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("IMEI যাচাই", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPickGalleryClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("pick_gallery_imei_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ImageSearch,
                        contentDescription = stringResource(R.string.cd_pick_gallery_imei),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ছবি থেকে পড়ুন", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPasteClick,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(0.7f)
                        .height(48.dp)
                        .testTag("paste_action_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentPaste,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("পেস্ট", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun HistoryStrip(
    entries: List<HistoryEntry>,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "সাম্প্রতিক যাচাই (এই সেশন)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            entries.forEach { entry ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (entry.isValid) StatusValidAccent.copy(alpha = 0.4f)
                        else StatusInvalidAccent.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onSelect(entry.digits) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (entry.isValid) StatusValidAccent else StatusInvalidAccent)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${entry.digits.take(6)}…${entry.digits.takeLast(4)}",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalysisResultCard(
    result: ImeiAnalysisResult,
    showLuhnMath: Boolean,
    onToggleLuhnMath: () -> Unit,
    onCopyImei: (String) -> Unit,
    onShareImageCard: () -> Unit,
    onSaveToRecord: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val statusBg = if (result.isLuhnValid) {
        if (isDark) StatusValidBgDark else StatusValidBgLight
    } else {
        if (isDark) StatusInvalidBgDark else StatusInvalidBgLight
    }
    val statusFg = if (result.isLuhnValid) {
        if (isDark) StatusValidFgDark else StatusValidFgLight
    } else {
        if (isDark) StatusInvalidFgDark else StatusInvalidFgLight
    }
    val statusAccent = if (result.isLuhnValid) StatusValidAccent else StatusInvalidAccent

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("imei_analysis_result_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.2.dp, statusAccent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Verdict Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = statusBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (result.isLuhnValid) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = stringResource(
                            if (result.isLuhnValid) R.string.cd_valid_icon else R.string.cd_invalid_icon
                        ),
                        tint = statusAccent,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                !result.isValidLength -> "অসম্পূর্ণ IMEI নম্বর"
                                result.isLuhnValid -> "বৈধ IMEI ফরম্যাট (Luhn পাস)"
                                else -> "অবৈধ চেকসাম (Luhn মেলেনি)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = statusFg,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = result.errorMessageBn
                                ?: "এই ১৫-ডিজিট নম্বরটি GSMA-র Luhn গাণিতিক চেকসাম পরীক্ষায় উত্তীর্ণ হয়েছে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = statusFg.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            if (result.isValidLength) {
                Spacer(modifier = Modifier.height(16.dp))

                // Formatted IMEI + Copy Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = result.formattedImei,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { onCopyImei(result.cleanedDigits) },
                        modifier = Modifier.testTag("copy_analyzed_imei_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_code),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Segmented IMEI Structure: TAC (8) • SNR (6) • CD (1)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ImeiSegmentBox(
                        label = "TAC (৮ ডিজিট)",
                        subLabel = "মডেল কোড",
                        digits = result.tac,
                        color = SegmentTacColor,
                        modifier = Modifier.weight(1.45f)
                    )
                    ImeiSegmentBox(
                        label = "SNR (৬ ডিজিট)",
                        subLabel = "সিরিয়াল নম্বর",
                        digits = result.snr,
                        color = SegmentSnrColor,
                        modifier = Modifier.weight(1.25f)
                    )
                    ImeiSegmentBox(
                        label = "CD",
                        subLabel = "চেক ডিজিট",
                        digits = result.actualCheckDigit?.toString().orEmpty(),
                        color = if (result.isLuhnValid) SegmentCdColor else SegmentCdInvalidColor,
                        modifier = Modifier.weight(0.65f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(12.dp))

                // GSMA Reporting Body Identifier (RBI) Info
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "GSMA রিপোর্টিং বডি (প্রথম ২ ডিজিট: ${result.rbiCode})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = result.rbiAuthority,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Expandable Luhn Math Breakdown
                TextButton(
                    onClick = onToggleLuhnMath,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("toggle_luhn_math_button")
                ) {
                    Text(
                        text = if (showLuhnMath) "Luhn গণনা বিবরণ লুকান" else "Luhn গণনা বিবরণ দেখুন",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (showLuhnMath) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = stringResource(R.string.cd_expand_section),
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(visible = showLuhnMath) {
                    LuhnMathBreakdown(result = result)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShareImageCard,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_single_image_card_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = stringResource(R.string.cd_share_image_card),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ইমেজ কার্ড",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = { onSaveToRecord(result.cleanedDigits) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_analyzed_to_record_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "রেকর্ডে সেভ",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImeiSegmentBox(
    label: String,
    subLabel: String,
    digits: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = digits,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = color,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = subLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LuhnMathBreakdown(result: ImeiAnalysisResult) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "প্রথম ১৪ ডিজিটের Luhn রূপান্তর (জোড় অবস্থান × ২):",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                result.luhnSteps.forEach { step ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (step.doubled) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${step.originalDigit}${if (step.doubled) "×2" else ""}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${step.transformedValue}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "মোট যোগফল (প্রথম ১৪): ${result.luhnSumWithoutCheck} • প্রত্যাশিত চেক ডিজিট: ${result.expectedCheckDigit} • প্রদত্ত চেক ডিজিট: ${result.actualCheckDigit}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyValidatorHintCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = "কীভাবে যাচাই শুরু করবেন?",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "উপরের বাটনে ট্যাপ করে *#06# ডায়াল করুন, তারপর ১৫ ডিজিটের IMEI নম্বরটি কপি করে এখানে যাচাই করুন। যাচাইকৃত নম্বর আপনার ব্যক্তিগত Google অ্যাকাউন্টের নিরাপদ হিস্ট্রিতে সংরক্ষিত হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
