# Dextop - Architecture Documentation

## High-Level Architecture

Dextop is a production-grade Android application that provides a desktop-like experience on external displays connected via USB-C to HDMI (DisplayPort Alt Mode).

### Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                      Presentation Layer                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   Phone UI   │  │ External UI  │  │  Compose Desktop │  │
│  │  (Monitor)   │  │ (Presentation)│  │   Shell/Windows │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                            ↓ ↑
┌─────────────────────────────────────────────────────────────┐
│                       ViewModel Layer                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   Display    │  │   Desktop    │  │     Window       │  │
│  │  ViewModel   │  │  ViewModel   │  │    ViewModel     │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                            ↓ ↑
┌─────────────────────────────────────────────────────────────┐
│                       Domain Layer                           │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   Use Cases  │  │    Models    │  │   Repositories   │  │
│  │              │  │              │  │   (Interfaces)   │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                            ↓ ↑
┌─────────────────────────────────────────────────────────────┐
│                        Data Layer                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │   Display    │  │     App      │  │     Desktop      │  │
│  │  Repository  │  │  Repository  │  │  State Manager   │  │
│  └──────────────┘  └──────────────┘  └──────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                            ↓ ↑
┌─────────────────────────────────────────────────────────────┐
│                    Android Framework                         │
│  DisplayManager │ PackageManager │ Presentation API │ etc.  │
└─────────────────────────────────────────────────────────────┘
```

## Module Structure

```
dextop/
├── app/
│   └── src/
│       └── main/
│           ├── kotlin/
│           │   └── com/dextop/
│           │       ├── di/                    # Dependency Injection
│           │       │   ├── AppModule.kt
│           │       │   ├── RepositoryModule.kt
│           │       │   └── UseCaseModule.kt
│           │       │
│           │       ├── domain/                # Domain Layer (Pure Kotlin)
│           │       │   ├── model/
│           │       │   │   ├── DisplayInfo.kt
│           │       │   │   ├── AppInfo.kt
│           │       │   │   ├── DesktopWindow.kt
│           │       │   │   └── WindowState.kt
│           │       │   ├── repository/
│           │       │   │   ├── DisplayRepository.kt
│           │       │   │   ├── AppRepository.kt
│           │       │   │   └── DesktopStateRepository.kt
│           │       │   └── usecase/
│           │       │       ├── ObserveExternalDisplayUseCase.kt
│           │       │       ├── GetInstalledAppsUseCase.kt
│           │       │       ├── LaunchAppUseCase.kt
│           │       │       └── ManageWindowUseCase.kt
│           │       │
│           │       ├── data/                  # Data Layer
│           │       │   ├── repository/
│           │       │   │   ├── DisplayRepositoryImpl.kt
│           │       │   │   ├── AppRepositoryImpl.kt
│           │       │   │   └── DesktopStateRepositoryImpl.kt
│           │       │   ├── local/
│           │       │   │   └── DesktopPreferences.kt
│           │       │   └── manager/
│           │       │       ├── ExternalDisplayManager.kt
│           │       │       └── AppLaunchManager.kt
│           │       │
│           │       └── ui/                    # UI Layer (Compose)
│           │           ├── MainActivity.kt
│           │           ├── phone/
│           │           │   ├── PhoneScreen.kt
│           │           │   └── PhoneViewModel.kt
│           │           ├── desktop/
│           │           │   ├── DesktopPresentation.kt
│           │           │   ├── DesktopViewModel.kt
│           │           │   ├── shell/
│           │           │   │   ├── DesktopShell.kt
│           │           │   │   ├── Taskbar.kt
│           │           │   │   ├── Wallpaper.kt
│           │           │   │   └── SystemTray.kt
│           │           │   ├── window/
│           │           │   │   ├── WindowContainer.kt
│           │           │   │   ├── DesktopWindowFrame.kt
│           │           │   │   ├── WindowDragHandler.kt
│           │           │   │   └── WindowResizeHandler.kt
│           │           │   ├── launcher/
│           │           │   │   ├── AppLauncher.kt
│           │           │   │   └── AppGrid.kt
│           │           │   └── input/
│           │           │       ├── KeyboardHandler.kt
│           │           │       └── MouseHandler.kt
│           │           ├── theme/
│           │           │   ├── Theme.kt
│           │           │   ├── Color.kt
│           │           │   └── Type.kt
│           │           └── common/
│           │               └── composables/
│           ├── res/
│           └── AndroidManifest.xml
│
├── build.gradle.kts
└── settings.gradle.kts
```

## Core Components

### 1. Display Detection & Management

**ExternalDisplayManager**
- Wraps Android DisplayManager
- Listens for display add/remove events
- Provides display information (resolution, DPI, refresh rate)
- Emits display state changes via Flow

**DisplayRepository**
- Interface defining display operations
- Implemented by DisplayRepositoryImpl
- Provides suspend functions for display queries
- Manages display lifecycle

### 2. Desktop Presentation

**DesktopPresentation**
- Extends Android Presentation class
- Creates secondary window on external display
- Hosts Compose content
- Manages presentation lifecycle
- Handles configuration changes

**DesktopViewModel**
- Manages desktop state (windows, taskbar, etc.)
- Coordinates between UI and domain layer
- Handles window operations (add, remove, update)
- Persists and restores desktop state

### 3. Window Management

**DesktopWindow (Model)**
```kotlin
data class DesktopWindow(
    val id: String,
    val title: String,
    val position: Offset,
    val size: Size,
    val state: WindowState,
    val content: WindowContent
)
```

**WindowContainer**
- Compose composable managing all windows
- Z-order management
- Window focus handling
- Renders each window with DesktopWindowFrame

**DesktopWindowFrame**
- Window chrome (title bar, borders, buttons)
- Drag handling for title bar
- Resize handles on corners/edges
- Minimize/Maximize/Close buttons

**WindowDragHandler & WindowResizeHandler**
- Compose gesture detection
- Position/size calculations
- Boundary constraints
- Snap-to-edge behavior

### 4. Desktop Shell

**DesktopShell**
- Root composable for external display
- Layered architecture:
  1. Wallpaper (background)
  2. WindowContainer (middle)
  3. Taskbar (overlay)

**Taskbar**
- App launcher button
- Active window indicators
- System tray (clock, battery, network)
- Always on top
- Mouse-optimized interactions

**AppLauncher**
- Grid/list view of installed apps
- Search/filter functionality
- Multi-window capability detection
- Launch intent creation

### 5. Input Handling

**KeyboardHandler**
- Global keyboard event interception
- Shortcuts: Alt+Tab, Ctrl+W, etc.
- Window focus switching
- System command handling

**MouseHandler**
- Hover states
- Right-click context menus
- Drag and drop
- Cursor feedback

### 6. App Launching

**AppRepository**
- Queries PackageManager for installed apps
- Filters apps supporting multi-window
- Provides app icons and metadata
- Caches app information

**LaunchAppUseCase**
- Creates launch intents
- Configures for external display
- Handles ActivityOptions for multi-window
- Error handling for unsupported apps

### 7. State Persistence

**DesktopStateRepository**
- Saves/restores window positions
- Persists open apps
- Desktop configuration
- Uses DataStore or SharedPreferences

## Data Flow

### Display Connection Flow
```
1. USB-C cable connected → DisplayManager.ACTION_DISPLAY_ADDED
2. ExternalDisplayManager detects event
3. DisplayRepository emits new display info
4. ObserveExternalDisplayUseCase forwards to ViewModel
5. ViewModel creates DesktopPresentation
6. Presentation shows DesktopShell on external display
```

### App Launch Flow
```
1. User clicks app in AppLauncher
2. AppLauncher calls ViewModel.launchApp()
3. ViewModel calls LaunchAppUseCase
4. UseCase creates Intent with FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_MULTIPLE_TASK
5. UseCase configures ActivityOptions for external display
6. Activity launches on external display
7. ViewModel creates DesktopWindow wrapper
8. Window appears in WindowContainer
```

### Window Drag Flow
```
1. User drags window title bar
2. WindowDragHandler detects PointerInputChange
3. Calculates delta from drag
4. Updates window position in ViewModel state
5. StateFlow emits new window list
6. WindowContainer recomposes
7. Window renders at new position
```

## Technology Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **DI**: Hilt
- **Async**: Coroutines + Flow
- **Display API**: Presentation API
- **State**: StateFlow / MutableStateFlow
- **Persistence**: DataStore (Preferences)
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)

## Key Design Decisions

### Why Presentation API?
- Official Android API for secondary displays
- Proper lifecycle management
- Configuration change handling
- Works without root or system privileges

### Why Compose?
- Modern, declarative UI
- Efficient recomposition
- Easy state management
- Desktop-style layout flexibility
- Mouse/keyboard event handling

### Window Management Approach
- User-space windows (not system windows)
- Each "window" is a composable component
- Activities launched with multi-window flags
- Embedded in our window frames using AndroidView

### Limitations vs Samsung DeX
- Cannot launch arbitrary apps in true multi-window (only those supporting it)
- Cannot override system navigation
- Cannot force apps to resize if they don't support it
- No system-level integration
- Apps must explicitly support external displays or multi-window

## Security & Privacy

- **No special permissions**: Only QUERY_ALL_PACKAGES for app list
- **No background services**: Display manager runs only when app is active
- **No data collection**: All state is local
- **Play Store compliant**: Uses only public APIs
- **Transparent**: User knows external display is being used

## Performance Optimizations

- **Lazy composition**: Windows compose only when visible
- **State hoisting**: Minimal recomposition scope
- **Remember keys**: Stable identifiers for windows
- **Derived states**: Computed values cached
- **Flow debouncing**: Prevents rapid state updates
- **Hardware acceleration**: GPU rendering enabled
- **Bitmap caching**: App icons cached

## Future Extensibility

- **Plugin system**: Allow third-party window types
- **Custom launchers**: Alternative app launcher UIs
- **Theming**: Dynamic color schemes
- **Gestures**: Touchpad gesture support
- **Widgets**: Desktop widgets support
- **File manager**: Built-in file browser window
- **Terminal**: Embedded terminal emulator
- **Split screen**: Snap windows to halves/quarters

## Testing Strategy

- **Unit tests**: Use cases, repositories
- **UI tests**: Compose test harness
- **Integration tests**: Display connection scenarios
- **Manual testing**: Various display resolutions
- **Device matrix**: Multiple Android versions

## Build & Deployment

- **Gradle**: Version catalogs
- **BuildConfig**: Debug/release variants
- **ProGuard**: Minification for release
- **Signing**: Keystore configuration
- **Play Store**: Alpha/beta tracks
