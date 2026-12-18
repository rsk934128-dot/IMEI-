package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class RecordStatus(val labelBn: String) {
    SAFE("নিরাপদ"),
    LOST("হারিয়েছে / চুরি");

    companion object {
        fun fromRaw(raw: String): RecordStatus =
            entries.firstOrNull { it.name == raw } ?: SAFE
    }
}

enum class ChecklistType(val docId: String, val titleBn: String, val subtitleBn: String) {
    BUY_USED(
        docId = "buy_used_phone",
        titleBn = "পুরোনো ফোন কেনার আগে",
        subtitleBn = "প্রতারণা ও চোরাই ফোন এড়াতে ৭টি জরুরি ধাপ"
    ),
    LOST_GD(
        docId = "lost_phone_gd",
        titleBn = "ফোন হারিয়ে গেলে GD ও ব্লক",
        subtitleBn = "দ্রুত সিম ব্লক, GD ও IMEI সুরক্ষার ধাপসমূহ"
    );

    companion object {
        fun fromRaw(raw: String): ChecklistType =
            entries.firstOrNull { it.name == raw } ?: BUY_USED
    }
}

@Keep
@IgnoreExtraProperties
data class PhoneRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val deviceLabel: String = "",
    val brandModel: String = "",
    val imei1: String = "",
    val imei2: String = "",
    val imei1Valid: Boolean = false,
    val imei2Valid: Boolean = false,
    val purchaseDate: String = "",
    val invoiceNumber: String = "",
    val notes: String = "",
    val recordStatus: String = RecordStatus.SAFE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: RecordStatus
        get() = RecordStatus.fromRaw(recordStatus)

    fun toGdSummary(): String = buildString {
        appendLine("ডিভাইসের নাম: $deviceLabel")
        if (brandModel.isNotBlank()) appendLine("মডেল: $brandModel")
        appendLine("IMEI 1: $imei1 (${if (imei1Valid) "Luhn বৈধ" else "চেকসাম মেলেনি"})")
        if (imei2.isNotBlank()) {
            appendLine("IMEI 2: $imei2 (${if (imei2Valid) "Luhn বৈধ" else "চেকসাম মেলেনি"})")
        }
        if (purchaseDate.isNotBlank()) appendLine("ক্রয়ের তারিখ: $purchaseDate")
        if (invoiceNumber.isNotBlank()) appendLine("ইনভয়েস নম্বর: $invoiceNumber")
        if (notes.isNotBlank()) appendLine("নোট: $notes")
        appendLine("অবস্থা: ${parsedStatus.labelBn}")
    }.trim()
}

