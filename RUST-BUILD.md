# Build and native implementation

Termux+ is based on Termux-Monet commit `8f19256797216b4b2f73803c268b5e115711a6b7`. This guide describes the source in this repository; it does not depend on files from the developer's parent workspace.

## Requirements

- OpenJDK 17
- Android SDK Platform 34 and Build Tools 34.0.0
- Android NDK 26.3.11579264
- Rust stable and Cargo, with the Android targets listed below
- Linux or macOS for the standard multi-ABI build

Install the Rust targets and Android SDK packages:

```sh
rustup target add aarch64-linux-android armv7-linux-androideabi i686-linux-android x86_64-linux-android
sdkmanager --install "platforms;android-34" "build-tools;34.0.0" "ndk;26.3.11579264"
sdkmanager --licenses
```

Set `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) to the SDK location. The Gradle wrapper downloads Gradle 8.8 and the project uses Android Gradle Plugin 8.5.0.

## Standard Linux/macOS build

From the repository root, run:

```sh
cargo test --manifest-path terminal-emulator/src/main/rust/Cargo.toml --locked
./gradlew test
./gradlew :app:assembleRelease
```

The Gradle task builds Rust static libraries for all four Android ABIs before the NDK builds the native libraries. Release APKs are written under `app/build/outputs/apk/release/`; split APKs are generated for supported ABIs along with a universal APK. The universal APK includes all configured native ABIs.

The GitHub Actions build workflow installs the same SDK/NDK and Rust targets. This standard multi-ABI path should be verified by CI on the new repository before distributing artifacts.

## Optional ARM64 build from Termux

On ARM64 Termux, install or provide a Rust toolchain, Android NDK r26b, `patchelf`, Java 17, Gradle's required Android SDK packages, and the Termux Clang tools. Set these environment variables to the local toolchain locations:

- `TERMUX_RUST_ROOT`: Rust toolchain `usr` directory containing `bin/rustc` and its sysroot.
- `ANDROID_NDK_HOME`: NDK r26b directory.
- `TERMUX_PATCHELF`: path to the `patchelf` executable.
- `TERMUX_AAPT2` (optional): path to an `aapt2` executable if Gradle's bundled one cannot run on the device.

Then run:

```sh
TERMUX_RUST_ROOT=/path/to/rust/usr \
ANDROID_NDK_HOME=/path/to/android-ndk-r26b \
TERMUX_PATCHELF=/path/to/patchelf \
sh tools/build-termux-arm64.sh
```

The script builds native libraries from source and invokes the Gradle wrapper with the ARM64-only local-native mode. It does not install the APK or alter existing Termux data. The `universal` output in this mode contains ARM64 only.

## Native code and validation

Rust implements PTY resizing, EINTR-aware child waiting, and file descriptor closing. The existing Java JNI API and `libtermux` name remain unchanged. The C bridge still handles fork/exec and UTF-8 mode setup; local sockets and the native Activity entrypoint remain C++.

Rust unit tests cover child exit/signal status, overflow handling and invalid PIDs. `tools/test-native.py` exercises a built ARM64 `libtermux.so`; `tools/JniSmoke.java` exercises the Java-to-JNI-to-C/Rust path on a compatible host. These checks do not replace Android installation, startup, UI or session-switching tests. The latest UI changes still need on-device regression testing.

## APK signing and package identity

Debug and release build types currently use the upstream publicly shared test signing key. Do not treat these APKs as production releases or as signed with a private Termux+ key. The application ID is `com.termux`, so it cannot coexist with another installation using that ID; update compatibility depends on matching signing certificates. Back up terminal data before changing APKs.
