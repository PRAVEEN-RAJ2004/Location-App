# 📍 Location Info - Android App

A 2D Android application that fetches the device's current GPS location and displays detailed information including coordinates, address, city, state, country, and ZIP code.

## Features
- **Real-time GPS** via FusedLocationProviderClient (high accuracy)
- **Reverse Geocoding** — converts coordinates to human-readable address
- **Share Location** — sends a formatted message with coordinates + Google Maps link
- **Permission Handling** — runtime location permission request

## Project Structure
```
app/src/main/
├── java/com/example/locationapp/
│   └── MainActivity.java       ← All logic here
├── res/layout/
│   └── activity_main.xml       ← UI layout (ScrollView + Cards)
├── res/values/
│   ├── strings.xml
│   └── themes.xml
└── AndroidManifest.xml         ← Location permissions declared
```

## Setup
1. Open in **Android Studio Hedgehog** or newer
2. Update `local.properties` with your SDK path: `sdk.dir=C:/Users/YourName/AppData/Local/Android/Sdk`
3. Sync Gradle → Run on device or emulator (API 24+)

## Permissions Used
| Permission | Purpose |
|---|---|
| `ACCESS_FINE_LOCATION` | High-accuracy GPS |
| `ACCESS_COARSE_LOCATION` | Fallback network location |
| `INTERNET` | Reverse geocoding |

## Dependencies
- `androidx.appcompat` 1.7.0
- `com.google.android.material` 1.12.0
- `play-services-location` 21.3.0
- `androidx.cardview` 1.0.0
