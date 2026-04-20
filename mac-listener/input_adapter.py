from pynput.keyboard import Controller, Key


class InputAdapter:
    def __init__(self) -> None:
        self._keyboard = Controller()

    def send_next(self) -> None:
        self._keyboard.press(Key.right)
        self._keyboard.release(Key.right)

    def send_prev(self) -> None:
        self._keyboard.press(Key.left)
        self._keyboard.release(Key.left)


def check_accessibility_permission() -> tuple[bool, str]:
    # A practical startup guard for local testing:
    # pynput often fails on macOS without Accessibility permissions.
    try:
        adapter = InputAdapter()
        adapter.send_next()
    except Exception as exc:  # noqa: BLE001
        return (
            False,
            "Input permission unavailable. Open macOS Settings > Privacy & Security > Accessibility "
            f"and allow your Python runtime or terminal app. Error: {exc}",
        )
    return True, "Input permission check passed."
