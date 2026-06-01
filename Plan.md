# Pocolauncher Recreation Plan

## Project Overview
Recreate a modern Android launcher using Jetpack Compose with seamless customization options, avoiding vendor-specific dependencies (particularly Xiaomi/MIUI hooks). Focus on smooth performance, Material Design 3 compliance, and extensive user customization.

## Technical Specifications
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose (Material3)
- **Minimum SDK**: 21
- **Target SDK**: 34
- **Architecture**: MVVM with StateFlow
- **Dependency Injection**: Hilt (or manual DI)
- **Navigation**: Android Navigation Component
- **Graphics**: Google Filament for advanced rendering (optional)
- **Image Loading**: Coil or Accompanist

## Core Dependencies
```kotlin
dependencies {
    // Compose
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.activity:activity-compose:1.7.2")
    implementation("androidx.compose.ui:ui:1.6.7")
    implementation("androidx.compose.ui:ui-tooling-preview:1.6.7")
    implementation("androidx.compose.material3:material3:1.2.1")
    implementation("androidx.compose.ui:ui-graphics:1.6.7")
    
    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.5")
    
    // State Management
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Dependency Injection (optional)
    // implementation("com.google.dagger:hilt-android:2.48")
    // kapt("com.google.dagger:hilt-android-compiler:2.48")
    
    // Image Loading
    implementation("io.coil-kt:coil-compose:2.6.0")
    
    // Graphics (Filament - optional for advanced effects)
    // implementation("com.google.android.filament:filament:1.23.0")
    // implementation("com.google.android.filament:filament-utils:1.23.0")
    // implementation("com.google.android.filament:gltfio:1.23.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    debugImplementation("androidx.compose.ui:ui-tooling:1.6.7")
    debugImplementation("androidx.compose.ui:ui-test-manifest:1.6.7")
}
```

## Architecture Decisions

### 1. Modular Composable Structure
Break the launcher into independent, previewable components:
- **AppIcon**: Reusable icon component with label, badge support, and long-press handling
- **AppGrid**: LazyVerticalGrid for icon arrangement with customizable columns/spacing
- **SearchBar**: Composable search field with voice/icon actions
- **Dock**: Bottom persistent row for favorite apps
- **FolderPreview**: Modal/folder content preview for editing
- **AppDrawer**: Optional app drawer implementation
- **WallpaperManager**: Handles wallpaper scrolling and effects

### 2. State Management
- ViewModel with StateFlow for UI state
- RememberSaveable for transient UI states (edit mode, open folders)
- MutableStateFlow for app list and configuration
- Sealed classes for UI events/actions

### 3. Navigation
- Single Activity with Navigation Compose
- Destinations: HomeScreen, AppDrawer, Settings, FolderEdit
- Proper back stack handling for launcher behavior

### 4. Persistence
- DataStore for user preferences (grid size, icon size, etc.)
- Room database optional for advanced features (app usage stats, etc.)
- Backup/Restore via Android Backup Service

## Implementation Plan

### Phase 1: Foundation (Week 1)
- [ ] Project setup with Compose and Material3
- [ ] Basic AppIcon composable with tap/long-press
- [ ] Static app data model and sample data
- [ ] Simple AppGrid with fixed 4-column layout
- [ ] Scaffold with top/app bar and bottom dock
- [ ] Preview implementations for all core components

### Phase 2: Core Functionality (Week 2)
- [ ] Dynamic app list from PackageManager
- [ ] App installation/uninstallation listeners
- [ ] Edit mode implementation (drag & drop, folder creation)
- [ ] Folder composable with grid/list view options
- [ ] Search bar with debounced input and voice action
- [ ] Dock with app pinning/unpinning
- [ ] Wallpaper scrolling with parallax effect

### Phase 3: Customization & Theming (Week 3)
- [ ] Theme system with light/dark/custom schemes
- [ ] Grid customization (columns 2-6, icon size 48-120dp)
- [ ] Icon shape options (circle, rounded square, squircle)
- [ ] Label positioning (below, overlay, hidden)
- [ ] Badge styles (dot, number, custom counters)
- [ ] Animation configuration (spring, timing, easing)
- [ ] Gesture customization (swipe actions, double-tap)

### Phase 4: Polish & Performance (Week 4)
- [ ] Advanced animations (shared element, physics-based)
- [ ] Accessibility improvements (content descriptions, touch targets)
- [ ] Performance profiling and optimization
- [ ] Battery and memory usage optimization
- [ ] Configuration change handling (rotation, multi-window)
- [ ] Localization support
- [ ] Comprehensive preview suite

## Key Customization Points

