import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PrintWriter out = new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8), true);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        Translator translator = new Translator();

        translator.addWordPair("hello", "привіт");
        translator.addWordPair("world", "світ");
        translator.addWordPair("i", "я");
        translator.addWordPair("love", "люблю");
        translator.addWordPair("java", "джава");
        translator.addWordPair("programming", "програмування");
        translator.addWordPair("is", "це");
        translator.addWordPair("great", "чудово");

        out.println("=== Initial Dictionary ===");
        out.println("hello -> привіт | world -> світ | i -> я | love -> люблю");
        out.println("java -> джава | programming -> програмування | is -> це | great -> чудово");

        out.print("\nDo you want to add new words to the dictionary? (yes/no): ");
        out.flush();
        if (!scanner.hasNextLine()) {
            return;
        }
        String answer = scanner.nextLine().trim().toLowerCase();

        while (answer.equals("yes") || answer.equals("y")) {
            out.print("Enter English word: ");
            out.flush();
            String en = scanner.nextLine();

            out.print("Enter Ukrainian translation: ");
            out.flush();
            String ua = scanner.nextLine();

            translator.addWordPair(en, ua);
            out.println("Word added!");

            out.print("Add another word? (yes/no): ");
            out.flush();
            answer = scanner.nextLine().trim().toLowerCase();
        }

        out.print("\nEnter an English phrase to translate (e.g. Hello world, I love Java!): ");
        out.flush();
        String phrase = scanner.nextLine();

        String result = translator.translatePhrase(phrase);
        out.println("Translation: " + result);
    }
}
