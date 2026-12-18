package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.ImeiLocationDiagramCard
import com.example.ui.theme.HeroDeepTeal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusInvalidAccent
import com.example.ui.theme.StatusInvalidBgDark
import com.example.ui.theme.StatusInvalidBgLight
import com.example.ui.theme.StatusInvalidFgDark
import com.example.ui.theme.StatusInvalidFgLight

private data class GuideStep(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val badgeCode: String? = null
)

private data class FaqItem(
    val question: String,
    val answer: String
)

private val checkSteps = listOf(
    GuideStep(
        title = "১. ডায়ালার থেকে *#06# চাপুন",
        description = "ফোনের কলিং অ্যাপ খুলে *#06# ডায়াল করলেই কল বাটন চাপার আগেই স্ক্রিনে আপনার ফোনের আসল IMEI (ডুয়াল সিমে ২টি) দেখা যাবে।",
        icon = Icons.Filled.Dialpad,
        badgeCode = "*#06#"
    ),
    GuideStep(
        title = "২. ফোনের Settings থেকে দেখুন",
        description = "Settings → About Phone → Status → IMEI Information-এ গিয়ে IMEI 1 ও IMEI 2 দেখতে পারবেন।",
        icon = Icons.Filled.Settings
    ),
    GuideStep(
        title = "৩. ফোনের বক্স ও ক্রয় রসিদ মিলিয়ে নিন",
        description = "ফোনের আসল বক্সের স্টিকার এবং ইনভয়েসের ১৫-ডিজিট নম্বরটি *#06# নম্বরের সাথে হুবহু মিলিয়ে নিন।",
        icon = Icons.Filled.Inventory2
    ),
    GuideStep(
        title = "৪. সিম ট্রে বা ব্যাটারি স্টিকার",
        description = "অনেক ফোনের সিম ট্রে বা পুরোনো ফোনের ব্যাটারির নিচে IMEI নম্বর খোদাই করা থাকে।",
        icon = Icons.Filled.SimCard
    )
)

private val faqItems = listOf(
    FaqItem(
        question = "সাধারণ APK দিয়ে কি IMEI পরিবর্তন করা সম্ভব?",
        answer = "না। IMEI নম্বর ফোনের মডেম ও NVRAM হার্ডওয়্যারে লক করা থাকে। Android অপারেটিং সিস্টেম কোনো সাধারণ অ্যাপকে IMEI পরিবর্তন বা এমনকি পড়ারও (Android 10+) অনুমতি দেয় না। যেসব অ্যাপ 'IMEI Changer' বলে দাবি করে, সেগুলো সাধারণত ভুয়া বা ক্ষতিকর ম্যালওয়্যার।"
    ),
    FaqItem(
        question = "IMEI পরিবর্তন করা কি আইনত বৈধ?",
        answer = "না। বাংলাদেশ (BTRC আইন), ভারত ও বিশ্বের অধিকাংশ দেশে ফোনের IMEI নম্বর পরিবর্তন, ক্লোন বা টেম্পারিং করা গুরুতর দণ্ডনীয় অপরাধ। এতে জেল ও জরিমানা হতে পারে।"
    ),
    FaqItem(
        question = "সেকেন্ড-হ্যান্ড ফোন কেনার আগে কী যাচাই করবেন?",
        answer = "*#06# দিয়ে দেখানো IMEI নম্বরটি ফোনের বক্স ও রসিদের সাথে মেলে কি না দেখুন, তারপর এই অ্যাপের 'যাচাই' ট্যাবে Luhn চেকসাম পরীক্ষা করুন। ডুয়াল-সিম ফোনে দুটি আলাদা IMEI থাকতে হবে। বাংলাদেশে BTRC-র অফিসিয়াল SMS/NEIR সিস্টেমেও নিবন্ধন যাচাই করে নিন।"
    ),
    FaqItem(
        question = "Shizuku দিয়ে ADB কমান্ড চালিয়ে কি IMEI বদলানো যায়?",
        answer = "না। Shizuku রুট ছাড়াই ADB shell (UID 2000) পারমিশন দেয়, যা দিয়ে অ্যাপ ফ্রিজ বা সেটিংস বদলানো যায়—কিন্তু আসল IMEI ফোনের মডেম ও NVRAM হার্ডওয়্যারে লক করা থাকে, যেখানে সাধারণ ADB shell লিখতে পারে না। এমন দাবি করা APK-গুলো হয় ভুয়া/স্পুফড, নাহয় ম্যালওয়্যার।"
    ),
    FaqItem(
        question = "ফোন চুরি বা হারিয়ে গেলে IMEI দিয়ে কী করবেন?",
        answer = "প্রথমে ফোনের বক্স বা এই অ্যাপের 'রেকর্ড' ট্যাব থেকে ১৫-ডিজিটের IMEI নম্বর সংগ্রহ করে নিকটস্থ থানায় সাধারণ ডায়েরি (GD) করুন। এরপর মোবাইল অপারেটরে যোগাযোগ করে সিম ব্লক করুন এবং 'চেকলিস্ট' ট্যাবের ধাপগুলো অনুসরণ করুন।"
    ),
    FaqItem(
        question = "শুধু IMEI দিয়ে কি ফোনের সিম নম্বর বা লাইভ লোকেশন বের করা যায়?",
        answer = "না। কোন IMEI-তে কোন সিম চালু আছে ও তার অবস্থান কোথায়—এই তথ্য শুধু মোবাইল অপারেটরদের সার্ভারে সংরক্ষিত থাকে। সাধারণ কোনো অ্যাপ বা ওয়েবসাইট এটি দেখতে পারে না। নিজের অনলাইন ফোনের লোকেশন দেখতে Google Find My Device ব্যবহার করুন, আর হারানো ফোনে নতুন সিম বা লোকেশন শনাক্ত করতে GD কপি ও IMEI 1/2 নিয়ে আইনশৃঙ্খলা বাহিনীর সহায়তা নিন।"
    )
)

