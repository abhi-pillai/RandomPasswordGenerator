"""Enumerations used throughout the Secure Key Generator application."""

from enum import Enum


class KeyType(Enum):
    """Represents the category of key/value that the application can generate."""

    REGULAR = ("Regular Secure Random Key",)
    SYMMETRIC = ("Symmetric Cryptographic Key (AES)",)
    ASYMMETRIC = ("Asymmetric Cryptographic Key Pair (RSA)",)
    HASH = ("Hash Value (SHA-256 / SHA-512)",)

    def __init__(self, display_name: str):
        self._display_name = display_name

    @property
    def display_name(self) -> str:
        return self._display_name


class HashAlgorithm(Enum):
    """Supported message digest algorithms for hash generation."""

    SHA_256 = "sha256"
    SHA_512 = "sha512"

    @property
    def algorithm_name(self) -> str:
        return {
            HashAlgorithm.SHA_256: "SHA-256",
            HashAlgorithm.SHA_512: "SHA-512",
        }[self]

    @property
    def hashlib_name(self) -> str:
        return self.value


class AesKeySize(Enum):
    """Supported AES symmetric key sizes, in bits."""

    BITS_128 = 128
    BITS_192 = 192
    BITS_256 = 256

    @property
    def bits(self) -> int:
        return self.value


class RsaKeySize(Enum):
    """Supported RSA asymmetric key sizes, in bits."""

    BITS_2048 = 2048
    BITS_3072 = 3072
    BITS_4096 = 4096

    @property
    def bits(self) -> int:
        return self.value
