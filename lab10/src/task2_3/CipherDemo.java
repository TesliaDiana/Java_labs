package task2_3;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CipherDemo {

    private static final String BUNDLE_BASE_NAME = "location.messages";
    private static final String DEFAULT_FILE_PATH = "encrypted.txt";
    private static final Logger LOGGER = LoggerConfig.getLogger();

    private static Locale currentLocale = Locale.ENGLISH;
    private static ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, currentLocale);

    public static void encryptFile(String text, String filePath, char key) throws IOException {
        LOGGER.finest("Entering encryptFile method.");
        LOGGER.fine("Encrypting " + text.length() + " chars with key code: " + (int) key);
        LOGGER.info("Starting encryption to file: " + filePath);

        try (EncryptWriter writer = new EncryptWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8), key)) {
            writer.write(text);
            LOGGER.info("Encryption completed successfully: " + filePath);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Encryption I/O error for file: " + filePath, e);
            throw e;
        }
    }

    public static String decryptFile(String filePath, char key) throws IOException {
        LOGGER.finest("Entering decryptFile method.");
        LOGGER.fine("Decrypting file with key code: " + (int) key);
        LOGGER.info("Starting decryption from file: " + filePath);

        StringBuilder result = new StringBuilder();
        try (DecryptReader reader = new DecryptReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8), key)) {
            int c;
            while ((c = reader.read()) != -1) {
                result.append((char) c);
            }
            LOGGER.fine("Total characters decrypted: " + result.length());
            LOGGER.info("Decryption completed successfully: " + filePath);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Decryption I/O error for file: " + filePath, e);
            throw e;
        }
        return result.toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        LOGGER.info("CipherDemo started. Initial locale: " + currentLocale.getLanguage());

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            LOGGER.fine("User selected menu item: " + choice);

            switch (choice) {
                case "1":
                    handleEncryptAndVerify(scanner);
                    break;
                case "2":
                    handleDecryptExistingFile(scanner);
                    break;
                case "3":
                    demonstrateLoggingLevels();
                    System.out.println(bundle.getString("msg.logging.done"));
                    break;
                case "4":
                    handleLanguageSelection(scanner);
                    break;
                case "0":
                    System.out.println(bundle.getString("msg.exit"));
                    LOGGER.info("CipherDemo exited normally.");
                    running = false;
                    break;
                default:
                    System.out.println(bundle.getString("menu.invalid"));
                    LOGGER.warning("Invalid menu choice entered: " + choice);
                    break;
            }
        }

        scanner.close();
        LoggerConfig.closeHandlers();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== " + bundle.getString("app.title") + " ===");
        System.out.println("1. " + bundle.getString("menu.option1"));
        System.out.println("2. " + bundle.getString("menu.option2"));
        System.out.println("3. " + bundle.getString("menu.option3"));
        System.out.println("4. " + bundle.getString("menu.option4"));
        System.out.println("0. " + bundle.getString("menu.option0"));
        System.out.print(bundle.getString("menu.prompt"));
    }

    private static void handleEncryptAndVerify(Scanner scanner) {
        System.out.print(bundle.getString("prompt.text"));
        String originalText = scanner.nextLine();

        char key = readKeyChar(scanner);

        try {
            encryptFile(originalText, DEFAULT_FILE_PATH, key);
            System.out.println(bundle.getString("msg.encrypted.saved") + DEFAULT_FILE_PATH);

            try (BufferedReader rawReader = new BufferedReader(
                    new InputStreamReader(new FileInputStream(DEFAULT_FILE_PATH), StandardCharsets.UTF_8))) {
                System.out.println(bundle.getString("msg.raw.content") + rawReader.readLine());
            }

            String decryptedText = decryptFile(DEFAULT_FILE_PATH, key);
            System.out.println(bundle.getString("msg.decrypted.text") + decryptedText);
        } catch (IOException e) {
            System.out.println(bundle.getString("msg.io.error") + e.getMessage());
            LOGGER.log(Level.SEVERE, "I/O failure in encrypt and verify workflow.", e);
        }
    }

    private static void handleDecryptExistingFile(Scanner scanner) {
        System.out.print(bundle.getString("prompt.filepath"));
        String filePath = scanner.nextLine().trim();
        if (filePath.isEmpty()) {
            filePath = DEFAULT_FILE_PATH;
            LOGGER.info("Empty path entered. Using default file: " + DEFAULT_FILE_PATH);
        }

        char key = readKeyChar(scanner);

        try {
            String decryptedText = decryptFile(filePath, key);
            System.out.println(bundle.getString("msg.decrypted.text") + decryptedText);
        } catch (IOException e) {
            System.out.println(bundle.getString("msg.io.error") + e.getMessage());
        }
    }

    private static char readKeyChar(Scanner scanner) {
        System.out.print(bundle.getString("prompt.key"));
        String keyInput = scanner.nextLine();
        if (keyInput.isEmpty()) {
            System.out.println(bundle.getString("msg.default.key"));
            LOGGER.warning("Empty key entered. Falling back to default key 'A'.");
            return 'A';
        }
        return keyInput.charAt(0);
    }

    private static void demonstrateLoggingLevels() {
        LOGGER.finest("[FINEST] Blocked by Logger level (neither console nor file).");
        LOGGER.fine("[FINE] Passed Logger, but blocked by FileHandler (INFO) and ConsoleHandler (WARNING).");
        LOGGER.info("[INFO] Written to application.log, but blocked by ConsoleHandler (WARNING).");
        LOGGER.warning("[WARNING] Written to BOTH application.log and Console.");
        LOGGER.severe("[SEVERE] Written to BOTH application.log and Console.");
    }

    private static void handleLanguageSelection(Scanner scanner) {
        System.out.println();
        System.out.println(bundle.getString("lang.title"));
        System.out.println(bundle.getString("lang.en"));
        System.out.println(bundle.getString("lang.de"));
        System.out.print(bundle.getString("menu.prompt"));

        String langChoice = scanner.nextLine().trim();
        switch (langChoice) {
            case "1":
                currentLocale = Locale.ENGLISH;
                break;
            case "2":
                currentLocale = Locale.GERMAN;
                break;
            default:
                System.out.println(bundle.getString("lang.invalid"));
                LOGGER.warning("Invalid language choice entered: " + langChoice);
                return;
        }

        bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, currentLocale);
        System.out.println(bundle.getString("lang.changed"));
        LOGGER.info("Interface language switched to: " + currentLocale.getLanguage());
    }
}
