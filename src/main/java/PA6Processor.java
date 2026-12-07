import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.ArrayList;
import java.util.HashMap;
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

        List<String> playlist = buildPlaylist(songs, clusters, selections);

        if (playlist.isEmpty()) {
            throw new IllegalArgumentException("Error: no songs to recommend. " +
                    "Songs may have been removed. Try with a larger file or fewer selections");
        }

        writePlaylist(outputFile, playlist);

    }

    private static double calculateDistance(Song first, Song second) {
        double sum = 0.0;
        for (String user : first.getRatings().keySet()) {
            double diff = first.getNormalizedRating(user) - second.getNormalizedRating(user);
            sum += diff * diff;
        }
        return Math.sqrt(sum);
    }

    private static List<String> buildPlaylist(Map<String, Song> songs, List<Cluster> clusters, String[] selections) {
        Map<String, Double> candidateScores = new HashMap<>();

        for (String likedSongName : selections) {
            Song likedSong = songs.get(likedSongName);
            if (likedSong == null) {
                continue;
            }

            Cluster cluster = findCluster(likedSong, clusters);

            if (cluster == null) {
                continue;
            }

            processLikedSong(likedSong, cluster, candidateScores);
        }

        for (String selection : selections) {
            candidateScores.remove(selection);
        }

        return buildPlaylistResults(candidateScores);
    }

    private static void processLikedSong(Song likedSong, Cluster cluster, Map<String, Double> candidateScores) {
        
        for (Song candidate : cluster.getSongs()) {
            if (candidate.getName().equals(likedSong.getName())) {
                continue;
            }

            double distance = calculateDistance(likedSong, candidate);

            double score;
            if (distance == 0.0) {
                score = Double.MAX_VALUE;
            } else {
                score = 1.0 / distance;
            }

            updateBestScore(candidateScores, candidate, score);
        }
    }

    private static List<String> buildPlaylistResults(Map<String, Double> candidateScores) {
        List<PlaylistCandidate> candidates = new ArrayList<>();

        for (var entry : candidateScores.entrySet()) {
            candidates.add(new PlaylistCandidate(entry.getKey(), entry.getValue()));
        }

        candidates.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        List<String> playlist = new ArrayList<>();

        int limit = Math.min(20, candidates.size());

        for (int i = 0; i < limit; i++) {
            playlist.add(candidates.get(i).getSongName());
        }

        return playlist;
    }

    private static Cluster findCluster(Song song, List<Cluster> clusters) {

            for (Cluster cluster : clusters) {
                if (cluster.getSongs().contains(song)) {
                    return cluster;
                }
            }
            return null;
    }

    private static void updateBestScore(Map<String, Double> scores, Song candidate, double score){
        Double currentBest = scores.get(candidate.getName());

        if (currentBest == null || score>currentBest) {
            scores.put(candidate.getName(), score);
        }
    }

    private static void writePlaylist(String outputFile, List<String> playlist) throws IOException {
        try (Writer writer = new FileWriter(outputFile)) {
            for (int i = 0; i < playlist.size(); i++) {
                if (i > 0) {
                    writer.write("\n");
                }
                writer.write(playlist.get(i));
            }
        }
    }
}