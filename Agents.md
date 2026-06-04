# Agents Instructions for Mi-Composed Launcher

This file provides guidance for AI agents working on the Mi-Composed Launcher project. It includes useful commands, technologies used, best practices, and development guidelines.

## Useful Commands

### Build Commands
```bash
# Debug build
./gradlew assembleDebug

# Release build with linting and testing
./gradlew assembleRelease lint test

# Clean build
./gradlew clean

# Run unit tests
./gradlew test

# Run connected Android tests
./gradlew connectedAndroidTest

# Generate APK bundle
./gradlew bundleRelease
```

### Development Commands
```bash
# Check dependencies
./gradlew dependencies

# Verify linting
./gradlew lint

# Generate dependency report
./gradlew app:dependencies

# Check for outdated dependencies
./gradlew dependencyUpdates
```

### Version Control
```bash
# Check status
git status

# View changes
git diff

# Commit changes
git commit -m "feat: description of changes"

# Push to remote
git push origin main

# Pull latest changes
git pull origin main
```

## Technologies

### Primary Technologies
- **Kotlin**: Main programming language
- **Jetpack Compose**: Modern UI toolkit for building native Android interfaces
- **Android SDK**: Targeting API level 35 (Android 15)
- **Gradle**: Build automation system

### Architecture & Design
- **Material Design 3**: Visual design system with dynamic color theming (Monet)
- **Clean Architecture**: Separation of concerns with modules organized by responsibility
- **Dependency Injection**: Hilt for dependency injection
- **Room Database**: Local data persistence for workspace and preferences
- **Coroutines**: Asynchronous programming

### Project Modules
- `app`: HOME activity, widget host, DI entry point
- `core:model`: Workspace, theme, preference models
- `data:*`: Apps data, Room workspace, icons, themes
- `domain:launcher`: LauncherViewModel business logic
- `feature:*`: Compose UI components (home, drawer, settings, etc.)

### Key Features Implementation
- **App Widgets**: AppWidgetHost for hosting widgets on home screen
- **Icon Packs**: Nova-style appfilter.xml support and per-app icon overrides
- **Theming**: Material 3 with dynamic color or imported theme.json
- **Privacy Focus**: No ad SDKs, analytics, or network permissions in base build
- **Backup/Export**: Workspace layout JSON export/import and theme JSON clipboard copy

## Best Practices

### Code Organization
1. Follow the existing module structure:
   - Keep UI code in `feature:*` modules
   - Place business logic in `domain:*` modules
   - Store data models in `core:model` and `data:*` modules
   - Keep Android-specific code in `app` module

2. Use meaningful, descriptive names for:
   - Packages: Reverse domain notation (e.g., `com.micomposed.launcher.feature.home`)
   - Classes: PascalCase (e.g., `MainActivity`, `WorkspaceViewModel`)
   - Functions/Variables: camelCase (e.g., `loadWorkspaceState()`, `isThemeDark`)
   - Constants: UPPER_SNAKE_CASE (e.g., `DEFAULT_THEME_NAME`, `MAX_PAGES`)

3. Follow Jetpack Compose best practices:
   - Keep composables small and focused
   - Use StateHoisting pattern for state management
   - Leverage remember/rememberSaveable for state persistence
   - Use Modifier parameter consistently for layout customization
   - Avoid heavy computations in composable functions

### Performance Guidelines
1. **Composition Performance**:
   - Avoid expensive calculations in composables
   - Use derivedStateOf for expensive state transformations
   - Implement proper keying in lists (LazyColumn/LazyRow)
   - Use remember with appropriate keys for expensive object creation

2. **Memory Management**:
   - Properly dispose of resources in ViewModels (onCleared)
   - Avoid memory leaks with proper context usage in coroutines
   - Use WeakReference when appropriate for callbacks
   - Clear cached bitmaps and drawables when no longer needed

3. **Battery Efficiency**:
   - Minimize wake locks and foreground services
   - Use JobScheduler for background tasks when needed
   - Optimize animation frame rates
   - Use proper lifecycle awareness for observers

### Privacy & Security
1. **Data Handling**:
   - Never log sensitive user information
   - Encrypt locally stored sensitive data when applicable
   - Follow principle of least privilege for permissions
   - Clear sensitive data from memory when no longer needed

2. **Network Security** (if adding network features):
   - Use HTTPS exclusively
   - Implement certificate pinning for sensitive communications
   - Validate all input data
   - Use Android Network Security Configuration

### Testing Practices
1. **Unit Testing**:
   - Test business logic in ViewModels and use cases
   - Mock dependencies using MockK or Mockito
   - Aim for high test coverage on critical paths
   - Test edge cases and error conditions

2. **UI Testing**:
   - Use Compose Testing API for UI tests
   - Test with different screen sizes and orientations
   - Verify accessibility semantics
   - Test theme changes and dynamic color adaptation

3. **Integration Testing**:
   - Test data flow between layers
   - Verify Room database operations
   - Test navigation flows
   - Validate theme import/export functionality

## Development Guidelines

