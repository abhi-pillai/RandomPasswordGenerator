"""Service layer for the Secure Key Generator.

Each service is defined as an abstract base class (contract) plus a
concrete default implementation, mirroring the interface/impl split used
in the Java version of this project. All randomness is sourced from the
``secrets`` module, Python's cryptographically secure random generator
(CSPRNG), which is the standard-library equivalent of Java's
``java.security.SecureRandom``.
"""

import base64
import hashlib
import secrets
import string
from abc import ABC, abstractmethod

from secure_keygen.enums import HashAlgorithm, KeyType
from secure_keygen.exceptions import KeyGenerationError
from secure_keygen.models import GeneratedKey, HashResult, KeyPairResult

try:
    from cryptography.hazmat.primitives import serialization
    from cryptography.hazmat.primitives.asymmetric import rsa
    _CRYPTOGRAPHY_AVAILABLE = True
except ImportError:  # pragma: no cover - exercised only when dependency is missing
    _CRYPTOGRAPHY_AVAILABLE = False


# ---------------------------------------------------------------------
# Regular secure random key service
# ---------------------------------------------------------------------

class RegularKeyService(ABC):
    """Service contract for generating 'regular' secure random keys
    (alphanumeric + symbol strings)."""

    @abstractmethod
    def generate(self, sequence_number: int, length: int) -> GeneratedKey:
        """Generates a single secure random key of the requested length."""
        raise NotImplementedError


class RegularKeyServiceImpl(RegularKeyService):
    """Default implementation of :class:`RegularKeyService`.

    Produces random strings drawn from uppercase letters, lowercase
    letters, digits, and symbols. At least one character from each
    category is guaranteed when the requested length allows it, and the
    final result is shuffled so the guaranteed characters do not sit in
    predictable positions.
    """

    _UPPER = string.ascii_uppercase
    _LOWER = string.ascii_lowercase
    _DIGITS = string.digits
    _SYMBOLS = "!@#$%^&*()-_=+[]{}<>?"
    _ALL_CHARS = _UPPER + _LOWER + _DIGITS + _SYMBOLS

    def generate(self, sequence_number: int, length: int) -> GeneratedKey:
        value = self._generate_random_string(length)
        return GeneratedKey(sequence_number, value, KeyType.REGULAR, length * 8)

    def _generate_random_string(self, length: int) -> str:
        chars = []

        if length >= 4:
            chars.append(secrets.choice(self._UPPER))
            chars.append(secrets.choice(self._LOWER))
            chars.append(secrets.choice(self._DIGITS))
            chars.append(secrets.choice(self._SYMBOLS))

        while len(chars) < length:
            chars.append(secrets.choice(self._ALL_CHARS))

        # Shuffle using a CSPRNG-backed Fisher-Yates shuffle (secrets has no
        # built-in shuffle, so we implement it explicitly with secrets.randbelow).
        for i in range(len(chars) - 1, 0, -1):
            j = secrets.randbelow(i + 1)
            chars[i], chars[j] = chars[j], chars[i]

        return "".join(chars)


# ---------------------------------------------------------------------
# Symmetric (AES) key service
# ---------------------------------------------------------------------

class SymmetricKeyService(ABC):
    """Service contract for generating symmetric (AES) cryptographic keys."""

    @abstractmethod
    def generate(self, sequence_number: int, key_size_bits: int) -> GeneratedKey:
        """Generates a single AES key of the given size (128/192/256 bits)."""
        raise NotImplementedError


