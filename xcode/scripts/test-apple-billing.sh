#!/bin/sh
# Build KeyVaultShared, generate strings, and run generate-projects.sh before this script.
set -eu
cd "$(dirname "$0")/../.."
xcodebuild -project macosApp/KeyVault.xcodeproj \
  -scheme 'KeyVault Billing Tests' -destination 'platform=macOS' \
  -parallel-testing-enabled NO -test-timeouts-enabled YES \
  -default-test-execution-time-allowance 30 -maximum-test-execution-time-allowance 60 test "$@"
