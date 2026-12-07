public class PlaylistCandidate {
    private final String songName;
    private final double score;

    public PlaylistCandidate(String songName, double score) {
        this.songName = songName;
        this.score = score;
    }

    public String getSongName() {
        return songName;
    }

    public double getScore() {
        return score;
    }
}