class SymmetricKeyServiceImpl(SymmetricKeyService):
    """Default implementation of :class:`SymmetricKeyService`.

    An AES key is simply a cryptographically random byte string of the
    correct length; generation is backed by :func:`secrets.token_bytes`.
    """

    _VALID_SIZES_BITS = (128, 192, 256)

    def generate(self, sequence_number: int, key_size_bits: int) -> GeneratedKey:
        if key_size_bits not in self._VALID_SIZES_BITS:
            raise KeyGenerationError(
                f"Unsupported AES key size: {key_size_bits} bits. "
                f"Valid sizes are {self._VALID_SIZES_BITS}."
            )
        try:
            key_bytes = secrets.token_bytes(key_size_bits // 8)
            encoded = base64.b64encode(key_bytes).decode("ascii")
            return GeneratedKey(sequence_number, encoded, KeyType.SYMMETRIC, key_size_bits)
        except Exception as exc:  # defensive: token_bytes practically never fails
            raise KeyGenerationError("Unable to generate AES key", exc) from exc


# ---------------------------------------------------------------------
# Asymmetric (RSA) key pair service
# ---------------------------------------------------------------------

class AsymmetricKeyService(ABC):
    """Service contract for generating asymmetric (RSA) cryptographic key pairs."""

    @abstractmethod
    def generate(self, sequence_number: int, key_size_bits: int) -> KeyPairResult:
        """Generates a single RSA public/private key pair of the given size."""
        raise NotImplementedError


class AsymmetricKeyServiceImpl(AsymmetricKeyService):
    """Default implementation of :class:`AsymmetricKeyService`, backed by the
    ``cryptography`` package's RSA key generation (equivalent to Java's
    ``java.security.KeyPairGenerator`` with the RSA algorithm).
    """

    _PUBLIC_EXPONENT = 65537

    def generate(self, sequence_number: int, key_size_bits: int) -> KeyPairResult:
        if not _CRYPTOGRAPHY_AVAILABLE:
            raise KeyGenerationError(
                "Unable to generate RSA key pair: the 'cryptography' package "
                "is not installed. Install it with: pip install cryptography"
            )
        try:
            private_key = rsa.generate_private_key(
                public_exponent=self._PUBLIC_EXPONENT,
                key_size=key_size_bits,
            )
            public_key = private_key.public_key()

            private_bytes = private_key.private_bytes(
                encoding=serialization.Encoding.DER,
                format=serialization.PrivateFormat.PKCS8,
                encryption_algorithm=serialization.NoEncryption(),
            )
            public_bytes = public_key.public_bytes(
                encoding=serialization.Encoding.DER,
                format=serialization.PublicFormat.SubjectPublicKeyInfo,
            )

            public_key_base64 = base64.b64encode(public_bytes).decode("ascii")
            private_key_base64 = base64.b64encode(private_bytes).decode("ascii")

            return KeyPairResult(sequence_number, public_key_base64,
                                  private_key_base64, key_size_bits)
        except KeyGenerationError:
            raise
        except Exception as exc:
            raise KeyGenerationError("Unable to generate RSA key pair", exc) from exc


# ---------------------------------------------------------------------
# Hash service
# ---------------------------------------------------------------------

class HashService(ABC):
    """Service contract for generating salted hash values from an input string."""

    @abstractmethod
    def generate(self, sequence_number: int, input_text: str,
                 algorithm: HashAlgorithm) -> HashResult:
        """Generates a single salted hash of the given input."""
        raise NotImplementedError


class HashServiceImpl(HashService):
    """Default implementation of :class:`HashService`, backed by
    :mod:`hashlib`. A fresh cryptographically random salt is generated per
    call and combined with the input before hashing, which defends
    against precomputed (rainbow table) attacks.
    """

    _SALT_LENGTH_BYTES = 16

    def generate(self, sequence_number: int, input_text: str,
                 algorithm: HashAlgorithm) -> HashResult:
        try:
            salt_hex = secrets.token_hex(self._SALT_LENGTH_BYTES)
            digest = hashlib.new(algorithm.hashlib_name)
            digest.update(salt_hex.encode("utf-8"))
            digest.update(input_text.encode("utf-8"))
            hash_value = digest.hexdigest()

            return HashResult(sequence_number, input_text, salt_hex, hash_value, algorithm)
        except ValueError as exc:
            raise KeyGenerationError(
                f"Unable to generate hash: algorithm {algorithm.algorithm_name} not available", exc
            ) from exc
