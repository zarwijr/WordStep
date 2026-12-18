#!/usr/bin/env bash
# Optional wrapper; the documented Gradle command works without this script.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
exec ./gradlew :app:testDebugUnitTest \
    --tests 'com.nhom3.wordstep.data.content.VocabularyCatalogTest' "$@"
