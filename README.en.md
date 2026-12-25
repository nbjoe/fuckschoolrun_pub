> [!WARNING]
> **Updates are paused. I do not recommend using this app at this time.**
>
> When I used this app for a campus run, 运动世界 detected it and invalidated the distance I ran.
>
> Until I find a solution, I advise against using this app for campus runs.

# SchoolRun

[![GitHub stars](https://img.shields.io/github/stars/nbjoe/fuckschoolrun_pub?style=for-the-badge&logo=github)](https://github.com/nbjoe/fuckschoolrun_pub/stargazers)
[![GitHub downloads](https://img.shields.io/github/downloads/nbjoe/fuckschoolrun_pub/total?style=for-the-badge)](https://github.com/nbjoe/fuckschoolrun_pub/releases)
[![GPLv3 License](https://img.shields.io/badge/license-GPLv3-blue?style=for-the-badge)](https://www.gnu.org/licenses/gpl-3.0.html)

An independently maintained Android mock-location, route simulation and NFC utility project for Android 9 and later.

## Location diagnostics (since v1.2)

Open My → Settings → Location diagnostics or use the route simulation menu. Enable recording before reproducing a problem. Export a text report with timing statistics and the latest 100 events before switching diagnostics off or exiting the process. Reports omit coordinates, routes and API keys. Recording is off by default.

A long interval exceeds both one second and three times the configured interval. A successful GPS write only confirms that the system call succeeded. Missing satellite callbacks alone cannot establish weak reception.

## Install the public build and set up maps

Download the public APK from [GitHub Releases](https://github.com/nbjoe/fuckschoolrun_pub/releases).

**The public build ships with an empty Baidu Maps AK. Supply your own Android SDK AK to use the Baidu basemap, map-based route drawing, and Baidu location.**

1. Open **My → AK settings** and copy the installed APK's signing **SHA‑1** and **package name**.
2. Create an **Android SDK** AK in the Baidu Maps console. Register the copied values as the release SHA‑1 and package name, and enable the Android Map and Location SDKs. [Baidu setup guide](https://lbsyun.baidu.com/docs/guide?title=android-guide%2Fcreate-project%2Fak)
3. Save the AK in **AK settings**, force-stop the app, and reopen it.

Place search uses Baidu POI search. Enable it for your Android AK and submit the query with the search key. Routes and NFC presets are local.

## Features

- Map drawing, movement recording with elevation, and local route import and export
- Speed-based route playback with elevation and configurable elevation error; remembers speed, loop count and recent route
- NFC tools are untested. Treat them as unavailable.
- An entry in the My tab to open the GitHub repository for source code, releases, and issues

## Local Configuration

Builds use the public profile by default. Select `-PschoolRunBuild=private` for a personal build with your own AK in the Git-ignored `local.private.properties` file.

```properties
MAPS_API_KEY=
MAPS_SAFE_CODE=SHA1;io.github.nbjoe.schoolrun
```

Current package name:

```text
io.github.nbjoe.schoolrun
```

## Build Guide

- [Build guide](./docs/build-guide.md)
- [Changelog](./CHANGELOG.md)

## Disclaimer

This project is provided only for lawful development, debugging, learning and research.

- Do not use it for cheating, bypassing platform rules, impersonating third-party apps or any illegal purpose.
- Users are solely responsible for the consequences of their own usage.
- Maintainers are not liable for direct or indirect loss caused by misuse.

## License

- `GPL-3.0-only`

## Upstream and Maintenance

[nbjoe](https://github.com/nbjoe) maintains this repository independently. The current version is based on [commit `f0d82ef` of Acooldog/fuckschoolrun](https://github.com/Acooldog/fuckschoolrun/commit/f0d82ef6b48fb2be64eb304483926a34a2096695), which evolved from [ZCShou/GoGoGo](https://github.com/ZCShou/GoGoGo).

This repository preserves upstream copyright notices and continues to use the [GPL-3.0-only license](./LICENSE). The history before this derivative is available in the [upstream repository](https://github.com/Acooldog/fuckschoolrun).
