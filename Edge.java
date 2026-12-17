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

    public void addMovie(int movieId) {
        // Avoid duplicates
        if (!vids.contains(movieId)) {
            vids.add(movieId);
        }
    }
}
