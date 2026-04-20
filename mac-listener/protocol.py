from dataclasses import dataclass
from typing import Any, Dict
import json
import time

COMMAND_NEXT = "next"
COMMAND_PREV = "prev"
COMMAND_ACK = "ack"
COMMAND_PING = "ping"
COMMAND_PONG = "pong"

SUPPORTED_COMMANDS = {COMMAND_NEXT, COMMAND_PREV, COMMAND_PING}


@dataclass(frozen=True)
class Envelope:
    type: str
    id: str
    ts: int
    payload: Dict[str, Any]


def parse_envelope(raw: str) -> Envelope:
    payload = json.loads(raw)
    if not isinstance(payload, dict):
        raise ValueError("Envelope must be a JSON object")

    for key in ("type", "id", "ts", "payload"):
        if key not in payload:
            raise ValueError(f"Missing envelope field: {key}")

    if payload["type"] not in SUPPORTED_COMMANDS:
        raise ValueError(f"Unsupported command type: {payload['type']}")

    if not isinstance(payload["id"], str) or not payload["id"].strip():
        raise ValueError("Envelope id must be a non-empty string")

    if not isinstance(payload["ts"], int):
        raise ValueError("Envelope ts must be an integer")

    if not isinstance(payload["payload"], dict):
        raise ValueError("Envelope payload must be an object")

    return Envelope(
        type=payload["type"],
        id=payload["id"],
        ts=payload["ts"],
        payload=payload["payload"],
    )


def build_ack(command_id: str, status: str) -> str:
    return json.dumps(
        {
            "type": COMMAND_ACK,
            "id": f"ack-{command_id}",
            "ts": int(time.time() * 1000),
            "payload": {"ack_id": command_id, "status": status},
        }
    )


def build_pong() -> str:
    return json.dumps(
        {"type": COMMAND_PONG, "id": "pong", "ts": int(time.time() * 1000), "payload": {}}
    )
