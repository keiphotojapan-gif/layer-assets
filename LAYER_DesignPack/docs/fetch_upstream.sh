#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p upstream/filament-v1.81.1 upstream/compose-samples
# Public reference source only, deliberately outside app/src/main. Do not paste or execute automatically.
F='https://raw.githubusercontent.com/google/filament/v1.81.1'
curl --fail --location --retry 2 "$F/android/filament-utils-android/src/main/java/com/google/android/filament/utils/ModelViewer.kt" -o upstream/filament-v1.81.1/ModelViewer.kt
curl --fail --location --retry 2 "$F/LICENSE" -o upstream/filament-v1.81.1/LICENSE
# A public Compose sample: retain copyright headers and its Apache license. Pin commit for reproducibility.
C='https://raw.githubusercontent.com/android/compose-samples/ee198110d8a7575da281de9bd0f84e91970468ca'
curl --fail --location --retry 2 "$C/LICENSE" -o upstream/compose-samples/LICENSE
curl --fail --location --retry 2 "$C/Jetchat/app/src/main/java/com/example/compose/jetchat/components/AnimatingFabContent.kt" -o upstream/compose-samples/AnimatingFabContent.kt
printf 'Downloaded public reference sources. Review before adapting.\n'
