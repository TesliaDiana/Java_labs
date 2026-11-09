import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class MaxWordsFinder {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter file path (e.g. input.txt): ");
        String filePath = scanner.nextLine();

        String maxWordsLine = "";
        int maxWordCount = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                int wordCount = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
                if (wordCount > maxWordCount) {
                    maxWordCount = wordCount;
                    maxWordsLine = line;
                }
            }

            if (maxWordCount > 0) {
                System.out.println("Line with maximum words (" + maxWordCount + " words):");
                System.out.println(maxWordsLine);
            } else {
                System.out.println("The file is empty or contains no words.");
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
}
