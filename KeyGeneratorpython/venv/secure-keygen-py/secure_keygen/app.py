"""Main application entry point for the Secure Key Generator.

Wires the service layer together behind a menu-driven console UI. This
class is a thin orchestration layer: it collects input via
:class:`ConsoleInputReader`, delegates actual generation work to the
service layer (one service per :class:`KeyType`), and prints results.
"""

from secure_keygen.enums import HashAlgorithm, KeyType
from secure_keygen.exceptions import KeyGenerationError
from secure_keygen.models import GenerationRequest
from secure_keygen.services import (
    AsymmetricKeyService,
    AsymmetricKeyServiceImpl,
    HashService,
    HashServiceImpl,
    RegularKeyService,
    RegularKeyServiceImpl,
    SymmetricKeyService,
    SymmetricKeyServiceImpl,
)
from secure_keygen.utils import ConsoleInputReader, DisplayFormatter


class KeyGeneratorApplication:
    """Menu-driven console application that generates regular keys,
    symmetric (AES) keys, asymmetric (RSA) key pairs, and salted hashes.
    """

    def __init__(self,
                 input_reader: ConsoleInputReader,
                 regular_key_service: RegularKeyService,
                 symmetric_key_service: SymmetricKeyService,
                 asymmetric_key_service: AsymmetricKeyService,
                 hash_service: HashService):
        self._input_reader = input_reader
        self._regular_key_service = regular_key_service
        self._symmetric_key_service = symmetric_key_service
        self._asymmetric_key_service = asymmetric_key_service
        self._hash_service = hash_service

    def run(self) -> None:
        """Runs the main menu loop until the user chooses to exit."""
        self._print_banner()

        continue_running = True
        while continue_running:
            self._print_menu()
            menu_choice = self._input_reader.read_int_in_range(
                "Enter your choice (1-5): ", 1, 5)

            if menu_choice == 5:
                print("\nExiting KeyGeneratorApplication. Goodbye!")
                continue_running = False
                continue

            request = self._build_request(menu_choice)
            self._execute_request(request)

            print("\n----------------------------------------------------")

    # -------------------------------------------------------------
    # Request building (collects all input needed for a given key type)
    # -------------------------------------------------------------

    def _build_request(self, menu_choice: int) -> GenerationRequest:
        request = GenerationRequest()
        key_type = list(KeyType)[menu_choice - 1]
        request.key_type = key_type

        count = self._input_reader.read_int_in_range(
            "How many keys/hashes do you want to generate? (1-100): ", 1, 100)
        request.count = count

        if key_type == KeyType.REGULAR:
            length = self._input_reader.read_int_in_range(
                "Enter desired key length in characters (8-128): ", 8, 128)
            request.regular_key_length = length
        elif key_type == KeyType.SYMMETRIC:
            request.aes_key_size_bits = self._prompt_aes_key_size()
        elif key_type == KeyType.ASYMMETRIC:
            request.rsa_key_size_bits = self._prompt_rsa_key_size()
        elif key_type == KeyType.HASH:
            request.plain_text_input = self._input_reader.read_non_blank_line(
                "Enter the input text to hash: ")
            request.hash_algorithm_name = self._prompt_hash_algorithm()
        else:
            raise ValueError(f"Unhandled key type: {key_type}")

        return request

    def _prompt_aes_key_size(self) -> int:
        print("Select AES key size:")
        print("  1. 128-bit")
        print("  2. 192-bit")
        print("  3. 256-bit (recommended)")
        choice = self._input_reader.read_int_in_range("Enter choice (1-3): ", 1, 3)
        return {1: 128, 2: 192, 3: 256}[choice]

    def _prompt_rsa_key_size(self) -> int:
        print("Select RSA key size:")
        print("  1. 2048-bit (standard)")
        print("  2. 3072-bit (stronger)")
        print("  3. 4096-bit (strongest, slower)")
        choice = self._input_reader.read_int_in_range("Enter choice (1-3): ", 1, 3)
        return {1: 2048, 2: 3072, 3: 4096}[choice]

    def _prompt_hash_algorithm(self) -> str:
        print("Select hash algorithm:")
        print("  1. SHA-256")
        print("  2. SHA-512")
        choice = self._input_reader.read_int_in_range("Enter choice (1-2): ", 1, 2)
        return HashAlgorithm.SHA_256.name if choice == 1 else HashAlgorithm.SHA_512.name

    # -------------------------------------------------------------
    # Request execution (delegates to the appropriate service)
    # -------------------------------------------------------------

    def _execute_request(self, request: GenerationRequest) -> None:
        print()
        try:
            if request.key_type == KeyType.REGULAR:
                self._execute_regular_generation(request)
            elif request.key_type == KeyType.SYMMETRIC:
                self._execute_symmetric_generation(request)
            elif request.key_type == KeyType.ASYMMETRIC:
                self._execute_asymmetric_generation(request)
            elif request.key_type == KeyType.HASH:
                self._execute_hash_generation(request)
            else:
                raise ValueError(f"Unhandled key type: {request.key_type}")
        except KeyGenerationError as exc:
            print(f"Generation failed: {exc}")

    def _execute_regular_generation(self, request: GenerationRequest) -> None:
        print(f"Generating {request.count} regular secure key(s) of length "
              f"{request.regular_key_length}:\n")
        for i in range(1, request.count + 1):
            key = self._regular_key_service.generate(i, request.regular_key_length)
            print(f"Key #{key.sequence_number}: {key.value}")

    def _execute_symmetric_generation(self, request: GenerationRequest) -> None:
        bits = request.aes_key_size_bits
        print(f"Generating {request.count} AES-{bits} key(s):\n")
        for i in range(1, request.count + 1):
            key = self._symmetric_key_service.generate(i, bits)
            print(f"AES-{bits} Key #{key.sequence_number} (Base64): {key.value}")

    def _execute_asymmetric_generation(self, request: GenerationRequest) -> None:
        bits = request.rsa_key_size_bits
        print(f"Generating {request.count} RSA-{bits} key pair(s). "
              f"This may take a moment...\n")
        for i in range(1, request.count + 1):
            key_pair = self._asymmetric_key_service.generate(i, bits)
            print(f"Key Pair #{key_pair.sequence_number}:")
            print(f"  Public Key (Base64) : "
                  f"{DisplayFormatter.truncate(key_pair.public_key_base64)}")
            print(f"  Private Key (Base64): "
                  f"{DisplayFormatter.truncate(key_pair.private_key_base64)}")
            print()

    def _execute_hash_generation(self, request: GenerationRequest) -> None:
        algorithm = HashAlgorithm[request.hash_algorithm_name]
        print(f"Generating {request.count} {algorithm.algorithm_name} "
              f"hash(es) with unique random salts:\n")
        for i in range(1, request.count + 1):
            result = self._hash_service.generate(i, request.plain_text_input, algorithm)
            print(f"Hash #{result.sequence_number} | Salt: {result.salt} | "
                  f"{result.algorithm.algorithm_name}: {result.hash_value}")

    # -------------------------------------------------------------
    # Console banner / menu
    # -------------------------------------------------------------

    def _print_banner(self) -> None:
        print("======================================================")
        print("        SECURE KEY / HASH GENERATOR (Python)         ")
        print("======================================================")

    def _print_menu(self) -> None:
        print("\nSelect the type of key/value you want to generate:")
        for index, key_type in enumerate(KeyType, start=1):
            print(f"  {index}. {key_type.display_name}")
        print("  5. Exit")


def main() -> None:
    """Composition root: builds the service graph and starts the app."""
    app = KeyGeneratorApplication(
        input_reader=ConsoleInputReader(),
        regular_key_service=RegularKeyServiceImpl(),
        symmetric_key_service=SymmetricKeyServiceImpl(),
        asymmetric_key_service=AsymmetricKeyServiceImpl(),
        hash_service=HashServiceImpl(),
    )
    app.run()


if __name__ == "__main__":
    main()