### Getting Started
1. **Environment Setup**:
   - Install Android Studio Ladybug or newer
   - Ensure JDK 17 is installed and configured
   - Install Android SDK 35 (API 35)
   - Set up an emulator or device with API 28+

2. **Initial Configuration**:
   - Clone the repository
   - Run `./gradlew assembleDebug` to verify setup
   - Install the debug APK on a device/emulator
   - Set as default launcher through system settings

### Making Changes
1. **Feature Development**:
   - Create a feature branch from main: `git checkout -b feature/your-feature-name`
   - Follow the existing code style and patterns
   - Add unit tests for new logic
   - Update README if adding significant features
   - Submit pull request with descriptive summary

2. **UI Changes**:
   - Follow Material Design 3 guidelines
   - Ensure compatibility with dynamic color theming
   - Test with both light and dark themes
   - Verify accessibility compliance (touch targets, contrast ratios)
   - Check behavior on different screen sizes

3. **Theme System**:
   - When modifying theme system, test with imported theme.json
   - Ensure backward compatibility with existing themes
   - Validate both Monet dynamic color and static theme.json approaches
   - Test theme export/import functionality

4. **Widget Support**:
   - Follow AppWidgetHost best practices
   - Test with various widget sizes and types
   - Ensure proper widget lifecycle management
   - Verify widget behavior in edit mode

### Code Review Checklist
- [ ] Code follows established patterns and conventions
- [ ] No commented-out code or debugging statements
- [ ] Proper error handling and edge case consideration
- [ ] Adequate test coverage for new functionality
- [ ] Documentation updated where necessary
- [ ] No performance anti-patterns in composables
- [ ] Proper resource management (no leaks)
- [ ] Accessibility considerations addressed
- [ ] Privacy implications evaluated
- [ ] Backward compatibility maintained

### Commit Messages
Use conventional commits format:
- `feat: ` for new features
- `fix: ` for bug fixes
- `docs: ` for documentation changes
- `style: ` for formatting changes
- `refactor: ` for code restructuring
- `perf: ` for performance improvements
- `test: ` for adding/modifying tests
- `chore: ` for maintenance tasks

Example: `feat: add support for custom icon packs in settings`

### Release Process
1. Update version numbers in gradle.properties
2. Run full test suite: `./gradlew clean assembleRelease lint test`
3. Create release tag: `git tag -a vX.Y.Z -m "Release X.Y.Z"`
4. Push tags: `git push origin --tags`
5. Generate release notes summarizing changes
6. Distribute APK through appropriate channels

## Troubleshooting

### Common Issues
1. **Build Failures**:
   - Ensure JDK 17 is properly configured
   - Check Android SDK 35 is installed
   - Verify Gradle wrapper version compatibility
   - Try `./gradlew --stop` followed by rebuild

2. **Runtime Issues**:
   - Check Logcat for error messages
   - Verify minimum SDK version compatibility (API 28+)
   - Test on both emulator and physical device
   - Clear app data/storage if encountering state issues

3. **Theme Problems**:
   - Validate theme.json format against ThemePackV1 schema
   - Check file permissions when importing theme files
   - Ensure proper JSON parsing error handling
   - Test theme application in different contexts

4. **Widget Issues**:
   - Verify AppWidgetHost implementation
   - Check widget provider manifest entries
   - Test widget resize behavior
   - Confirm proper update frequency settings

## Resources
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Material Design 3 Guidelines](https://m3.material.io/)
- [Android App Widgets Guide](https://developer.android.com/guide/topics/appwidgets)
- [Kotlin Coroutines Guide](https://developer.android.com/kotlin/coroutines)
- [Android Architecture Guide](https://developer.android.com/jetpack/guide)

This document should be updated as the project evolves to reflect new technologies, practices, and guidelines.

## Learned User Preferences

- Target POCO/MIUI-like launcher UX without ads or promotional feeds; prioritize accessible icon and theme customization.
- Chosen v1 scope is near POCO parity (multi-page home, widgets, gestures, themes, icon packs).
- Do not modify `Plan.md` when implementing an attached plan.
- Run Gradle verification (`assembleDebug`, `test`, `lint`) before treating work as complete.
- Do not `git push` without explicit user permission.
- Do not create git commits unless the user explicitly asks.

## Learned Workspace Facts

- Mi-Composed Launcher is a Kotlin + Jetpack Compose multi-module Android launcher (`app`, `core:*`, `data:*`, `domain:launcher`, `feature:*`).
- POCO/MIUI typically blocks layout XML export to third-party launchers; “Import from POCO” XML often fails by design.
- MIUI launcher local backups are `Systemlauncher(com.miui.home).bak` under `Internal storage/MIUI/backup/AllBackup/`, not a standalone `.db` in that folder.
- `.bak` files wrap a MIUI/Android backup payload (text header + compressed tar); launcher SQLite with a `favorites` table is extracted via `MiuiBackupPayloadExtractor` and `LauncherDatabaseFileResolver`.
- Preferred layout migration path: Settings → Appearance → Import launcher backup (`.bak` / `.db` / `.zip`), not XML export from POCO.
- Build and test with `gradlew.bat` (not npm/eslint); on Windows use `cmd.exe` if the default PowerShell host fails due to missing .NET.