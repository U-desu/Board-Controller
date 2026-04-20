## ADDED Requirements

### Requirement: Local WebSocket Session for Paging
The system MUST establish and maintain a WebSocket session between Android and macOS over local Wi-Fi for presentation paging commands.

#### Scenario: Session established on same LAN
- **WHEN** Android connects to the configured macOS listener endpoint on the same local network
- **THEN** the system SHALL enter a connected session state and allow paging command exchange

#### Scenario: Session loss is detected
- **WHEN** the transport is interrupted or heartbeat fails
- **THEN** the system SHALL mark the session disconnected and block command dispatch until reconnection

### Requirement: Swipe to Semantic Paging Commands
The Android client MUST convert horizontal swipe gestures into semantic paging commands and SHALL ignore non-qualifying gestures.

#### Scenario: Valid horizontal swipe produces next command
- **WHEN** a swipe passes configured horizontal distance and axis-dominance thresholds in the next-page direction
- **THEN** the client SHALL emit exactly one `next` command for that gesture

#### Scenario: Valid horizontal swipe produces previous command
- **WHEN** a swipe passes configured horizontal distance and axis-dominance thresholds in the previous-page direction
- **THEN** the client SHALL emit exactly one `prev` command for that gesture

#### Scenario: Non-qualifying gesture is ignored
- **WHEN** touch movement does not satisfy paging thresholds or is primarily vertical
- **THEN** the client SHALL emit no paging command

### Requirement: Debounce and Duplicate Suppression for Paging
The system MUST reduce accidental multiple page turns by applying command debounce on Android and duplicate suppression on macOS.

#### Scenario: Rapid repeated gesture is debounced
- **WHEN** two equivalent paging commands are generated within the configured debounce window
- **THEN** the Android client SHALL send only the first command

#### Scenario: Duplicate command ID is received on macOS
- **WHEN** macOS receives a paging command with an already-processed command ID
- **THEN** the command handler SHALL ignore re-execution and return an acknowledgment indicating duplicate handling

### Requirement: Connection-State Visibility in Android UI
The Android UI MUST display current connection status and provide a basic way to retry connection.

#### Scenario: Connecting state is visible
- **WHEN** the client is attempting to establish a WebSocket connection
- **THEN** the UI SHALL display a connecting indicator

#### Scenario: Connected state is visible
- **WHEN** the WebSocket session is active and healthy
- **THEN** the UI SHALL display a connected indicator

#### Scenario: Disconnected state provides retry action
- **WHEN** the session is unavailable
- **THEN** the UI SHALL display disconnected status and expose a reconnect action

### Requirement: macOS Input Mapping for Presentation Paging
The macOS listener MUST map `next` and `prev` commands to right and left keyboard events respectively.

#### Scenario: Next command maps to right arrow
- **WHEN** a valid `next` command is accepted by macOS command handler
- **THEN** the input adapter SHALL inject a right-arrow key event

#### Scenario: Previous command maps to left arrow
- **WHEN** a valid `prev` command is accepted by macOS command handler
- **THEN** the input adapter SHALL inject a left-arrow key event

#### Scenario: Required permission not available
- **WHEN** macOS input simulation permission is not granted
- **THEN** the listener SHALL report not-ready state and SHALL NOT claim successful command execution
