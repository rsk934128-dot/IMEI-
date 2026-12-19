package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GdPdfGenerator
import com.example.data.ImeiHistoryItem
import com.example.data.ImeiValidator
import com.example.data.PhoneRecord
import com.example.data.RecordPhotoKind
import com.example.data.RecordPhotoStore
import com.example.data.RecordStatus
import com.example.ui.VaultUiState
import com.example.ui.components.RecordPhotoSlot
import com.example.ui.components.RecordPhotoViewerDialog
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    currentUserId: String,
    recordsState: VaultUiState<List<PhoneRecord>>,
    historyState: VaultUiState<List<ImeiHistoryItem>>,
    isSaving: Boolean,
    prefillImeiForNewRecord: String?,
    prefillImei2ForNewRecord: String = "",
    onPrefillConsumed: () -> Unit,
    onSaveRecord: (PhoneRecord, onSuccess: (savedRecordId: String) -> Unit) -> Unit,
    onToggleStatus: (PhoneRecord) -> Unit,
    onDeleteRecord: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
    onShareGdSummary: (String) -> Unit,
    onSharePdf: (Uri, String) -> Unit,
    onSharePhoto: (Uri, String) -> Unit,
    onPhotoMessage: (String) -> Unit,
    onCheckHistoryItem: (String) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedSection by rememberSaveable { mutableIntStateOf(0) } // 0 = Records, 1 = History
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<PhoneRecord?>(null) }
    var recordToDelete by remember { mutableStateOf<PhoneRecord?>(null) }
    var photoVersion by remember { mutableIntStateOf(0) }
    var generatingPdfRecordId by remember { mutableStateOf<String?>(null) }
    var viewingPhoto by remember { mutableStateOf<Triple<String, RecordPhotoKind, Bitmap>?>(null) }

    // Open editor prefilled if user tapped "রেকর্ডে সেভ করুন" from Checker / Box Match tab
    if (prefillImeiForNewRecord != null && !showEditorSheet) {
        editingRecord = PhoneRecord(
            imei1 = prefillImeiForNewRecord,
            imei2 = prefillImei2ForNewRecord
        )
        showEditorSheet = true
        onPrefillConsumed()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("vault_tab_records"),
                    label = {
                        Text(
                            text = "ফোন রেকর্ড",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.PhoneAndroid,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
                FilterChip(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("vault_tab_history"),
                    label = {
                        Text(
                            text = "নিরাপদ হিস্ট্রি",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (selectedSection == 0) {
                RecordsListContent(
                    currentUserId = currentUserId,
                    photoVersion = photoVersion,
                    state = recordsState,
                    onAddClick = {
                        editingRecord = PhoneRecord()
                        showEditorSheet = true
                    },
                    onEditClick = { rec ->
                        editingRecord = rec
                        showEditorSheet = true
                    },
                    onToggleStatus = onToggleStatus,
                    onDeleteClick = { rec -> recordToDelete = rec },
                    onCopyImei = { imei -> onCopyText(imei, "IMEI নম্বর কপি করা হয়েছে") },
                    onShareGd = onShareGdSummary,
                    generatingPdfRecordId = generatingPdfRecordId,
                    onExportGdPdf = { rec ->
                        if (generatingPdfRecordId == null) {
                            generatingPdfRecordId = rec.id
                            scope.launch {
                                GdPdfGenerator.generateGdPdf(context, currentUserId, rec)
                                    .onSuccess { uri ->
                                        onSharePdf(uri, "GD রিপোর্ট - ${rec.deviceLabel}")
                                    }
                                    .onFailure {
                                        onPhotoMessage("GD PDF তৈরি করা যায়নি। পুনরায় চেষ্টা করুন।")
                                    }
                                generatingPdfRecordId = null
                            }
                        }
                    },
                    onViewPhoto = { recordId, kind ->
                        scope.launch {
                            val bmp = withContext(Dispatchers.IO) {
                                RecordPhotoStore.loadPreviewBitmap(context, currentUserId, recordId, kind)
                            }
                            if (bmp != null) {
                                viewingPhoto = Triple(recordId, kind, bmp)
                            } else {
                                onPhotoMessage("ছবিটি লোড করা যায়নি")
                            }
                        }
                    }
                )
            } else {
                HistoryListContent(
                    state = historyState,
                    onCopyImei = { imei -> onCopyText(imei, "IMEI নম্বর কপি করা হয়েছে") },
                    onRecheck = onCheckHistoryItem,
                    onSaveAsRecord = { imei ->
                        editingRecord = PhoneRecord(imei1 = imei)
                        showEditorSheet = true
                    },
                    onDelete = onDeleteHistoryItem
                )
            }
        }

        if (selectedSection == 0) {
            FloatingActionButton(
                onClick = {
                    editingRecord = PhoneRecord()
                    showEditorSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("add_phone_record_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "নতুন ফোন রেকর্ড যোগ করুন"
                )
            }
        }
    }

    if (showEditorSheet && editingRecord != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val initialRec = editingRecord!!
        val photoKey = remember(initialRec) {
            initialRec.id.ifBlank { "draft_${UUID.randomUUID()}" }
        }
        ModalBottomSheet(
            onDismissRequest = {
                if (!isSaving) {
                    if (initialRec.id.isBlank()) {
                        RecordPhotoStore.deleteAllForRecord(context, currentUserId, photoKey)
                    }
                    showEditorSheet = false
                }
            },
            sheetState = sheetState
        ) {
            PhoneRecordEditorSheet(
                currentUserId = currentUserId,
                photoKey = photoKey,
                initial = initialRec,
                isSaving = isSaving,
                onPhotoMessage = onPhotoMessage,
                onPhotoChanged = { photoVersion++ },
                onCancel = {
                    if (initialRec.id.isBlank()) {
                        RecordPhotoStore.deleteAllForRecord(context, currentUserId, photoKey)
                    }
                    showEditorSheet = false
                },
                onSave = { updated ->
                    onSaveRecord(updated) { savedId ->
                        if (initialRec.id.isBlank()) {
                            scope.launch {
                                RecordPhotoStore.copyTempPhotosToRecord(
                                    context = context,
                                    userId = currentUserId,
                                    sourceKey = photoKey,
                                    targetRecordId = savedId
                                )
                                photoVersion++
                            }
                        } else {
                            photoVersion++
                        }
                        showEditorSheet = false
                        editingRecord = null
                    }
                }
            )
        }
    }

    viewingPhoto?.let { (recordId, kind, bitmap) ->
        RecordPhotoViewerDialog(
            title = kind.labelBn,
            bitmap = bitmap,
            onShare = {
                val uri = RecordPhotoStore.getShareUri(context, currentUserId, recordId, kind)
                if (uri != null) {
                    onSharePhoto(uri, kind.labelBn)
                } else {
                    onPhotoMessage("শেয়ার করার জন্য ছবি পাওয়া যায়নি")
                }
            },
            onDelete = {
                RecordPhotoStore.deletePhoto(context, currentUserId, recordId, kind)
                photoVersion++
                viewingPhoto = null
                onPhotoMessage("${kind.labelBn} মুছে ফেলা হয়েছে")
            },
            onDismiss = { viewingPhoto = null }
        )
    }

    recordToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("রেকর্ড মুছে ফেলবেন?", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    text = "\"${target.deviceLabel}\" রেকর্ডটি ও এর সংযুক্ত ছবিগুলো মুছে ফেলা হবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        RecordPhotoStore.deleteAllForRecord(context, currentUserId, target.id)
                        onDeleteRecord(target.id)
                        photoVersion++
                        recordToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_record_button")
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun RecordsListContent(
    currentUserId: String,
    photoVersion: Int,
    state: VaultUiState<List<PhoneRecord>>,
    onAddClick: () -> Unit,
    onEditClick: (PhoneRecord) -> Unit,
    onToggleStatus: (PhoneRecord) -> Unit,
    onDeleteClick: (PhoneRecord) -> Unit,
    onCopyImei: (String) -> Unit,
    onShareGd: (String) -> Unit,
    generatingPdfRecordId: String?,
    onExportGdPdf: (PhoneRecord) -> Unit,
    onViewPhoto: (String, RecordPhotoKind) -> Unit
) {
    when (state) {
        VaultUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is VaultUiState.Error -> ErrorStateCard(state.message)
        is VaultUiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.PhoneAndroid,
                    illustrationRes = R.drawable.img_vault_empty_1797625672988,
                    title = "কোনো ফোন রেকর্ড এখনো সংরক্ষিত নেই",
                    description = "আপনার ফোনের IMEI 1, IMEI 2, বক্স ও ক্রয় রসিদের ছবি নিরাপদে সংরক্ষণ করুন। ফোন হারিয়ে গেলে দ্রুত GD করতে এটি কাজে লাগবে।",
                    actionLabel = "প্রথম ফোন রেকর্ড যোগ করুন",
                    onAction = onAddClick
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.data, key = { it.id }) { record ->
                        PhoneRecordCard(
                            currentUserId = currentUserId,
                            photoVersion = photoVersion,
                            record = record,
                            isGeneratingPdf = generatingPdfRecordId == record.id,
                            onEdit = { onEditClick(record) },
                            onToggleStatus = { onToggleStatus(record) },
                            onDelete = { onDeleteClick(record) },
                            onCopyImei = onCopyImei,
                            onShareGd = { onShareGd(record.toGdSummary()) },
                            onExportGdPdf = { onExportGdPdf(record) },
                            onViewPhoto = { kind -> onViewPhoto(record.id, kind) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneRecordCard(
    currentUserId: String,
    photoVersion: Int,
    record: PhoneRecord,
    isGeneratingPdf: Boolean,
    onEdit: () -> Unit,
    onToggleStatus: () -> Unit,
    onDelete: () -> Unit,
    onCopyImei: (String) -> Unit,
    onShareGd: () -> Unit,
    onExportGdPdf: () -> Unit,
    onViewPhoto: (RecordPhotoKind) -> Unit
) {
    val context = LocalContext.current
    val hasBoxPhoto = remember(record.id, currentUserId, photoVersion) {
        RecordPhotoStore.hasPhoto(context, currentUserId, record.id, RecordPhotoKind.BOX)
    }
    val hasReceiptPhoto = remember(record.id, currentUserId, photoVersion) {
        RecordPhotoStore.hasPhoto(context, currentUserId, record.id, RecordPhotoKind.RECEIPT)
    }
    val isDark = isSystemInDarkTheme()
    val isLost = record.parsedStatus == RecordStatus.LOST
    val badgeBg = if (isLost) {
        if (isDark) StatusInvalidBgDark else StatusInvalidBgLight
    } else {
        if (isDark) StatusValidBgDark else StatusValidBgLight
    }
    val badgeFg = if (isLost) {
        if (isDark) StatusInvalidFgDark else StatusInvalidFgLight
    } else {
        if (isDark) StatusValidFgDark else StatusValidFgLight
    }
    val borderAccent = if (isLost) StatusInvalidAccent else MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phone_record_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, borderAccent.copy(alpha = if (isLost) 0.55f else 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.deviceLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (record.brandModel.isNotBlank()) {
                        Text(
                            text = record.brandModel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg
                ) {
                    Text(
                        text = record.parsedStatus.labelBn,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            ImeiRecordRow(label = "IMEI 1", digits = record.imei1, isValid = record.imei1Valid, onCopy = onCopyImei)
            if (record.imei2.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                ImeiRecordRow(label = "IMEI 2", digits = record.imei2, isValid = record.imei2Valid, onCopy = onCopyImei)
            }

            if (record.purchaseDate.isNotBlank() || record.invoiceNumber.isNotBlank() || record.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                Spacer(modifier = Modifier.height(8.dp))
                if (record.purchaseDate.isNotBlank() || record.invoiceNumber.isNotBlank()) {
                    Text(
                        text = listOfNotNull(
                            record.purchaseDate.takeIf { it.isNotBlank() }?.let { "ক্রয়: $it" },
                            record.invoiceNumber.takeIf { it.isNotBlank() }?.let { "ইনভয়েস: $it" }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (record.notes.isNotBlank()) {
                    Text(
                        text = record.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            if (hasBoxPhoto || hasReceiptPhoto) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasBoxPhoto) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onViewPhoto(RecordPhotoKind.BOX) }
                                .testTag("view_box_photo_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Inventory2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "বক্সের ছবি",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    if (hasReceiptPhoto) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { onViewPhoto(RecordPhotoKind.RECEIPT) }
                                .testTag("view_receipt_photo_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ReceiptLong,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "রসিদের ছবি",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = if (isLost) Icons.Filled.VerifiedUser else Icons.Filled.ReportProblem,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isLost) StatusValidAccent else StatusInvalidAccent
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isLost) "নিরাপদ করুন" else "হারিয়েছে চিহ্নিত",
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Row {
                    IconButton(
                        onClick = onExportGdPdf,
                        enabled = !isGeneratingPdf,
                        modifier = Modifier.testTag("export_gd_pdf_button")
                    ) {
                        if (isGeneratingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.PictureAsPdf,
                                contentDescription = stringResource(R.string.cd_export_gd_pdf),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = onShareGd) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.cd_share_record),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.cd_edit_record),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_record),
                            tint = StatusInvalidAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImeiRecordRow(
    label: String,
    digits: String,
    isValid: Boolean,
    onCopy: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(46.dp)
        )
        Text(
            text = digits,
            fontFamily = JetBrainsMonoFontFamily,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (isValid) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = if (isValid) StatusValidAccent else StatusInvalidAccent,
            modifier = Modifier.size(16.dp)
        )
        IconButton(onClick = { onCopy(digits) }) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_code),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun HistoryListContent(
    state: VaultUiState<List<ImeiHistoryItem>>,
    onCopyImei: (String) -> Unit,
    onRecheck: (String) -> Unit,
    onSaveAsRecord: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    when (state) {
        VaultUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is VaultUiState.Error -> ErrorStateCard(state.message)
        is VaultUiState.Success -> {
            if (state.data.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.History,
                    illustrationRes = R.drawable.img_history_empty_1797626167671,
                    title = "নিরাপদ হিস্ট্রি এখনো খালি",
                    description = "'যাচাই' ট্যাবে যেকোনো ১৫-ডিজিটের IMEI নম্বর পরীক্ষা করলেই সেটি এখানে ক্লাউড-সুরক্ষিত হিস্ট্রি হিসেবে জমা হবে।"
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.data, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (item.luhnValid) StatusValidAccent.copy(alpha = 0.35f)
                                else StatusInvalidAccent.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (item.luhnValid) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (item.luhnValid) StatusValidAccent else StatusInvalidAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.digits,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${item.rbiAuthority} • ${item.updatedAt?.toDate()?.let { dateFormatter.format(it) } ?: "এখনই"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onCopyImei(item.digits) }) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = stringResource(R.string.cd_copy_code),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDelete(item.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = stringResource(R.string.cd_delete_record),
                                            tint = StatusInvalidAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(
                                        onClick = { onRecheck(item.digits) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("পুনরায় বিশ্লেষণ")
                                    }
                                    TextButton(
                                        onClick = { onSaveAsRecord(item.digits) },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("রেকর্ডে সেভ করুন")
                                    }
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
private fun PhoneRecordEditorSheet(
    currentUserId: String,
    photoKey: String,
    initial: PhoneRecord,
    isSaving: Boolean,
    onPhotoMessage: (String) -> Unit,
    onPhotoChanged: () -> Unit,
    onCancel: () -> Unit,
    onSave: (PhoneRecord) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var deviceLabel by remember { mutableStateOf(initial.deviceLabel) }
    var brandModel by remember { mutableStateOf(initial.brandModel) }
    var imei1 by remember { mutableStateOf(initial.imei1) }
    var imei2 by remember { mutableStateOf(initial.imei2) }
    var purchaseDate by remember { mutableStateOf(initial.purchaseDate) }
    var invoiceNumber by remember { mutableStateOf(initial.invoiceNumber) }
    var notes by remember { mutableStateOf(initial.notes) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var pendingPhotoKind by remember { mutableStateOf<RecordPhotoKind?>(null) }
    var boxBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var receiptBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var localPhotoTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(photoKey, localPhotoTick) {
        boxBitmap = withContext(Dispatchers.IO) {
            RecordPhotoStore.loadPreviewBitmap(context, currentUserId, photoKey, RecordPhotoKind.BOX, 480)
        }
        receiptBitmap = withContext(Dispatchers.IO) {
            RecordPhotoStore.loadPreviewBitmap(context, currentUserId, photoKey, RecordPhotoKind.RECEIPT, 480)
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val kind = pendingPhotoKind ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val saved = RecordPhotoStore.saveFromUri(context, currentUserId, photoKey, kind, uri)
            saved.onSuccess {
                localPhotoTick++
                onPhotoChanged()
                onPhotoMessage("${kind.labelBn} সংযুক্ত হয়েছে")
            }.onFailure {
                onPhotoMessage("ছবি সংযুক্ত করা যায়নি। অন্য একটি ছবি চেষ্টা করুন।")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (initial.id.isBlank()) "নতুন ফোন রেকর্ড যোগ করুন" else "ফোন রেকর্ড সম্পাদনা করুন",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = deviceLabel,
            onValueChange = { if (it.length <= 60) deviceLabel = it },
            label = { Text("ফোনের নাম * (যেমন: আমার ফোন)") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("record_label_input")
        )
        OutlinedTextField(
            value = brandModel,
            onValueChange = { if (it.length <= 80) brandModel = it },
            label = { Text("ব্র্যান্ড ও মডেল (ঐচ্ছিক)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = imei1,
            onValueChange = { imei1 = ImeiValidator.sanitizeInput(it) },
            label = { Text("IMEI 1 * (১৫ ডিজিট)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = {
                if (imei1.length == 15) {
                    val ok = ImeiValidator.analyze(imei1).isLuhnValid
                    Text(
                        text = if (ok) "Luhn চেকসাম বৈধ" else "সতর্কতা: Luhn চেকসাম মেলেনি",
                        color = if (ok) StatusValidAccent else StatusInvalidAccent
                    )
                } else {
                    Text("${imei1.length}/15 ডিজিট")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("record_imei1_input")
        )
        OutlinedTextField(
            value = imei2,
            onValueChange = { imei2 = ImeiValidator.sanitizeInput(it) },
            label = { Text("IMEI 2 (ঐচ্ছিক, ডুয়াল সিমের জন্য)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = {
                Text(if (imei2.isEmpty()) "খালি রাখতে পারেন" else "${imei2.length}/15 ডিজিট")
            },
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = purchaseDate,
                onValueChange = { if (it.length <= 30) purchaseDate = it },
                label = { Text("ক্রয়ের তারিখ") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = invoiceNumber,
                onValueChange = { if (it.length <= 60) invoiceNumber = it },
                label = { Text("ইনভয়েস নং") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = notes,
            onValueChange = { if (it.length <= 300) notes = it },
            label = { Text("নোট (দোকান, ওয়ারেন্টি বা GD নম্বর)") },
            minLines = 2,
            maxLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "বক্স ও রসিদের ছবি সংযুক্তি (এই ডিভাইসে সংরক্ষিত)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecordPhotoSlot(
                kind = RecordPhotoKind.BOX,
                bitmap = boxBitmap,
                onPick = {
                    pendingPhotoKind = RecordPhotoKind.BOX
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onView = {
                    pendingPhotoKind = RecordPhotoKind.BOX
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onRemove = {
                    RecordPhotoStore.deletePhoto(context, currentUserId, photoKey, RecordPhotoKind.BOX)
                    localPhotoTick++
                    onPhotoChanged()
                },
                modifier = Modifier.weight(1f)
            )
            RecordPhotoSlot(
                kind = RecordPhotoKind.RECEIPT,
                bitmap = receiptBitmap,
                onPick = {
                    pendingPhotoKind = RecordPhotoKind.RECEIPT
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onView = {
                    pendingPhotoKind = RecordPhotoKind.RECEIPT
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onRemove = {
                    RecordPhotoStore.deletePhoto(context, currentUserId, photoKey, RecordPhotoKind.RECEIPT)
                    localPhotoTick++
                    onPhotoChanged()
                },
                modifier = Modifier.weight(1f)
            )
        }

        validationError?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                enabled = !isSaving,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text("বাতিল")
            }
            Button(
                onClick = {
                    val trimmedLabel = deviceLabel.trim()
                    when {
                        trimmedLabel.isEmpty() -> validationError = "অনুগ্রহ করে ফোনের একটি নাম লিখুন।"
                        imei1.length != 15 -> validationError = "IMEI 1 অবশ্যই ঠিক ১৫ ডিজিটের হতে হবে।"
                        imei2.isNotEmpty() && imei2.length != 15 -> validationError = "IMEI 2 খালি রাখুন অথবা ঠিক ১৫ ডিজিট লিখুন।"
                        else -> {
                            validationError = null
                            onSave(
                                initial.copy(
                                    deviceLabel = trimmedLabel,
                                    brandModel = brandModel.trim(),
                                    imei1 = imei1,
                                    imei2 = imei2,
                                    purchaseDate = purchaseDate.trim(),
                                    invoiceNumber = invoiceNumber.trim(),
                                    notes = notes.trim()
                                )
                            )
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("save_record_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("সংরক্ষণ করুন")
                }
            }
        }
    }
}

@Composable
private fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    illustrationRes: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (illustrationRes != null) {
                    Image(
                        painter = painterResource(id = illustrationRes),
                        contentDescription = stringResource(R.string.cd_vault_empty_art),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(156.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("empty_state_add_record_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(actionLabel)
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorStateCard(message: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(16.dp)
        )
    }
}
