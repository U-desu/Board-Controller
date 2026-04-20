from dataclasses import dataclass
import os


@dataclass(frozen=True)
class ListenerConfig:
    host: str
    port: int
    dedupe_ttl_seconds: int


def load_config() -> ListenerConfig:
    host = os.getenv("BOARD_LISTENER_HOST", "0.0.0.0")
    port = int(os.getenv("BOARD_LISTENER_PORT", "8765"))
    ttl = int(os.getenv("BOARD_DEDUPE_TTL_SECONDS", "30"))
    return ListenerConfig(host=host, port=port, dedupe_ttl_seconds=ttl)
