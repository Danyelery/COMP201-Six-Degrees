// One adjacency-list edge: a neighbor actor id and the movies shared with them.
public class Edge {

    private int nId;
    private MyLinkedList<Integer> vids;

    public Edge(int neighborId, int movieId) {
        this.nId = neighborId;
        vids = new MyLinkedList<>();
        vids.add(movieId);
    }

    public int getNeighborId() {
        return nId;
    }

    public MyLinkedList<Integer> getMovieIds() {
        return vids;
    }

    // Records another shared movie if it is not already stored on this edge.
    public void addMovie(int movieId) {
        // Avoid duplicates
        if (!vids.contains(movieId)) {
            vids.add(movieId);
        }
    }
}
