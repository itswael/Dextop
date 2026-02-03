# Quick Start Guide - Dextop

Get up and running with Dextop in 5 minutes!

## 🚀 For Users

### What You Need
- Android phone/tablet (Android 8.0+)
- USB-C to HDMI cable or adapter
- External monitor/TV with HDMI input
- (Optional) Bluetooth keyboard and mouse

### Installation
1. Download Dextop APK from releases
2. Install on your Android device
3. Grant permissions when prompted

### First Use
1. **Launch Dextop** from your app drawer
2. **Connect external display** via USB-C to HDMI
3. **Desktop mode activates automatically!**
4. On phone screen, you'll see connection status
5. On external display, you'll see the desktop environment

### Using Desktop Mode

#### Launching Apps
1. Click the **app launcher button** (bottom-left of taskbar)
2. Browse or search for apps
3. Click an app to launch it in a window

#### Window Management
- **Move**: Drag window title bar
- **Resize**: Drag corner or edge handles
- **Minimize**: Click minimize button (left in title bar)
- **Maximize**: Click maximize button (middle in title bar)
- **Close**: Click close button (red X)
- **Focus**: Click anywhere on window

#### Taskbar
- **Running apps**: See indicators for open windows
- **Click app**: Bring window to front or restore if minimized
- **System tray**: Shows time, battery, network status

### Tips
- Use a mouse for best experience
- Some apps may not support desktop mode
- Windows are saved and restored on reconnect
- Disconnect display anytime to return to phone mode

---

## 👨‍💻 For Developers

### Quick Setup
```bash
# Clone
git clone https://github.com/yourusername/dextop.git
cd dextop

# Open in Android Studio
# (File → Open → select dextop folder)

# Build and Run
./gradlew installDebug
```

### Project Structure
```
app/src/main/kotlin/com/dextop/
├── domain/     # Business logic (pure Kotlin)
├── data/       # Data sources (Android APIs)
└── ui/         # Compose UI
```

### Key Files
- `MainActivity.kt` - Entry point
- `DesktopPresentation.kt` - External display UI
- `DesktopViewModel.kt` - Desktop state management
- `DesktopShell.kt` - Main desktop UI

### Running on Device
1. Enable USB debugging on Android device
2. Connect via USB
3. Run from Android Studio (Shift+F10)
4. Connect external display to see desktop mode

### Testing Without External Display
- Use wireless display (Miracast) if available
- Some development devices support display simulation
- Review UI in code - most components work standalone

### Making Changes
1. Modify Kotlin files in `ui/` for UI changes
2. Modify `domain/` for business logic
3. Preview Compose components with `@Preview`
4. Run `./gradlew build` to check compilation

### Common Tasks

#### Add a New Window Type
1. Add case to `WindowContentType` sealed class
2. Update `WindowContent` composable
3. Create launcher logic in `DesktopViewModel`

#### Customize Theme
1. Edit `ui/theme/Color.kt` for colors
2. Edit `ui/theme/Theme.kt` for theme logic
3. Recompose to see changes

#### Add a Use Case
1. Create in `domain/usecase/`
2. Inject dependencies
3. Add to ViewModel
4. Call from UI

### Debugging
```bash
# View logs
adb logcat | grep Dextop

# Check display state
adb shell dumpsys display

# Monitor window state
# (Add logging in DesktopViewModel)
```

### Testing
```bash
# Unit tests
./gradlew test

# Generate coverage report
./gradlew jacocoTestReport
```

---

## 📚 Next Steps

### For Users
- Explore different apps in desktop mode
- Connect keyboard/mouse for better productivity
- Try different display resolutions
- Report bugs or request features

### For Developers
- Read [ARCHITECTURE.md](ARCHITECTURE.md) for deep dive
- Check [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guide
- Review [EDGE_CASES.md](EDGE_CASES.md) for edge cases
- Explore code and add features!

## ❓ Troubleshooting

### Display Not Detected
- Ensure USB-C cable supports DisplayPort Alt Mode
- Check device supports external display
- Try different cable/adapter
- Restart app after connecting display

### App Won't Launch in Window
- App may not support multi-window mode
- Try different app
- Check app compatibility in app info

### Window Off-Screen
- Disconnect and reconnect display
- Windows should reposition automatically
- Or clear app data to reset

### Performance Issues
- Close unused windows
- Reduce number of open apps
- Use lower resolution display
- Restart app

## 🆘 Getting Help

- **Documentation**: See README.md
- **Issues**: GitHub Issues for bugs
- **Questions**: GitHub Discussions
- **Email**: your.email@example.com

---

**Enjoy your desktop mode experience!** 🎉
