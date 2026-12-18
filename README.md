# Offline Compass & Tilt Level

A lightweight, native Android application built with **Kotlin** and **Jetpack Compose** that provides a magnetic compass and a bullseye tilt level. Designed for outdoor use (like hiking in the mountains), it works completely offline without requiring an internet connection.

## Features

- **100% Offline:** Uses your device's internal hardware sensors (`TYPE_ROTATION_VECTOR` / accelerometer, magnetometer, and gyroscope) via Android's `SensorManager`. No cellular data or Wi-Fi is needed.
- **Native Performance:** Built with Jetpack Compose and native `Canvas` drawing for smooth, responsive needle and bubble movement.
- **Optional True North:** If location permission (`ACCESS_COARSE_LOCATION`) is granted, the app uses the device's passive GPS receiver and Android's offline `GeomagneticField` model to calculate Magnetic Declination for True North. If denied or unavailable, it seamlessly falls back to Magnetic North.

## Screens

1. **Compass**
   - Displays a rotating compass dial showing azimuth/heading in degrees ( $0^\circ$ – $360^\circ$ ) and cardinal directions (N, E, S, W).
2. **Tilt Level (Bullseye)**
   - A 2D circular spirit level crosshair that tracks device **pitch** (front/back tilt) and **roll** (left/right tilt) using a floating bubble.

## How to Compile and Install

### Prerequisites
- **Android Studio** (latest version with Kotlin & Jetpack Compose support)
- An Android device running Android 8.0+ (or an emulator, though physical hardware is required for real compass/tilt readings)

### Option 1: Using Android Studio (Easiest)
1. Clone or download this repository.
2. Open **Android Studio** and select **Open**, then choose the project folder.
3. Wait for Gradle to finish syncing dependencies.
4. Connect your Android phone via USB (with **Developer Options** and **USB Debugging** enabled).
5. Click the **Run** button (green play icon) to compile and install the app directly onto your phone.

### Option 2: Using the Command Line (Gradle)
From the project root directory:

1. **Build the debug APK:**
   ```bash
   ./gradlew assembleDebug
   ```
   *(On Windows, use `gradlew.bat assembleDebug`)*

2. **Install onto a connected device via ADB:**
   ```bash
   ./gradlew installDebug
   ```
   *(Alternatively, find the APK at `app/build/outputs/apk/debug/app-debug.apk`, copy it to your phone, and tap it to install.)*

## Calibration Tip
If the compass heading appears stuck or drifts, remove any magnetic phone cases, step away from metal objects, and slowly move your phone in a **figure-8** motion a few times to recalibrate the magnetometer.

## License
This project is licensed under the **GNU General Public License v2.0 (GPL-2.0)** — see the [LICENSE.md](LICENSE.md) file for details.