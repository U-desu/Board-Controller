import unittest

from dedupe import DedupeCache
from protocol import COMMAND_NEXT, build_ack, parse_envelope


class ProtocolTests(unittest.TestCase):
    def test_parse_valid_envelope(self) -> None:
        raw = '{"type":"next","id":"abc","ts":123,"payload":{}}'
        envelope = parse_envelope(raw)
        self.assertEqual(envelope.type, COMMAND_NEXT)
        self.assertEqual(envelope.id, "abc")

    def test_invalid_type_raises(self) -> None:
        raw = '{"type":"unknown","id":"abc","ts":123,"payload":{}}'
        with self.assertRaises(ValueError):
            parse_envelope(raw)

    def test_ack_payload_contains_status(self) -> None:
        ack = build_ack("cmd-1", "ok")
        self.assertIn('"ack_id": "cmd-1"', ack)
        self.assertIn('"status": "ok"', ack)


class DedupeTests(unittest.TestCase):
    def test_seen_returns_false_then_true(self) -> None:
        cache = DedupeCache(ttl_seconds=60)
        self.assertFalse(cache.seen("id-1"))
        self.assertTrue(cache.seen("id-1"))


if __name__ == "__main__":
    unittest.main()
