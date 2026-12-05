#!/bin/sh
set -eu

PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
BUILD_VARIANT=${TERMUX_BUILD_VARIANT:-Release}

case "$BUILD_VARIANT" in
    Debug|Release) ;;
    *) echo "TERMUX_BUILD_VARIANT must be Debug or Release" >&2; exit 1 ;;
esac

: "${TERMUX_RUST_ROOT:?Set TERMUX_RUST_ROOT to the extracted usr directory of the Rust toolchain}"
: "${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME to Android NDK r26 or newer}"
: "${TERMUX_PATCHELF:?Set TERMUX_PATCHELF to the patchelf executable}"

sh "$PROJECT_DIR/tools/build-native-termux.sh"
cd "$PROJECT_DIR"

set -- -PtermuxLocalNative
if [ -n "${TERMUX_AAPT2:-}" ]; then
    set -- "$@" "-Pandroid.aapt2FromMavenOverride=$TERMUX_AAPT2"
fi

exec sh ./gradlew --no-daemon "$@" ":app:assemble$BUILD_VARIANT"
