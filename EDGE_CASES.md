# Edge Cases and Error Handling

This document outlines how Dextop handles various edge cases and error conditions.

## Display Connection/Disconnection

### Scenario: Display Disconnected During Use

**What Happens:**
1. `DisplayManager.DisplayListener.onDisplayRemoved()` fires
2. `ExternalDisplayManager` emits `null` via Flow
3. `MainActivity` receives null display state
4. `DesktopPresentation.dismiss()` called
5. Desktop presentation is destroyed
6. Windows are saved to DataStore
7. Phone UI shows "Connect External Display" screen

**Error Handling:**
- All window operations check for presentation existence
- Graceful degradation if save fails (logs error, continues)
- No crashes from dangling references

### Scenario: Multiple Displays Connected

**Current Behavior:**
- Only the first external display (ID > 0) is used
- Additional displays are ignored

**Future Enhancement:**
- Multi-monitor support with display selection

### Scenario: Hot-Plug During App Launch

**What Happens:**
1. User launches app from launcher
2. Display disconnects mid-launch
3. `LaunchAppUseCase` attempts to launch on disconnected display
4. Activity launches on primary display instead (fallback)
5. Window is not created in desktop state
6. User sees error message in phone UI

**Error Handling:**
- Try-catch around `startActivity()`
- Display connection check before launch
- User notification of failure

## Configuration Changes

### Scenario: Display Rotation

**What Happens:**
1. External display rotates (if supported)
2. Presentation receives `onConfigurationChanged()`
3. Compose recomposes with new dimensions
4. Windows may be off-screen after rotation

**Error Handling:**
- Window positions validated against new screen bounds
- Off-screen windows moved to visible area
- Maximized windows resized to new dimensions

### Scenario: Display DPI Change

**What Happens:**
1. System DPI changes (rare on external displays)
2. Presentation recreated
3. All windows recreated with new DPI scaling

**Error Handling:**
- Window sizes scaled proportionally
- Minimum window size enforced regardless of DPI

## App Launching Issues

### Scenario: App Doesn't Support Multi-Window

**Detection:**
- `AppInfo.supportsMultiWindow` flag checked
- Apps filtered in launcher by default

**Behavior:**
- App may launch but not be resizable
- May open in fullscreen on external display
- Window frame shows but doesn't contain activity

**User Feedback:**
- Apps marked as "May not support desktop mode"
- Warning before launching incompatible apps

### Scenario: App Crashes After Launch

**What Happens:**
1. App launches successfully
2. App crashes (e.g., incompatibility)
3. Window remains in desktop state
4. User cannot interact with crashed app

**Error Handling:**
- Window manager detects no activity in window
- Shows "App stopped responding" in window
- Provides "Close" button to remove window

### Scenario: Package Name Not Found

**What Happens:**
1. User tries to launch app from saved state
2. App has been uninstalled
3. `PackageManager` throws `NameNotFoundException`

**Error Handling:**
- Try-catch in `LaunchAppUseCase`
- Remove invalid windows from saved state
- Clean up state on load

## Memory and Performance

### Scenario: Too Many Windows Open

**Detection:**
- Monitor window count
- Warn at 10+ windows

**Behavior:**
- Compose continues to render all windows
- Performance degradation possible

**Mitigation:**
- Suggest closing unused windows
- Consider window limit (configurable)

### Scenario: Out of Memory

**What Happens:**
1. Too many windows with complex content
2. System runs low on memory
3. System kills background activities

**Error Handling:**
- Windows with killed activities show placeholder
- User can restart app from window
- Desktop state preserved

### Scenario: External Display Low on Resources

**Detection:**
- Monitor frame rate drops
- Presentation rendering issues

**Mitigation:**
- Reduce animation complexity
- Disable shadows on low-end devices
- Limit maximum window count

## State Persistence

### Scenario: DataStore Write Failure

**What Happens:**
1. User closes/moves windows
2. Automatic save to DataStore
3. Storage full or I/O error

**Error Handling:**
- Log error but don't crash
- Try again on next state change
- Fallback to in-memory state

