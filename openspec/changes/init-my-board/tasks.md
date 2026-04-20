## 1. Project Skeleton and Protocol Contract

- [x] 1.1 Create Android and macOS MVP module folders and baseline runtime entry points.
- [x] 1.2 Define shared command envelope fields (`type`, `id`, `ts`, `payload`) and paging command constants (`next`, `prev`, `ack`, `ping`, `pong`).
- [x] 1.3 Add configurable local endpoint and basic environment/config loading for self-use local testing.

## 2. Android Client: Transport and UI State

- [x] 2.1 Implement WebSocket client lifecycle (`connecting`, `connected`, `disconnected`) with heartbeat and reconnect strategy.
- [x] 2.2 Build a simple Android UI that displays connection status and provides manual reconnect action.
- [x] 2.3 Add fallback previous/next buttons that dispatch semantic paging commands through the same send pipeline.

## 3. Android Client: Gesture to Command with Debounce

- [x] 3.1 Implement horizontal swipe detection with distance threshold and axis-dominance checks.
- [x] 3.2 Map valid swipes to exactly one semantic paging command per gesture (`next` or `prev`).
- [x] 3.3 Implement command-level debounce window and command ID assignment before dispatch.

## 4. macOS Listener: Command Handling and Input Injection

- [x] 4.1 Implement WebSocket listener that parses command envelope and validates required fields.
- [x] 4.2 Implement duplicate suppression keyed by command ID and emit `ack` responses.
- [x] 4.3 Implement input adapter mapping `next` to right-arrow and `prev` to left-arrow key events.
- [x] 4.4 Add startup permission check and clear not-ready status output when accessibility/input permission is missing.

## 5. End-to-End Validation and Hardening

- [ ] 5.1 Validate LAN connection, reconnection, and status transitions between Android and macOS.
- [ ] 5.2 Validate debounce and dedupe behavior with rapid repeated swipes and retries.
- [ ] 5.3 Verify paging behavior in foreground PowerPoint/Keynote sessions and document usage prerequisites.
