package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.CheckStatus
import com.example.data.ImeiValidator
import com.example.data.MatchCheckRow
import com.example.data.MatchVerdict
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
fun BoxMatchSection(
    phoneImei1: String,
    phoneImei2: String,
    boxImei1: String,
    boxImei2: String,
    report: BoxMatchReport?,
    onPhoneImei1Change: (String) -> Unit,
    onPhoneImei2Change: (String) -> Unit,
    onBoxImei1Change: (String) -> Unit,
    onBoxImei2Change: (String) -> Unit,
    onPasteField: (onValue: (String) -> Unit) -> Unit,
    onScanField: (onValue: (String) -> Unit) -> Unit,
    onPickBoxPhotoClick: () -> Unit,
    onClearAll: () -> Unit,
    onCompareClick: () -> Unit,
    onCopyReport: (String) -> Unit,
    onShareReport: (String) -> Unit,
    onShareReportCard: (BoxMatchReport) -> Unit,
    onSavePairToRecord: (imei1: String, imei2: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboard = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Input Group: Phone IMEIs (*#06#)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "ফোনের স্ক্রিন থেকে (*#06#)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(
                        onClick = onClearAll,
                        modifier = Modifier.testTag("box_match_clear_button")
                    ) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("রিসেট")
                    }
                }

                ImeiMatchField(
                    label = "ফোন IMEI 1 *",
                    value = phoneImei1,
                    onValueChange = onPhoneImei1Change,
                    onPaste = { onPasteField(onPhoneImei1Change) },
                    onScan = { onScanField(onPhoneImei1Change) },
                    testTag = "match_phone_imei1"
                )
                ImeiMatchField(
                    label = "ফোন IMEI 2 (ঐচ্ছিক, ডুয়াল সিম)",
                    value = phoneImei2,
                    onValueChange = onPhoneImei2Change,
                    onPaste = { onPasteField(onPhoneImei2Change) },
                    onScan = { onScanField(onPhoneImei2Change) },
                    testTag = "match_phone_imei2"
                )
            }
        }

        // Input Group: Box / Invoice IMEIs
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            imageVector = Icons.Filled.Inventory2,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "বক্স ও ইনভয়েসের স্টিকার থেকে",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onPickBoxPhotoClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("pick_box_photo_autofill_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ImageSearch,
                        contentDescription = stringResource(R.string.cd_pick_gallery_imei),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("বক্স বা রসিদের ছবি থেকে অটো-ফিল", maxLines = 1)
                }

                ImeiMatchField(
                    label = "বক্স IMEI 1 *",
                    value = boxImei1,
                    onValueChange = onBoxImei1Change,
                    onPaste = { onPasteField(onBoxImei1Change) },
                    onScan = { onScanField(onBoxImei1Change) },
                    testTag = "match_box_imei1"
                )
                ImeiMatchField(
                    label = "বক্স IMEI 2 (ঐচ্ছিক, ডুয়াল সিম)",
                    value = boxImei2,
                    onValueChange = onBoxImei2Change,
                    onPaste = { onPasteField(onBoxImei2Change) },
                    onScan = { onScanField(onBoxImei2Change) },
                    imeAction = ImeAction.Done,
                    testTag = "match_box_imei2"
                )
            }
        }

        // Primary Compare Button
        Button(
            onClick = {
                keyboard?.hide()
                onCompareClick()
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("run_box_match_button")
        ) {
            Icon(
                imageVector = Icons.Filled.CompareArrows,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "ফোন ও বক্স মিলিয়ে দেখুন",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // Match Result Report Card
        AnimatedVisibility(
            visible = report != null,
            enter = fadeIn(spring()) + expandVertically(spring()),
            exit = fadeOut() + shrinkVertically()
        ) {
            report?.let { r ->
                BoxMatchResultCard(
                    report = r,
                    onCopyReport = { onCopyReport(r.toShareableReport()) },
                    onShareReport = { onShareReport(r.toShareableReport()) },
                    onShareReportCard = { onShareReportCard(r) },
                    onSaveToRecord = { onSavePairToRecord(r.phoneImei1, r.phoneImei2) }
                )
            }
        }
    }
}

@Composable
private fun ImeiMatchField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onPaste: () -> Unit,
    onScan: () -> Unit,
    imeAction: ImeAction = ImeAction.Next,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = { onValueChange(ImeiValidator.sanitizeInput(it)) },
        label = { Text(label) },
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        supportingText = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (value.length == 15) {
                    val ok = ImeiValidator.analyze(value).isLuhnValid
                    Text(
                        text = if (ok) "Luhn বৈধ" else "Luhn চেকসাম মেলেনি",
                        color = if (ok) StatusValidAccent else StatusInvalidAccent
                    )
                } else {
                    Text(if (value.isEmpty()) "১৫ ডিজিট লিখুন" else "অসম্পূর্ণ")
                }
                Text(
                    text = "${value.length}/15",
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
        },
        trailingIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onScan,
                    modifier = Modifier.testTag("${testTag}_scan_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = stringResource(R.string.cd_scan_barcode),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onPaste,
                    modifier = Modifier.testTag("${testTag}_paste_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentPaste,
                        contentDescription = stringResource(R.string.cd_paste_imei),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}

@Composable
private fun BoxMatchResultCard(
    report: BoxMatchReport,
    onCopyReport: () -> Unit,
    onShareReport: () -> Unit,
    onShareReportCard: () -> Unit,
    onSaveToRecord: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val (bg, fg, accent) = when (report.verdict) {
        MatchVerdict.PERFECT_MATCH -> Triple(
            if (isDark) StatusValidBgDark else StatusValidBgLight,
            if (isDark) StatusValidFgDark else StatusValidFgLight,
            StatusValidAccent
        )
        MatchVerdict.MATCH_WITH_WARNING, MatchVerdict.INCOMPLETE -> Triple(
            if (isDark) StatusWarningBgDark else StatusWarningBgLight,
            if (isDark) StatusWarningFgDark else StatusWarningFgLight,
            StatusWarningAccent
        )
        MatchVerdict.MISMATCH_FOUND -> Triple(
            if (isDark) StatusInvalidBgDark else StatusInvalidBgLight,
            if (isDark) StatusInvalidFgDark else StatusInvalidFgLight,
            StatusInvalidAccent
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("box_match_result_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = bg
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = when (report.verdict) {
                            MatchVerdict.PERFECT_MATCH -> Icons.Filled.CheckCircle
                            MatchVerdict.MISMATCH_FOUND -> Icons.Filled.Cancel
                            else -> Icons.Filled.Warning
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = report.verdict.titleBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = fg
                        )
                        Text(
                            text = report.verdict.subtitleBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = fg.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            report.checks.forEachIndexed { index, row ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                MatchCheckRowItem(row)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyReport,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_match_report_button")
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("রিপোর্ট কপি", maxLines = 1)
                }
                Button(
                    onClick = onShareReport,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_match_report_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("শেয়ার করুন", maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onShareReportCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_match_image_card_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = stringResource(R.string.cd_share_image_card),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("ভেরিফিকেশন ইমেজ কার্ড শেয়ার করুন")
            }

            if (report.canSaveToRecord) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSaveToRecord,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_matched_pair_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("উভয় IMEI রেকর্ডে সেভ করুন")
                }
            }
        }
    }
}

@Composable
private fun MatchCheckRowItem(row: MatchCheckRow) {
    val tint = when (row.status) {
        CheckStatus.PASS -> StatusValidAccent
        CheckStatus.WARNING -> StatusWarningAccent
        CheckStatus.FAIL -> StatusInvalidAccent
    }
    val icon = when (row.status) {
        CheckStatus.PASS -> Icons.Filled.CheckCircle
        CheckStatus.WARNING -> Icons.Filled.Warning
        CheckStatus.FAIL -> Icons.Filled.Cancel
    }

    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = row.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = row.detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
