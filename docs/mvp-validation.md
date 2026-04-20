# MVP Validation Notes

This document tracks validation for OpenSpec tasks 5.1, 5.2, and 5.3.

## 5.1 LAN connection, reconnection, and status transitions

### Steps

1. Start listener: `python3 mac-listener/server.py`.
2. Launch Android app and set endpoint to `ws://<mac-lan-ip>:8765`.
3. Confirm UI state transitions:
   - `CONNECTING` during initial connection.
   - `CONNECTED` after socket opens.
   - `DISCONNECTED` when listener stops.
4. Tap `Reconnect` and verify it returns to `CONNECTED` after listener restarts.

### Expected

- UI always reflects current connection state.
- Commands are blocked when state is disconnected.

## 5.2 Debounce and dedupe behavior

### Steps

1. Perform rapid repeated swipe gestures in same direction.
2. Confirm Android logs show `Debounced <type>` within 300 ms window.
3. Resend same command ID intentionally (or replay packet) from test client.
4. Confirm mac listener returns ACK with `status=duplicate` and does not inject second key event.

### Expected

- First command executes; rapid duplicates are filtered.
- Duplicate IDs never trigger repeated key injection.

## 5.3 Foreground presentation behavior and prerequisites

### Steps

1. Open PowerPoint or Keynote and enter slideshow mode.
2. Keep presentation window focused.
3. Send `next` and `prev` via swipe and fallback buttons.
4. Remove focus (switch app) and verify behavior does not claim guaranteed paging.

### Expected

- Paging works when presentation app is foreground and focused.
- Requirement is documented: app must already be open and focused.

## Known Prerequisites

- Same LAN for Android and macOS.
- macOS Accessibility permission granted.
- Listener process remains running during remote control.
