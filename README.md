# Termux+

Termux+ is a fork of Termux:Monet with customizable session tabs, compact header controls, and partial Rust/JNI integration.

Based on [Termux:Monet](https://github.com/Termux-Monet/termux-monet), which is based on [Termux](https://github.com/termux/termux-app).

Current source version: `0.119.0-b1+plus`.

## Project status

This is an experimental fork. The source has built locally and the Rust/JNI path has passed native smoke checks. The latest Android UI changes have not yet completed on-device regression testing, and no performance improvement has been measured. Treat generated APKs as test builds.

## Features

- Adjustable session header height from 20 to 80 dp, with Settings, Keyboard, New and Kill controls.
- Session tabs with fit-name or custom-width modes, active-session highlighting, and horizontal scrolling.
- Rust implements PTY resize, child wait and file descriptor close operations through the existing JNI/C bridge. Other native components remain C/C++.
- Existing Termux:Monet features, project notices and license files are retained.

## Important installation note

The Android application ID remains `com.termux`. Termux+ therefore cannot be installed alongside another app using that ID. APK signatures also determine whether an existing installation can be updated. Back up terminal data before changing builds. The repository's debug/test signing key is publicly shared upstream and is not a private production release key.

## Build

See [RUST-BUILD.md](RUST-BUILD.md) for a clean Linux/macOS build and the optional ARM64 Termux build. Generated APKs and local signing files should stay out of Git.

## Attribution and license

Termux+ is based on Termux:Monet and Termux. Upstream documentation and credits are preserved in [README-UPSTREAM.md](README-UPSTREAM.md); the original license and copyright notices remain in the repository. The upstream README contains links for upstream releases, not Termux+ downloads.
