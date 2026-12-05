#!/bin/sh
# For standard Linux/macOS Android builds, install Rust Android targets first.
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
for pair in 'arm64-v8a aarch64-linux-android' 'armeabi-v7a armv7-linux-androideabi' 'x86 i686-linux-android' 'x86_64 x86_64-linux-android'; do
    set -- $pair
    cargo build --manifest-path "$PROJECT_DIR/terminal-emulator/src/main/rust/Cargo.toml" --release --target "$2" --locked
    mkdir -p "$PROJECT_DIR/terminal-emulator/src/main/rust/prebuilt/$1"
    cp "$PROJECT_DIR/terminal-emulator/src/main/rust/target/$2/release/libtermux_pty.a" "$PROJECT_DIR/terminal-emulator/src/main/rust/prebuilt/$1/"
done
