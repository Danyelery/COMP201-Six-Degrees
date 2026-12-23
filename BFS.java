// Uses a queue to perform breadth-first search.
// Actors are visited level by level, so the first path found is a shortest path.

public class BFS implements SearchAlgorithm {

    // Stores how an actor was reached: the previous actor and the shared movie.
    private static class Step {
        final int from;
        final int movie;
        final int distance;

        Step(int from, int movie, int distance) {
            this.from = from;
            this.movie = movie;
            this.distance = distance;
        }
    }

    // Finds a shortest path between two actors. Stops when the target is reached.
    @Override
    public SearchResult search(Graph graph, int startId, int targetId) {
        long begin = System.nanoTime();

        // Checks if both actors exist.
        if (graph == null || !graph.hasActor(startId) || !graph.hasActor(targetId)) {
            return SearchResult.invalid(System.nanoTime() - begin);
        }

        // The same actor: the distance is 0 and no movie is needed.
        if (startId == targetId) {
            return SearchResult.found(new int[]{startId}, new int[0],
                    0, System.nanoTime() - begin);
        }

        MyQueue<Integer> open = new MyQueue<>();
        MyHashTable<Integer, Step> discovered = new MyHashTable<>();
        int expanded = 0;

        open.enqueue(startId);
        discovered.put(startId, new Step(-1, -1, 0));

        while (!open.isEmpty()) {
            int current = open.dequeue();
            int nextDistance = discovered.get(current).distance + 1;
            expanded++;

            for (Edge edge : graph.neighbors(current)) {
                int neighbor = edge.getNeighborId();

                // The first way we reach an actor is the shortest one, so keep it.
                if (discovered.containsKey(neighbor)) {
                    continue;
                }

                // Marked when it is enqueued, so nobody enters the queue twice.
                int movieId = edge.getMovieIds().iterator().next();
                discovered.put(neighbor, new Step(current, movieId, nextDistance));

                if (neighbor == targetId) {
                    return buildResult(discovered, targetId, expanded, begin);
                }

                open.enqueue(neighbor);
            }
        }

        return SearchResult.notFound(expanded, System.nanoTime() - begin);
    }

    // Returns the shortest distance from the start to every reachable actor.
    // Does not stop early: it runs until the queue is empty.
    // Actors that are not in the returned table cannot be reached.
    public MyHashTable<Integer, Integer> distancesFrom(Graph graph, int startId) {
        if (graph == null || !graph.hasActor(startId)) {
            throw new IllegalArgumentException("Actor not found: " + startId);
        }

        MyQueue<Integer> open = new MyQueue<>();
        MyHashTable<Integer, Integer> distances = new MyHashTable<>();

        open.enqueue(startId);
        distances.put(startId, 0);

        while (!open.isEmpty()) {
            int current = open.dequeue();
            int nextDistance = distances.get(current) + 1;

            for (Edge edge : graph.neighbors(current)) {
                int neighbor = edge.getNeighborId();

                if (!distances.containsKey(neighbor)) {
                    distances.put(neighbor, nextDistance);
                    open.enqueue(neighbor);
                }
            }
        }

        return distances;
    }

    // Follows the steps from the target back to the start.
    // The distance tells us the path length, so the arrays are filled from the end.
    private SearchResult buildResult(MyHashTable<Integer, Step> discovered,
            int targetId, int expanded, long begin) {
        int links = discovered.get(targetId).distance;
        int[] actorPath = new int[links + 1];
        int[] moviePath = new int[links];

        int current = targetId;

        for (int i = links; i > 0; i--) {
            Step step = discovered.get(current);
            actorPath[i] = current;
            moviePath[i - 1] = step.movie;
            current = step.from;
        }

        actorPath[0] = current;

        return SearchResult.found(actorPath, moviePath,
                expanded, System.nanoTime() - begin);
    }
}
