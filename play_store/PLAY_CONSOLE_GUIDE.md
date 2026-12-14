# Google Play Console Submission Guide for G5 Companion

This comprehensive guide answers every question, declaration, and policy questionnaire required by Google Play Console to publish **G5 Companion** for free.

---

## Table of Contents

1. [App Setup & Basic Declarations](#1-app-setup--basic-declarations)
   - [Privacy Policy](#privacy-policy)
   - [App Access (Reviewer Credentials)](#app-access-reviewer-credentials)
   - [Ads Declaration](#ads-declaration)
   - [Content Rating (IARC)](#content-rating-iarc)
   - [Target Audience & Content](#target-audience--content)
   - [News, COVID-19, Government, Health & Finance](#policy-declarations)
2. [Data Safety Form (Field-by-Field Answers)](#2-data-safety-form)
3. [Generative AI Declaration](#3-generative-ai-declaration)
4. [Sensitive & Restricted Permissions Declarations](#4-sensitive--restricted-permissions-declarations)
   - [Foreground Service Types (`connectedDevice`, `microphone`)](#foreground-service-declaration)
   - [Notification Listener Service](#notification-listener-service)
   - [SMS & Call Log Permissions (`SEND_SMS`, `CALL_PHONE`)](#sms--call-permissions)
5. [Store Listing Graphic Assets](#5-store-listing-graphic-assets)
6. [Release Signing & App Bundle Build Instructions](#6-release-signing--bundle-generation)

---

## 1. App Setup & Basic Declarations

In the Google Play Console, navigate to **Policy > App content** (or the **Set up your app** dashboard task list).

### Privacy Policy
- **Question**: Privacy Policy URL
- **Answer**: Enter the public URL where you host `PRIVACY_POLICY.html` (e.g. `https://parkfour.com/g5/privacy` or your uploaded URL).
- *Google Play requires an active, accessible web link. G5 Companion accesses camera/storage, microphone, Bluetooth, and notifications, so an active Privacy Policy is mandatory.*

---

### App Access (Reviewer Credentials)
Google Play automated and human reviewers will test your app in a sandbox environment without physical DPVR G5 smart glasses. If not given instructions, they may reject the app because it displays "Disconnected / Scan for glasses".

- **Selection**: Choose **"All or some functionality is restricted"** > **Add instructions**.
- **Title**: `Hardware Companion Access Instructions`
- **Instructions Text**:
```text
G5 Companion is a standalone hardware companion app for DPVR G5 smart glasses.

Reviewers do not need an account or login credentials. The app does not require a registration or sign-in.

Testing without physical smart glasses:
1. Launch the app. The "Glasses" tab demonstrates the Bluetooth Low Energy (BLE) scanning, device status, and reconnection interface.
2. The "Gallery" tab accesses locally stored media synced from the glasses (files stored in DCIM/DPVR_G5). Reviewers can test local media viewing, zooming, and sharing.
3. The "AI & Settings" tab allows configuration of third-party AI providers (Google Gemini, Anthropic Claude, OpenAI, or custom OpenAI-compatible endpoints) and hands-free voice intent configurations. Reviewers can enter any standard API key or test mock settings.
4. Demo video demonstrating connection to physical glasses: https://example.com/g5-demo.mp4 (replace with your video link if available)
```

---

### Ads Declaration
- **Question**: Does your app contain ads?
- **Answer**: Select **"No, my app does not contain ads"**.

---

### Content Rating (IARC)
Start the questionnaire and select the appropriate answers:
- **Category**: Select **"Utility, Productivity, Communication, or Other"**.
- **Violence**: No.
- **Sexuality**: No.
- **Language / Profanity**: No.
- **Controlled Substances**: No.
- **Miscellaneous**:
  - *Does the app allow users to interact or exchange content with other users through voice, text, or sharing photos?* -> **No** (Direct AI interaction is handled under the GenAI policy).
  - *Does the app share the user's current and precise physical location with other users?* -> **No**.
  - *Does the app allow users to purchase digital goods?* -> **No**.
- **Expected Rating**: **Everyone / PEGI 3 / USK 0**.

---

### Target Audience & Content
- **Target Age Group**: Select **"18 and over"** (Recommended).
  > **Why 18+?** Selecting any age group under 13 triggers Google Play's "Designed for Families" policy, requiring specialized SDK certifications, COPPA compliance audits, and strict restrictions on AI features. Smart glasses are adult consumer hardware; selecting 18+ avoids family policy rejections.
- **Appeal to Children**: Select **"No"**.

---

### Policy Declarations

| Policy Question | Selection / Answer |
|---|---|
| **News Apps** | "No, this app is not a news app" |
| **COVID-19 Contact Tracing / Status** | "My app is not a publicly available COVID-19 contact tracing or status app" |
| **Government Apps** | "No, this app is not developed by or on behalf of a government entity" |
| **Financial Features** | "My app doesn't provide any financial features" |
| **Health Apps** | "My app doesn't access or collect any health data" |
| **Advertising ID** | "No, this app does not use the Advertising ID" |

---

## 2. Data Safety Form

This is the most critical questionnaire. Google compares your answers against the permissions declared in your `AndroidManifest.xml`.

### Initial Data Overview Questions
1. **Does your app collect or share any of the required user data types?**
   - **Answer**: **Yes** *(Because AI queries send audio/prompts/POV photos to Google Gemini / Anthropic / OpenAI over the internet).*
2. **Is all of the user data collected by your app encrypted in transit?**
   - **Answer**: **Yes** *(All external API calls use HTTPS/TLS).*
3. **Do you provide a way for users to request that their data be deleted?**
   - **Answer**: **Yes** *(All data is stored locally on the device; clearing app storage or deleting files in DCIM removes all data).*

---

### Data Types Breakdown

#### 1. Location > Approximate location
- **Collected?**: **Yes**
- **Shared?**: **Yes** *(Transmitted directly to user-selected AI provider when location context is attached).*
- **Is this data processed ephemerally?**: **Yes** *(Processed in memory for the single query, not stored by the developer).*
- **Is this data required or optional?**: **Optional** *(Users can deny the `ACCESS_COARSE_LOCATION` permission and still use all other features).*
- **Data collection purpose**: **App functionality** *(Context for AI queries such as weather or local information).*

#### 2. Photos and videos > Photos & Videos
- **Collected?**: **Yes**
- **Shared?**: **Yes** *(Photos captured by glasses can be optionally sent to user's configured AI provider for visual analysis).*
- **Is this data processed ephemerally?**: **Yes** *(When sent to AI APIs).*
- **Is this data required or optional?**: **Optional**
- **Data collection purpose**: **App functionality** *(Visual intelligence, photo viewing, Wi-Fi Direct sync).*

#### 3. Audio files > Voice or sound recordings
- **Collected?**: **Yes**
- **Shared?**: **Yes** *(Sent to Google Gemini API when using Gemini voice mode; for Claude/OpenAI, voice is transcribed locally).*
- **Is this data processed ephemerally?**: **Yes**
- **Is this data required or optional?**: **Optional**
- **Data collection purpose**: **App functionality** *(Voice queries via glasses microphone).*

#### 4. Personal Info, Financial, Health, Messages, Contacts, Device IDs
- **Contacts**: Select **Not collected / Not shared**.
  - *Note: Even though `READ_CONTACTS` is declared for hands-free voice dialing ("Call Alex"), contact lookups happen 100% on-device via Android system services. Contacts are never collected or transmitted off the phone.*
- **Messages (SMS)**: Select **Not collected / Not shared**.
  - *Processed 100% locally via Android `SmsManager`.*
- **App info and performance (Crash logs / Diagnostics)**: Select **No**.
- **Device or other IDs**: Select **No**.

---

## 3. Generative AI Declaration

Google Play requires disclosure for applications integrating Large Language Models.

1. **Does your app generate content using AI?**
   - **Answer**: **Yes**.
2. **Declaration of AI Capabilities**:
   - G5 Companion integrates Google Gemini, Anthropic Claude, OpenAI, and custom user-provided endpoints to respond to voice queries initiated via the glasses.
3. **Harmful Content Mitigation**:
   - The app delegates queries directly to commercial foundation model APIs (Google Gemini, Claude, OpenAI) which enforce upstream safety filtering and moderation.
   - The user provides their own API keys; G5 Companion provides standard UI disclaimers reminding users that AI output may occasionally be inaccurate.

---

## 4. Sensitive & Restricted Permissions Declarations

### Foreground Service Declaration
Since Android 14 (API 34+), declaring foreground service permissions requires explicit justification in the Play Console.

#### 1. `FOREGROUND_SERVICE_CONNECTED_DEVICE`
- **Which user-facing task does this service perform?**
  > G5 Companion maintains an active Bluetooth Low Energy (BLE) connection to DPVR G5 smart glasses to receive hardware button events (AI button press, photo capture trigger) while the screen is off or the phone is in a pocket, and manages high-speed Wi-Fi Direct peer-to-peer file synchronization of photos and videos.
- **What user-initiated action starts this service?**
  > The user pairs and connects their DPVR G5 smart glasses in the app, or toggles the connection switch. A persistent system notification is displayed showing the active connection and battery status.
- **Why can't this be done with WorkManager or JobScheduler?**
  > Hardware smart glasses require an active, low-latency Bluetooth link to respond immediately when the user taps physical buttons on the frames. WorkManager jobs are subject to OS execution delays and battery throttling that disrupt real-time wearable control.

#### 2. `FOREGROUND_SERVICE_MICROPHONE`
- **Which user-facing task does this service perform?**
  > Streams audio from the glasses' microphone during continuous two-way voice conversations (Gemini Live mode) and hands-free voice assistant interactions.
- **What user-initiated action starts this service?**
  > User taps the AI voice button on the glasses or enables the hands-free wake word mode. A clear persistent notification indicates active audio streaming.

#### Demonstration Videos (Optional link if requested by Google Reviewer)
Screen recordings captured directly from the connected hardware:
- **Connected Device & Notification**: [foreground_service_connected_device.mp4](file:///home/paul/src/g5/play_store/foreground_service_connected_device.mp4) (shows live BLE connection & persistent notification)
- **Audio / Microphone**: [foreground_service_microphone.mp4](file:///home/paul/src/g5/play_store/foreground_service_microphone.mp4) (shows audio recording toggle & AI voice mic routing)

---

### Notification Listener Service
- **Permission**: `android.permission.BIND_NOTIFICATION_LISTENER_SERVICE`
- **Justification Statement**:
  > G5 Companion uses the Notification Listener Service solely for its optional "Read notifications aloud" accessibility and convenience feature. When DPVR G5 smart glasses are connected and the phone is stored in the user's pocket (e.g. while commuting or walking), the app filters and speaks incoming message notifications through the glasses' open-ear speakers. Notification data is processed strictly in-memory on the device and is never stored, logged, or transmitted.

---

### SMS & Call Permissions (Resolved via Option 2: Android Intents)
> [!NOTE]
> **No Restricted Permissions Needed:**
> G5 Companion uses standard Android Intents (`Intent.ACTION_DIAL` and `Intent.ACTION_SENDTO`) instead of requesting restricted `CALL_PHONE` or `SEND_SMS` permissions. 
>
> - **Result**: You do **NOT** need to complete an SMS / Call Log Permissions Declaration form in Google Play Console.
> - **No Demo Video Required**: Google Play automated review does not flag or delay your submission for SMS/Call policy review.
> - **Permissions Required**: Only `READ_CONTACTS` is requested at runtime to match names (e.g. "Alex") to numbers before pre-populating the system dialer or messaging app. In the Data Safety form, contacts remain declared as strictly on-device (not collected or shared).

---

## 5. Store Listing Graphic Assets

All required graphic assets have been generated and pre-formatted to Google Play specifications in the `play_store/` directory:

| Asset | File Location | Dimensions | Format | Specifications Met |
|---|---|---|---|---|
| **App Icon** | `play_store/graphics/app_icon_512.png` | 512 x 512 px | 32-bit PNG | Full canvas, centered logo, < 1024 KB |
| **Feature Graphic** | `play_store/graphics/feature_graphic_1024x500.png` | 1024 x 500 px | 24-bit RGB PNG | No alpha channel, safe margins, < 15 MB |
| **Store Cards (Option A)** | `play_store/screenshots/store_cards/` (6 cards) | 1080 x 2160 px | 24-bit RGB PNG | Exact 2:1 aspect ratio, high-conversion marketing headers |
| **Clean Phone (Option B)** | `play_store/screenshots/clean_phone/` (6 screenshots) | 1080 x 2160 px | 24-bit RGB PNG | Exact 2:1 aspect ratio, clean Android demo status bar |

Both sets are generated from the raw phone captures in `play_store/screenshots/raw/` (1080 x 2410, taken with the
SystemUI demo status bar and Do Not Disturb on):

```bash
python3 play_store/screenshots/make_store_images.py
```

> [!TIP]
> **Which screenshots to upload?**
> We recommend uploading the 6 images from `play_store/screenshots/store_cards/` into **Phone Screenshots**. They feature clean headline banners explaining each core capability (Direct Connection, Wi-Fi Direct Sync, Media Viewer, Multi-LLM AI, Voice Action Intents, Hands-Free).

---

## 6. Release Signing & Bundle Generation

Google Play requires distributing Android apps as signed **Android App Bundles (`.aab`)**.

### Step 1: Create a Release Keystore (if you do not have one yet)
Run the following standard JDK command in your terminal (do not commit keystore files or passwords to git):

```bash
keytool -genkey -v -keystore release-key.jks \
  -alias g5-release -keyalg RSA -keysize 2048 -validity 10000
```

### Step 2: Configure Signing in `app/build.gradle.kts`
Update the `release` block in `app/build.gradle.kts`:

```kotlin
signingConfigs {
    create("release") {
        storeFile = file(System.getenv("KEYSTORE_PATH") ?: "release-key.jks")
        storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "your-store-password"
        keyAlias = System.getenv("KEY_ALIAS") ?: "g5-release"
        keyPassword = System.getenv("KEY_PASSWORD") ?: "your-key-password"
    }
}
buildTypes {
    release {
        isMinifyEnabled = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        signingConfig = signingConfigs.getByName("release")
    }
}
```

### Step 3: Build the Production Bundle
Run the Gradle bundle task:

```bash
./gradlew bundleRelease
```

The output file will be created at:
`app/build/outputs/bundle/release/app-release.aab`

Upload `app-release.aab` to your Google Play Console release track (Internal Testing, Closed Testing, or Production).
