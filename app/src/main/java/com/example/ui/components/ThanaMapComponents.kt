package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.theme.HeroDeepTeal
import com.example.ui.theme.HeroMintProgress
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.net.URLEncoder
import java.util.Locale

data class ThanaAreaPreset(
    val labelBn: String,
    val queryEn: String,
    val lat: Double,
    val lng: Double
)

val bangladeshThanaPresets: List<ThanaAreaPreset> = listOf(
    ThanaAreaPreset("ঢাকা", "Dhaka", 23.8103, 90.4125),
    ThanaAreaPreset("মিরপুর", "Mirpur Dhaka", 23.8223, 90.3654),
    ThanaAreaPreset("ধানমন্ডি", "Dhanmondi Dhaka", 23.7461, 90.3742),
    ThanaAreaPreset("উত্তরা", "Uttara Dhaka", 23.8759, 90.3795),
    ThanaAreaPreset("গুলশান", "Gulshan Dhaka", 23.7925, 90.4078),
    ThanaAreaPreset("চট্টগ্রাম", "Chattogram", 22.3569, 91.7832),
    ThanaAreaPreset("রাজশাহী", "Rajshahi", 24.3745, 88.6042),
    ThanaAreaPreset("সিলেট", "Sylhet", 24.8949, 91.8687),
    ThanaAreaPreset("খুলনা", "Khulna", 22.8456, 89.5403),
    ThanaAreaPreset("বরিশাল", "Barishal", 22.7010, 90.3535),
    ThanaAreaPreset("রংপুর", "Rangpur", 25.7439, 89.2752),
    ThanaAreaPreset("ময়মনসিংহ", "Mymensingh", 24.7471, 90.4203)
)

