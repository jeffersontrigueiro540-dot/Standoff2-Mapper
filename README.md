# Standoff2 Mapper — Input Engine 2.0

Android input mapper experiment focused on keyboard/mouse-to-touch controls.

## Architecture update

The original prototype used AccessibilityService `dispatchGesture` and global key filtering. That route is inconsistent across games and Android vendor builds. Version 2.0 adds a Shizuku UserService backend:
- Shizuku authorization (no root; wireless debugging/ADB starts Shizuku).
- Shell-identity input reader using `getevent -lt`.
- Physical `KEY_2` / `KEY_KP2` detection with repeat/debounce handling.
- Touch swipe injection through Android's `input swipe` command.
- Adjustable start/end screen percentages and gesture duration.
- Test gesture, start/stop controls and status reporting.

## Setup

1. Install and open Shizuku.
2. Enable Developer options and Wireless debugging.
3. In Shizuku, pair using the pairing notification/code, then tap Start.
4. Open Standoff Mapper and tap **Conectar e autorizar**.
5. Set the swipe start/end positions over the game's weapon-switch HUD.
6. Tap **Testar gesto agora** to validate the coordinates.
7. Tap **Iniciar mapeamento**, open the game and press physical 2.
8. Stop mapping before leaving the game.

## Current scope (2.0 foundation)

Implemented in this build: Shizuku connection and permission request, shell UserService, getevent-based key-2 reader, swipe injection, configurable coordinates, test and status UI.

Not yet implemented: full visual HUD editor with draggable markers, arbitrary key/button binding editor, mouse cursor/relative-look mapping, multi-touch joystick/camera engine, per-game profile manager, macro/sequence editor, controller axis calibration, on-device compatibility matrix and automatic game detection. These are planned as separate tested modules rather than fake UI toggles.

## Important compatibility and safety notes

- Shizuku must be running; after a reboot it generally needs to be started again.
- Android firmware may restrict shell access to input devices. The app status will report if the reader exits or fails.
- The current input reader recognizes Linux key names `KEY_2` and `KEY_KP2`. Some keyboards expose different key codes/layouts; device-specific support needs real-device diagnostics.
- Screen coordinates are calculated from the current display size. Recalibrate after rotating or changing display resolution.
- Games may restrict remapped/injected input. This project does not bypass anti-cheat and cannot promise that use is permitted or ban-proof. Check the game's rules and test offline/training first.
- CI build success verifies compilation only. It does not replace testing on a physical Samsung/Android device with Shizuku and a connected keyboard/mouse.

## Build

GitHub Actions runs `gradle assembleDebug` on pushes to `main` and publishes the debug APK as an artifact.
