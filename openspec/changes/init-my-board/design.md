## Context

This change targets a local self-use scenario where presentation software is already open on macOS and the user needs stable remote page turning from Android. The repository is currently at an early stage, so this design defines a minimal architecture that is easy to implement now while preserving extension points for future modes.

Constraints:
- Transport is fixed to Wi-Fi + WebSocket.
- Scope is slide paging only (`next`/`prev`), no cursor, no laser, no app launch flow.
- Reliability is prioritized over feature breadth.
- Android UI should remain simple but must expose connection state.
- macOS input simulation must run with required system permissions.

## Goals / Non-Goals

**Goals:**
- Provide reliable low-latency command delivery from Android to macOS on local network.
- Convert swipe gestures into debounced paging commands.
- Show clear connection state and reconnect affordance on Android.
- Simulate left/right keyboard events on macOS for focused presentation apps.
- Define a command envelope and handler boundary that can support future command types.

**Non-Goals:**
- No generic remote-desktop behavior (cursor, drag, click, keyboard typing).
- No Bluetooth transport.
- No product-level onboarding, account system, or internet relay.
- No support for launching or focusing presentation applications.

## Decisions

1) Transport protocol: WebSocket over local Wi-Fi  
Rationale: simple bidirectional channel with broad platform support and lower integration complexity than Bluetooth HID.  
Alternatives considered:
- Bluetooth HID: rejected for MVP due to platform compatibility and debugging overhead.
- HTTP polling: rejected due to higher latency and weak bidirectional semantics.

2) Command model: semantic commands with envelope (`type`, `id`, `ts`, `payload`)  
Rationale: keeps MVP simple while preserving backward-compatible room for future control modes.  
Alternatives considered:
- Raw gesture event streaming: rejected because it couples UI implementation to desktop behavior.

3) Gesture strategy: horizontal swipe only with threshold and axis dominance checks  
Rationale: reduces accidental triggers and aligns with single-job UX (page turn).  
Alternatives considered:
- Multi-gesture combinations: deferred to avoid recognition ambiguity in MVP.

4) Reliability policy: client-side debounce + server-side dedupe + command ACK  
Rationale: handles accidental repeats and supports basic delivery confidence without complex queues.  
Alternatives considered:
- Debounce only on Android: insufficient when retransmission or duplicated packets appear.
- Guaranteed exactly-once delivery: overkill for MVP complexity.

5) Android UI state model: explicit `connecting`, `connected`, `disconnected` states plus manual reconnect  
Rationale: simple visibility into operational status is critical for presentation confidence.  
Alternatives considered:
- Hidden background reconnect only: rejected because failures become opaque to user.

6) macOS adapter boundary: `CommandHandler -> InputAdapter`  
Rationale: isolates protocol logic from platform input APIs and keeps future replacements feasible (e.g., signed app variant).  
Alternatives considered:
- Inline input calls in networking layer: rejected due to poor maintainability and testability.

## Risks / Trade-offs

- [Accessibility permission not granted] -> Show explicit startup validation and user guidance before entering ready state.
- [Wrong app focus on macOS] -> Document prerequisite that PPT/Keynote must be focused; expose status hint in Android UI.
- [Gesture sensitivity mismatch across devices] -> Keep threshold configurable via constants and tune with local test logs.
- [LAN instability causes delayed commands] -> Use heartbeat and reconnect loop; preserve command IDs for dedupe/observability.
- [Future feature growth causes protocol drift] -> Enforce envelope versioning and keep handlers registered by command type.

## Migration Plan

1. Introduce Android MVP client with gesture-to-command conversion and connection-state UI.
2. Introduce macOS listener service with command parsing and left/right key simulation.
3. Validate end-to-end paging in local network test environment.
4. Rollback strategy: disable remote sender app and stop macOS listener; no persistent data migration is involved.

## Open Questions

- Should ACK be required for every paging command or only used for diagnostics in MVP?
- What default swipe threshold provides the best balance between responsiveness and false-positive control on common Android screen sizes?
- Should direction mapping (`left->next`, `right->prev`) be fixed in MVP or immediately exposed as a local setting?
