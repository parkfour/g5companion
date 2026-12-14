# Privacy Policy for G5 Companion

*Last updated: November 18, 2026*

**G5 Companion** is an independent, open companion application designed for DPVR G5 smart glasses. This privacy policy explains how G5 Companion handles your data.

---

## Summary (Privacy First)

- **Zero Accounts**: No registration, no login, and no user profiles.
- **Zero Developer Telemetry**: We do not collect analytics, telemetry, diagnostics, crash reports, advertising identifiers, or tracking cookies.
- **Direct Local Communication**: The app communicates directly with your DPVR G5 smart glasses over local Bluetooth Low Energy (BLE) and Wi-Fi Direct. No media or telemetry passes through any intermediate cloud servers managed by us.
- **Direct-to-Provider AI**: When you use AI features, requests (including text prompts, audio recordings, or POV photos) are sent directly from your device to the AI provider of your choice (Google Gemini, Anthropic Claude, OpenAI, or your custom endpoint) using your own API credentials.
- **On-Device Data Storage**: All synced photos, videos, audio recordings, and voice history remain strictly on your device storage unless you choose to share them.

---

## 1. Information Handled by the App

### A. Media Files (Photos, Videos, and Audio)
- **Source**: Captured directly from the DPVR G5 glasses' on-board camera and microphone.
- **Transfer**: Synced locally over direct peer-to-peer Wi-Fi Direct into standard Android storage folders (`DCIM/DPVR_G5` and `Recordings/DPVR_G5`).
- **Destination**: Files are saved directly to your local device. They are never uploaded to any server or cloud service operated by G5 Companion.

### B. Voice Queries & Audio Recordings
- **Source**: When you press the glasses' AI button or trigger a voice action, audio is captured via the glasses' microphone.
- **Processing**:
  - If using Google Gemini: Ephemeral audio may be streamed directly to Google's Gemini API over an encrypted TLS connection.
  - If using other AI providers (Claude, OpenAI, Custom): Speech is transcribed locally on your device using Android's on-device speech recognizer. Only the transcribed text (and optional POV photo) is sent to the provider.
- **Retention**: Voice audio is processed in memory during the query and is not retained or logged by G5 Companion.

### C. Approximate Location Data (Optional)
- **Source**: Android Approximate Location permission (`ACCESS_COARSE_LOCATION`).
- **Purpose**: If granted, your approximate city/region and local time are appended to your AI questions (e.g., asking "What is the weather outside?").
- **Sharing**: Sent only to your selected AI provider as part of the prompt context.
- **Control**: Location access is optional. If denied, AI queries continue to work without local context.

### D. Device Contacts & Calling/Messaging Data (Optional)
- **Source**: `READ_CONTACTS`, `CALL_PHONE`, and `SEND_SMS`.
- **Purpose**: Used strictly for hands-free voice commands initiated by the user through the glasses (e.g., "Call Alex" or "Text Alex saying I am on my way").
- **Processing**: Contact lookups and call/SMS dispatching occur 100% locally on your device via standard Android system services. Contacts and message contents are never collected, logged, or transmitted over the internet.

### E. Notification Data (Optional)
- **Source**: Android Notification Listener Service (`BIND_NOTIFICATION_LISTENER_SERVICE`).
- **Purpose**: Used strictly to read allowed incoming notifications (e.g., messages and caller announcements) aloud through the glasses' speakers while connected.
- **Processing**: Filtered locally on-device. Silent notifications and Do Not Disturb alerts are ignored. Notification content is spoken via local text-to-speech and is never saved, uploaded, or transmitted off-device.

---

## 2. Third-Party AI Services

G5 Companion allows you to connect third-party generative AI services of your choice:
- **Google Gemini API** (Google LLC)
- **Anthropic Claude API** (Anthropic, PBC)
- **OpenAI API** (OpenAI, L.L.C.)
- **Custom / Self-Hosted Endpoints** (e.g., Ollama, LocalAI, OpenRouter, Groq)

When you make an AI query, your prompt, selected model options, and any attached POV photo are transmitted directly over HTTPS/TLS from your device to the respective provider's API endpoint using your API key. Data handling by these providers is governed by their respective privacy policies and API terms of service. G5 Companion operates purely as a direct client and has no access to your API communications.

---

## 3. Data Storage and Deletion

All user data (downloaded photos, videos, recordings, API settings, and recent question history) is stored locally on your device.

- **To delete synced media**: Delete the files from your gallery app or the file manager in `DCIM/DPVR_G5` and `Recordings/DPVR_G5`.
- **To clear app settings and history**: Open Android **Settings > Apps > G5 Companion > Storage & cache > Clear storage**.
- **To delete all data completely**: Uninstalling the app removes all internal application data, preferences, and API keys.

---

## 4. Children's Privacy

G5 Companion is not directed to individuals under the age of 13 (or 16 in the European Union). We do not knowingly collect personal information from children.

---

## 5. Security

All external communications (such as requests to AI API providers or firmware update checks) are conducted exclusively over secure, encrypted transport protocols (HTTPS/TLS). Local communication between the phone and smart glasses occurs over direct Bluetooth LE and Wi-Fi Direct channels.

---

## 6. Changes to this Policy

If this privacy policy is updated, the revised policy will be posted with an updated effective date.

---

## 7. Contact Us

If you have questions or feedback regarding this privacy policy, please contact:

- **Email**: apps@parkfour.com
- **Project Website**: https://parkfour.com

---

&copy; 2026 Park Four, LLC. All rights reserved.
