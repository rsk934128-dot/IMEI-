<div align="center">

<img src="app/src/main/res/drawable/imeichecker_icon_fg.png" alt="IMEI চেকার আইকন" width="110" />

# IMEI চেকার (IMEI Checker)

**বাংলাদেশি ব্যবহারকারীদের জন্য নিরাপদ ও বৈধ IMEI যাচাই, বক্স-ম্যাচ, বারকোড স্ক্যান, ফোন রেকর্ড ভল্ট, জরুরি GD চেকলিস্ট এবং কাছাকাছি থানার ম্যাপ অ্যাপ।**

![Android](https://img.shields.io/badge/Platform-Android-0B4F4A?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack_Compose-059669?style=for-the-badge&logo=kotlin&logoColor=white)
![Material 3](https://img.shields.io/badge/Design-Material_3-0F4C4D?style=for-the-badge)
![Firebase](https://img.shields.io/badge/Cloud-Firebase_Firestore-19A97E?style=for-the-badge&logo=firebase&logoColor=white)

<br />

<img src="app/src/main/res/drawable/img_security_banner.jpg" alt="IMEI চেকার নিরাপত্তা ব্যানার" width="100%" />

</div>

---

## অ্যাপের পরিচিতি

**IMEI চেকার** একটি আধুনিক Jetpack Compose (Material 3) Android অ্যাপ, যা ফোন কেনা বা হারিয়ে যাওয়ার সময় আপনাকে বৈধ ও নিরাপদভাবে সহায়তা করে।

> **নিরাপত্তা ও আইনি নীতিমালা:** এই অ্যাপ **কোনোভাবেই IMEI পরিবর্তন, ক্লোন বা স্পুফ করে না** এবং শুধু IMEI দিয়ে অন্য কারো সিম নম্বর বা লাইভ লোকেশন ট্র্যাক করে না। Android নিরাপত্তা এবং প্রচলিত আইন অনুযায়ী এগুলো অসম্ভব ও নিষিদ্ধ। এই অ্যাপ শুধুমাত্র বৈধ যাচাই, রেকর্ড সংরক্ষণ ও জরুরি সহায়তার জন্য তৈরি।

---

## ভিজ্যুয়াল গ্যালারি (অ্যাপের আর্ট ও ব্যানারসমূহ)

<table>
  <tr>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_auth_shield_1797626167310.jpg" alt="সুরক্ষিত ক্লাউড ভল্ট সাইন-ইন" width="100%" /><br />
      <sub><b>সুরক্ষিত Google সাইন-ইন ও ক্লাউড ভল্ট</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_banner_guide_1797626182005.jpg" alt="নিরাপত্তা নির্দেশিকা ব্যানার" width="100%" /><br />
      <sub><b>IMEI নিরাপত্তা ও আইনি গাইড</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_banner_buy_used_1797626180699.jpg" alt="পুরোনো ফোন কেনার চেকলিস্ট" width="100%" /><br />
      <sub><b>পুরোনো ফোন কেনার চেকলিস্ট</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_banner_lost_gd_1797626180885.jpg" alt="হারানো ফোন ও জরুরি GD চেকলিস্ট" width="100%" /><br />
      <sub><b>হারানো ফোন ও জরুরি GD সহায়তা</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_banner_thana_map_1797626554916.jpg" alt="কাছাকাছি থানার ম্যাপ" width="100%" /><br />
      <sub><b>কাছাকাছি থানার ইন্টারঅ্যাক্টিভ ম্যাপ</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_where_is_imei_1797626167294.jpg" alt="IMEI কোথায় থাকে" width="100%" /><br />
      <sub><b>বক্স, সিম ট্রে ও ক্যাশমেমোতে IMEI-এর অবস্থান</b></sub>
    </td>
  </tr>
</table>

<table>
  <tr>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_vault_empty_1797625672988.jpg" alt="ফোন রেকর্ড ভল্ট" width="85%" /><br />
      <sub><b>সংরক্ষিত ফোন রেকর্ড ও ছবি সংযুক্তি</b></sub>
    </td>
    <td align="center" width="50%">
      <img src="app/src/main/res/drawable/img_history_empty_1797626167671.jpg" alt="নিরাপদ যাচাই হিস্ট্রি" width="85%" /><br />
      <sub><b>ক্লাউড-সুরক্ষিত IMEI যাচাই হিস্ট্রি</b></sub>
    </td>
  </tr>
</table>

---

## প্রধান বৈশিষ্ট্যসমূহ

### ১. ১৫-ডিজিট IMEI যাচাই ও বিশ্লেষণ
- **GSMA Luhn চেকসাম পরীক্ষা** (ধাপে ধাপে গাণিতিক ব্যাখ্যাসহ)।
- **TAC (মডেল কোড) • SNR (সিরিয়াল) • CD (চেক ডিজিট)** আলাদা করে প্রদর্শন।
- **GSMA Reporting Body (RBI)** তথ্য শনাক্তকরণ।
- সরাসরি **`*#06#`** ডায়াল, কপি এবং ফোন সেটিংস (`About Phone`) শর্টকাট।

### ২. ক্যামেরা বারকোড স্ক্যানার ও গ্যালারি OCR
- **লাইভ ক্যামেরা বারকোড স্ক্যান (CameraX + ML Kit):** Code-128, Code-39, Code-93, EAN-13, UPC-A, QR ও Data Matrix সমর্থিত; ফ্ল্যাশ/টর্চ টগল ও হ্যাপটিক ফিডব্যাকসহ সম্পূর্ণ অফলাইনে স্ক্যান করে।
- **গ্যালারি ছবি থেকে IMEI পড়া (Barcode + OCR):** কোনো স্টোরেজ পারমিশন ছাড়াই Android Photo Picker দিয়ে বক্স, রসিদ বা স্ক্রিনশট থেকে ১৫-ডিজিট IMEI (একাধিক হলে বাছাইসহ) বের করে।

### ৩. বক্স ও ডুয়াল-সিম ম্যাচ চেকার
- ফোনের **`*#06#`** IMEI 1/2 এবং বক্স/ইনভয়েসের IMEI 1/2 একসাথে মিলিয়ে দেখা।
- অদল-বদল (swapped slot), ডুপ্লিকেট নম্বর, Luhn বৈধতা ও অমিলের অবস্থান শনাক্তকরণ।
- এক ট্যাপে বক্সের ছবি থেকে অটো-ফিল এবং সম্পূর্ণ ম্যাচ রিপোর্ট **কপি/শেয়ার**।

### ৪. ভেরিফিকেশন ইমেজ কার্ড (PNG শেয়ার)
- একক যাচাই এবং বক্স/ডুয়াল-সিম ম্যাচ—উভয় ফলাফলকে **হাই-রেজোলিউশন PNG রিপোর্ট কার্ড** হিসেবে প্রিভিউ দেখে ক্রেতা বা বিক্রেতার সাথে শেয়ার করা যায় (`FileProvider` ব্যবহার করে)।

### ৫. সংরক্ষিত ফোন রেকর্ড ও নিরাপদ হিস্ট্রি (Cloud Vault)
- **Google Sign-In (Credential Manager)** ও **Firebase Firestore**-এ আপনার ব্যক্তিগত অ্যাকাউন্টে নিরাপদে সংরক্ষিত থাকে।
- প্রতিটি রেকর্ডের সাথে **বক্সের ছবি** এবং **রসিদ/ক্যাশমেমোর ছবি** যুক্ত, বড় করে দেখা ও শেয়ার করার সুবিধা *(গোপনীয়তার জন্য ছবিগুলো শুধু ডিভাইসের প্রাইভেট স্টোরেজে সংরক্ষিত থাকে)*।
- ফোন হারিয়ে গেলে স্ট্যাটাস **`হারিয়েছে / চুরি`** হিসেবে চিহ্নিত করে **GD সারাংশ** শেয়ার করা যায়।

### ৬. ইন্টারঅ্যাক্টিভ জরুরি চেকলিস্ট ও সহায়তা
- **পুরোনো ফোন কেনার আগে:** ৭টি ধাপের চেকলিস্ট + **`BTRC / NEIR (16002)`** SMS শর্টকাট।
- **হারানো ফোন / GD:** সিম ব্লক হেল্পলাইন (**999, GP, Robi, Banglalink, Airtel, Teletalk**), **Google Find My Device** শর্টকাট, **বাংলাদেশ পুলিশ অনলাইন GD** পোর্টাল এবং GD নোট সংরক্ষণ।

### ৭. কাছাকাছি থানার ম্যাপ (Nearby Thana Map)
- **OpenStreetMap + Leaflet + Overpass API** ব্যবহার করে নির্বাচিত এলাকা বা আপনার বর্তমান GPS অবস্থানের (অনুমতি সাপেক্ষে) ৬ কিমির মধ্যে থাকা বাস্তব থানাগুলোর পিন প্রদর্শন।
- ঢাকা (মিরপুর, ধানমন্ডি, উত্তরা, গুলশান), চট্টগ্রাম, রাজশাহী, সিলেট, খুলনা, বরিশাল, রংপুর ও ময়মনসিংহের দ্রুত এলাকা চিপ এবং সার্চ বার।
- প্রতিটি পিন থেকে সরাসরি **Google Maps ডিরেকশন** ও দ্রুত **999** কল।

### ৮. ডিভাইস, ব্যাটারি, নেটওয়ার্ক ও সেন্সর ডায়াগনস্টিক
- সিস্টেম তথ্য ও **শুধু দেখার জন্য (Read-only) Android ID**।
- লাইভ ব্যাটারি তাপমাত্রা, স্ট্যাটাস ও চার্জিং তথ্য।
- বর্তমান নেটওয়ার্ক ধরন (Wi-Fi/Cellular) এবং ডিভাইসের সকল হার্ডওয়্যার সেন্সরের তালিকা।

---

## ব্যবহৃত প্রযুক্তি (Tech Stack)

| বিভাগ | প্রযুক্তি |
| :--- | :--- |
| **ভাষা ও UI** | Kotlin, Jetpack Compose, Material Design 3, Hind Siliguri ও JetBrains Mono ফন্ট |
| **আর্কিটেকচার** | MVVM, `StateFlow` / `collectAsStateWithLifecycle`, Kotlin Coroutines |
| **ক্যামেরা ও ভিশন** | CameraX (`1.5.0`), ML Kit Barcode Scanning (`17.3.0`), ML Kit Text Recognition (`16.0.1`) |
| **ক্লাউড ও অথেনটিকেশন** | Firebase Firestore, Firebase Auth, Jetpack Credential Manager (Google Sign-In) |
| **ম্যাপ ও লোকেশন** | OpenStreetMap + Leaflet.js, Overpass API, Android `LocationManager`, Google Maps Intents |
| **ফাইল শেয়ারিং** | Android `FileProvider`, `Canvas` PNG রিপোর্ট কার্ড জেনারেটর |

---

## অনুমতি ও গোপনীয়তা (Permissions)

এই অ্যাপ Google Play Policy অনুসরণ করে **সর্বনিম্ন প্রয়োজনীয় অনুমতি** ব্যবহার করে:

| অনুমতি | উদ্দেশ্য | ধরন |
| :--- | :--- | :--- |
| `INTERNET`, `ACCESS_NETWORK_STATE` | ক্লাউড সিঙ্ক ও থানার ম্যাপ লোড করা | ইনস্টল-টাইম |
| `CAMERA` | বক্স/রসিদের বারকোড লাইভ স্ক্যান (ছবি আপলোড করা হয় না) | রানটাইম (ঐচ্ছিক) |
| `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` | থানার ম্যাপে আপনার বর্তমান অবস্থান দেখানো | রানটাইম (ঐচ্ছিক) |
| **ছবি নির্বাচন** | Android Photo Picker (`PickVisualMedia`) — **কোনো স্টোরেজ পারমিশন নেই** | পারমিশন-মুক্ত |

---

## প্রজেক্ট স্ট্রাকচার

```text
app/src/main/java/com/example/
├── auth/                  # Google Credential Manager অথেনটিকেশন
├── data/                  # ImeiValidator, BoxMatchChecker, ImeiBarcodeParser,
│                          # GalleryImeiScanner, RecordPhotoStore, ReportCardGenerator,
│                          # VaultModels, VaultRepository, DeviceInfoProvider, DiagnosticsProvider
└── ui/
    ├── components/        # HeroBanner, BoxMatchCard, BarcodeScannerOverlay,
    │                      # ReportCardPreviewDialog, RecordPhotoComponents,
    │                      # ImeiCandidatePickerDialog, ImeiLocationDiagramCard, ThanaMapComponents
    ├── screens/           # AuthScreen, CheckerScreen, VaultScreen,
    │                      # ChecklistScreen, DeviceScreen, GuideScreen
    ├── theme/             # Color, Type, Theme (Material 3 Deep Teal & Emerald)
    ├── MainScreen.kt
    ├── MainViewModel.kt
    └── VaultViewModel.kt
```

---

## বিল্ড ও ইউনিট টেস্ট

প্রজেক্টটি রান বা যাচাই করতে:

```bash
# ইউনিট টেস্ট চালানো (IMEI ভ্যালিডেটর, বক্স ম্যাচ ও বারকোড পার্সার)
./gradlew :app:testDebugUnitTest

# ডিবাগ APK বিল্ড করা
./gradlew :app:assembleDebug
```

> **নোট:** Firebase ক্লাউড সিঙ্ক ব্যবহারের জন্য `app/google-services.json` এবং `app/src/main/res/values/firebase_applet_config.xml` কনফিগার করা থাকতে হবে।

---

## গিটহাব থেকে APK রিলিজ (GitHub Releases)

এই রিপোজিটরিতে [`.github/workflows/release-apk.yml`](.github/workflows/release-apk.yml) ওয়ার্কফ্লো যুক্ত করা আছে, যা স্বয়ংক্রিয়ভাবে ইউনিট টেস্ট চালিয়ে **APK ও SHA-256 চেকসাম** তৈরি করে এবং **GitHub Releases**-এ প্রকাশ করে।

### ১. অটোমেটিক রিলিজ (ভার্শন ট্যাগ দিয়ে)

গিটহাবে কোড পুশ করার পর নিচের কমান্ডে একটি ট্যাগ পুশ করুন:

```bash
git tag v1.0.0
git push origin v1.0.0
```

কিছুক্ষণের মধ্যে আপনার রিপোজিটরির **Releases** ট্যাবে `imei-checker-v1.0.0-*.apk` ফাইল ডাউনলোডের জন্য চলে আসবে। এছাড়া **Actions → Release APK → Run workflow** থেকেও ম্যানুয়ালি APK বিল্ড করা যাবে।

### ২. নিজস্ব Release Signing সেটআপ (ঐচ্ছিক, প্রস্তাবিত)

সাইন করা **Release APK** তৈরি করতে:

1. আপনার কম্পিউটারে আপলোড কীস্টোর তৈরি করুন (**alias অবশ্যই `upload` রাখবেন**):

   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   ```

2. কীস্টোরটি Base64-এ কনভার্ট করুন:

   ```bash
   base64 -w 0 my-upload-key.jks
   ```

3. গিটহাব রিপোজিটরির **Settings → Secrets and variables → Actions**-এ নিচের Secret-গুলো যোগ করুন:

   | Secret নাম | বিবরণ |
   | :--- | :--- |
   | `RELEASE_KEYSTORE_BASE64` | `my-upload-key.jks`-এর Base64 স্ট্রিং |
   | `STORE_PASSWORD` | কীস্টোরের পাসওয়ার্ড |
   | `KEY_PASSWORD` | `upload` কী-এর পাসওয়ার্ড |
   | `GOOGLE_SERVICES_JSON_BASE64` | *(ঐচ্ছিক)* `app/google-services.json`-এর Base64 স্ট্রিং |

> **টিপস:** Secret না থাকলেও ওয়ার্কফ্লোটি প্রথমবার স্বয়ংক্রিয়ভাবে `debug` সাইন করা APK রিলিজ করবে (pre-release হিসেবে)। চূড়ান্ত `release` APK-তে Google Sign-In চালু রাখতে আপনার release keystore-এর **SHA-1** ফিঙ্গারপ্রিন্ট Firebase Console-এ যুক্ত করে নতুন `google-services.json` আপডেট করুন।

---

<div align="center">
  <sub>সতর্ক থাকুন • বৈধভাবে ফোন যাচাই করুন • প্রতারণা এড়িয়ে চলুন</sub>
</div>
