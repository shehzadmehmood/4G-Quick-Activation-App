# 📶 4G Quick Activation App (Android)

A lightweight Android app designed to quickly complete 4G SIM activation tasks with minimal user interaction.  
The app automatically detects inserted SIMs, runs required USSD strings, downloads a test file, and confirms 4G readiness.

---

## 🚀 Key Features

### 1️⃣ SIM Detection & Logging
- Automatically detects the SIM number when inserted into the phone
- Saves SIM numbers with date & time
- Displays SIM history grouped **day-wise**

### 2️⃣ Auto USSD Dialing
Automatically dials the following USSD codes:
- *1000*2*1#
- *180#
- *124#

(Executed sequentially)

### 3️⃣ Test File Download
- Downloads an **18 MB test file**
- File URL is configurable (Google Drive link will be provided later)
- Download runs in background using Android Download Manager

### 4️⃣ Completion Confirmation
After USSD execution and file download:
- Shows popup message:
  **"✅ 4G is done. Now exit your SIM."**

### 5️⃣ WhatsApp Sharing
- User can share **today’s 4G completion screenshot**
- One-tap share directly to WhatsApp

---

## ⚙️ App Workflow

1. User inserts SIM
2. App detects SIM number automatically
3. User taps **Start 4G Activation**
4. App dials USSD strings one by one
5. App downloads 18MB test file
6. Completion popup shown
7. User can share confirmation via WhatsApp

---

## 🧩 Technical Stack

- **Language:** Kotlin
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** Latest
- **Architecture:** MVVM
- **UI:** XML (Lightweight, fast load)
- **Storage:** Room / SharedPreferences

---

## 🔐 Required Permissions

```xml
<uses-permission android:name="android.permission.READ_PHONE_STATE"/>
<uses-permission android:name="android.permission.CALL_PHONE"/>
<uses-permission android:name="android.permission.READ_CALL_LOG"/>
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"/>
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"/>
<uses-permission android:name="android.permission.INTERNET"/>
