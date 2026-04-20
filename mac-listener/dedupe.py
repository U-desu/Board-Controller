import time
from typing import Dict


class DedupeCache:
    def __init__(self, ttl_seconds: int) -> None:
        self.ttl_seconds = ttl_seconds
        self._store: Dict[str, float] = {}

    def seen(self, command_id: str) -> bool:
        now = time.time()
        self._evict(now)
        if command_id in self._store:
            return True
        self._store[command_id] = now
        return False

    def _evict(self, now: float) -> None:
        expiry = now - self.ttl_seconds
        stale_keys = [key for key, ts in self._store.items() if ts < expiry]
        for key in stale_keys:
            del self._store[key]
