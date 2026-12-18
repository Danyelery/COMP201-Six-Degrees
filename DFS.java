// Uses a stack to perform depth-first search.
// Finds a path between two actors, but not always the shortest path.

public class DFS implements SearchAlgorithm {

    // Stores the previous actor and the movie connecting them.
    private static final class Step {

        final int from;
        final int movie;

        Step(int from, int movie) {
            this.from = from;
            this.movie = movie;
        }
    }

    @Override
    public SearchResult search(Graph graph, int startId, int targetId) {

        long begin = System.nanoTime();

        // Checks if both actors exist.
        if (!graph.hasActor(startId) || !graph.hasActor(targetId)) {
            return SearchResult.invalid(System.nanoTime() - begin);
        }

        MyStack open = new MyStack();
        MyHashTable<Integer, Boolean> closed = new MyHashTable<>();
        MyHashTable<Integer, Step> previous = new MyHashTable<>();

        int expanded = 0;

        open.push(startId);

        while (!open.isEmpty()) {

            int n = open.pop();

            // Checks if the target actor is found.
            if (n == targetId) {
                return buildResult(previous, startId, targetId,
                        expanded, begin);
            }

            // Skips actors that were already visited.
            if (closed.containsKey(n)) {
                continue;
            }

            closed.put(n, true);
            expanded++;

            // Gets the neighbors of the current actor.
            MyLinkedList<Edge> neighbors = graph.neighbors(n);

            Edge[] edges = new Edge[neighbors.size()];

            int index = 0;

            // Copies the neighbors into an array.
            for (Edge edge : neighbors) {
                edges[index] = edge;
                index++;
            }

            // Adds neighbors in reverse order.
            for (int i = edges.length - 1; i >= 0; i--) {

                int v = edges[i].getNeighborId();

                if (!closed.containsKey(v)) {

                    // Gets the first shared movie.
                    int movieId = edges[i].getMovieIds().iterator().next();

                    previous.put(v, new Step(n, movieId));

                    open.push(v);
                }
            }
        }

        return SearchResult.notFound(expanded,
                System.nanoTime() - begin);
    }

    // Builds the path from the starting actor to the target actor.
    private SearchResult buildResult(MyHashTable<Integer, Step> previous,
            int start, int target,
            int expanded, long begin) {

        MyStack actors = new MyStack();
        MyStack movies = new MyStack();

        int links = 0;
        int current = target;

        // Follows the path backwards.
        while (current != start) {

            Step step = previous.get(current);

            actors.push(current);
            movies.push(step.movie);

            current = step.from;
            links++;
        }

        int[] actorPath = new int[links + 1];
        int[] moviePath = new int[links];

        actorPath[0] = start;

        // Reverses the path using stacks.
        for (int i = 0; i < links; i++) {

            actorPath[i + 1] = actors.pop();
            moviePath[i] = movies.pop();
        }

        return SearchResult.found(actorPath, moviePath,
                expanded, System.nanoTime() - begin);
    }
}
