import java.util.HashSet;
import java.util.Set;

final public class SelectionValidator {
    private SelectionValidator() {
    }

    public static void validateSelections(String[] selections, Set<String> allSongs) {

        for (String song : selections) {
            if (!allSongs.contains(song)) {
                throw new IllegalArgumentException("selected songs must exist");
            }
        }
    }

    public static void validateNoDuplicates(String[] selections) {

        Set<String> unique = new HashSet<>();

        for (String song : selections) {
            if (!unique.add(song)) {
                throw new IllegalArgumentException("duplicate song selections");
            }
        }
    }
}
