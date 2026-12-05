#!/bin/sh
# Build from source on ARM64 Termux using NDK headers/stubs and the Termux host compiler.
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
: "${TERMUX_RUST_ROOT:?Set TERMUX_RUST_ROOT to the extracted usr directory of the Rust toolchain}"
: "${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME to Android NDK r26 or newer}"
: "${TERMUX_PATCHELF:?Set TERMUX_PATCHELF to the patchelf executable}"
TERMUX_PREFIX=${TERMUX_PREFIX:-/data/data/com.termux/files/usr}
NDK_SYSROOT="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/sysroot"
export PATH="$TERMUX_PREFIX/bin:/system/bin${PATH:+:$PATH}"
export LD_LIBRARY_PATH="$TERMUX_RUST_ROOT/lib${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
RUST_DIR="$PROJECT_DIR/terminal-emulator/src/main/rust"
mkdir -p "$RUST_DIR/prebuilt/arm64-v8a"
"$TERMUX_RUST_ROOT/bin/rustc" --sysroot "$TERMUX_RUST_ROOT" --edition=2021 --crate-name termux_pty --crate-type staticlib -C panic=abort -C opt-level=s "$RUST_DIR/src/lib.rs" -o "$RUST_DIR/prebuilt/arm64-v8a/libtermux_pty.a"
for module in terminal-emulator termux-shared native-entrypoint; do
    mkdir -p "$PROJECT_DIR/$module/src/main/jniLibs/arm64-v8a"
done
# Explicit NDK target avoids linking against private Termux libraries in the application.
clang --target=aarch64-linux-android26 --sysroot="$NDK_SYSROOT" -fuse-ld=lld -L"$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/lib/clang/17/lib/linux/aarch64" -shared -fPIC -Os -Wall -Wextra -Werror -Wl,-soname,libtermux.so "$PROJECT_DIR/terminal-emulator/src/main/jni/termux.c" "$RUST_DIR/prebuilt/arm64-v8a/libtermux_pty.a" -o "$PROJECT_DIR/terminal-emulator/src/main/jniLibs/arm64-v8a/libtermux.so"
clang++ --target=aarch64-linux-android26 --sysroot="$NDK_SYSROOT" -fuse-ld=lld -L"$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/lib/clang/17/lib/linux/aarch64" -shared -fPIC -Os -nostdlib++ -isystem "$NDK_SYSROOT/usr/include/c++/v1" -Wl,-soname,liblocal-socket.so "$PROJECT_DIR/termux-shared/src/main/cpp/local-socket.cpp" "$NDK_SYSROOT/usr/lib/aarch64-linux-android/libc++_static.a" "$NDK_SYSROOT/usr/lib/aarch64-linux-android/libc++abi.a" -llog -o "$PROJECT_DIR/termux-shared/src/main/jniLibs/arm64-v8a/liblocal-socket.so"
clang++ --target=aarch64-linux-android26 --sysroot="$NDK_SYSROOT" -fuse-ld=lld -L"$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/lib/clang/17/lib/linux/aarch64" -shared -fPIC -Os -nostdlib++ -isystem "$NDK_SYSROOT/usr/include/c++/v1" -Wl,-soname,libnative-entrypoint.so "$PROJECT_DIR/native-entrypoint/src/main/jni/main.cpp" -llog -landroid -ldl -o "$PROJECT_DIR/native-entrypoint/src/main/jniLibs/arm64-v8a/libnative-entrypoint.so"

for module in terminal-emulator termux-shared native-entrypoint; do
    for library in "$PROJECT_DIR/$module/src/main/jniLibs/arm64-v8a/"*.so; do
        "$TERMUX_PATCHELF" --remove-rpath "$library"
    done
done
