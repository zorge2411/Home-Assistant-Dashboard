# Home Assistant Dashboard

A dedicated Android application designed to display a custom Home Assistant dashboard. This app provides a streamlined, full-screen experience optimized for wall-mounted tablets or dedicated control panels.

## Features

- **Full-Screen WebView**: Maximizes screen real estate for your dashboard.
- **Adaptive App Icon**: Custom-designed "Burner/Flame" icon with adaptive support for all Android versions and launchers.
- **Clean Interface**: Minimal distractions, keeping the focus on your smart home controls.

## Getting Started

### Prerequisites

- Android Studio Flamingo or newer
- JDK 17
- An existing Home Assistant instance

### Building the App

1. Clone the repository:

   ```bash
   git clone https://github.com/zorge2411/Home-Assistant-Dashboard.git
   ```

2. Open the project in **Android Studio**.
3. Sync Gradle project.
4. Build and run on your device or emulator.

## Customization

### App Icon

The app features a custom adaptive icon. You can find the assets in `app/src/main/res/mipmap-anydpi-v26/` and `app/src/main/res/drawable/`.

To change the icon colors, modify `app/src/main/res/values/colors.xml`:

```xml
<color name="ic_launcher_background">#263238</color> 
```

## Technologies

- **Kotlin**: 100% Kotlin codebase.
- **Android Views**: Standard Android UI components.
- **WebView**: For rendering the Home Assistant frontend.
