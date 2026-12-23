// One adjacency-list edge: a neighbor actor id and the movies shared with them.
public class Edge {

    private int neighborId;
    private MyLinkedList<Integer> movieIds;

    public Edge(int neighborId, int movieId) {
        this.neighborId = neighborId;
        movieIds = new MyLinkedList<>();
        movieIds.add(movieId);
    }

    public int getNeighborId() {
        return neighborId;
    }

    public MyLinkedList<Integer> getMovieIds() {
        return movieIds;
    }

    // Records another shared movie if it is not already stored on this edge.
    public void addMovie(int movieId) {
        // Avoid duplicates
        if (!movieIds.contains(movieId)) {
            movieIds.add(movieId);
        }
    }
}
