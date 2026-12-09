# Beleprompter

A modern, minimal, offline Android teleprompter camera app built with **Kotlin**, **Jetpack Compose**, and **CameraX**. Record smooth, confident videos while reading your scrolling script right next to the camera lens—with no account or internet connection required.

---

## Features

- **Script Manager (Home):** Save, edit, and delete scripts locally on your device with automatic word counts.
- **Distraction-Free Editor:** Write your title and full script, save offline, and jump straight into recording.
- **Full-Screen Camera Prompter:**
  - Live CameraX preview (front camera by default, with one-tap front/back camera flip).
  - Auto-scrolling **Poppins ExtraBold** script text (40–140 sp, 1.4x line height) over a customizable dimmed overlay.
  - Reading-guide line positioned at ~40% from the top for natural eye-line contact.
  - Supports both **Landscape** (primary studio layout) and **Portrait** orientations.
  - Keeps the screen awake during prompting and recording.
- **Video & Audio Recording:**
  - Large one-tap red record button (right side in landscape, bottom-center in portrait).
  - Saves recorded MP4 videos with audio directly to your phone gallery (`Movies/Beleprompter`).
- **Customizable Prompter Controls:**
  - Tap anywhere to show or hide controls (auto-hides during playback).
  - Play / Pause, Reset to top, Scroll speed slider, Text size slider, and Background dim slider.
  - Mirror text toggle (for teleprompter glass rigs) and 3-2-1 countdown toggle.
  - Script text color options (White, Yellow, Green) and Video Quality selector (720p, 1080p, 4K if supported).
- **3 Switchable Studio Themes:**
  - **Amber Gold** (`#FFC040`)
  - **Cyber Teal** (`#14B8A6`)
  - **Cobalt Pro** (`#38BDF8`)

---

## Privacy & Permissions

- **100% Offline:** All scripts and preferences are stored locally on your device. No login, tracking, or internet connection required.
- **Runtime Permissions:** Requests **Camera** and **Microphone** permissions only when recording/prompting.

---

## Download & Install (Android)

1. Open the **[Releases](../../releases)** section of this repository.
2. Download **`Beleprompter.apk`** on your Android phone (Android 7.0 / API 24 or higher).
3. Tap the downloaded APK and allow installation from your browser/files app if prompted.

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Camera & Video:** AndroidX CameraX (`camera2`, `lifecycle`, `video`, `view`)
- **Local Storage:** Room Database & Jetpack DataStore Preferences
- **Typography:** Poppins (Bold & ExtraBold)
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 36

---

## Build from Source

```bash
git clone https://github.com/itproborno/<your-repo-name>.git
cd <your-repo-name>
./gradlew assembleDebug
