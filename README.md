# Mi-Composed Launcher

Kotlin + Jetpack Compose Android home launcher inspired by POCO-style layouts, without ads, vendor lock-in, or promotional feeds. Full control over grid, icons, themes, and icon packs.

## Features

- HOME app replacement with multi-page home, dock, and folders
- App drawer with A–Z sections and search
- Material 3 + dynamic color (Monet) or imported `theme.json`
- Icon packs (Nova-style `appfilter.xml`) and per-app icon overrides
- App widgets on home screen (`AppWidgetHost`)
- Privacy-first base build: no ad SDKs, no analytics, no network permission

## Requirements

- Android Studio Ladybug or newer
- JDK 17
- Android SDK 35
- Device or emulator API 28+

## Build

```bash
./gradlew assembleDebug
```

Release:

```bash
./gradlew assembleRelease lint test
```

## Set as default launcher

1. Install the APK.
2. Press Home — choose **Mi-Composed**, or use in-app onboarding **Set as default home app**.
3. On Android 10+: the system role picker is used when available.

## Theme import

Place a `theme.json` matching `ThemePackV1` (see `app/src/main/assets/themes/default_dark.json`) and import from **Settings → Appearance → Import theme.json**.

## Project structure

| Module | Role |
|--------|------|
| `app` | HOME activity, widget host, DI entry |
| `core:model` | Workspace, theme, preference models |
| `data:*` | Apps, Room workspace, icons, themes |
| `domain:launcher` | `LauncherViewModel` |
| `feature:*` | Compose UI (home, drawer, settings, …) |

## Privacy

The base app does not include advertising, news/minus-one feeds, or telemetry. Optional cloud backup is not enabled in v1.

## License

Apache-2.0 (add `LICENSE` if distributing).
