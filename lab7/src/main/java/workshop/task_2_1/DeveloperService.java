package workshop.task_2_1;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service for querying domain information about a team of developers.
 */
public class DeveloperService {

    public static List<String> getLanguages(List<Developer> team) {
        if (team == null) {
            return Collections.emptyList();
        }

        return team.stream()
                .filter(Objects::nonNull)
                .map(Developer::getLanguages)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .distinct()
                .collect(Collectors.toList());
    }
}
