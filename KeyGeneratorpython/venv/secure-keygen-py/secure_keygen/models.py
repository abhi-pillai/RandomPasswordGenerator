"""Data model classes (POJO-equivalents) for the Secure Key Generator.

Each class exposes private backing fields (prefixed with a single
underscore) accessed exclusively through ``@property`` getters and
``@<name>.setter`` setters, mirroring the getter/setter convention used
in the Java version of this project.
"""

from datetime import datetime

from secure_keygen.enums import HashAlgorithm, KeyType


class GeneratedKey:
    """Represents a single generated key result (REGULAR or SYMMETRIC)."""

    def __init__(self, sequence_number: int = 0, value: str = "",
                 key_type: KeyType = None, bit_length: int = 0):
        self._sequence_number = sequence_number
        self._value = value
        self._key_type = key_type
        self._bit_length = bit_length
        self._generated_at = datetime.now()

    @property
    def sequence_number(self) -> int:
        return self._sequence_number

    @sequence_number.setter
    def sequence_number(self, value: int) -> None:
        self._sequence_number = value

    @property
    def value(self) -> str:
        return self._value

    @value.setter
    def value(self, value: str) -> None:
        self._value = value

    @property
    def key_type(self) -> KeyType:
        return self._key_type

    @key_type.setter
    def key_type(self, key_type: KeyType) -> None:
        self._key_type = key_type

    @property
    def bit_length(self) -> int:
        return self._bit_length

    @bit_length.setter
    def bit_length(self, bit_length: int) -> None:
        self._bit_length = bit_length

    @property
    def generated_at(self) -> datetime:
        return self._generated_at

    @generated_at.setter
    def generated_at(self, generated_at: datetime) -> None:
        self._generated_at = generated_at

    def __eq__(self, other) -> bool:
        if not isinstance(other, GeneratedKey):
            return NotImplemented
        return (self._sequence_number == other._sequence_number
                and self._value == other._value
                and self._key_type == other._key_type
                and self._bit_length == other._bit_length)

    def __hash__(self) -> int:
        return hash((self._sequence_number, self._value, self._key_type, self._bit_length))

    def __repr__(self) -> str:
        return (f"GeneratedKey(sequence_number={self._sequence_number!r}, "
                f"key_type={self._key_type!r}, bit_length={self._bit_length!r}, "
                f"value={self._value!r}, generated_at={self._generated_at!r})")


class KeyPairResult:
    """Represents a single generated asymmetric (RSA) key pair."""

    def __init__(self, sequence_number: int = 0, public_key_base64: str = "",
                 private_key_base64: str = "", bit_length: int = 0):
        self._sequence_number = sequence_number
        self._public_key_base64 = public_key_base64
        self._private_key_base64 = private_key_base64
        self._bit_length = bit_length
        self._generated_at = datetime.now()

    @property
    def sequence_number(self) -> int:
        return self._sequence_number

    @sequence_number.setter
    def sequence_number(self, value: int) -> None:
        self._sequence_number = value

    @property
    def public_key_base64(self) -> str:
        return self._public_key_base64

    @public_key_base64.setter
    def public_key_base64(self, value: str) -> None:
        self._public_key_base64 = value

    @property
    def private_key_base64(self) -> str:
        return self._private_key_base64

    @private_key_base64.setter
    def private_key_base64(self, value: str) -> None:
        self._private_key_base64 = value

    @property
    def bit_length(self) -> int:
        return self._bit_length

    @bit_length.setter
    def bit_length(self, value: int) -> None:
        self._bit_length = value

    @property
    def generated_at(self) -> datetime:
        return self._generated_at

    @generated_at.setter
    def generated_at(self, value: datetime) -> None:
        self._generated_at = value

    def __eq__(self, other) -> bool:
        if not isinstance(other, KeyPairResult):
            return NotImplemented
        return (self._sequence_number == other._sequence_number
                and self._bit_length == other._bit_length
                and self._public_key_base64 == other._public_key_base64
                and self._private_key_base64 == other._private_key_base64)

    def __hash__(self) -> int:
        return hash((self._sequence_number, self._public_key_base64,
                     self._private_key_base64, self._bit_length))

    def __repr__(self) -> str:
        return (f"KeyPairResult(sequence_number={self._sequence_number!r}, "
                f"bit_length={self._bit_length!r}, "
                f"public_key_base64={self._public_key_base64!r}, "
                f"generated_at={self._generated_at!r})")


