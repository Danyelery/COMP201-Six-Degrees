// Common interface for DFS, BFS and bidirectional BFS.

public interface SearchAlgorithm {

    SearchResult search(Graph graph, int startId, int targetId);
}
