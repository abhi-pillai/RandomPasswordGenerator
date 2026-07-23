"""Custom exceptions for the Secure Key Generator application."""


class KeyGenerationError(Exception):
    """Raised when a cryptographic key, key pair, or hash cannot be generated.

    Examples include an unsupported algorithm, an unavailable third-party
    dependency (e.g. the 'cryptography' package for RSA), or invalid
    parameters reaching the service layer.
    """

    def __init__(self, message: str, cause: Exception = None):
        super().__init__(message)
        self.message = message
        self.cause = cause

    def __str__(self) -> str:
        if self.cause is not None:
            return f"{self.message} (caused by: {self.cause!r})"
        return self.message