@Keep
@IgnoreExtraProperties
data class ImeiHistoryItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val digits: String = "",
    val luhnValid: Boolean = false,
    val rbiAuthority: String = "",
    val sourceLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChecklistState(
    @DocumentId val id: String = "",
    val userId: String = "",
    val checklistType: String = ChecklistType.BUY_USED.name,
    val completedStepIds: List<String> = emptyList(),
    val caseNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ChecklistStepTemplate(
    val id: String,
    val title: String,
    val detail: String,
    val actionDialCode: String? = null,
    val actionUrl: String? = null,
    val actionLabel: String? = null
)

object ChecklistTemplates {

    val buyUsedSteps: List<ChecklistStepTemplate> = listOf(
        ChecklistStepTemplate(
            id = "buy_dial_imei",
            title = "১. *#06# ডায়াল করে আসল IMEI দেখুন",
            detail = "ডুয়াল-সিম ফোনে দুটি আলাদা ১৫-ডিজিট IMEI আসছে কি না নিশ্চিত করুন।",
            actionDialCode = "*#06#",
            actionLabel = "*#06# ডায়াল"
        ),
        ChecklistStepTemplate(
            id = "buy_match_box",
            title = "২. বক্স ও ইনভয়েসের সাথে IMEI মিলিয়ে নিন",
            detail = "ফোনের স্ক্রিনে দেখানো IMEI 1 ও IMEI 2 যেন বক্সের স্টিকার এবং আসল ক্যাশ মেমোর সাথে হুবহু মিলে যায়।"
        ),
        ChecklistStepTemplate(
            id = "buy_luhn_check",
            title = "৩. এই অ্যাপে Luhn চেকসাম যাচাই করুন",
            detail = "'যাচাই' ট্যাবে নম্বরটি বসিয়ে নিশ্চিত করুন ১৫-ডিজিট ফরম্যাটটি GSMA Luhn পরীক্ষায় উত্তীর্ণ হয়েছে।"
        ),
        ChecklistStepTemplate(
            id = "buy_btrc_neir",
            title = "৪. BTRC / NEIR নিবন্ধন যাচাই করুন",
            detail = "বাংলাদেশে অফিসিয়াল নিবন্ধন দেখতে 16002 নম্বরে KYD <space> ১৫-ডিজিট IMEI লিখে SMS পাঠান (অপারেটর চার্জ প্রযোজ্য হতে পারে)।"
        ),
        ChecklistStepTemplate(
            id = "buy_seller_id",
            title = "৫. বিক্রেতার পরিচয় ও লিখিত রসিদ নিন",
            detail = "বিক্রেতার NID কপি, সক্রিয় ফোন নম্বর ও তারিখসহ স্বাক্ষরিত বিক্রয় রসিদ সংরক্ষণ করুন।"
        ),
        ChecklistStepTemplate(
            id = "buy_factory_reset",
            title = "৬. Google / iCloud অ্যাকাউন্ট লগ-আউট ও রিসেট",
            detail = "কেনার সময় বিক্রেতার সামনেই ফোনের পুরোনো অ্যাকাউন্ট সরিয়ে Factory Reset করে দেখুন কোনো FRP লক চাইছে কি না।"
        ),
        ChecklistStepTemplate(
            id = "buy_hardware_test",
            title = "৭. কল, নেটওয়ার্ক, চার্জিং ও ডিসপ্লে টেস্ট করুন",
            detail = "নিজের সিম ঢুকিয়ে কল, মোবাইল ডেটা, Wi-Fi, ক্যামেরা, ফিঙ্গারপ্রিন্ট ও স্পিকার পরীক্ষা করে নিন।"
        )
    )

    val lostGdSteps: List<ChecklistStepTemplate> = listOf(
        ChecklistStepTemplate(
            id = "lost_collect_imei",
            title = "১. সংরক্ষিত রেকর্ড বা বক্স থেকে IMEI বের করুন",
            detail = "এই অ্যাপের 'রেকর্ড' ট্যাব বা ফোনের আসল বক্স/রসিদ থেকে IMEI 1, IMEI 2 ও মডেল লিখে রাখুন।"
        ),
        ChecklistStepTemplate(
            id = "lost_remote_lock",
            title = "২. অন্য ডিভাইস থেকে Find My Device দিয়ে লক করুন",
            detail = "Google অ্যাকাউন্টে লগইন করে লোকেশন দেখুন, ফোনটি লক করুন এবং প্রয়োজন হলে ডেটা মুছে ফেলুন।",
            actionUrl = "https://www.google.com/android/find/",
            actionLabel = "Find My Device"
        ),
        ChecklistStepTemplate(
            id = "lost_change_passwords",
            title = "৩. Google, মোবাইল ব্যাংকিং ও সোশ্যাল পাসওয়ার্ড বদলান",
            detail = "bKash/Nagad/Rocket, ব্যাংক অ্যাপ, Gmail ও Facebook অ্যাকাউন্টের পাসওয়ার্ড দ্রুত পরিবর্তন করুন।"
        ),
        ChecklistStepTemplate(
            id = "lost_block_sim",
            title = "৪. মোবাইল অপারেটরে কল করে সিম ব্লক করুন",
            detail = "নতুন কোনো OTP বা কল যেন চোর না পায় সেজন্য নিজের অপারেটরের কাস্টমার কেয়ারে জানিয়ে সিম সাময়িক ব্লক করুন।"
        ),
        ChecklistStepTemplate(
            id = "lost_file_gd",
            title = "৫. নিকটস্থ থানায় বা অনলাইনে সাধারণ ডায়েরি (GD) করুন",
            detail = "GD-তে অবশ্যই ফোনের মডেল, রঙ, হারিয়ে যাওয়ার স্থান/সময় এবং উভয় IMEI নম্বর উল্লেখ করুন ও GD কপি সংগ্রহ করুন।",
            actionDialCode = "999",
            actionLabel = "জরুরি 999"
        ),
        ChecklistStepTemplate(
            id = "lost_submit_imei_track",
            title = "৬. পুলিশের কাছে IMEI ট্র্যাক/ব্লক করার আবেদন জানান",
            detail = "GD কপি ও ক্রয় রসিদের ফটোকপি নিয়ে তদন্তকারী কর্মকর্তার মাধ্যমে অপারেটর/আইনশৃঙ্খলা বাহিনীতে IMEI নজরদারির অনুরোধ করুন।"
        ),
        ChecklistStepTemplate(
            id = "lost_mark_record",
            title = "৭. অ্যাপে ফোনের অবস্থা 'হারিয়েছে / চুরি' হিসেবে চিহ্নিত করুন",
            detail = "রেকর্ড কার্ড থেকে স্ট্যাটাস আপডেট করে রাখুন এবং নিচের নোটে GD নম্বর ও থানার নাম সেভ করুন।"
        )
    )

    val operatorHelplines: List<Pair<String, String>> = listOf(
        "জরুরি সেবা" to "999",
        "GP" to "121",
        "Robi" to "121",
        "Banglalink" to "121",
        "Airtel" to "786",
        "Teletalk" to "121"
    )

    fun stepsFor(type: ChecklistType): List<ChecklistStepTemplate> = when (type) {
        ChecklistType.BUY_USED -> buyUsedSteps
        ChecklistType.LOST_GD -> lostGdSteps
    }
}
