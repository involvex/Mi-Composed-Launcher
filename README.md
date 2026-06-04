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

On first launch, a **3-step setup wizard** walks you through making Mi-Composed the default Home app:

1. **Welcome** — overview of features  
2. **Default home** — opens the system picker (`RoleManager` on Android 10+), with status card, **Check again**, and fallback **Home app settings**  
3. **Ready** — **Get started** (enabled once Mi-Composed is default)

The wizard re-checks default-launcher status whenever you return from the system UI. You can run it again from **Settings → Run setup wizard again**.

## Theme import

Place a `theme.json` matching `ThemePackV1` (see `app/src/main/assets/themes/default_dark.json`) and import from **Settings → Appearance → Import theme.json from file**.

## Edit mode (home screen)

1. Long-press empty space (or double-tap) → edit mode.
2. **Drag** icons to move; a floating preview follows your finger.
3. **Drop one app on another** → creates a folder; drop on a folder → adds the app inside.
4. **Drag dock icons** in edit mode to reorder slots.
5. Toolbar: **Icon** (photo picker override), **Reset** (clear override), **Remove**, **Widget**, **Done**.

## Wallpaper & themes

- **Settings → Appearance → Choose wallpaper** uses the system photo picker on Android 13+ (no broad storage permission).
- **Import theme pack (.zip)** unpacks `theme.json` plus optional `wallpaper.png` / assets into app storage.
- **Import theme.json** for color-only packs.

## Backup & migration

**Settings → Appearance** can export/import Mi-Composed layout JSON, try POCO/MIUI XML import (often blocked), import MIUI local backup `Systemlauncher(com.miui.home).bak` (no standalone `.db` in `MIUI/backup/AllBackup/`), and copy theme JSON to the clipboard.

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
