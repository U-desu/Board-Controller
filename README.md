# Board Controller MVP

Local-first PPT remote MVP for Android to macOS page control over Wi-Fi + WebSocket.

## Repository Layout

- `android-client/`: Android app with connection state UI, swipe-to-command, debounce, and fallback buttons.
- `mac-listener/`: Python WebSocket listener that deduplicates commands, sends ACK, and injects arrow keys.
- `openspec/changes/init-my-board/`: OpenSpec proposal/design/spec/tasks for this MVP.

## Usage Prerequisites

1. Android phone and Mac are connected to the same LAN.
2. PowerPoint or Keynote is already open and focused on Mac.
3. macOS Accessibility permission is granted for the Python runtime or terminal app used to run listener.

## Start macOS listener

```bash
cd mac-listener
python3 -m pip install -r requirements.txt
python3 server.py
```

Optional environment variables:

- `BOARD_LISTENER_HOST` (default: `0.0.0.0`)
- `BOARD_LISTENER_PORT` (default: `8765`)
- `BOARD_DEDUPE_TTL_SECONDS` (default: `30`)

## Android endpoint

Default endpoint is configured as:

`ws://192.168.1.100:8765`

Use the endpoint field in the app UI to set your Mac LAN IP and reconnect.

## Scope of this MVP

- Supports only `next` and `prev` page commands.
- No cursor, no laser, and no app launch/focus management.
- Architecture keeps protocol envelope extensible for future modes.
