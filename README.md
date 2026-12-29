# Standoff Mapper

A configurable Android keyboard/mouse-to-touch mapper for Standoff 2 and other touch-first games.

## Important project direction

This project is no longer a hard-coded "press 2 to swipe" utility. The key is chosen by the user in the in-game HUD editor. A placed control can be bound to a physical keyboard key or supported mouse button; the mapped action is determined by the control type and its position.

## Engine foundation

The current alpha is based on the Apache-2.0-licensed KeySync project by aka-munan, with package/app integration changes. See `LICENSE-KEYSYNC`. It provides a Shizuku-backed input injection path, a floating HUD editor, key learning, WASD movement, pointer capture/shooting mode, and per-game saved button layouts. This is a foundation, not a claim of full feature parity with commercial products.

## Planned feature parity

- Tap, hold, toggle and swipe controls.
- Draggable, resizable on-screen HUD controls.
- Assign any supported keyboard key and mouse button (not a fixed key).
- WASD virtual joystick and camera/free-look mode.
- Mouse aim with independent X/Y sensitivity and smoothing.
- Multiple game profiles and saved layouts.
- Combo/chord bindings, action layers and scene profiles.
- Macro sequences with explicit delays and safe repeat controls.
- Mouse wheel and extra mouse buttons where Android exposes them.
- Diagnostics for connected input devices, permission state and injection failures.
- Import/export of profiles.

Some advanced actions depend on Android firmware, Shizuku access and the physical input device. No app can guarantee every mouse/keyboard feature works on every Android build. This project does not implement anti-cheat evasion or promise ban immunity; check the game's rules before using input remapping or macros.

## Build

CI builds the debug APK with Java 17, Android Gradle Plugin 8.7.3 and Gradle 8.9:
`gradle assembleDebug`

## Setup

1. Install and start Shizuku (Android 11+ can pair using Wireless debugging).
2. Open Standoff Mapper and grant Shizuku permission.
3. Grant display-over-other-apps permission.
4. Add Standoff 2 from the game list and launch the overlay.
5. Open the floating editor, add controls, drag them onto the matching game buttons, and press a physical key/button to bind it.
6. Save the layout and test each mapping in training mode.

## Attribution

The input engine and UI foundation incorporate code from [KeySync](https://github.com/aka-munan/keysync), Copyright its contributors, under the Apache License 2.0. The license is included as `LICENSE-KEYSYNC`.