@Composable
fun GuideScreen(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val alertBg = if (isDark) StatusInvalidBgDark else StatusInvalidBgLight
    val alertFg = if (isDark) StatusInvalidFgDark else StatusInvalidFgLight

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Security Guide Visual Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = HeroDeepTeal),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_banner_guide_1797626182005),
                            contentDescription = stringResource(R.string.cd_guide_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            HeroDeepTeal.copy(alpha = 0.94f),
                                            HeroDeepTeal.copy(alpha = 0.68f),
                                            HeroDeepTeal.copy(alpha = 0.14f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "IMEI নিরাপত্তা নির্দেশিকা",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "বৈধভাবে যাচাইয়ের নিয়ম, বক্স/রসিদে বারকোডের অবস্থান ও নিরাপত্তা FAQ।",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.fillMaxWidth(0.68f)
                            )
                        }
                    }
                }
            }

            // Direct answer header card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = alertBg),
                    border = BorderStroke(1.dp, StatusInvalidAccent.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(StatusInvalidAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Gavel,
                                    contentDescription = null,
                                    tint = StatusInvalidAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "APK দিয়ে IMEI পরিবর্তন করা যায় না",
                                style = MaterialTheme.typography.titleMedium,
                                color = alertFg,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "IMEI হলো আপনার ফোনের স্থায়ী হার্ডওয়্যার পরিচয়। কোনো APK বা অ্যাপ দিয়ে এটি বদলানো সম্ভব নয় এবং IMEI পরিবর্তন বা ক্লোন করা আইনত দণ্ডনীয় অপরাধ। ইন্টারনেটে 'IMEI Changer APK' নামে পাওয়া ফাইলগুলো থেকে সতর্ক থাকুন—এগুলো ফোনে ভাইরাস বা ডেটা চুরির ঝুঁকি তৈরি করে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = alertFg.copy(alpha = 0.94f)
                        )
                    }
                }
            }

            // Section Title: Valid Checking Steps
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "বৈধভাবে IMEI চেক করার ৪টি উপায়",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 4 Step Cards
            items(checkSteps.size) { index ->
                val step = checkSteps[index]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = step.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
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
                                    text = step.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                step.badgeCode?.let { code ->
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = code,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Visual Diagram: Where IMEI & Barcode are located
            item {
                ImeiLocationDiagramCard()
            }

            // FAQ Section Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.ReportProblem,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "সাধারণ প্রশ্নোত্তর (FAQ)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Expandable FAQ cards
            items(faqItems.size) { index ->
                ExpandableFaqCard(item = faqItems[index], index = index)
            }
        }
    }
}

@Composable
private fun ExpandableFaqCard(
    item: FaqItem,
    index: Int
) {
    var expanded by rememberSaveable { mutableStateOf(index == 0) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("faq_card_$index"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.question,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = stringResource(R.string.cd_expand_section),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = item.answer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
        }
    }
}
