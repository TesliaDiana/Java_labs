import java.io.*;
import java.util.Scanner;

public class CipherDemo {
    public static void encryptFile(String text, String filePath, char key) throws IOException {
        try (EncryptWriter writer = new EncryptWriter(new FileWriter(filePath), key)) {
            writer.write(text);
        }
    }

    public static String decryptFile(String filePath, char key) throws IOException {
        StringBuilder result = new StringBuilder();
        try (DecryptReader reader = new DecryptReader(new FileReader(filePath), key)) {
            int c;
            while ((c = reader.read()) != -1) {
                result.append((char) c);
            }
        }
        return result.toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter text to encrypt: ");
        String originalText = scanner.nextLine();

        System.out.print("Enter key character (e.g. K): ");
        String keyInput = scanner.nextLine();
        char key = keyInput.isEmpty() ? 'A' : keyInput.charAt(0);

        String filePath = "encrypted.txt";

        try {
            encryptFile(originalText, filePath, key);
            System.out.println("Encrypted data saved to " + filePath);

            try (BufferedReader rawReader = new BufferedReader(new FileReader(filePath))) {
                System.out.println("Raw encrypted content in file: " + rawReader.readLine());
            }

            String decryptedText = decryptFile(filePath, key);
            System.out.println("Decrypted text: " + decryptedText);
        } catch (IOException e) {
            System.out.println("I/O Error: " + e.getMessage());
        }
    }
}
