# Dextop - Android Desktop Mode Application

**A production-grade Android application that provides a desktop-like experience on external displays connected via USB-C to HDMI (DisplayPort Alt Mode).**

![Min SDK](https://img.shields.io/badge/Min%20SDK-26-blue)
![Target SDK](https://img.shields.io/badge/Target%20SDK-34-green)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.21-purple)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-2023.10.01-orange)

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Requirements](#requirements)
- [Installation](#installation)
- [How It Works](#how-it-works)
- [Limitations](#limitations)
- [Technical Details](#technical-details)
- [Development](#development)
- [Future Roadmap](#future-roadmap)
- [Contributing](#contributing)
- [License](#license)

## 🌟 Overview

Dextop transforms your Android device into a desktop computing experience when connected to an external display. Similar in concept to Samsung DeX or Motorola Ready For, but implemented as a standard Android app using only public APIs.

### What Makes Dextop Different?

- **100% Public APIs**: No root, no custom ROMs, no hidden APIs
- **Play Store Compatible**: Fully compliant with Google Play policies
- **Modern Architecture**: Built with Jetpack Compose, Hilt, and Kotlin Coroutines
- **Production-Ready**: Clean architecture, comprehensive error handling, state management

## ✨ Features

### External Display Management
- ✅ Automatic detection of external displays via USB-C to HDMI
- ✅ Hot-plug support (connect/disconnect handling)
- ✅ Multiple resolution support (1080p, 1440p, 4K)
- ✅ Adaptive DPI scaling

### Desktop Shell
- ✅ Desktop wallpaper with gradient background
- ✅ Bottom taskbar with:
  - App launcher button
  - Running app indicators
  - System tray (time, battery, network)
- ✅ Full mouse and keyboard support

### Window Management
- ✅ Draggable windows (click and drag title bar)
- ✅ Resizable windows (corner and edge handles)
- ✅ Window controls:
  - Minimize (hides window)
  - Maximize (fills screen)
  - Close (removes window)
- ✅ Focus management (click to focus)
- ✅ Z-order stacking (focused window on top)
- ✅ Cascade layout for new windows

### App Launching
- ✅ App launcher with grid layout
- ✅ Search functionality
- ✅ Icon display for installed apps
- ✅ Filters apps compatible with multi-window mode
- ✅ Launches apps on external display

### State Management
- ✅ Persistent window positions
- ✅ Restores desktop state on reconnect
- ✅ Proper lifecycle handling
- ✅ Configuration change support

## 🏗️ Architecture

Dextop follows **Clean Architecture** principles with **MVVM** pattern:

```
┌─────────────────────────────────────────┐
│         Presentation Layer (UI)         │
│  Jetpack Compose + ViewModels           │
│  - MainActivity                          │
│  - DesktopPresentation                  │
│  - Desktop Shell Components             │
└─────────────────────────────────────────┘
                  ↓ ↑
┌─────────────────────────────────────────┐
│         Domain Layer (Business)         │
│  - Use Cases                             │
│  - Models (DesktopWindow, DisplayInfo)  │
│  - Repository Interfaces                │
└─────────────────────────────────────────┘
                  ↓ ↑
┌─────────────────────────────────────────┐
│         Data Layer (Implementation)     │
│  - DisplayManager wrapper               │
│  - PackageManager wrapper               │
│  - DataStore persistence                │
└─────────────────────────────────────────┘
```

### Key Components

#### Domain Layer
- **Models**: `DisplayInfo`, `DesktopWindow`, `AppInfo`, `WindowState`
- **Use Cases**: `ObserveExternalDisplayUseCase`, `LaunchAppUseCase`, `ManageWindowUseCase`
- **Repositories**: Interfaces for display, app, and state management

#### Data Layer
- **ExternalDisplayManager**: Wraps Android DisplayManager, provides reactive display state
- **AppRepositoryImpl**: Queries installed apps, filters for multi-window support
- **DesktopStateRepositoryImpl**: Persists desktop state using DataStore

#### UI Layer
- **DesktopPresentation**: Extends Android Presentation API, renders on external display
- **DesktopViewModel**: Manages window state, app launching, desktop operations
- **DesktopShell**: Layered composable (Wallpaper → Windows → Taskbar → Launcher)
- **WindowContainer**: Renders all windows in z-order
- **DesktopWindowFrame**: Individual window with title bar, borders, resize handles

## 📱 Requirements

### Device Requirements
- Android 8.0 (API 26) or higher
- USB-C port with DisplayPort Alt Mode support
- Multi-window mode support (most devices API 24+)

### Hardware Requirements
- USB-C to HDMI cable or adapter
- External display (monitor, TV, projector)
- Optionally: Bluetooth/USB keyboard and mouse

### Software Requirements
- Android Studio Hedgehog or later (for development)
- Kotlin 1.9.21+
- Gradle 8.2+

## 🚀 Installation

### From Source

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/dextop.git
   cd dextop
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory

3. **Build the project**
   ```bash
   ./gradlew assembleDebug
   ```

4. **Install on device**
   ```bash
   ./gradlew installDebug
   ```

   Or use Android Studio's "Run" button.

### From Release (Future)
Download the APK from the [Releases](https://github.com/yourusername/dextop/releases) page.

## 🔧 How It Works

### Display Connection Flow

1. **Detection**
   - App monitors `DisplayManager` for `DISPLAY_ADDED` events
   - Filters for external displays (display ID > 0)
   - Emits display info via Kotlin Flow

2. **Presentation Launch**
   - Creates `DesktopPresentation` instance for external display
   - Presentation extends Android's `Presentation` class
   - Sets up Compose content with lifecycle management

3. **Desktop Rendering**
   - `DesktopShell` composable renders layered UI:
     1. **Background**: Gradient wallpaper
     2. **Windows**: WindowContainer with all open windows
     3. **Taskbar**: Always-on-top bar with launcher and system tray
     4. **Launcher**: Modal dialog for app selection

4. **Window Management**
   - Each window is a `DesktopWindow` data class
   - Windows are Compose components with drag/resize gestures
   - State managed in `DesktopViewModel` via `StateFlow`
   - Z-order handled by sorting windows before rendering

5. **App Launching**
   - User selects app from launcher
   - Creates `Intent` with `FLAG_ACTIVITY_NEW_TASK` and `FLAG_ACTIVITY_MULTIPLE_TASK`
   - Uses `ActivityOptions.setLaunchDisplayId()` to target external display
   - Creates `DesktopWindow` wrapper for visual representation

### State Persistence

- Window positions and sizes saved to DataStore
- Automatic save on window changes
- Restore on display reconnect
- JSON serialization for complex data

## ⚠️ Limitations

### vs OEM Desktop Modes (Samsung DeX, Motorola Ready For)

Dextop is a user-space application and **cannot**:

1. **System-Level Integration**
   - Cannot override system navigation bar
   - Cannot modify status bar behavior
   - Cannot access system window manager

2. **App Compatibility**
   - Can only launch apps that support `resizeableActivity=true`
   - Cannot force non-compatible apps to resize
   - Cannot guarantee all apps work correctly

3. **Window Embedding**
   - Activities run in their own windows (not embedded in our frames)
   - Visual representation is a "frame" around activity windows
   - Limited control over activity lifecycle

4. **Hardware Integration**
   - Cannot intercept all keyboard shortcuts (some handled by system)
   - Limited trackpad gesture support
   - No stylus integration

5. **Performance**
   - Extra overhead from dual rendering (phone + desktop)
   - Compose recomposition costs for window management
   - Memory usage from maintaining window state

### Known Issues

- **App Activities**: Currently shows placeholder, not embedded activities (requires advanced AndroidView integration)
- **Keyboard Shortcuts**: Limited to app-level, system shortcuts not intercepted
- **Multi-Monitor**: Only supports one external display at a time
- **Rotation**: Desktop mode assumes landscape external display

## 🛠️ Technical Details

### Technology Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 100% |
| UI Framework | Jetpack Compose |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Async | Coroutines + Flow |
| Persistence | DataStore (Preferences) |
| Display API | Presentation API |
| Build System | Gradle (Kotlin DSL) |

### Dependencies

```kotlin
// Core
androidx.core:core-ktx:1.12.0
androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0

// Compose
androidx.compose.ui:ui
androidx.compose.material3:material3
androidx.activity:activity-compose:1.8.2

// Hilt
com.google.dagger:hilt-android:2.50

// Coroutines
org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3

// DataStore
androidx.datastore:datastore-preferences:1.0.0
```

### Package Structure

```
com.dextop/
├── di/                          # Hilt modules
│   ├── AppModule.kt
│   └── RepositoryModule.kt
├── domain/                      # Business logic
│   ├── model/
│   ├── repository/
│   └── usecase/
├── data/                        # Data sources
│   ├── local/
│   ├── manager/
│   └── repository/
└── ui/                          # Presentation
    ├── desktop/
    │   ├── shell/
    │   ├── window/
    │   └── launcher/
    ├── phone/
    └── theme/
```

## 👨‍💻 Development

### Building

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test

# Code analysis
./gradlew lint
```

### Running

1. **Connect Android device** via USB (with USB debugging enabled)
2. **Run app** from Android Studio or:
   ```bash
   ./gradlew installDebug
   adb shell am start -n com.dextop/.ui.MainActivity
   ```

3. **Connect external display** via USB-C to HDMI
4. **Desktop mode** should launch automatically

### Testing External Display

If you don't have a physical external display:

1. **Wireless Display** (Miracast)
   - Some devices support wireless display casting
   - Acts as external display

2. **Desktop Mirror Apps**
   - Apps like "SecondScreen" can simulate external displays
   - Requires developer options

3. **Emulator** (Limited)
   - AVD doesn't fully support external display simulation
   - Better to test on physical hardware

### Debugging

```bash
# View logs
adb logcat -s Dextop

# Monitor display state
adb shell dumpsys display

# Check running activities
adb shell dumpsys activity activities
```

## 🗺️ Future Roadmap

### Short Term
- [ ] Implement actual activity embedding in windows (AndroidView integration)
- [ ] Add WebView window type for browser-like windows
- [ ] Implement Alt+Tab window switcher
- [ ] Add window snap zones (drag to edge to snap)
- [ ] Notification support in system tray

### Medium Term
- [ ] File manager window
- [ ] Settings panel for customization
- [ ] Multiple wallpaper support
- [ ] Keyboard shortcut customization
- [ ] Window animations and transitions

### Long Term
- [ ] Plugin system for third-party window types
- [ ] Desktop widgets support
- [ ] Multi-monitor support
- [ ] Terminal emulator window
- [ ] Virtual desktops / workspaces

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork the repository**
2. **Create a feature branch** (`git checkout -b feature/amazing-feature`)
3. **Follow code style**: Kotlin official conventions, ktlint
4. **Write tests** for new features
5. **Commit changes** (`git commit -m 'Add amazing feature'`)
6. **Push to branch** (`git push origin feature/amazing-feature`)
7. **Open a Pull Request**

### Code Style

- Use Kotlin official style guide
- Run `./gradlew ktlintFormat` before committing
- All public APIs must have KDoc comments
- Follow SOLID principles

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Inspired by Samsung DeX and Motorola Ready For
- Android team for Presentation API
- Jetpack Compose team for modern UI toolkit
- Community contributors

## 📞 Contact

- **Issues**: [GitHub Issues](https://github.com/yourusername/dextop/issues)
- **Discussions**: [GitHub Discussions](https://github.com/yourusername/dextop/discussions)
- **Email**: your.email@example.com

---

**Built with ❤️ using Kotlin and Jetpack Compose**
