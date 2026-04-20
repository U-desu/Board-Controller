## Why

Current slide control during presentations is inconvenient and inconsistent. We need a lightweight, local-first MVP that prioritizes stable page turning over feature breadth so it can be used reliably in real talks and demos now.

## What Changes

- Build an Android-to-macOS local remote flow over Wi-Fi + WebSocket for slide paging only.
- Limit scope to the scenario where PowerPoint or Keynote is already open and focused.
- Add simple gesture-to-command mapping from Android swipe events to `next` and `prev`.
- Add command debouncing and duplicate suppression to reduce accidental multiple page turns.
- Add clear connection-state UI on Android (`connecting`, `connected`, `disconnected`) with a basic reconnect action.
- Add a macOS input simulation adapter that sends left/right key events with required system permission guidance.
- Define an extensible message envelope so future modes can be added without breaking MVP behavior.

## Capabilities

### New Capabilities
- `presentation-remote-mvp`: Local Wi-Fi slide paging between Android and macOS with WebSocket transport, swipe command mapping, debouncing, connection state visibility, and macOS key event simulation.

### Modified Capabilities
- None.

## Impact

- Affected systems: Android app (gesture, transport, UI state), macOS listener/service (WebSocket handling and key injection).
- External dependencies: WebSocket libraries on Android/macOS runtime, macOS accessibility/input permissions.
- User impact: improves reliability for local self-use testing while keeping architecture open for future control modes.
