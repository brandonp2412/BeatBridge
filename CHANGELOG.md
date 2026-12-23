# Changelog

All notable changes to BeatBridge are documented here.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.89] - 2026-12-23

Light and dark launcher icons ship, and CI moves to the standard release flow with the binary verifier as the gate.

## [1.0.88] - 2026-12-08

BeatBridge now opens your apps and starts playback once per Bluetooth connection, even if Android reports the connection more than once.
If the device disconnects during the delay, the remaining app launches and playback are cancelled.

## [1.0.87] - 2026-11-26

### Changed
- fix(android): load installed music apps off the main thread

## [1.0.86] - 2026-11-15

### Changed
- fix(android): disable ABI splits for Play app bundles

## [1.0.85] - 2026-11-07

### Changed
- fix(android): optimize release and handle system insets
- build(android): upgrade AGP and enforce reproducible releases

## [1.0.84] - 2026-11-02

### Changed
- chore: scrub private verification artifacts [skip ci]

## [1.0.83] - 2026-11-01

### Changed
- fix(android): normalize companion callbacks verified on Samsung
- fix(android): handle restricted foreground service starts
- docs: remove internal device reference from changelog
- docs: remove internal device identifiers from public text

## [1.0.82] - 2026-10-30

### Changed
- ci: validate main pushes and require manual releases
- merge: reconcile cross-host project histories
- chore: remove redundant main window background (#31)
- chore: prune no-op search listener callbacks (#30)
- chore: remove duplicate companion association check (#28)
- chore: remove unused launch notification channel (#27)
- chore: deduplicate identical Android launcher icons (#26)
- chore: drop redundant empty selected-device guard (#29)
- chore: remove unused device-configure callback default (#24)
- chore: remove unused color resources (#21)
- chore: remove unused View import (#22)
- chore: remove unused app-launch return values (#23)
- chore: remove redundant companion support precondition (#25)
- Show upgrade changelog snackbar no more than every 14 days
- chore: upgrade Android tooling and libraries
- chore: stop tracking Serena project files

## [1.0.81] - 2026-10-12

### Changed
- Merge remote-tracking branch 'origin/main' into integrate/play-audit-beatbridge-20261011
- fix(android): avoid crashes when no browser handles links
- fix(ci): respect fortnightly release gate for checks
- feat(l10n): complete European Portuguese localization
- feat(l10n): complete Ukrainian localization
- feat(l10n): complete Malay localization
- fix: avoid repeated notification permission prompts
- feat(l10n): complete Persian localization
- feat(l10n): complete Urdu localization
- feat(l10n): complete Bengali localization
- feat(l10n): complete Italian localization
- feat(l10n): complete Dutch localization
- feat(l10n): complete Polish localization
- feat(l10n): complete Thai localization
- feat(l10n): complete Turkish localization
- feat(l10n): complete Indonesian localization
- feat(l10n): complete Russian localization
- feat(l10n): complete Arabic localization
- ci: release on a fortnightly cadence

## [1.0.80] - 2026-09-27

### Changed
- feat(l10n): complete Hindi localization

## [1.0.79] - 2026-09-27

### Changed
- feat(l10n): complete Traditional Chinese localization

## [1.0.78] - 2026-09-27

### Changed
- feat(l10n): complete Simplified Chinese localization

## [1.0.77] - 2026-09-27

### Changed
- feat(l10n): complete Korean localization

## [1.0.76] - 2026-09-27

### Changed
- feat(l10n): complete Japanese localization

## [1.0.75] - 2026-09-27

### Changed
- feat(l10n): complete German localization

## [1.0.74] - 2026-09-26

### Changed
- feat(l10n): complete French localization

## [1.0.73] - 2026-09-26

### Changed
- fix: localize default status and stabilize UI test

## [1.0.72] - 2026-09-25

### Changed
- fix(play): use accepted Vietnamese listing locale

## [1.0.71] - 2026-09-24

### Changed
- Add in-app language switcher

## [1.0.70] - 2026-09-24

### Changed
- feat(l10n): add Thai Ukrainian Czech and Romanian (#19)

## [1.0.69] - 2026-09-23

### Changed
- Merge pull request #18 from brandonp2412/prompta-beatbridge-translations-20260924
- feat(l10n): add Arabic Hindi Vietnamese and Traditional Chinese

## [1.0.68] - 2026-09-23

### Changed
- Merge pull request #17 from brandonp2412/prompta-beatbridge-translations-20260924
- feat(l10n): localize Polish Turkish and Dutch store listings
- feat(l10n): add Polish Turkish and Dutch
- feat(l10n): add more localized Play Store listings
- feat(l10n): add Italian Korean Russian and Indonesian
- feat(l10n): localize Play Store listing
- feat(l10n): add Portuguese Japanese and Chinese translations
- feat(l10n): add core German Spanish and French translations

## [1.0.67] - 2026-09-23

### Changed
- Match GitHub download badge to F-Droid style

## [1.0.66] - 2026-09-18

### Changed
- docs: make README copy more natural
- Update README.md
- docs: improve user-facing README assets
- Remove slop from release bodies

## [1.0.65] - 2026-09-18

### Changed
- docs: sync app icon artwork
- docs: simplify user-facing README

## [1.0.64] - 2026-09-18

### Changed
- Use pulse icon on main

## [1.0.63] - 2026-09-18

### Changed
- Merge companion-device reliability fix
- Revert "ci: add temporary signed branch build"
- ci: add temporary signed branch build
- fix: guard companion APIs by platform level
- fix: use Android 16 companion presence events
- chore: remove temporary validation note
- test: cover duplicate companion connection events
- feat: declare companion-device wake privileges
- feat: associate selected devices for reliable wakeups
- feat: handle companion device wakeups in monitor service
- feat: revive monitor from companion presence
- fix: keep companion support compatible with Android 12+
- feat: add companion device association support
- chore: add issue 15 validation note

## [1.0.62] - 2026-09-18

### Changed
- Refresh main screen visual hierarchy

## [1.0.61] - 2026-09-10

### Changed
- Fix duplicate app picker entries

## [1.0.60] - 2026-09-10

### Changed
- Fix per-device app overrides

## [1.0.59] - 2026-09-10

### Changed
- Keep Bluetooth monitor sticky

## [1.0.58] - 2026-09-10

### Changed
- Guard Bluetooth monitor startup permission

## [1.0.57] - 2026-09-10

### Changed
- Allow Bluetooth use without notifications

## [1.0.56] - 2026-09-10

### Changed
- Merge remote-tracking branch 'origin/main'
- Preserve existing BeatBridge worktree fixes

## [1.0.55] - 2026-09-10

### Changed
- Fix background app launches on modern Android

## [1.0.54] - 2026-09-10

### Changed
- Require overlay permission before app auto-launch

## [1.0.53] - 2026-09-09

### Changed
- Flatten app selection flow

## [1.0.52] - 2026-09-08

### Changed
- Remove redundant screenshot test comments

## [1.0.51] - 2026-09-08

### Changed
- Remove redundant fastlane comments

## [1.0.50] - 2026-09-07

### Changed
- Flatten device connection filtering

## [1.0.49] - 2026-09-06

### Changed
- test: assert displayed status behavior

## [1.0.48] - 2026-09-05

### Changed
- ci: migrate release pipeline to main
- ci: target main branch for Play metadata sync
- chore: reconcile master history into main
- ci: fix hardened VirusTotal release update [skip ci]
- ci: fix release version continuity

## [1.0.47] - 2026-09-03

### Changed
- ci: harden GitHub Actions

## [1.0.46] - 2026-09-01

### Changed
- fix: restore reproducible F-Droid releases
- ci: preserve secure Play metadata credentials
- Fix linting errors
- ci: sync Play metadata automatically
- ci: move release pipeline to main

## [1.0.44] - 2026-08-27

### Changed
- Harden release pipeline and Bluetooth monitor state
- Sync Google Play store metadata automatically (#10)
- Setup automated e2e and screenshot tests

## [Unreleased]

### Changed
- Allow multi-select and configure delay
- Add adi-registration.properties

## [1.0.26] - 2026-04-26

### Changed
- Add "Play on any bluetooth device" toggle
- Fix music app not launching

## [1.0.25] - 2026-04-04

### Changed
- Fix music app not launching

## [1.0.24] - 2026-04-04

### Changed
- Fix pixelated looking notification icon
- Improve list performance
- Upgrade kotlin to 9.0.1
- Remove redundant qualifiers
- Suppress warnings for query all apps & foreground service
- Clean up BluetoothMonitorService.kt

## [1.0.23] - 2026-04-02

### Changed
- Update screenshots

## [1.0.22] - 2026-04-01

### Changed
- Add FUNDING.yml

## [1.0.21] - 2026-04-01

### Changed
- Fix f-droid issue

## [1.0.20] - 2026-04-01

### Changed
- Automatically start beatbridge on reboot
- Change persistent notification
- Allow selecting music app
- Sign release APKs with keystore from GitHub secrets
- Trigger tag and release automatically

## [1.0.0] - 2024-01-01

### Added
- Select any paired Bluetooth device as the auto-play trigger
- Foreground service monitors for Bluetooth ACL connection events
- Automatically dispatches `MEDIA_PLAY` key event to the active media session on connect
- Persistent selected-device preference across app restarts
- Status label shows the currently watched device name
- Empty-state message when no paired devices are found
- Supports Android 8.0 (API 26) through Android 15 (API 36)
- Handles runtime Bluetooth permissions for Android 12+ and notification permission for Android 13+
