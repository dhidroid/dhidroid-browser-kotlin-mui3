# DhidroidBrowser

A modern, fast, and secure Android web browser built with **GeckoView** and **Jetpack Compose**, following **Material Design 3** principles.

![App Icon](app/src/main/res/drawable/ic_brand_logo.xml) <!-- Note: This is a placeholder for a screenshot in a real scenario -->

## 🚀 Features

- **GeckoView Engine**: Powered by the same engine as Firefox for superior performance and web standards compliance.
- **Material 3 Design**: A modern, clean UI with dynamic color support and system-native typography.
- **Redesigned Home Screen**: 
    - **Firefox-inspired** layout with a colorful brand header.
    - **Bottom Search Bar** for easier one-handed navigation.
    - **"Jump Back In"** card to quickly resume your last session.
    - Customizable **Shortcuts** and **Recent Visits** sections.
    - Integrated **Articles feed** powered by pocket-style recommendations.
- **Advanced Tab Management**:
    - Multi-tab support with a grid-based switcher.
    - **Swipe-to-Close** gesture for quick tab management.
- **Smart History**: Persistent browser history using Room Database, with automatic recording of visited pages.
- **Seamless Experience**:
    - **Professional Splash Screen**: Using the latest Android Splash Screen API.
    - **Onboarding Flow**: A beautiful pager-based introduction for new users.
    - **Persistent State**: Onboarding and tab states are saved across launches.

## 🛠️ Technical Stack

- **UI**: Jetpack Compose (Material 3)
- **Browser Engine**: Mozilla GeckoView
- **Architecture**: MVVM with Kotlin Coroutines and Flow
- **Local Database**: Room for History and Tabs
- **Dependency Injection**: Manual (ViewModel + Repository pattern)
- **Data Persistence**: Jetpack DataStore (Settings and Onboarding state)
- **Image Loading**: Coil
- **Navigation**: Jetpack Navigation Compose

## 📦 Getting Started

### Prerequisites
- Android Studio Ladybug or newer
- JDK 17+
- Android Device/Emulator running API 26+

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/your-repo/DhidroidBrowser.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and build the project.
4. Run the `app` module on your device.

## 📸 Screenshots

*Coming Soon*

## 📄 License

Copyright (c) 2026 Dhidroid. Licensed under the [MIT License](LICENSE).
