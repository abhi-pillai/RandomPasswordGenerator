"""Utility helpers for the Secure Key Generator console application."""


class ConsoleInputReader:
    """Wraps stdin and provides validated, re-prompting input reads for
    integers within a range and non-blank text.
    """

    def read_int_in_range(self, prompt: str, minimum: int, maximum: int) -> int:
        """Repeatedly prompts until the user enters an integer within
        [minimum, maximum]."""
        while True:
            line = input(prompt).strip()
            try:
                value = int(line)
            except ValueError:
                print("Invalid number. Please try again.")
                continue
            if value < minimum or value > maximum:
                print(f"Please enter a number between {minimum} and {maximum}.")
                continue
            return value

    def read_non_blank_line(self, prompt: str) -> str:
        """Repeatedly prompts until the user enters a non-blank line of text."""
        while True:
            line = input(prompt)
            if line.strip():
                return line
            print("Input cannot be blank. Please try again.")


class DisplayFormatter:
    """Utility for formatting long Base64/hex strings for readable console output."""

    _DEFAULT_MAX_LENGTH = 80

    @staticmethod
    def truncate(value: str, max_length: int = _DEFAULT_MAX_LENGTH) -> str:
        if value is None or len(value) <= max_length:
            return value
        return f"{value[:max_length]}... [truncated, {len(value)} chars total]"
