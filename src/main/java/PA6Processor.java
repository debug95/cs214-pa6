import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PA6Processor {
    public static void run(String inputFile, String outputFile, String[] selections, String[] kUserSelections) {
        try {
            Validator.validateInputFile(inputFile);
            Validator.validateOutputPath(outputFile);
            process(inputFile, outputFile, selections, kUserSelections);
        } catch (FileNotFoundException e) {
            ErrorPrinter.printFileNotFound(inputFile);
        } catch (IllegalArgumentException e) {
            ErrorPrinter.print(e.getMessage());
        } catch (IOException e) {
            ErrorPrinter.print(e.getMessage());
        }
    }

    public static void process(String inputFile, String outputFile, String[] selections, String[] kUserSelections)
            throws IOException {

        UserDatabase database = new UserDatabase();

        PA3Processor.loadCsvIntoDatabase(inputFile, database);

        Map<String, User> users = database.getUsers();

        PA3Processor.removeUncooperativeUsers(users);

        if (users.size() < 2) {
            throw new IllegalArgumentException("at least two cooperative users are required");
        }

        Set<String> allSongs = PA3Processor.collectAllSongs(users);

        SelectionValidator.validateSelections(selections, allSongs);
        SelectionValidator.validateNoDuplicates(selections);

        RatingStats userStats = PA5Processor.buildUserStats(users);
        RatingStats songStats = PA5Processor.buildSongStats(inputFile);

        Map<String, User> normalizedUsers = PA5Processor.cloneUsers(users);

        PA3Processor.normalizeAllUsers(normalizedUsers);

        PA3Processor.fillMissingRatings(normalizedUsers, allSongs);
        PA3Processor.fillMissingRatings(users, allSongs);

        PA5Processor.fillPredictedRatings(users, normalizedUsers, allSongs);

        PA5Processor.fillRemainingRatings(users, allSongs, songStats, userStats);

        Map<String, Song> songs = SongPreparation.prepareSongs(users, allSongs, selections);

        List<String> usersInOrder = new ArrayList<>(users.keySet());

        List<Cluster> clusters = PA5Processor.initializeClusters(songs, kUserSelections, usersInOrder);

        for (int iteration = 0; iteration < 10; iteration++) {
            PA5Processor.assignSongsToClusters(songs, clusters);

            for (Cluster cluster : clusters) {
                cluster.recomputeCentroid(usersInOrder);
            }
        }
    }
}