#!/usr/bin/env bash
# Prints the version the next release will publish.
set -euo pipefail
cd "$(dirname "$0")/.."
base=$(sed -n 's/^versionBase=//p' version.properties)
code=$(sed -n 's/^versionCode=//p' version.properties)
tagged=$(git tag --list "v$base.*" | sed "s/^v$base\.//" | grep -E '^[0-9]+$' | sort -n | tail -n 1 || true)
(( ${tagged:-0} > code )) && code=$tagged
echo "$base.$((code + 1))"
