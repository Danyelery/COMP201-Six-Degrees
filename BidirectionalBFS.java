public class BidirectionalBFS implements SearchAlgorithm {

    private static class Info {
        int parent;
        int movie;
        int dist;

        Info(int parent, int movie, int dist) {
            this.parent = parent;
            this.movie = movie;
            this.dist = dist;
        }
    }

    @Override
    public SearchResult search(Graph graph, int startId, int targetId) {
        long startTime = System.nanoTime();

        if (graph == null || !graph.hasActor(startId) || !graph.hasActor(targetId)) {
            return SearchResult.invalid(System.nanoTime() - startTime);
        }

        if (startId == targetId) {
            return SearchResult.found(new int[]{startId}, new int[0], 0, System.nanoTime() - startTime);
        }

        MyQueue<Integer> openS = new MyQueue<>();
        MyQueue<Integer> openT = new MyQueue<>();
        MyHashTable<Integer, Info> infoS = new MyHashTable<>();
        MyHashTable<Integer, Info> infoT = new MyHashTable<>();

        openS.enqueue(startId);
        infoS.put(startId, new Info(-1, -1, 0));

        openT.enqueue(targetId);
        infoT.put(targetId, new Info(-1, -1, 0));

        int expanded = 0;

        while (!openS.isEmpty() && !openT.isEmpty()) {
            MyQueue<Integer> open;
            MyHashTable<Integer, Info> info;
            MyHashTable<Integer, Info> other;

            if (openS.size() <= openT.size()) {
                open = openS;
                info = infoS;
                other = infoT;
            } else {
                open = openT;
                info = infoT;
                other = infoS;
            }

            Integer meet = null;
            int bestDist = Integer.MAX_VALUE;
            int levelSize = open.size();

            for (int i = 0; i < levelSize; i++) {
                int n = open.dequeue();
                expanded++;

                for (Edge e : graph.neighbors(n)) {
                    int v = e.getNeighborId();
                    if (!info.containsKey(v)) {
                        int movieId = e.getMovieIds().iterator().next();
                        int newDist = info.get(n).dist + 1;
                        info.put(v, new Info(n, movieId, newDist));
                        open.enqueue(v);

                        if (other.containsKey(v)) {
                            int total = newDist + other.get(v).dist;
                            if (meet == null || total < bestDist) {
                                meet = v;
                                bestDist = total;
                            }
                        }
                    }
                }
            }

            if (meet != null) {
                return joinPaths(infoS, infoT, meet, expanded, startTime);
            }
        }

        return SearchResult.notFound(expanded, System.nanoTime() - startTime);
    }

    private SearchResult joinPaths(
            MyHashTable<Integer, Info> infoS,
            MyHashTable<Integer, Info> infoT,
            int meet,
            int expanded,
            long startTime) {
        int distS = infoS.get(meet).dist;
        int distT = infoT.get(meet).dist;

        int[] actors = new int[distS + distT + 1];
        int[] movies = new int[distS + distT];

        int cur = meet;
        for (int i = distS; i >= 0; i--) {
            actors[i] = cur;
            Info nodeInfo = infoS.get(cur);
            if (i > 0) {
                movies[i - 1] = nodeInfo.movie;
                cur = nodeInfo.parent;
            }
        }

        cur = meet;
        for (int i = 0; i < distT; i++) {
            Info nodeInfo = infoT.get(cur);
            movies[distS + i] = nodeInfo.movie;
            cur = nodeInfo.parent;
            actors[distS + i + 1] = cur;
        }

        return SearchResult.found(actors, movies, expanded, System.nanoTime() - startTime);
    }
}
