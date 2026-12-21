# ArcTemplate

A ready-to-run multi-module Gradle template for [Arc](https://github.com/Anuken/Arc) — Anuken's game framework based on libGDX and used by Mindustry.
Arc version: **v160.8** (configured in `gradle.properties` via `arcVersion`).
(in a future i will do a GDX liftoff like app for arc, but I'm lazy, but I will do a Kotlin version too)


## Modules

- `core` — shared game code. Depends on `com.github.Anuken.Arc:arc-core`. `MainClass` extends `ApplicationCore` and registers `DemoRenderer`, a small `ApplicationListener` that shows sprites, sprite rotation animation and mouse hit-testing.(actually i was messing around with this xD)
- `desktop` — desktop launcher using Arc's SDL backend (`SdlApplication` + `SdlConfig`). Provides `run` and a self-contained `dist` jar.
- `server` — headless dedicated-server launcher (`HeadlessApplication`). Provides `run` and a `dist` jar. Supports `--ticks <n>` to stop after a number of updates.
- `android` — Android launcher (`AndroidApplication`) built with the Android Gradle Plugin. Shares `assets/` and extracts Arc's native `.so` files from JitPack into `android/libs/` automatically.
- `assets` — shared assets for every platform (`Core.files.internal("...")`).

## Requirements

- JDK 17 (Arc itself targets Java 8 bytecode, but i like java 17 so it compiles with `--release 17`).
- Android SDK with platform 36 (only needed for the `android` module). Point `ANDROID_HOME` at it or create `local.properties` with `sdk.dir=...`.

## Running

```bat
:: Desktop (builds and launches the SDL window)
gradlew.bat :desktop:run

:: Headless server (runs forever; Ctrl+C to stop)
gradlew.bat :server:run

:: Android (requires a connected device/emulator and Android SDK)
gradlew.bat :android:assembleDebug
gradlew.bat :android:installDebug
```

On Linux/macOS use `./gradlew` instead of `gradlew.bat`.

## Building

```bat
:: Compile every Java module
gradlew.bat :core:build :desktop:build :server:build

:: Runnable desktop jar -> desktop/build/libs/ArcTemplate.jar
gradlew.bat :desktop:dist
java -jar desktop\build\libs\ArcTemplate.jar

:: Runnable server jar -> server/build/libs/ArcTemplate-server.jar
gradlew.bat :server:dist
java -jar server\build\libs\ArcTemplate-server.jar --ticks 120

:: Android APK -> android/build/outputs/apk/debug/android-debug.apk
gradlew.bat :android:assembleDebug
```

## GitHub Actions / CI

`.github/workflows/build.yml` builds three separate artifacts on push/PR/manual run:

- `ArcTemplate-desktop-jar` — `desktop/build/libs/ArcTemplate.jar`
- `ArcTemplate-server-jar` — `server/build/libs/ArcTemplate-server.jar`
- `ArcTemplate-android-debug-apk` — `android/build/outputs/apk/debug/android-debug.apk`

Each artifact contains one file. GitHub always wraps artifact downloads in a zip.

## Renaming the template

The placeholder identity is:

- app name: `ArcTemplate` (`gradle.properties`, `DesktopLauncher`, `MainClass`, `android/res/values/strings.xml`, `assets/README.md`, this README)
- package: `com.example.arctemplate` (directory names under `*/src/main/java`, `namespace`/`applicationId` in `android/build.gradle`, `AndroidManifest.xml`, `proguard-rules.pro`)

Search and replace both values to rename the project.

## Using optional Arc extensions

`core/build.gradle`, `desktop/build.gradle` and `android/build.gradle` contain commented entries for extensions such as `freetype` (runtime TTF font generation), `g3d`, `tiled`, `arcnet`, `fx`, `flabel`, `profiling`, `packer` and `filedialogs`. Uncomment the lines you need; desktop and Android extensions usually need their matching native artifacts (`natives-freetype-desktop`, `natives-filedialogs`, `natives-freetype-android`, …).

## Using Arc related Libraries

I have found no Libraries made in Arc XD.

## Important Stuff

- `Time.delta` is expressed in 60 Hz ticks (1.0 = one frame at 60 FPS). Divide by 60 for seconds.
- `Core.settings.setAppName(...)` controls where settings are stored; call it before loading settings.
- Arc's desktop backend restarts itself with `-XstartOnFirstThread` on macOS automatically.
- Public Arc artifacts on JitPack use the group `com.github.Anuken.Arc` and the repository's module names as artifact IDs (`arc-core`, `backend-sdl`, `backend-headless`, `backend-android`, `natives-desktop`, `natives-android`, `freetype`, `g3d`, …).
- Arc is licensed under Apache-2.0. See the [Arc README](https://github.com/Anuken/Arc) for its current feature list and caveats.
- What else can I add here?.



















































yes idc
<img width="1087" height="192" alt="whodecidedthat" src="https://github.com/user-attachments/assets/953cb87e-fe8f-401c-858d-508a4146a58d" />