@Composable
fun NearbyThanaMapBannerCard(
    onOpenMapClick: () -> Unit,
    onOpenGoogleMapsDirect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearby_thana_map_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = HeroDeepTeal),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_banner_thana_map_1797626554916),
                contentDescription = stringResource(R.string.cd_thana_map_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                HeroDeepTeal.copy(alpha = 0.95f),
                                HeroDeepTeal.copy(alpha = 0.78f),
                                HeroDeepTeal.copy(alpha = 0.22f)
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
                Column(modifier = Modifier.fillMaxWidth(0.74f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalPolice,
                            contentDescription = null,
                            tint = HeroMintProgress,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "থানা ও পুলিশ স্টেশন",
                            style = MaterialTheme.typography.labelMedium,
                            color = HeroMintProgress,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "কাছাকাছি থানার ম্যাপ দেখুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "GD করতে এলাকার থানা ম্যাপে দেখুন, দূরত্ব জানুন ও ডিরেকশন নিন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenMapClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("open_thana_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = stringResource(R.string.cd_open_thana_map),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ম্যাপে দেখুন", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenGoogleMapsDirect,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_google_maps_thana_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google Maps", color = Color.White, maxLines = 1)
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ThanaMapOverlay(
    onOpenUrl: (String) -> Unit,
    onDial999: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current

    BackHandler(onBack = onClose)

    var selectedPreset by remember { mutableStateOf(bangladeshThanaPresets.first()) }
    var searchQuery by remember { mutableStateOf("") }
    var activeLat by remember { mutableDoubleStateOf(selectedPreset.lat) }
    var activeLng by remember { mutableDoubleStateOf(selectedPreset.lng) }
    var activeLabel by remember { mutableStateOf(selectedPreset.labelBn) }
    var usingGpsLocation by remember { mutableStateOf(false) }
    var locationStatusMsg by remember { mutableStateOf<String?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var mapLoadFailed by remember { mutableStateOf(false) }
    var mapWebViewRef by remember { mutableStateOf<WebView?>(null) }

    fun fetchCurrentLocation() {
        isLocating = true
        locationStatusMsg = "আপনার লোকেশন খোঁজা হচ্ছে..."
        try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            if (lm == null) {
                isLocating = false
                locationStatusMsg = "লোকেশন সেবা পাওয়া যায়নি। নিচে থেকে এলাকা বেছে নিন।"
                return
            }
            val bestLast = findBestLastKnownLocation(context, lm)
            if (bestLast != null) {
                activeLat = bestLast.latitude
                activeLng = bestLast.longitude
                activeLabel = "আমার বর্তমান অবস্থান"
                usingGpsLocation = true
                isLocating = false
                locationStatusMsg = String.format(
                    Locale.US,
                    "লোকেশন পাওয়া গেছে (%.4f, %.4f)",
                    bestLast.latitude,
                    bestLast.longitude
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val provider = when {
                    lm.isProviderEnabled(LocationManager.FUSED_PROVIDER) -> LocationManager.FUSED_PROVIDER
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    else -> null
                }
                if (provider != null && context.hasAnyLocationPermission()) {
                    lm.getCurrentLocation(
                        provider,
                        null,
                        ContextCompat.getMainExecutor(context)
                    ) { loc ->
                        isLocating = false
                        if (loc != null) {
                            activeLat = loc.latitude
                            activeLng = loc.longitude
                            activeLabel = "আমার বর্তমান অবস্থান"
                            usingGpsLocation = true
                            locationStatusMsg = String.format(
                                Locale.US,
                                "লোকেশন পাওয়া গেছে (%.4f, %.4f)",
                                loc.latitude,
                                loc.longitude
                            )
                        } else {
                            locationStatusMsg = "GPS চালু নেই। নিচে থেকে এলাকা বেছে নিন অথবা Google Maps খুলুন।"
                        }
                    }
                } else {
                    isLocating = false
                    locationStatusMsg = "ফোনের GPS/Location চালু করুন অথবা এলাকা বেছে নিন।"
                }
            } else {
                isLocating = false
                locationStatusMsg = "সাম্প্রতিক লোকেশন পাওয়া যায়নি। নিচে থেকে এলাকা বেছে নিন।"
            }
        } catch (_: SecurityException) {
            isLocating = false
            locationStatusMsg = "লোকেশন অনুমতি পাওয়া যায়নি। এলাকা বেছে নিয়ে ম্যাপ দেখুন।"
        } catch (_: Exception) {
            isLocating = false
            locationStatusMsg = "লোকেশন আনা যায়নি। নিচে থেকে এলাকা বেছে নিন।"
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchCurrentLocation()
        } else {
            locationStatusMsg = "অনুমতি ছাড়াও আপনি নিচের তালিকা থেকে যেকোনো এলাকার থানা দেখতে পারেন।"
        }
    }

    // Re-center leaflet map when coordinates change
    LaunchedEffect(activeLat, activeLng, activeLabel) {
        mapLoadFailed = false
        val safeLat = activeLat.coerceIn(-85.0, 85.0)
        val safeLng = activeLng.coerceIn(-180.0, 180.0)
        val isGps = if (usingGpsLocation) "true" else "false"
        mapWebViewRef?.evaluateJavascript(
            "if (window.updateThanaCenter) { window.updateThanaCenter($safeLat, $safeLng, $isGps); }",
            null
        )
    }

    fun googleMapsUrl(): String {
        val custom = searchQuery.trim()
        return if (custom.isNotEmpty()) {
            val encoded = URLEncoder.encode("$custom police station thana Bangladesh", "UTF-8")
            "https://www.google.com/maps/search/?api=1&query=$encoded"
        } else {
            String.format(
                Locale.US,
                "https://www.google.com/maps/search/police+station/@%.5f,%.5f,14z",
                activeLat,
                activeLng
            )
        }
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("thana_map_overlay"),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_thana_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "ম্যাপ বন্ধ করুন"
                        )
                    }
                    Column {
                        Text(
                            text = "কাছাকাছি থানার ম্যাপ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(
                    onClick = onDial999,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .height(48.dp)
                        .testTag("thana_map_call_999")
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("999")
                }
            }

            // Area Search + My Location Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { if (it.length <= 60) searchQuery = it },
                    placeholder = { Text("এলাকা বা থানার নাম লিখুন") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboard?.hide()
                        val matched = bangladeshThanaPresets.firstOrNull {
                            it.labelBn.contains(searchQuery.trim(), ignoreCase = true) ||
                                it.queryEn.contains(searchQuery.trim(), ignoreCase = true)
                        }
                        if (matched != null) {
                            selectedPreset = matched
                            activeLat = matched.lat
                            activeLng = matched.lng
                            activeLabel = matched.labelBn
                            usingGpsLocation = false
                        } else if (searchQuery.isNotBlank()) {
                            onOpenUrl(googleMapsUrl())
                        }
                    }),
                    trailingIcon = {
                        IconButton(onClick = {
                            keyboard?.hide()
                            val matched = bangladeshThanaPresets.firstOrNull {
                                it.labelBn.contains(searchQuery.trim(), ignoreCase = true) ||
                                    it.queryEn.contains(searchQuery.trim(), ignoreCase = true)
                            }
                            if (matched != null) {
                                selectedPreset = matched
                                activeLat = matched.lat
                                activeLng = matched.lng
                                activeLabel = matched.labelBn
                                usingGpsLocation = false
                            } else if (searchQuery.isNotBlank()) {
                                onOpenUrl(googleMapsUrl())
                            }
                        }) {
                            Icon(Icons.Filled.Search, contentDescription = "থানা খুঁজুন")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("thana_search_input")
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    IconButton(
                        onClick = {
                            if (context.hasAnyLocationPermission()) {
                                fetchCurrentLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("thana_my_location_button")
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = stringResource(R.string.cd_my_location),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Quick Area Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bangladeshThanaPresets.forEach { preset ->
                    val isSelected = !usingGpsLocation && selectedPreset == preset
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedPreset = preset
                            activeLat = preset.lat
                            activeLng = preset.lng
                            activeLabel = preset.labelBn
                            searchQuery = ""
                            usingGpsLocation = false
                            locationStatusMsg = null
                        },
                        modifier = Modifier.height(48.dp),
                        label = { Text(preset.labelBn, maxLines = 1) }
                    )
                }
            }

            locationStatusMsg?.let { status ->
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = if (usingGpsLocation) JetBrainsMonoFontFamily else null,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                )
            }

            // Live Interactive Map (OpenStreetMap + Leaflet + live Overpass police station pins)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                if (!mapLoadFailed) {
                    val initialHtml = remember {
                        buildThanaMapHtml(activeLat, activeLng, usingGpsLocation)
                    }
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    settings.userAgentString = "ImeiCheckerApp/1.0 (Android)"
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            val uri = request?.url ?: return false
                                            val scheme = uri.scheme?.lowercase(Locale.ROOT)
                                            if (scheme == "https" && uri.host?.contains("google.com") == true) {
                                                onOpenUrl(uri.toString())
                                                return true
                                            }
                                            if (scheme == "geo") {
                                                onOpenUrl(uri.toString())
                                                return true
                                            }
                                            return false
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            if (request?.isForMainFrame == true) {
                                                mapLoadFailed = true
                                            }
                                        }
                                    }
                                    loadDataWithBaseURL(
                                        "https://www.openstreetmap.org/",
                                        initialHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                    mapWebViewRef = this
                                }
                            },
                            onRelease = { webView ->
                                mapWebViewRef = null
                                webView.destroy()
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "ইন-অ্যাপ ম্যাপ লোড করা যায়নি",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ইন্টারনেট সংযোগ পরীক্ষা করুন অথবা নিচের বাটনে সরাসরি Google Maps খুলে কাছাকাছি থানা দেখুন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Bottom Primary CTA Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onOpenUrl(googleMapsUrl()) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("thana_open_external_maps_button")
                ) {
                    Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Google Maps-এ খুলুন", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun Context.hasAnyLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission")
private fun findBestLastKnownLocation(context: Context, lm: LocationManager): Location? {
    if (!context.hasAnyLocationPermission()) return null
    val providers = lm.getProviders(true)
    var best: Location? = null
    for (p in providers) {
        val loc = runCatching { lm.getLastKnownLocation(p) }.getOrNull() ?: continue
        if (best == null || loc.accuracy < best.accuracy) {
            best = loc
        }
    }
    return best
}

private fun buildThanaMapHtml(initialLat: Double, initialLng: Double, isGps: Boolean): String {
    val latStr = String.format(Locale.US, "%.6f", initialLat.coerceIn(-85.0, 85.0))
    val lngStr = String.format(Locale.US, "%.6f", initialLng.coerceIn(-180.0, 180.0))
    val gpsFlag = if (isGps) "true" else "false"
    return """
<!DOCTYPE html>
<html lang="bn">
<head>
  <meta charset="utf-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
  <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
  <style>
    html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; background: #e8f1ef; font-family: sans-serif; }
    .status-pill {
      position: fixed; top: 10px; left: 50%; transform: translateX(-50%);
      z-index: 999; background: rgba(8,45,46,0.9); color: #fff;
      padding: 6px 14px; border-radius: 999px; font-size: 12px; font-weight: 600;
      box-shadow: 0 2px 10px rgba(0,0,0,0.2); white-space: nowrap;
    }
    .popup-btn {
      display: inline-block; margin-top: 6px; padding: 6px 10px;
      background: #0B4F4A; color: #fff !important; text-decoration: none;
      border-radius: 8px; font-size: 12px; font-weight: 600;
    }
  </style>
</head>
<body>
  <div id="status" class="status-pill">ম্যাপ লোড হচ্ছে...</div>
  <div id="map"></div>
  <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
  <script>
    function esc(s) {
      return String(s || '').replace(/[&<>"']/g, function(c) {
        return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];
      });
    }
    var statusEl = document.getElementById('status');
    var map = L.map('map', { zoomControl: true }).setView([$latStr, $lngStr], 13);
    L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap'
    }).addTo(map);

    var markersLayer = L.layerGroup().addTo(map);
    var centerMarker = null;

    function fetchPoliceStations(lat, lng, isGps) {
      markersLayer.clearLayers();
      if (centerMarker) map.removeLayer(centerMarker);
      centerMarker = L.circleMarker([lat, lng], {
        radius: 9, fillColor: isGps ? '#059669' : '#0B4F4A',
        color: '#ffffff', weight: 3, fillOpacity: 0.95
      }).addTo(map).bindPopup(isGps ? 'আপনার বর্তমান অবস্থান' : 'নির্বাচিত এলাকা');

      L.circle([lat, lng], {
        radius: 5000, color: '#059669', weight: 1.5, fillColor: '#10B981', fillOpacity: 0.08
      }).addTo(markersLayer);

      statusEl.textContent = 'কাছাকাছি থানা খোঁজা হচ্ছে...';
      var query = '[out:json][timeout:12];(node["amenity"="police"](around:6000,' + lat + ',' + lng + ');way["amenity"="police"](around:6000,' + lat + ',' + lng + '););out center 25;';
      fetch('https://overpass-api.de/api/interpreter?data=' + encodeURIComponent(query))
        .then(function(r) { return r.json(); })
        .then(function(data) {
          var elements = (data && data.elements) ? data.elements : [];
          if (!elements.length) {
            statusEl.textContent = '৬ কিমিতে তথ্য নেই — Google Maps ব্যবহার করুন';
            return;
          }
          var count = 0;
          elements.forEach(function(el) {
            var pLat = el.lat !== undefined ? el.lat : (el.center && el.center.lat);
            var pLng = el.lon !== undefined ? el.lon : (el.center && el.center.lon);
            if (pLat === undefined || pLng === undefined) return;
            count++;
            var tags = el.tags || {};
            var name = tags['name:bn'] || tags.name || 'থানা / পুলিশ স্টেশন';
            var addr = tags['addr:full'] || tags['addr:street'] || tags['addr:district'] || '';
            var gUrl = 'https://www.google.com/maps/dir/?api=1&destination=' + pLat + ',' + pLng;
            var html = '<b>' + esc(name) + '</b>' + (addr ? '<br><small>' + esc(addr) + '</small>' : '') +
              '<br><a class="popup-btn" href="' + gUrl + '">ডিরেকশন দেখুন</a>';
            L.marker([pLat, pLng]).addTo(markersLayer).bindPopup(html);
          });
          statusEl.textContent = count + 'টি থানা পাওয়া গেছে (পিনে ট্যাপ করুন)';
        })
        .catch(function() {
          statusEl.textContent = 'অফলাইন বা সার্ভার ব্যস্ত — Google Maps খুলুন';
        });
    }

    window.updateThanaCenter = function(lat, lng, isGps) {
      map.setView([lat, lng], 13);
      fetchPoliceStations(lat, lng, isGps);
    };

    fetchPoliceStations($latStr, $lngStr, $gpsFlag);
  </script>
</body>
</html>
    """.trimIndent()
}
