public class Graph {

    private static class ActorEntry {
        MyLinkedList<Edge> edges = new MyLinkedList<>();
    }

    private final ActorEntry[] actors;
    private int actorCount;
    private int edgeCount;

    public Graph(int maxActorId) {
        this.actors = new ActorEntry[maxActorId + 1];
    }

    public void addActor(int id) {
        if (id < 0 || id >= actors.length) {
            throw new IllegalArgumentException("Invalid actor ID: " + id);
        }

        if (actors[id] == null) {
            actors[id] = new ActorEntry();
            actorCount++;
        }
    }

    public boolean hasActor(int id) {
        return id >= 0 && id < actors.length && actors[id] != null;
    }

    public MyLinkedList<Edge> neighbors(int id) {
        if (!hasActor(id)) {
            throw new IllegalArgumentException("Actor not found: " + id);
        }
        return actors[id].edges;
    }

    public Edge findEdge(int from, int to) {
        for (Edge edge : neighbors(from)) {
            if (edge.getNeighborId() == to) {
                return edge;
            }
        }
        return null;
    }

    public void addEdge(int a, int b, int movieId) {
        if (!hasActor(a) || !hasActor(b)) {
            throw new IllegalArgumentException("Actor not found: " + a + ", " + b);
        }
        if (a == b) {
            return;
        }

        MyLinkedList<Edge> edgesA = actors[a].edges;
        MyLinkedList<Edge> edgesB = actors[b].edges;
        Edge existing = findEdge(a, b);

        if (existing == null) {
            edgesA.add(new Edge(b, movieId));
            edgesB.add(new Edge(a, movieId));
            edgeCount++;
        } else {
            existing.addMovie(movieId);
            findEdge(b, a).addMovie(movieId);
        }
    }

    public int actorCount() {
        return actorCount;
    }

    public int edgeCount() {
        return edgeCount;
    }
}
