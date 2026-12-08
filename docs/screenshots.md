# Automated screenshot suite

The E2E GitHub Actions job runs the real Android application in an isolated
emulator and captures twelve screens on phone, 7-inch and 10-inch displays, in
light and dark themes. Pushes to `main` publish them to the
[screenshot gallery](https://brandonp2412.github.io/BeatBridge/screenshots/).
The four store listing images are the light phone captures.

The screens cover empty and populated device lists, single and full-list
selections, any-device mode, launch delay, app selection, language picker,
per-device settings, ask on connection, equalizer and What's New. Bluetooth
devices in the first four captures are fictional fixtures; the equalizer
reflects the emulator's actual audio capabilities.

Run `bash .github/scripts/run-e2e.sh` against a disposable Android emulator
(set `ANDROID_SERIAL` if a phone is also connected). `ARTIFACTS_DIR` overrides
the default `artifacts` output folder. Never run the fixture on a personal device.