### Layout Customization
```kotlin
AppGrid(
    apps = appState.apps,
    columns = gridState.columnCount,        // 2-6
    iconSize = gridState.iconSize,          // 48-120dp
    horizontalSpacing = gridState.hSpacing, // 4-32dp
    verticalSpacing = gridState.vSpacing,   // 4-32dp
    iconShape = gridState.iconShape,        // Circle/Rounded/Squircle
    showLabels = gridState.showLabels,
    labelMaxLines = gridState.labelLines,
    contentPadding = gridState.padding
)
```

### Behavior Customization
```kotlin
LauncherHomeScreen(
    apps = apps,
    onAppClick = { /* ... */ },
    onAppLongClick = { /* ... */ },
    dockBehavior = DockBehavior.AutoHide,    // AutoHide/Persistent/SwipeUp
    scrollEffect = ScrollEffect.Parallax,    // Parallax/Fade/Scale/None
    gestureMap = GestureMap(
        swipeUp = GestureAction.AppDrawer,
        swipeDown = GestureAction.NotificationShade,
        doubleTap = GestureAction.LockScreen
    )
)
```

### Appearance Customization
```kotlin
MaterialTheme(
    colorScheme = themeState.colorScheme,    // Light/Dark/Custom
    typography = themeState.typography,
    shapes = themeState.shapes
) {
    // UI content
}
FolderPreview(
    folder = folderState,
    previewStyle = folderState.style,        // Grid/List/Carousel
    backgroundBlur = folderState.blurEnabled,
    cornerRadius = folderState.cornerRadius
)
```

## Performance Considerations

### Rendering Optimization
- Stable keys in LazyVerticalGrid for efficient recomposition
- Remember{ } for expensive calculations (icon loading simulation)
- Key-based animations to prevent unnecessary recomposition
- Baseline profiles for critical rendering paths
- Proper disposal of resources in ViewModel onCleared

### Memory Management
- Weak references for bitmap caching where needed
- Proper lifecycle awareness for listeners
- LeakCanary in debug builds
- VectorDrawables for scalable icons where appropriate
- Efficient image loading with memory/disk cache

### Startup Optimization
- Deferred loading of non-essential components
- Profileable for startup tracing
- Lazy initialization of services
- Efficient PackageManager queries with caching

## Testing Strategy

### Unit Testing
- ViewModel logic with coroutines testing
- Data transformation and filtering logic
- State machine for edit mode/folder operations
- Utility functions (date formatting, string manipulation)

### UI Testing
- Compose testing for individual components
- Navigation flow verification
- Gesture testing (drag, long-press, swipe)
- Accessibility testing (content descriptions, touch targets)
- Screenshot testing with Paparazzi or Shot

### Performance Testing
- Android Studio Profiler for CPU/memory/network
- Jank detection with FrameMetrics
- Battery historian for power consumption
- Startup time measurement
- Memory leak detection

## Build & Release

### Configuration
- Multiple build flavors (free/paid, if applicable)
- Signing configs for release builds
- R8 rules for code shrinking and obfuscation
- Resource shrinking for unused assets
- BuildConfig fields for feature flags

### Distribution
- GitHub Releases for APK distribution
- Google Play Store internal/test tracks
- Firebase App Distribution for tester feedback
- Proper versioning strategy (SemVer)
- Change log maintenance

## Xiaomi/MUI Avoidance Strategy

### Replaced Features
| Xiaomi Feature | Replacement Solution |
|----------------|----------------------|
| MIUI Blur Effects | `Blur` modifier from `androidx.compose.foundation` |
| Auto-start Permissions | Standard Android `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` |
| Vendor Theme APIs | Material3 dynamic color + custom theme system |
| Proprietary Gestures | Standard Android gesture navigation + customizable mappings |
| Vendor-specific Notifications | Standard NotificationCompat with Adaptive Icons |
| App Vault/Space | Custom folder implementation with Compose state |

### Standard Android Alternatives
- Use `PackageManager` for app queries instead of vendor APIs
- Implement folder logic with `mutableStateListOf()` and drag gestures
- Use `WallpaperManager` for wallpaper handling
- Rely on standard Android shortcuts and pinning APIs
- Use `AccessibilityService` only when absolutely necessary with proper user consent

## Future Enhancements
- [ ] AI-driven app suggestions (on-device ML Kit)
- [ ] Adaptive icon generation from user photos
- [ ] Advanced widget resizing and customization
- [ ] Backup to cloud services (Google Drive, etc.)
- [ ] Themes marketplace integration
- [ ] Kustom-like layering system for advanced customization
- [ ] Wear OS companion app for glanceable info
- [ ] TV/Android Auto variants

---
*Last Updated: $(date +%Y-%m-%d)*
*This plan avoids vendor lock-in while providing extensive customization options comparable to premium launchers.*