class HashResult:
    """Represents a single salted hash computation result."""

    def __init__(self, sequence_number: int = 0, original_input: str = "",
                 salt: str = "", hash_value: str = "",
                 algorithm: HashAlgorithm = None):
        self._sequence_number = sequence_number
        self._original_input = original_input
        self._salt = salt
        self._hash_value = hash_value
        self._algorithm = algorithm
        self._generated_at = datetime.now()

    @property
    def sequence_number(self) -> int:
        return self._sequence_number

    @sequence_number.setter
    def sequence_number(self, value: int) -> None:
        self._sequence_number = value

    @property
    def original_input(self) -> str:
        return self._original_input

    @original_input.setter
    def original_input(self, value: str) -> None:
        self._original_input = value

    @property
    def salt(self) -> str:
        return self._salt

    @salt.setter
    def salt(self, value: str) -> None:
        self._salt = value

    @property
    def hash_value(self) -> str:
        return self._hash_value

    @hash_value.setter
    def hash_value(self, value: str) -> None:
        self._hash_value = value

    @property
    def algorithm(self) -> HashAlgorithm:
        return self._algorithm

    @algorithm.setter
    def algorithm(self, value: HashAlgorithm) -> None:
        self._algorithm = value

    @property
    def generated_at(self) -> datetime:
        return self._generated_at

    @generated_at.setter
    def generated_at(self, value: datetime) -> None:
        self._generated_at = value

    def __eq__(self, other) -> bool:
        if not isinstance(other, HashResult):
            return NotImplemented
        return (self._sequence_number == other._sequence_number
                and self._salt == other._salt
                and self._hash_value == other._hash_value
                and self._algorithm == other._algorithm)

    def __hash__(self) -> int:
        return hash((self._sequence_number, self._salt, self._hash_value, self._algorithm))

    def __repr__(self) -> str:
        return (f"HashResult(sequence_number={self._sequence_number!r}, "
                f"algorithm={self._algorithm!r}, salt={self._salt!r}, "
                f"hash_value={self._hash_value!r}, generated_at={self._generated_at!r})")


class GenerationRequest:
    """Captures the parameters of a single generation request made by the user."""

    def __init__(self):
        self._key_type: KeyType = None
        self._count: int = 0
        self._regular_key_length: int = 0
        self._aes_key_size_bits: int = 0
        self._rsa_key_size_bits: int = 0
        self._hash_algorithm_name: str = ""
        self._plain_text_input: str = ""

    @property
    def key_type(self) -> KeyType:
        return self._key_type

    @key_type.setter
    def key_type(self, value: KeyType) -> None:
        self._key_type = value

    @property
    def count(self) -> int:
        return self._count

    @count.setter
    def count(self, value: int) -> None:
        self._count = value

    @property
    def regular_key_length(self) -> int:
        return self._regular_key_length

    @regular_key_length.setter
    def regular_key_length(self, value: int) -> None:
        self._regular_key_length = value

    @property
    def aes_key_size_bits(self) -> int:
        return self._aes_key_size_bits

    @aes_key_size_bits.setter
    def aes_key_size_bits(self, value: int) -> None:
        self._aes_key_size_bits = value

    @property
    def rsa_key_size_bits(self) -> int:
        return self._rsa_key_size_bits

    @rsa_key_size_bits.setter
    def rsa_key_size_bits(self, value: int) -> None:
        self._rsa_key_size_bits = value

    @property
    def hash_algorithm_name(self) -> str:
        return self._hash_algorithm_name

    @hash_algorithm_name.setter
    def hash_algorithm_name(self, value: str) -> None:
        self._hash_algorithm_name = value

    @property
    def plain_text_input(self) -> str:
        return self._plain_text_input

    @plain_text_input.setter
    def plain_text_input(self, value: str) -> None:
        self._plain_text_input = value

    def __repr__(self) -> str:
        return (f"GenerationRequest(key_type={self._key_type!r}, count={self._count!r}, "
                f"regular_key_length={self._regular_key_length!r}, "
                f"aes_key_size_bits={self._aes_key_size_bits!r}, "
                f"rsa_key_size_bits={self._rsa_key_size_bits!r}, "
                f"hash_algorithm_name={self._hash_algorithm_name!r})")
