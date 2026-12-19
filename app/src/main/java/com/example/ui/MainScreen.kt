package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.auth.signOutUser
import com.example.data.FullscreenHardwareTest
import com.example.data.GalleryImeiScanner
import com.example.data.HardwareTestId
import com.example.data.HardwareTestStatus
import com.example.data.ImeiValidator
import com.example.data.ReportCardGenerator
import com.example.data.VaultRepository
import com.example.ui.components.BarcodeScannerOverlay
import com.example.ui.components.ImeiCandidatePickerDialog
import com.example.ui.components.ReportCardPreviewDialog
import com.example.ui.components.ScreenColorTestOverlay
import com.example.ui.components.ThanaMapOverlay
import com.example.ui.components.TouchGridTestOverlay
import com.example.ui.screens.CheckerScreen
import com.example.ui.screens.ChecklistScreen
import com.example.ui.screens.DeviceScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.VaultScreen
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    currentUserId: String,
    userEmail: String,
    onSignedOut: () -> Unit,
    mainViewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val credentialManager = remember { CredentialManager.create(context) }

    // Key VaultViewModel by currentUserId so account switches cleanly isolate listeners & state
    val vaultViewModel: VaultViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                VaultViewModel(VaultRepository(db), currentUserId)
            }
        }
    )

    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val recordsState by vaultViewModel.recordsState.collectAsStateWithLifecycle()
    val historyState by vaultViewModel.historyState.collectAsStateWithLifecycle()
    val checklistsState by vaultViewModel.checklistsState.collectAsStateWithLifecycle()
    val isSaving by vaultViewModel.isSaving.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showSignOutDialog by remember { mutableStateOf(false) }
    var showThanaMap by remember { mutableStateOf(false) }
    var activeHardwareTest by remember { mutableStateOf<FullscreenHardwareTest?>(null) }
    var hardwareTestResults by remember { mutableStateOf<Map<HardwareTestId, HardwareTestStatus>>(emptyMap()) }
    var activeScanRequest by remember { mutableStateOf<Pair<String, (String) -> Unit>?>(null) }
    var isScanningGallery by remember { mutableStateOf(false) }
    var pendingGalleryMode by remember { mutableStateOf<String>("single") } // "single", "box", "callback"
    var galleryCandidates by remember { mutableStateOf<List<String>?>(null) }
    var pendingSingleCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
    var reportCardPreview by remember { mutableStateOf<Triple<String, String, Bitmap>?>(null) } // title, prefix, bitmap

    val copiedUssdMsg = stringResource(R.string.copied_ussd)
    val copiedDeviceMsg = stringResource(R.string.copied_device_info)
    val copiedImeiMsg = stringResource(R.string.copied_imei)
    val dialerUnavailableMsg = stringResource(R.string.dialer_unavailable)
    val settingsUnavailableMsg = stringResource(R.string.settings_unavailable)

    // Sync VaultViewModel one-shot messages to Snackbar
    LaunchedEffect(vaultViewModel) {
        vaultViewModel.events.collect { event ->
            when (event) {
                is VaultEvent.Message -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }

    // Automatically log valid-length analyzed IMEIs into cloud-synced secure history
    LaunchedEffect(uiState.analysisResult?.cleanedDigits, uiState.analysisResult?.isValidLength) {
        val result = uiState.analysisResult
        if (result != null && result.isValidLength) {
            vaultViewModel.logHistory(result, sourceLabel = "যাচাই ট্যাব")
        }
    }

    BackHandler(enabled = !showThanaMap && activeScanRequest == null && (uiState.showGuide || uiState.currentTab != AppTab.CHECKER)) {
        if (uiState.showGuide) {
            mainViewModel.setShowGuide(false)
        } else {
            mainViewModel.selectTab(AppTab.CHECKER)
        }
    }

    fun showMessage(msg: String) {
        coroutineScope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun copyToClipboard(label: String, text: String, feedback: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        showMessage(feedback)
    }

    fun openDialer(code: String) {
        val encoded = Uri.encode(code)
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encoded"))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard("Dial", code, dialerUnavailableMsg)
        }
    }

    fun openWebUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard("Link", url, "ব্রাউজার পাওয়া যায়নি—লিংক কপি করা হয়েছে")
        }
    }

    fun openBtrcSms() {
        val prefillImei = uiState.analysisResult?.cleanedDigits
            ?.takeIf { it.length == 15 }
            .orEmpty()
        val body = if (prefillImei.isNotEmpty()) "KYD $prefillImei" else "KYD "
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:16002")).apply {
            putExtra("sms_body", body)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            copyToClipboard("BTRC SMS", body, "SMS অ্যাপ পাওয়া যায়নি—ফরম্যাট কপি হয়েছে (16002)")
        }
    }

    fun openAboutPhoneSettings() {
        val intent = Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            showMessage(settingsUnavailableMsg)
        }
    }

    fun shareText(summary: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ফোন ও IMEI তথ্য (GD সারাংশ)")
            putExtra(Intent.EXTRA_TEXT, summary)
        }
        try {
            context.startActivity(Intent.createChooser(intent, "GD সারাংশ শেয়ার করুন"))
        } catch (_: Exception) {
            copyToClipboard("GD Summary", summary, "GD সারাংশ কপি করা হয়েছে")
        }
    }

    fun shareImageUri(uri: Uri, subject: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(Intent.createChooser(intent, subject))
        } catch (_: Exception) {
            showMessage("ছবি শেয়ার করার কোনো অ্যাপ পাওয়া যায়নি")
        }
    }

    fun applySingleGalleryImei(digits: String) {
        val customCb = pendingSingleCallback
        if (customCb != null) {
            pendingSingleCallback = null
            customCb(digits)
        } else {
            mainViewModel.onImeiInputChange(digits)
            mainViewModel.analyzeCurrentInput()
            showMessage("ছবি থেকে IMEI পড়ে যাচাই করা হয়েছে")
        }
    }

    val galleryImeiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isScanningGallery = true
        coroutineScope.launch {
            val scanResult = GalleryImeiScanner.scanImageForImeis(context, uri)
            isScanningGallery = false
            scanResult.onSuccess { found ->
                when {
                    found.isEmpty() -> {
                        showMessage("ছবিতে কোনো ১৫-ডিজিটের IMEI পাওয়া যায়নি। আরও স্পষ্ট ছবি দিন।")
                    }
                    found.size == 1 -> {
                        if (pendingGalleryMode == "box") {
                            mainViewModel.updateMatchBox1(found[0])
                            showMessage("বক্সের ছবি থেকে IMEI 1 যুক্ত হয়েছে")
                        } else {
                            applySingleGalleryImei(found[0])
                        }
                    }
                    else -> {
                        if (pendingGalleryMode == "box") {
                            galleryCandidates = found
                        } else {
                            galleryCandidates = found
                        }
                    }
                }
            }.onFailure {
                showMessage("ছবিটি স্ক্যান করা যায়নি। অন্য একটি ছবি চেষ্টা করুন।")
            }
        }
    }

    fun launchGalleryScanForSingle(callback: ((String) -> Unit)? = null) {
        pendingGalleryMode = if (callback != null) "callback" else "single"
        pendingSingleCallback = callback
        galleryImeiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun launchGalleryScanForBox() {
        pendingGalleryMode = "box"
        pendingSingleCallback = null
        galleryImeiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val text = clipboard?.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
        if (text.isNotBlank()) {
            mainViewModel.pasteImei(text)
        } else {
            showMessage("ক্লিপবোর্ডে কোনো নম্বর পাওয়া যায়নি")
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                CenterAlignedTopAppBar(
                    navigationIcon = {
                        if (uiState.showGuide) {
                            IconButton(
                                onClick = { mainViewModel.setShowGuide(false) },
                                modifier = Modifier.testTag("guide_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "পিছনে যান"
                                )
                            }
                        }
                    },
                    title = {
                        Text(
                            text = if (uiState.showGuide) {
                                "IMEI নিরাপত্তা গাইড"
                            } else {
                                when (uiState.currentTab) {
                                    AppTab.CHECKER -> stringResource(R.string.app_name)
                                    AppTab.RECORDS -> "রেকর্ড ও নিরাপদ হিস্ট্রি"
                                    AppTab.CHECKLIST -> "জরুরি চেকলিস্ট"
                                    AppTab.DEVICE -> "ডিভাইসের তথ্য"
                                }
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        if (!uiState.showGuide) {
                            IconButton(
                                onClick = { mainViewModel.setShowGuide(true) },
                                modifier = Modifier.testTag("open_guide_topbar_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                    contentDescription = stringResource(R.string.cd_open_guide)
                                )
                            }
                        }
                        IconButton(
                            onClick = { showSignOutDialog = true },
                            modifier = Modifier.testTag("sign_out_topbar_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = stringResource(R.string.cd_sign_out)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavigationRail && !uiState.showGuide) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { mainViewModel.selectTab(tab) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && !uiState.showGuide) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = uiState.currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { mainViewModel.selectTab(tab) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tabLabel(tab)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tabLabel(tab),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                }
                            )
                        }
                    }
                }

                if (uiState.showGuide) {
                    GuideScreen(modifier = Modifier.weight(1f))
                } else {
                    Crossfade(
                        targetState = uiState.currentTab,
                        label = "main_tab_crossfade",
                        modifier = Modifier.weight(1f)
                    ) { tab ->
                        when (tab) {
                            AppTab.CHECKER -> CheckerScreen(
                                uiState = uiState,
                                onImeiChange = mainViewModel::onImeiInputChange,
                                onAnalyzeClick = {
                                    mainViewModel.analyzeCurrentInput()
                                    val analyzed = ImeiValidator.analyze(uiState.imeiInput)
                                    if (analyzed.isValidLength) {
                                        vaultViewModel.logHistory(analyzed, sourceLabel = "যাচাই")
                                    }
                                },
                                onPasteClick = ::pasteFromClipboard,
                                onClearClick = mainViewModel::clearInput,
                                onDialUssdClick = { openDialer("*#06#") },
                                onCopyUssdClick = { copyToClipboard("USSD", "*#06#", copiedUssdMsg) },
                                onOpenSettingsClick = ::openAboutPhoneSettings,
                                onCopyImeiClick = { digits -> copyToClipboard("IMEI", digits, copiedImeiMsg) },
                                onHistoryClick = mainViewModel::selectHistoryItem,
                                onToggleLuhnMath = mainViewModel::toggleLuhnMath,
                                onOpenGuideClick = { mainViewModel.setShowGuide(true) },
                                onSaveToRecordClick = { imei1, imei2 ->
                                    mainViewModel.openSaveRecordWithImei(imei1, imei2)
                                },
                                onSelectMode = mainViewModel::selectCheckerMode,
                                onMatchPhone1Change = mainViewModel::updateMatchPhone1,
                                onMatchPhone2Change = mainViewModel::updateMatchPhone2,
                                onMatchBox1Change = mainViewModel::updateMatchBox1,
                                onMatchBox2Change = mainViewModel::updateMatchBox2,
                                onPasteMatchField = { setter ->
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    val text = clipboard?.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
                                    if (text.isNotBlank()) {
                                        setter(text)
                                    } else {
                                        showMessage("ক্লিপবোর্ডে কোনো নম্বর পাওয়া যায়নি")
                                    }
                                },
                                onScanImeiClick = {
                                    activeScanRequest = "IMEI বারকোড স্ক্যান" to { digits ->
                                        mainViewModel.onImeiInputChange(digits)
                                        mainViewModel.analyzeCurrentInput()
                                        showMessage("বারকোড থেকে IMEI স্ক্যান ও যাচাই করা হয়েছে")
                                    }
                                },
                                onPickGalleryImeiClick = { launchGalleryScanForSingle() },
                                onScanMatchField = { setter ->
                                    activeScanRequest = "বক্স/ফোন বারকোড স্ক্যান" to { digits ->
                                        setter(digits)
                                        showMessage("বারকোড থেকে IMEI যুক্ত হয়েছে")
                                    }
                                },
                                onPickGalleryForBox = ::launchGalleryScanForBox,
                                onShareSingleReportCard = { result ->
                                    coroutineScope.launch {
                                        val bmp = withContext(Dispatchers.Default) {
                                            ReportCardGenerator.generateSingleReportCard(context, result)
                                        }
                                        reportCardPreview = Triple("IMEI যাচাই রিপোর্ট কার্ড", "imei_report", bmp)
                                    }
                                },
                                onShareBoxReportCard = { report ->
                                    coroutineScope.launch {
                                        val bmp = withContext(Dispatchers.Default) {
                                            ReportCardGenerator.generateBoxMatchReportCard(context, report)
                                        }
                                        reportCardPreview = Triple("বক্স/ডুয়াল-সিম ম্যাচ কার্ড", "box_match_report", bmp)
                                    }
                                },
                                onClearBoxMatch = mainViewModel::clearBoxMatch,
                                onRunBoxMatch = mainViewModel::runBoxMatchCheck,
                                onCopyReport = { reportText ->
                                    copyToClipboard("Match Report", reportText, "ম্যাচ রিপোর্ট কপি করা হয়েছে")
                                },
                                onShareReport = ::shareText
                            )
                            AppTab.RECORDS -> VaultScreen(
                                currentUserId = currentUserId,
                                recordsState = recordsState,
                                historyState = historyState,
                                isSaving = isSaving,
                                prefillImeiForNewRecord = uiState.pendingPrefillImei,
                                prefillImei2ForNewRecord = uiState.pendingPrefillImei2,
                                onPrefillConsumed = mainViewModel::consumePendingPrefill,
                                onSaveRecord = { rec, onDone -> vaultViewModel.saveRecord(rec, onDone) },
                                onToggleStatus = vaultViewModel::toggleRecordStatus,
                                onDeleteRecord = vaultViewModel::deleteRecord,
                                onCopyText = { value, msg -> copyToClipboard("IMEI", value, msg) },
                                onShareGdSummary = ::shareText,
                                onSharePdf = { uri, label ->
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/pdf"
                                        putExtra(Intent.EXTRA_SUBJECT, label)
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    try {
                                        context.startActivity(Intent.createChooser(intent, "$label শেয়ার / প্রিন্ট করুন"))
                                    } catch (_: Exception) {
                                        showMessage("PDF শেয়ার করার কোনো অ্যাপ পাওয়া যায়নি")
                                    }
                                },
                                onSharePhoto = { uri, label ->
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "image/jpeg"
                                        putExtra(Intent.EXTRA_SUBJECT, label)
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    try {
                                        context.startActivity(Intent.createChooser(intent, "$label শেয়ার করুন"))
                                    } catch (_: Exception) {
                                        showMessage("ছবি শেয়ার করার কোনো অ্যাপ পাওয়া যায়নি")
                                    }
                                },
                                onPhotoMessage = ::showMessage,
                                onCheckHistoryItem = { digits ->
                                    mainViewModel.onImeiInputChange(digits)
                                    mainViewModel.selectCheckerMode(CheckerMode.SINGLE)
                                    mainViewModel.selectTab(AppTab.CHECKER)
                                },
                                onDeleteHistoryItem = vaultViewModel::deleteHistoryItem
                            )
                            AppTab.CHECKLIST -> ChecklistScreen(
                                checklistsState = checklistsState,
                                isSaving = isSaving,
                                onToggleStep = vaultViewModel::toggleChecklistStep,
                                onSaveNote = vaultViewModel::saveChecklistNote,
                                onResetChecklist = vaultViewModel::resetChecklist,
                                onDialCode = ::openDialer,
                                onOpenUrl = ::openWebUrl,
                                onOpenBtrcSms = ::openBtrcSms,
                                onOpenThanaMapClick = { showThanaMap = true }
                            )
                            AppTab.DEVICE -> DeviceScreen(
                                deviceInfo = uiState.deviceInfo,
                                hardwareTestResults = hardwareTestResults,
                                onMarkHardwareTest = { id, status ->
                                    hardwareTestResults = hardwareTestResults + (id to status)
                                },
                                onResetHardwareTests = {
                                    hardwareTestResults = emptyMap()
                                    showMessage("হার্ডওয়্যার টেস্ট ফলাফল রিসেট করা হয়েছে")
                                },
                                onLaunchFullscreenTest = { mode -> activeHardwareTest = mode },
                                onFeedback = ::showMessage,
                                onRefreshClick = {
                                    mainViewModel.refreshDeviceInfo()
                                    showMessage("ডিভাইসের তথ্য ও ডায়াগনস্টিক আপডেট হয়েছে")
                                },
                                onCopySummaryClick = { summary ->
                                    copyToClipboard("Device Info", summary, copiedDeviceMsg)
                                },
                                onCopyText = { label, value, feedback ->
                                    copyToClipboard(label, value, feedback)
                                },
                                onOpenSettingsClick = ::openAboutPhoneSettings,
                                onShareText = ::shareText
                            )
                        }
                    }
                }
            }
        }
    }

    if (showThanaMap) {
        ThanaMapOverlay(
            onOpenUrl = ::openWebUrl,
            onDial999 = { openDialer("999") },
            onClose = { showThanaMap = false }
        )
    }

    activeHardwareTest?.let { testMode ->
        when (testMode) {
            FullscreenHardwareTest.SCREEN_COLOR -> ScreenColorTestOverlay(
                onResult = { status ->
                    hardwareTestResults = hardwareTestResults + (HardwareTestId.SCREEN_COLOR to status)
                    activeHardwareTest = null
                },
                onClose = { activeHardwareTest = null }
            )
            FullscreenHardwareTest.TOUCH_GRID -> TouchGridTestOverlay(
                onResult = { status ->
                    hardwareTestResults = hardwareTestResults + (HardwareTestId.TOUCH_GRID to status)
                    activeHardwareTest = null
                },
                onClose = { activeHardwareTest = null }
            )
        }
    }

    activeScanRequest?.let { (scanTitle, callback) ->
        BarcodeScannerOverlay(
            title = scanTitle,
            onImeiScanned = { digits ->
                activeScanRequest = null
                callback(digits)
            },
            onPickFromGalleryClick = {
                activeScanRequest = null
                launchGalleryScanForSingle(callback)
            },
            onClose = { activeScanRequest = null }
        )
    }

    if (isScanningGallery) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                    Text(
                        text = "ছবি থেকে বারকোড ও টেক্সট পড়া হচ্ছে...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        )
    }

    galleryCandidates?.let { candidates ->
        ImeiCandidatePickerDialog(
            candidates = candidates,
            onSelectSingle = { chosen ->
                galleryCandidates = null
                if (pendingGalleryMode == "box") {
                    mainViewModel.updateMatchBox1(chosen)
                    showMessage("বক্সের ছবি থেকে IMEI 1 যুক্ত হয়েছে")
                } else {
                    applySingleGalleryImei(chosen)
                }
            },
            onFillBoth = if (pendingGalleryMode == "box") { first, second ->
                galleryCandidates = null
                mainViewModel.updateMatchBox1(first)
                mainViewModel.updateMatchBox2(second)
                showMessage("বক্সের ছবি থেকে IMEI 1 ও 2 যুক্ত হয়েছে")
            } else null,
            onDismiss = {
                galleryCandidates = null
                pendingSingleCallback = null
            }
        )
    }

    reportCardPreview?.let { (title, prefix, bitmap) ->
        ReportCardPreviewDialog(
            bitmap = bitmap,
            title = title,
            onShare = {
                coroutineScope.launch {
                    val saved = ReportCardGenerator.saveForSharing(context, bitmap, prefix)
                    saved.onSuccess { uri ->
                        shareImageUri(uri, title)
                    }.onFailure {
                        showMessage("রিপোর্ট ইমেজ তৈরি করা যায়নি")
                    }
                }
            },
            onDismiss = { reportCardPreview = null }
        )
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("সাইন আউট করবেন?", style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    text = if (userEmail.isNotBlank()) {
                        "বর্তমান অ্যাকাউন্ট: $userEmail\nআপনার সংরক্ষিত রেকর্ডগুলো ক্লাউডে নিরাপদ থাকবে এবং পরে আবার সাইন-ইন করলে পাবেন।"
                    } else {
                        "আপনার সংরক্ষিত রেকর্ডগুলো ক্লাউডে নিরাপদ থাকবে।"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        signOutUser(
                            credentialManager = credentialManager,
                            scope = coroutineScope,
                            onComplete = onSignedOut
                        )
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("সাইন আউট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun tabLabel(tab: AppTab): String = when (tab) {
    AppTab.CHECKER -> stringResource(R.string.tab_checker)
    AppTab.RECORDS -> stringResource(R.string.tab_records)
    AppTab.CHECKLIST -> stringResource(R.string.tab_checklist)
    AppTab.DEVICE -> stringResource(R.string.tab_device)
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.CHECKER -> if (selected) Icons.Filled.VerifiedUser else Icons.Outlined.VerifiedUser
    AppTab.RECORDS -> if (selected) Icons.Filled.FolderSpecial else Icons.Outlined.FolderSpecial
    AppTab.CHECKLIST -> if (selected) Icons.Filled.Checklist else Icons.Outlined.Checklist
    AppTab.DEVICE -> if (selected) Icons.Filled.Devices else Icons.Outlined.Devices
}
