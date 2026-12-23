public class SearchResult {

        public enum Status {
        FOUND,
        NOT_FOUND,
        INVALID_INPUT
    }

    private final Status status;
    private final int[] actorPath;
    private final int[] moviePath;
    private final int linkCount;
    private final int expandedNodes;
    private final long elapsedNanos;
    private final String message;

        public SearchResult(
            Status status,
            int[] actorPath,
            int[] moviePath,
            int linkCount,
            int expandedNodes,
            long elapsedNanos,
            String message) {
        this.status = status;
        this.actorPath = actorPath != null ? actorPath : new int[0];
        this.moviePath = moviePath != null ? moviePath : new int[0];
        this.linkCount = linkCount;
        this.expandedNodes = expandedNodes;
        this.elapsedNanos = elapsedNanos;
        this.message = message;
    }

        public static SearchResult found(
            int[] actorPath,
            int[] moviePath,
            int expandedNodes,
            long elapsedNanos) {
        int links = moviePath != null ? moviePath.length : 0;
        return new SearchResult(Status.FOUND, actorPath, moviePath, links, expandedNodes, elapsedNanos, null);
    }

        public static SearchResult notFound(int expandedNodes, long elapsedNanos) {
        return new SearchResult(Status.NOT_FOUND, new int[0], new int[0], -1, expandedNodes, elapsedNanos, null);
    }

        public static SearchResult invalidInput(String message) {
        return new SearchResult(Status.INVALID_INPUT, new int[0], new int[0], -1, 0, 0L, message);
    }

    public static SearchResult invalid(long elapsedNanos) {
        return new SearchResult(Status.INVALID_INPUT, new int[0], new int[0], -1, 0, elapsedNanos, null);
    }

    public Status getStatus() {
        return status;
    }

    public boolean isFound() {
        return status == Status.FOUND;
    }

    public int[] getActorPath() {
        return actorPath;
    }

    public int[] getMoviePath() {
        return moviePath;
    }

    public int getLinkCount() {
        return linkCount;
    }

    public int getExpandedNodes() {
        return expandedNodes;
    }

    public long getElapsedNanos() {
        return elapsedNanos;
    }

    public double getElapsedMillis() {
        return elapsedNanos / 1_000_000.0;
    }

    public String getMessage() {
        return message;
    }
}
