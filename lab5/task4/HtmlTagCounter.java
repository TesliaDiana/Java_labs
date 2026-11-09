import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HtmlTagCounter {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter URL (or press Enter for https://example.com): ");
        String urlString = scanner.nextLine().trim();
        if (urlString.isEmpty()) {
            urlString = "https://example.com";
        }

        Map<String, Integer> tagFrequency = new HashMap<>();

        try {
            HttpURLConnection connection = (HttpURLConnection) URI.create(urlString).toURL().openConnection();
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");

            StringBuilder htmlContent = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    htmlContent.append(line).append("\n");
                }
            }

            Pattern tagPattern = Pattern.compile("<([a-zA-Z][a-zA-Z0-9-]*)\\b[^>]*>");
            Matcher matcher = tagPattern.matcher(htmlContent.toString());

            while (matcher.find()) {
                String tagName = matcher.group(1).toLowerCase();
                tagFrequency.put(tagName, tagFrequency.getOrDefault(tagName, 0) + 1);
            }

            if (tagFrequency.isEmpty()) {
                System.out.println("No HTML tags found.");
                return;
            }

            System.out.println("\n=== Tags sorted alphabetically (lexicographical order) ===");
            Map<String, Integer> sortedByName = new TreeMap<>(tagFrequency);
            for (Map.Entry<String, Integer> entry : sortedByName.entrySet()) {
                System.out.printf("%-15s : %d%n", entry.getKey(), entry.getValue());
            }

            System.out.println("\n=== Tags sorted by frequency (ascending) ===");
            var sortedByFreq = new ArrayList<>(tagFrequency.entrySet());
            sortedByFreq.sort(Map.Entry.comparingByValue());
            for (var entry : sortedByFreq) {
                System.out.printf("%-15s : %d%n", entry.getKey(), entry.getValue());
            }

        } catch (Exception e) {
            System.out.println("Failed to process URL: " + e.getMessage());
        }
    }
}
