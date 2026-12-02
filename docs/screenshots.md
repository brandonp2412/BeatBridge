# Automated screenshot suite

The E2E GitHub Actions job runs the real Android application in an isolated
emulator and uploads twelve named screenshots separately from four curated
store listing images. It covers empty and populated device lists, single and
full-list selections, any-device mode, launch delay, app selection,
language picker, per-device settings, ask on connection, equalizer and
What's New. Bluetooth devices in the original four captures are fictional
fixtures; the equalizer reflects the emulator's actual audio capabilities.

Run `bash .github/scripts/run-e2e.sh` against a disposable Android emulator.
Never run the fixture on a personal device.
