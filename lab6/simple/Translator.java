import java.util.HashMap;
import java.util.Map;

public class Translator {
    private final Map<String, String> dictionary;

    public Translator() {
        this.dictionary = new HashMap<>();
    }

    public void addWordPair(String englishWord, String ukrainianWord) {
        if (englishWord != null && ukrainianWord != null) {
            dictionary.put(englishWord.trim().toLowerCase(), ukrainianWord.trim().toLowerCase());
        }
    }

    public String translatePhrase(String phrase) {
        if (phrase == null || phrase.trim().isEmpty()) {
            return "";
        }

        String[] words = phrase.trim().split("\\s+");
        StringBuilder translated = new StringBuilder();

        for (String word : words) {
            String punctuation = "";
            String cleanWord = word;

            if (word.matches(".*[.,!?;:]$")) {
                punctuation = word.substring(word.length() - 1);
                cleanWord = word.substring(0, word.length() - 1);
            }

            String lookup = dictionary.get(cleanWord.toLowerCase());
            if (lookup != null) {
                translated.append(lookup).append(punctuation);
            } else {
                translated.append("[").append(cleanWord).append("]").append(punctuation);
            }
            translated.append(" ");
        }

        return translated.toString().trim();
    }

    public void printDictionary() {
        for (var entry : dictionary.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}