### Scenario: Corrupted Saved State

**What Happens:**
1. App starts, tries to restore state
2. JSON deserialization fails
3. Invalid window positions

**Error Handling:**
- Catch deserialization errors
- Clear corrupted state
- Start with clean slate
- Log error for debugging

### Scenario: Version Migration

**What Happens:**
1. App updated with new window fields
2. Old saved state doesn't match new schema

**Error Handling:**
- JSON with `ignoreUnknownKeys = true`
- Default values for missing fields
- Gradual migration strategy

## Input Handling

### Scenario: Mouse Not Available

**Behavior:**
- Windows still draggable via touch
- Resize handles larger for touch
- Hover states disabled

**Detection:**
- Check `InputDevice` capabilities
- Adapt UI based on input type

### Scenario: Keyboard Disconnected Mid-Use

**Behavior:**
- Keyboard shortcuts no longer work
- Touch/mouse still functional
- No crash or error

**Mitigation:**
- All keyboard shortcuts have UI equivalents
- Visual feedback for keyboard state

## Network and Connectivity

### Scenario: No Network Connection

**Impact:**
- App launcher still works (local apps)
- System tray shows no network icon
- No online features affected (app is offline-first)

**Handling:**
- Graceful degradation
- No network-dependent features currently

## System Integration

### Scenario: Low Battery

**Behavior:**
- Battery indicator in taskbar shows low state
- No automatic shutdown of desktop mode
- User decides when to disconnect

**Mitigation:**
- Consider battery-saving mode (reduce animations)

### Scenario: Incoming Call/Notification

**Behavior:**
- Notification shown on phone screen
- Desktop mode continues on external display
- User can interact with both

**Note:**
- Standard Android behavior
- No special handling needed

## Gradle and Build Issues

### Scenario: Dependency Conflict

**Prevention:**
- Use BOM (Bill of Materials) for Compose
- Version catalogs for dependency management
- Regular dependency updates

### Scenario: Build Failure

**Common Causes:**
- Gradle sync issues
- Missing SDK components
- Kotlin version mismatch

**Resolution:**
- Clear `.gradle` cache
- Invalidate caches and restart
- Update Android Studio

## Testing Edge Cases

### Manual Test Scenarios

1. **Display Connection**
   - Connect display → Launch app → Disconnect → Reconnect
   - Verify state restored

2. **Window Management**
   - Open 10+ windows
   - Drag to screen edges
   - Resize to minimum/maximum
   - Rapid minimize/maximize

3. **App Launching**
   - Launch compatible app
   - Launch incompatible app
   - Launch then uninstall

4. **Configuration Changes**
   - Rotate device
   - Change system DPI
   - Switch display

5. **Resource Constraints**
   - Low memory device
   - Slow display
   - Many apps installed

## Logging and Debugging

### Key Log Points

```kotlin
// Display state changes
Log.d("Dextop", "Display connected: ${display.name}")

// Window operations
Log.d("Dextop", "Window opened: ${window.id}")

// Errors
Log.e("Dextop", "Failed to launch app", exception)
```

### Debug Flags

```kotlin
object DebugFlags {
    const val LOG_WINDOW_OPERATIONS = BuildConfig.DEBUG
    const val LOG_DISPLAY_EVENTS = BuildConfig.DEBUG
    const val SHOW_PERFORMANCE_OVERLAY = false
}
```

## Recovery Strategies

### Automatic Recovery

1. **State Corruption**: Clear and restart
2. **Presentation Crash**: Recreate presentation
3. **Window Off-Screen**: Reposition to center

### Manual Recovery

1. **App Settings**: Clear app data option
2. **Safe Mode**: Launch without restoring state
3. **Factory Reset**: Remove all saved windows

## Monitoring and Analytics

### Recommended Metrics

- Display connection success rate
- Window operation latency
- App launch success rate
- Crash-free sessions
- Memory usage patterns

### Error Reporting

- Consider Firebase Crashlytics
- Anonymized error reports
- User consent required

---

**Note:** This is a living document. Update as new edge cases are discovered.
