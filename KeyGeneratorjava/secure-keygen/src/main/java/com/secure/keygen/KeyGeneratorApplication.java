package com.secure.keygen;

import com.secure.keygen.enums.HashAlgorithm;
import com.secure.keygen.enums.KeyType;
import com.secure.keygen.exception.KeyGenerationException;
import com.secure.keygen.model.GeneratedKey;
import com.secure.keygen.model.GenerationRequest;
import com.secure.keygen.model.HashResult;
import com.secure.keygen.model.KeyPairResult;
import com.secure.keygen.service.AsymmetricKeyService;
import com.secure.keygen.service.AsymmetricKeyServiceImpl;
import com.secure.keygen.service.HashService;
import com.secure.keygen.service.HashServiceImpl;
import com.secure.keygen.service.RegularKeyService;
import com.secure.keygen.service.RegularKeyServiceImpl;
import com.secure.keygen.service.SymmetricKeyService;
import com.secure.keygen.service.SymmetricKeyServiceImpl;
import com.secure.keygen.util.ConsoleInputReader;
import com.secure.keygen.util.DisplayFormatter;

import java.security.SecureRandom;
import java.util.Scanner;

/**
 * KeyGeneratorApplication
 * -----------------------
 * Entry point for a professionally structured, menu-driven console
 * application that generates:
 * <ul>
 *     <li>Regular secure random keys (alphanumeric + symbols)</li>
 *     <li>Symmetric cryptographic keys (AES 128/192/256-bit)</li>
 *     <li>Asymmetric cryptographic key pairs (RSA 2048/3072/4096-bit)</li>
 *     <li>Salted hash values (SHA-256 / SHA-512)</li>
 * </ul>
 * The user chooses the generation mode and how many keys/hashes to produce.
 * All randomness is sourced from {@link SecureRandom}, a cryptographically
 * strong pseudo-random number generator (CSPRNG).
 *
 * <p>The class itself is a thin orchestration layer: it collects input via
 * {@link ConsoleInputReader}, delegates actual generation work to the
 * service layer (one service per {@link KeyType}), and prints results.
 */
public class KeyGeneratorApplication {

    private final ConsoleInputReader inputReader;
    private final RegularKeyService regularKeyService;
    private final SymmetricKeyService symmetricKeyService;
    private final AsymmetricKeyService asymmetricKeyService;
    private final HashService hashService;

    public KeyGeneratorApplication(ConsoleInputReader inputReader,
                                    RegularKeyService regularKeyService,
                                    SymmetricKeyService symmetricKeyService,
                                    AsymmetricKeyService asymmetricKeyService,
                                    HashService hashService) {
        this.inputReader = inputReader;
        this.regularKeyService = regularKeyService;
        this.symmetricKeyService = symmetricKeyService;
        this.asymmetricKeyService = asymmetricKeyService;
        this.hashService = hashService;
    }

    public static void main(String[] args) {
        SecureRandom secureRandom = new SecureRandom();
        ConsoleInputReader inputReader = new ConsoleInputReader(new Scanner(System.in));

        KeyGeneratorApplication app = new KeyGeneratorApplication(
                inputReader,
                new RegularKeyServiceImpl(secureRandom),
                new SymmetricKeyServiceImpl(secureRandom),
                new AsymmetricKeyServiceImpl(secureRandom),
                new HashServiceImpl(secureRandom)
        );

        app.run();
    }

    /**
     * Runs the main menu loop until the user chooses to exit.
     */
    public void run() {
        printBanner();

        boolean continueRunning = true;
        while (continueRunning) {
            printMenu();
            int menuChoice = inputReader.readIntInRange("Enter your choice (1-5): ", 1, 5);

            if (menuChoice == 5) {
                System.out.println("\nExiting KeyGeneratorApplication. Goodbye!");
                continueRunning = false;
                continue;
            }

            GenerationRequest request = buildRequest(menuChoice);
            executeRequest(request);

            System.out.println("\n----------------------------------------------------");
        }

        inputReader.close();
    }

    // -----------------------------------------------------------------
    // Request building (collects all input needed for a given key type)
    // -----------------------------------------------------------------

    private GenerationRequest buildRequest(int menuChoice) {
        GenerationRequest request = new GenerationRequest();
        KeyType keyType = KeyType.values()[menuChoice - 1];
        request.setKeyType(keyType);

        int count = inputReader.readIntInRange(
                "How many keys/hashes do you want to generate? (1-100): ", 1, 100);
        request.setCount(count);

        switch (keyType) {
            case REGULAR:
                int length = inputReader.readIntInRange(
                        "Enter desired key length in characters (8-128): ", 8, 128);
                request.setRegularKeyLength(length);
                break;
            case SYMMETRIC:
                request.setAesKeySizeBits(promptAesKeySize());
                break;
            case ASYMMETRIC:
                request.setRsaKeySizeBits(promptRsaKeySize());
                break;
            case HASH:
                request.setPlainTextInput(inputReader.readNonBlankLine("Enter the input text to hash: "));
                request.setHashAlgorithmName(promptHashAlgorithm());
                break;
            default:
                throw new IllegalStateException("Unhandled key type: " + keyType);
        }

        return request;
    }

