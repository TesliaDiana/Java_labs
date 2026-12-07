package workshop.task_1_1;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Builds an abbreviation string from the first letter of each non-empty word.
 */
public class AbbrivationBuilder {

    public static String build(List<String> list) {
        if (list == null) {
            return "";
        }

        return list.stream()
                .filter(Objects::nonNull)
                .filter(word -> !word.isEmpty())
                .map(word -> word.substring(0, 1))
                .collect(Collectors.joining());
    }
}
