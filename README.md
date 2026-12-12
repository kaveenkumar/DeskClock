# DeskClock

## Sun-time labels — 1.0.2

Version **1.0.2**, version code **14**, removes the timezone suffix such as `GMT+01` from
sunrise and sunset. These times still use the **selected weather location's timezone** and its
daylight-saving rules: for example, `07:30 GMT+01` is now `07:30`, or `7:30 AM` in 12-hour mode.
The suffix was originally added to distinguish city-local sun times from the phone-local clock.
Only the label formatting changes; sun-based themes and Sunset dimming still compare the same
actual moments. Building this update does not install it on a phone.

Verification on 2026-11-29: all **14 unit tests passed**; lint reported **zero errors and three warnings**. Debug and signed release APKs built as 1.0.2/code14 and both signatures verify; certificates match the retained 1.0.1 builds. Files: `DeskClock-v1.0.2-debug.apk` and `DeskClock-v1.0.2-release.apk`. The initial build did not install the update. After the user authorized installation on 2026-11-29, the matching debug APK updated the Pixel 4 in place to 1.0.2/code14 and reopened successfully. The installed certificate matched; saved preferences were byte-identical before installation, after installation and after reopening. On-screen sun labels were verified as `🌅 07:40` and `🌇 16:23`, without timezone suffixes. No uninstall, commit or push occurred. Udyam **#197** records the change and installation; earlier phone-review tickets remain separate.

## Nighttime brightness update — 1.0.1

Version **1.0.1**, version code **13**, extends the dim-brightness slider from **5–100% to 1–100%**.
Only the slider's lower bound and the saved-value lower bound change. The existing hardware
brightness handling, software dimming curve, schedule, default, and saved settings remain unchanged.
There is no new dimming mode, extra-dark overlay, or restart timer.

In Settings, select your existing Sunset or Schedule mode and move **Dim brightness** down to **1%**.
The dimming applies only when that mode is active. Existing settings above 1% are not automatically
lowered. If 1% is too dark, raise it again. The phone's physical minimum brightness still determines
the light output; the percentage is an app setting rather than a calibrated light measurement.

Before this update, the connected Pixel 4 had `com.deskclock.app.debug` version **0.9.0**, code **10**, and its installed
APK certificate matches the current debug signing key. `DeskClock-v1.0.1-debug.apk` is the matching
update variant; the release APK has a separate application ID. The earlier ChargeMeter signing
mismatch does not apply to this installed DeskClock app. This patch also includes the approved
1.0.0 review fixes; previous version-specific verification records below remain historical evidence.


Verification on 2026-11-23: the final offline build passed all **14 unit tests**, lint reported
**zero errors and three warnings**, and both debug and signed release APKs built successfully.
The matching debug APK was installed in place on the Pixel 4 and reopened as **1.0.1/code13**.
The settings-file SHA-256 checksum was identical before and after installation, confirming the
saved settings were preserved. No uninstall, global brightness change, Git commit or push occurred.
The slider now permits 1%; choose it manually when desired. Nighttime comfort remains for the user
to assess; Udyam **#192** records this patch and device verification.

