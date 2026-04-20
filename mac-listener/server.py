import asyncio

import websockets
from websockets.server import WebSocketServerProtocol

from config import load_config
from dedupe import DedupeCache
from input_adapter import InputAdapter, check_accessibility_permission
from protocol import (
    COMMAND_NEXT,
    COMMAND_PING,
    COMMAND_PREV,
    build_ack,
    build_pong,
    parse_envelope,
)


async def handle_client(
    websocket: WebSocketServerProtocol,
    adapter: InputAdapter,
    dedupe: DedupeCache,
    ready: bool,
) -> None:
    async for raw in websocket:
        try:
            envelope = parse_envelope(raw)
        except Exception as exc:  # noqa: BLE001
            await websocket.send(build_ack("invalid", f"invalid:{exc}"))
            continue

        if envelope.type == COMMAND_PING:
            await websocket.send(build_pong())
            continue

        if dedupe.seen(envelope.id):
            await websocket.send(build_ack(envelope.id, "duplicate"))
            continue

        if not ready:
            await websocket.send(build_ack(envelope.id, "not_ready_permission_missing"))
            continue

        if envelope.type == COMMAND_NEXT:
            adapter.send_next()
            await websocket.send(build_ack(envelope.id, "ok"))
        elif envelope.type == COMMAND_PREV:
            adapter.send_prev()
            await websocket.send(build_ack(envelope.id, "ok"))
        else:
            await websocket.send(build_ack(envelope.id, "unsupported"))


async def main() -> None:
    config = load_config()
    permission_ok, permission_message = check_accessibility_permission()
    print(permission_message)
    print(
        f"Starting listener on ws://{config.host}:{config.port} "
        f"(ready={permission_ok}, dedupe_ttl={config.dedupe_ttl_seconds}s)"
    )

    adapter = InputAdapter()
    dedupe = DedupeCache(config.dedupe_ttl_seconds)

    async with websockets.serve(
        lambda ws: handle_client(ws, adapter, dedupe, permission_ok),
        config.host,
        config.port,
        ping_interval=10,
        ping_timeout=10,
    ):
        await asyncio.Future()


if __name__ == "__main__":
    asyncio.run(main())
