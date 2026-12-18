package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChecklistState
import com.example.data.ChecklistTemplates
import com.example.data.ChecklistType
import com.example.ui.VaultUiState
import com.example.ui.components.NearbyThanaMapBannerCard
import com.example.ui.theme.EmergencyBannerScrim
import com.example.ui.theme.HeroDeepTeal
import com.example.ui.theme.HeroMintProgress
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusValidAccent

@Composable
fun ChecklistScreen(
    checklistsState: VaultUiState<Map<ChecklistType, ChecklistState>>,
    isSaving: Boolean,
    onToggleStep: (ChecklistType, String, ChecklistState?) -> Unit,
    onSaveNote: (ChecklistType, String, ChecklistState?) -> Unit,
    onResetChecklist: (ChecklistType) -> Unit,
    onDialCode: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenBtrcSms: () -> Unit,
    onOpenThanaMapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTypeName by rememberSaveable { mutableStateOf(ChecklistType.BUY_USED.name) }
    val selectedType = ChecklistType.fromRaw(selectedTypeName)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (checklistsState) {
            VaultUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            is VaultUiState.Error -> Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                Text(
                    text = checklistsState.message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
            is VaultUiState.Success -> {
                val activeState = checklistsState.data[selectedType]
                val steps = ChecklistTemplates.stepsFor(selectedType)
                val completedSet = activeState?.completedStepIds.orEmpty().toSet()
                val doneCount = steps.count { completedSet.contains(it.id) }
                val progress = if (steps.isEmpty()) 0f else doneCount.toFloat() / steps.size.toFloat()

                var noteDraft by remember(selectedType, activeState?.caseNote) {
                    mutableStateOf(activeState?.caseNote.orEmpty())
                }
                LaunchedEffect(selectedType, activeState?.caseNote) {
                    noteDraft = activeState?.caseNote.orEmpty()
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Checklist Mode Selector
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = selectedType == ChecklistType.BUY_USED,
                                onClick = { selectedTypeName = ChecklistType.BUY_USED.name },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("checklist_tab_buy_used"),
                                label = { Text("পুরোনো ফোন কেনা", maxLines = 1) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.ShoppingBag,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            FilterChip(
                                selected = selectedType == ChecklistType.LOST_GD,
                                onClick = { selectedTypeName = ChecklistType.LOST_GD.name },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("checklist_tab_lost_gd"),
                                label = { Text("হারানো ফোন / GD", maxLines = 1) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Gavel,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }

                    // Visual Banner + Progress Summary Card
                    item {
                        val isLostMode = selectedType == ChecklistType.LOST_GD
                        val bannerRes = if (isLostMode) {
                            R.drawable.img_banner_lost_gd_1797626180885
                        } else {
                            R.drawable.img_banner_buy_used_1797626180699
                        }
                        val bannerDesc = stringResource(
                            if (isLostMode) R.string.cd_lost_gd_banner else R.string.cd_buy_used_banner
                        )
                        val scrimColor = if (isLostMode) EmergencyBannerScrim else HeroDeepTeal

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = scrimColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = bannerRes),
                                    contentDescription = bannerDesc,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(
                                                    scrimColor.copy(alpha = 0.94f),
                                                    scrimColor.copy(alpha = 0.72f),
                                                    scrimColor.copy(alpha = 0.18f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = selectedType.titleBn,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = selectedType.subtitleBn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.88f),
                                                modifier = Modifier.fillMaxWidth(0.76f)
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color.Black.copy(alpha = 0.36f)
                                        ) {
                                            IconButton(
                                                onClick = { onResetChecklist(selectedType) },
                                                modifier = Modifier.testTag("reset_checklist_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Refresh,
                                                    contentDescription = "চেকলিস্ট রিসেট করুন",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }

                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$doneCount / ${steps.size} ধাপ সম্পন্ন",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "${(progress * 100).toInt()}%",
                                                fontFamily = JetBrainsMonoFontFamily,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(50)),
                                            color = if (doneCount == steps.size) StatusValidAccent else HeroMintProgress,
                                            trackColor = Color.White.copy(alpha = 0.28f),
                                            strokeCap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Operator Helplines + Official Find My Device / GD / BTRC Card for Lost Phone Mode
                    if (selectedType == ChecklistType.LOST_GD) {
                        item {
                            NearbyThanaMapBannerCard(
                                onOpenMapClick = onOpenThanaMapClick,
                                onOpenGoogleMapsDirect = {
                                    onOpenUrl("https://www.google.com/maps/search/?api=1&query=police+station+thana+near+me")
                                }
                            )
                        }

                        item {
                            OfficialTrackingAndGdCard(
                                onOpenFindMyDevice = { onOpenUrl("https://www.google.com/android/find/") },
                                onOpenOnlineGd = { onOpenUrl("https://gd.police.gov.bd/") },
                                onOpenBtrcSms = onOpenBtrcSms
                            )
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "দ্রুত কল (সিম ব্লক ও জরুরি সহায়তা)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ChecklistTemplates.operatorHelplines.forEach { (name, number) ->
                                        OutlinedButton(
                                            onClick = { onDialCode(number) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Call,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "$name ($number)",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Interactive Checklist Steps
                    items(steps, key = { it.id }) { step ->
                        val isChecked = completedSet.contains(step.id)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleStep(selectedType, step.id, activeState) }
                                .testTag("checklist_step_${step.id}"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isChecked) {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isChecked) StatusValidAccent.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { onToggleStep(selectedType, step.id, activeState) }
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 10.dp, top = 8.dp)
                                ) {
                                    Text(
                                        text = step.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = step.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    step.actionDialCode?.let { dialCode ->
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { onDialCode(dialCode) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(step.actionLabel ?: dialCode)
                                        }
                                    }
                                    step.actionUrl?.let { url ->
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = { onOpenUrl(url) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("step_url_${step.id}")
                                        ) {
                                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(step.actionLabel ?: "খুলুন")
                                        }
                                    }
                                    if (step.id == "buy_btrc_neir") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = onOpenBtrcSms,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("open_btrc_sms_button")
                                        ) {
                                            Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("16002 নম্বরে SMS লিখুন")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Case Note / GD Reference Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (selectedType == ChecklistType.LOST_GD) {
                                        "GD নম্বর, থানা ও ফলো-আপ নোট"
                                    } else {
                                        "বিক্রেতার তথ্য ও যাচাই নোট"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = noteDraft,
                                    onValueChange = { if (it.length <= 300) noteDraft = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("checklist_note_input"),
                                    minLines = 2,
                                    maxLines = 4,
                                    placeholder = {
                                        Text(
                                            if (selectedType == ChecklistType.LOST_GD)
                                                "যেমন: মিরপুর থানা GD-1245, তারিখ..."
                                            else
                                                "যেমন: বিক্রেতার নাম, মোবাইল নং, দাম..."
                                        )
                                    },
                                    supportingText = { Text("${noteDraft.length}/300") }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onSaveNote(selectedType, noteDraft, activeState) },
                                    enabled = !isSaving,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("save_checklist_note_button")
                                ) {
                                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("নোট ক্লাউডে সেভ করুন")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialTrackingAndGdCard(
    onOpenFindMyDevice: () -> Unit,
    onOpenOnlineGd: () -> Unit,
    onOpenBtrcSms: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("official_tracking_gd_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "লোকেশন খোঁজা ও আইনি GD সহায়তা",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "শুধু IMEI দিয়ে কোনো অ্যাপ সিম নম্বর বা লাইভ লোকেশন দেখাতে পারে না। নিচের বৈধ মাধ্যমগুলো ব্যবহার করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onOpenFindMyDevice,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_find_my_device_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Google Find My Device খুলুন",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenOnlineGd,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_online_gd_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("অনলাইন GD", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenBtrcSms,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("open_btrc_guide_sms_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Sms,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("BTRC 16002", maxLines = 1)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• Find My Device শুধু নিজের Google লগইন করা ও অনলাইন ফোনে কাজ করে।\n• হারানো ফোনে সচল সিম নম্বর ও লোকেশন জানতে GD কপি ও IMEI 1/2 নিয়ে থানায় যোগাযোগ করুন।\n• BTRC/NEIR নিবন্ধন যাচাইয়ে 16002 নম্বরে KYD <স্পেস> IMEI লিখে SMS পাঠানো হয় (অপারেটর চার্জ প্রযোজ্য হতে পারে)।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