[Always-on](../../../GLOSSARY.md#aod) desk clock for a permanently-docked, permanently-charging phone on a stand.
Date, weather and battery on top, big time in the middle, today's conditions along the bottom.

![Clock, landscape](screenshots/clock-landscape.png)

## Features

- **Huge clock** (12/24h) with a small **seconds counter** and a separator that **blinks with the
  seconds**, sized from measured text to fill the screen, **landscape-first but rotation aware**.
- **27 selectable clock fonts** (system Roboto plus 26 bundled OFL faces from Google Fonts), with
  **live previews** in settings. The clock is sized from the **actual time string**, so every font
  fills the screen edge to edge.
- **Info row** above the clock: full **date and day**, current **weather** (temperature +
  condition), **battery** icon with percentage. The bolt shows whenever power is connected — solid
  while charging, faint while a **charge limiter** is holding the level.
- **Conditions strip** along the bottom: **sunrise and sunset**, today's **precipitation
  probability**, max **UV index**, **air quality** (European AQI), **humidity**, **wind**, and the
  current **moon phase** (computed locally, no network).
- Weather and air quality from **[Open-Meteo](https://open-meteo.com)** — **keyless** and free for
  non-commercial use. Location is a city picked once in settings, so the app needs **no location
  permission**; `INTERNET` is its only permission.
- **Day/night theme** switched by the location's **real sunrise/sunset** (from the same weather
  response), with a 07:00/19:00 fallback when offline.
- **Dimming modes**: **Off**, **Schedule** (user-set window, default 22:00–06:00), or **Sunset**
  (sunset→sunrise). **Dim brightness** sets the backlight level while dimmed: 100% = no dimming,
  lower = dimmer.
- **Weather-reactive background** (clear / clouds / fog / rain / snow / thunder) — plus low-alpha
  **animations** behind the clock (capped at ~30 fps): rain streaks, snowflakes, stars on clear
  nights, faint thunder flashes (switchable off in settings). Three background modes:
  **Colorful** (bright day gradients), **Dark** (deep weather tints all day, the default — kinder
  to an always-on OLED), or **Black** (pure black at all times).
- **Separator blink modes**: **Steady**, **Pulse** (dips within every second), or **Alternate**
  (bright/dim on alternate seconds, the default).
- **OLED burn-in protection**: the whole layout drifts a few dp to a new position every minute.
- Screen is **held on** via `FLAG_KEEP_SCREEN_ON` while the app is in the foreground.

## Settings

Long-press anywhere → settings. The dialog opens by itself on first launch, before a location is
set.

| | |
|:---:|:---:|
| ![Settings, page 1](screenshots/settings-portrait.png) | ![Settings, page 2](screenshots/settings-portrait-2.png) |

## Build

```sh
./gradlew assembleDebug     # drops DeskClock-v<version>-debug.apk in the repo root
./gradlew assembleRelease   # signed release, if keystore.properties + keystore exist (not in VCS)
```

Requires a JDK 17+ and an Android [SDK](../../../GLOSSARY.md#sdk) pointed to by `local.properties` (machine-local, not
committed).

## License

[MIT](LICENSE). Bundled fonts are under the
[SIL Open Font License 1.1](THIRD_PARTY_LICENSES.md) from
[Google Fonts](https://fonts.google.com); weather, air quality, and geocoding by
[Open-Meteo](https://open-meteo.com), free for non-commercial use — see
[THIRD_PARTY_LICENSES.md](THIRD_PARTY_LICENSES.md).

## Version 1.0.0: what changed

Version **0.9.1 (versionCode 11)** is a local [candidate](../../../GLOSSARY.md#release-candidate) for phone verification. The previous
0.9.0 APKs remain available. Building or signing a candidate does not install it on a phone or
publish a [GitHub](../../../GLOSSARY.md#github) release.

- The big clock, date, and fixed dimming schedule use the **phone's [timezone](../../../GLOSSARY.md#timezone)**. Sun-based colors
  and Sunset dimming compare the current instant with the **selected city's** sunrise/sunset.
  Sun times originally showed their timezone abbreviation; **1.0.2 removes that visible suffix**
  while preserving the selected city's local times. 12-hour sun times still include AM/PM.
- Weather belongs to the city that produced it. Selecting another city immediately hides the old
  readings, including when the new city's request fails. A same-city refresh failure may retain
  useful previous readings, but the screen explicitly says **Refresh failed** and shows their age.
  Readings at least one hour old say **Weather stale**. Age comes from the provider's observation
  timestamp, so downloading an old observation again does not make it look new.
- The second ticker, battery subscription, weather polling, layout-drift timer, and weather
  animation loop stop when the screen is no longer visible. Foreground always-on behavior stays
  intentional. Returning to the screen restarts collection and requests fresh weather.
- Weather animation arithmetic keeps precision after long device uptime, rather than converting
  an absolute frame timestamp to a low-precision number before calculating motion.
- Editing the city query, starting a newer search, or selecting a result invalidates earlier
  requests. A slow old result cannot replace the newer results or reappear after selection.
  Search failures are distinguished from a successful search with no matches.

The original feature descriptions above describe the existing experience. Two qualifications
matter: layout drift **reduces repeated pixel placement but cannot guarantee prevention of OLED
burn-in**, and plugging in the phone does **not** eliminate energy use, heat, or display wear.
The 07:00–19:00 fallback applies when today's usable sun times are unavailable, not on every
brief network failure: [cached](../../../GLOSSARY.md#cache) sun times for the selected city's current date remain useful.

## How the application works

DeskClock runs entirely on the Android device. Yantra stores and builds its source; there is no
DeskClock server [container](../../../GLOSSARY.md#container) to keep running. The only online features are requests to Open-Meteo
for city lookup, weather, and air quality. The selected coordinates go to that provider; the app
does not ask Android for the phone's GPS location.

The screen is written in **[Jetpack Compose](../../../GLOSSARY.md#jetpack-compose)**, Android's declarative UI toolkit. “Declarative”
means the code describes how the screen should look for the current state; the toolkit updates
the relevant parts when that state changes. `MainActivity` is the Android entry point. It hides
the system bars, requests that the foreground display stay awake, and opens `ClockScreen`.

`DeskClockViewModel` connects settings, the clock, weather, and battery readings to that screen.
A **[ViewModel](../../../GLOSSARY.md#viewmodel)** retains application state across ordinary screen configuration changes. Its life
can extend beyond the time the screen is visible, so putting a timer inside it does not
inherently make that timer pause when you leave the app.

A **[StateFlow](../../../GLOSSARY.md#stateflow)** is a stream carrying a current value, such as the last weather result. The screen
collects it through `collectAsStateWithLifecycle`, which subscribes while Android considers the
screen started and stops collecting when it is stopped. The producers also use **WhileSubscribed**:
when there are no screen subscribers, they stop their own work. Both halves are necessary. Merely
stopping the screen from observing an eagerly running timer leaves the timer running.

A **[coroutine](../../../GLOSSARY.md#coroutine)** is a task that can suspend while waiting without dedicating a thread to that wait.
Cancellation tells it to stop when its result is no longer needed. The weather/search code
rethrows cancellation instead of treating it as an ordinary network failure. Already-started
blocking [HTTP](../../../GLOSSARY.md#http) requests can take time to unwind under their configured connection/read timeouts;
stopping collection prevents the next polling request rather than promising that every existing
network operation disappears instantly.

The source is divided by responsibility:

| File or area | Purpose |
| --- | --- |
| `settings/Settings.kt` | Saves the small set of preferences and publishes their current values. |
| `weather/WeatherRepository.kt` | Fetches and parses the provider's responses on an I/O worker. |
| `weather/WeatherState.kt` | Models city-bound data, timestamps, sun rules, age labels, and fixed time windows. |
| `weather/WeatherMonitor.kt` | Refreshes visible weather, preserves useful same-city data, and retries failures. |
| `weather/CitySearch.kt` | Cancels and guards overlapping searches so only the current request may publish. |
| `VisibleUpdates.kt` | Shares streams only while viewed and aligns the clock to wall-clock seconds. |
| `ui/ClockScreen.kt` | Lays out the clock, conditions, settings entry, brightness, and drift. |
| `ui/WeatherEffects.kt`, `ui/AnimationTime.kt` | Draw ambient effects using precise frame-time arithmetic. |
| `battery/BatteryMonitor.kt` | Listens to Android's battery-state broadcasts while subscribed. |

## Timezones, stale weather, and background behavior

An **instant** identifies one moment independently of a country or clock face. A timezone turns
that instant into local date/time and includes daylight-saving rules. At 14:00 [UTC](../../../GLOSSARY.md#utc) on a November
day, a Munich phone can read 15:00 while Bengaluru reads 19:30. Comparing the bare number 15:00
with Bengaluru's 17:50 sunset would incorrectly say that Bengaluru is still in daylight.
Version 1.0.0 retains the provider's timezone and compares the actual moments instead.

Today's sun times are valid for the selected city's date, which can differ from the phone's
date near midnight. If those sun times are from an older date or a sun event is missing, the
app falls back to phone-local day hours of 07:00–19:00. This is a predictable fallback, not an
astronomical estimate for polar day/night. Fixed schedules remain phone-local: a 22:00–06:00
schedule crosses midnight, starts at 22:00, and ends at 06:00; equal start/end times mean no
scheduled dimming.

While visible, successful weather requests are followed by a **30-minute** wait; a failed
request is followed by a **two-minute** retry wait. These are polling intervals, not service
restarts. Air quality is fetched separately and may be absent even when weather works.
Weather is [retained](../../../GLOSSARY.md#retained-message) in memory, not persisted as an offline [database](../../../GLOSSARY.md#database). Closing the process loses
that in-memory sample; saved settings remain. On a fresh offline launch, the clock works and
weather reports that it is unavailable after the request fails.

The weather animation uses a monotonic frame timestamp: a clock intended to measure progress
rather than the calendar date. A single-precision `Float` loses small increments when its
absolute value grows. Version 1.0.0 keeps time and phase calculations in double precision and
converts only final drawing values to the canvas's floating-point coordinates. This preserves
smooth timing mathematically after long uptime; physical display smoothness still needs a phone
check.

## Building and checking on Yantra

The canonical directory is now `/home/k1ba/mandala/android/apps/DeskClock`. The [Gradle wrapper](../../../GLOSSARY.md#gradle)
selects the project's build-tool version, while the JDK runs those tools. The installed JDK is
at `/home/k1ba/tools/jdk17`; it does not have to be installed a second time just because `java`
is absent from the [shell](../../../GLOSSARY.md#shell)'s ordinary search path.

Run from the project directory:

```sh
cd /home/k1ba/mandala/android/apps/DeskClock
export JAVA_HOME=/home/k1ba/tools/jdk17
export PATH="$JAVA_HOME/bin:$PATH"
./gradlew --offline --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
./gradlew --offline --no-daemon :app:assembleRelease
```

`--offline` uses the already-downloaded dependencies and fails rather than downloading a missing
one. If a dependency is absent, have the user run the relevant task without that flag to populate
the cache, then repeat verification. `--no-daemon` avoids retaining a long-lived Gradle process;
Gradle may still start a temporary build process to honor its memory settings.

The unit tests run controlled timezone, freshness, cancellation, subscription, search-order,
and long-uptime scenarios without calling the live weather service. Lint performs static Android
checks and writes `app/build/reports/lint-results-debug.html`. Successful [compilation](../../../GLOSSARY.md#compiler) and unit
tests do not prove physical layout, brightness, or the phone's lifecycle behavior.

`assembleDebug` creates `DeskClock-v1.0.0-debug.apk` using application ID
`com.deskclock.app.debug`. It is a separate installation from the signed release app, so it does
not overwrite the release app's preferences. `assembleRelease` creates
`DeskClock-v1.0.0-release.apk` using the existing signing configuration when available. The release
build shrinks code/resources, so it should also receive a launch and feature check on the device.
The project can build an unsigned release when signing configuration is absent; verify the [APK](../../../GLOSSARY.md#apk)'s
signature before treating it as an installable update. Do not regenerate an existing [signing key](../../../GLOSSARY.md#keystore)
as a build troubleshooting shortcut.

### Debug APK versus release APK

**APK** means **Android Package**: the file Android installs on a phone. Debug and release are
both APKs, prepared for different purposes. They contain the same DeskClock features and version,
but differ in development settings, optimization, and signing identity.

| | Debug APK | Release APK |
| --- | --- | --- |
| Filename | `DeskClock-v1.0.0-debug.apk` | `DeskClock-v1.0.0-release.apk` |
| Intended use | Development and testing | Everyday use and distribution |
| Debugging | Enabled, allowing development tools to inspect the running app | Disabled |
| Approximate 1.0.0 size | 12.2 MiB | 2.3 MiB |
| Optimization | Code/resource shrinking disabled | Unused code/resources removed and code optimized |
| Signing | Development key | Your protected release key, when configured |
| Application ID | `com.deskclock.app.debug` | `com.deskclock.app` |
| Installation and settings | Separate app with its own settings; can coexist with release | Updates the existing release app when signing identity matches and Android accepts the version |

A **signing key** provides the app's cryptographic identity. Android checks an update's signature
so another publisher cannot simply replace your installed app with their own version. Preserve
the existing release key securely: a filename change does not change that identity.

Use the **release APK for everyday use**, and the debug APK when investigating or testing changes.
“Release” describes how the file was built; it does **not** mean it has been published to an app
store. Store publication remains a separate pending activity tracked in Udyam #160.

Earlier debug copies used `DeskClock-v<version>.apk` without the `-debug` suffix. Starting with
this naming correction, root-level debug copies explicitly include `-debug`; release names remain
unchanged. Renaming a file changes neither its contents nor the installed app's version or settings.
The size figures above describe the verified 1.0.0 builds and can change in future versions.

### Phone verification for 1.0.0

1. Install the intended 1.0.0 APK deliberately; keep the old APK. Confirm the expected version
   and that an update to the release app preserves settings. A debug installation has separate settings.
2. Check portrait/landscape, a few wide and narrow fonts, 12/24-hour modes, and larger system font
   settings. Confirm that status labels and sun times remain readable, with no timezone suffix
   in 1.0.2 and AM/PM present in 12-hour mode.
3. Pick a city in another timezone. The large clock must stay on phone time; Sunset dimming and
   the day/night theme must follow that city's current sun times. Check a fixed schedule separately.
4. Load weather, then disconnect the network. The retained same-city sample must acquire a
   refresh-failure/age label. Change cities while offline: the old city's values must disappear.
5. Start searches in quick succession, edit the query while one is pending, and select a result.
   Verify that old results do not replace newer ones or reappear after selection.
6. Leave the app and return. The clock should immediately catch up, weather should refresh, and
   foreground keep-awake/dimming should still work. Inspect app resource/network behavior if
   confirming background suspension on the device; mathematical tests are not a battery measurement.
7. Toggle weather effects and try rain/snow/night conditions when available. Confirm visual motion
   and brightness. Do not change the phone's real clock merely to simulate weeks of device uptime.

## Settings, backup, recovery, and removal

Settings use Android **[SharedPreferences](../../../GLOSSARY.md#sharedpreferences)**, a private application file for small named values.
They include the selected city, clock font, background, blink mode, dimming window, brightness,
and 12/24-hour preference. The app's existing key names and [migrations](../../../GLOSSARY.md#migration) are retained, so a normal
same-identity update is intended to preserve them. Uninstalling the app or clearing its data can
erase them. Phone-side OS backup/transfer behavior is separate from Raksha; this review does not
claim a verified backup of the device's preferences.

Raksha's configured Mandala scope includes this source tree, local [Git](../../../GLOSSARY.md#git) history, and signing
files. Generated Gradle caches, build directories, and APKs are excluded. That backup can help
rebuild an app; it does not collect the phone's live settings. The move from `/home/k1ba/android-apps`
is documented in the [workspace guide](../README.md#backup-restore-and-removal). Older [snapshots](../../../GLOSSARY.md#snapshot)
use the old path. Select an explicit verified full snapshot ID and inspect its contents before
recovery rather than assuming `latest` contains the desired location and signing files.

For source recovery, restore into a separate private directory first. Preserve `release.keystore`
and `keystore.properties` with their owner-only [permissions](../../../GLOSSARY.md#permissions) and verify that the SDK path in
`local.properties` matches the recovery machine. Build, verify the APK identity/signature, and test
before replacing a known-good installation. Source [commits](../../../GLOSSARY.md#commit) alone cannot recover ignored signing
material. No commit, push, release publication, or phone installation is part of this review.

To retire the app, remove it on the phone separately from deleting its source on Yantra. Preserve
source and signing material if future updates or recovery matter. Other Android projects share
the SDK and JDK, so removing DeskClock is not a reason to delete those tools.

## Troubleshooting

- **Clock runs but weather is unavailable:** check connectivity and selected city. Weather failure
  does not require resetting all settings or granting location permission.
- **Weather looks old:** read its age/failure notice. Same-city readings are retained intentionally;
  selecting a new city clears them, and fresh data requires a successful request.
- **Sunset mode differs from the wall clock:** check the selected city's timezone. The clock and
  fixed schedule use phone time; sun-based mode uses the selected city's sun times.
- **New APK will not update the existing app:** distinguish debug and release application IDs,
  versionCode, and signing [certificate](../../../GLOSSARY.md#certificate). Do not uninstall and lose settings just to bypass a signature
  mismatch; first identify which package and key produced the APK.
- **Gradle says a library is unavailable offline:** this means its local cache is incomplete, not
  that the app code necessarily has a compilation defect. Download the named existing dependency
  through the user-run Gradle task and rerun the check.
- **The display is too bright or warm:** use the existing dark/black background, dimming, and effects
  settings as appropriate. Keep-awake is intentional; drift and external power do not remove display
  wear or energy use.

## Build verification (2026-11-06)

The final 1.0.0 debug and release builds passed offline using the existing dependency versions.
All 14 unit tests passed. Android lint reported zero errors and eight warnings: five
available-dependency-update notices, the existing orientation-policy warning, the redundant
minimum-SDK resource qualifier, and the existing monochrome-icon suggestion. These warnings
were not hidden or represented as fixed.

The release APK verifies with Android's signing tool, reports application ID `com.deskclock.app`,
version name `1.0.0`, version code `12`, and uses the same signing certificate as the retained
0.9.0 release APK. Its SHA-256 is `8ddeab49e1ddbd9b36d81b124323a59e348b65e4575adfcf54df43592283ac55`. The debug APK uses the separate `.debug` application ID.

The expanded guide and its glossary links render through Yukti. Udyam #158 records the
implemented and automatically verified corrections; #159 was completed after the user reported
successful physical-phone verification on 2026-11-06. No phone installation, Git commit, push, or GitHub release publication was performed.