    private int promptAesKeySize() {
        System.out.println("Select AES key size:");
        System.out.println("  1. 128-bit");
        System.out.println("  2. 192-bit (requires Unlimited Strength JCE on older JDKs)");
        System.out.println("  3. 256-bit (recommended)");
        int choice = inputReader.readIntInRange("Enter choice (1-3): ", 1, 3);
        return choice == 1 ? 128 : choice == 2 ? 192 : 256;
    }

    private int promptRsaKeySize() {
        System.out.println("Select RSA key size:");
        System.out.println("  1. 2048-bit (standard)");
        System.out.println("  2. 3072-bit (stronger)");
        System.out.println("  3. 4096-bit (strongest, slower)");
        int choice = inputReader.readIntInRange("Enter choice (1-3): ", 1, 3);
        return choice == 1 ? 2048 : choice == 2 ? 3072 : 4096;
    }

    private String promptHashAlgorithm() {
        System.out.println("Select hash algorithm:");
        System.out.println("  1. SHA-256");
        System.out.println("  2. SHA-512");
        int choice = inputReader.readIntInRange("Enter choice (1-2): ", 1, 2);
        return choice == 1 ? HashAlgorithm.SHA_256.name() : HashAlgorithm.SHA_512.name();
    }

    // -----------------------------------------------------------------
    // Request execution (delegates to the appropriate service)
    // -----------------------------------------------------------------

    private void executeRequest(GenerationRequest request) {
        System.out.println();
        try {
            switch (request.getKeyType()) {
                case REGULAR:
                    executeRegularGeneration(request);
                    break;
                case SYMMETRIC:
                    executeSymmetricGeneration(request);
                    break;
                case ASYMMETRIC:
                    executeAsymmetricGeneration(request);
                    break;
                case HASH:
                    executeHashGeneration(request);
                    break;
                default:
                    throw new IllegalStateException("Unhandled key type: " + request.getKeyType());
            }
        } catch (KeyGenerationException e) {
            System.out.println("Generation failed: " + e.getMessage());
        }
    }

    private void executeRegularGeneration(GenerationRequest request) {
        System.out.println("Generating " + request.getCount() + " regular secure key(s) of length "
                + request.getRegularKeyLength() + ":\n");
        for (int i = 1; i <= request.getCount(); i++) {
            GeneratedKey key = regularKeyService.generate(i, request.getRegularKeyLength());
            System.out.printf("Key #%d: %s%n", key.getSequenceNumber(), key.getValue());
        }
    }

    private void executeSymmetricGeneration(GenerationRequest request) throws KeyGenerationException {
        int bits = request.getAesKeySizeBits();
        System.out.println("Generating " + request.getCount() + " AES-" + bits + " key(s):\n");
        for (int i = 1; i <= request.getCount(); i++) {
            GeneratedKey key = symmetricKeyService.generate(i, bits);
            System.out.printf("AES-%d Key #%d (Base64): %s%n",
                    bits, key.getSequenceNumber(), key.getValue());
        }
    }

    private void executeAsymmetricGeneration(GenerationRequest request) throws KeyGenerationException {
        int bits = request.getRsaKeySizeBits();
        System.out.println("Generating " + request.getCount()
                + " RSA-" + bits + " key pair(s). This may take a moment...\n");
        for (int i = 1; i <= request.getCount(); i++) {
            KeyPairResult keyPair = asymmetricKeyService.generate(i, bits);
            System.out.println("Key Pair #" + keyPair.getSequenceNumber() + ":");
            System.out.println("  Public Key (Base64) : "
                    + DisplayFormatter.truncate(keyPair.getPublicKeyBase64()));
            System.out.println("  Private Key (Base64): "
                    + DisplayFormatter.truncate(keyPair.getPrivateKeyBase64()));
            System.out.println();
        }
    }

    private void executeHashGeneration(GenerationRequest request) throws KeyGenerationException {
        HashAlgorithm algorithm = HashAlgorithm.valueOf(request.getHashAlgorithmName());
        System.out.println("Generating " + request.getCount() + " " + algorithm.getAlgorithmName()
                + " hash(es) with unique random salts:\n");
        for (int i = 1; i <= request.getCount(); i++) {
            HashResult result = hashService.generate(i, request.getPlainTextInput(), algorithm);
            System.out.printf("Hash #%d | Salt: %s | %s: %s%n",
                    result.getSequenceNumber(), result.getSalt(),
                    result.getAlgorithm().getAlgorithmName(), result.getHashValue());
        }
    }

    // -----------------------------------------------------------------
    // Console banner / menu
    // -----------------------------------------------------------------

    private void printBanner() {
        System.out.println("======================================================");
        System.out.println("        SECURE KEY / HASH GENERATOR (Core Java)      ");
        System.out.println("======================================================");
    }

    private void printMenu() {
        System.out.println("\nSelect the type of key/value you want to generate:");
        for (KeyType keyType : KeyType.values()) {
            System.out.println("  " + (keyType.ordinal() + 1) + ". " + keyType.getDisplayName());
        }
        System.out.println("  5. Exit");
    }
}
