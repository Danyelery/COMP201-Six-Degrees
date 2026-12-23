// Undirected actor graph stored as an adjacency list backed by MyHashTable.
public class Graph {

    private static class ActorEntry {
        MyLinkedList<Edge> edges = new MyLinkedList<>();
    }

    private final MyHashTable<Integer, ActorEntry> actors = new MyHashTable<>();
    private final int maxActorId;
    private final MyHashTable<Integer, Actor> people = new MyHashTable<>();
    private final MyHashTable<Integer, Movie> films = new MyHashTable<>();
    private final MyHashTable<String, MyLinkedList<Actor>> names = new MyHashTable<>();
    private final MyLinkedList<Actor> orderedActors = new MyLinkedList<>();
    private int actorCount;
    private int edgeCount;

    public Graph(int maxActorId) {
        this.maxActorId = maxActorId;
    }

    // Adds an empty adjacency list for the actor if it does not exist yet.
    public void addActor(int id) {
        if (id < 0 || id > maxActorId) {
            throw new IllegalArgumentException("Invalid actor ID: " + id);
        }

        if (actors.get(id) == null) {
            actors.put(id, new ActorEntry());
            actorCount++;
        }
    }

    public boolean hasActor(int id) {
        return id >= 0 && id <= maxActorId && actors.get(id) != null;
    }

    public MyLinkedList<Edge> neighbors(int id) {
        if (!hasActor(id)) {
            throw new IllegalArgumentException("Actor not found: " + id);
        }
        return actors.get(id).edges;
    }

    // Finds the edge between two actors, or returns null if they are not connected.
    public Edge findEdge(int from, int to) {
        for (Edge edge : neighbors(from)) {
            if (edge.getNeighborId() == to) {
                return edge;
            }
        }
        return null;
    }

    // Adds an undirected connection between actors a and b for the given movie.
    public void addEdge(int a, int b, int movieId) {
        if (!hasActor(a) || !hasActor(b)) {
            throw new IllegalArgumentException("Actor not found: " + a + ", " + b);
        }
        if (a == b) {
            return;
        }

        MyLinkedList<Edge> edgesA = actors.get(a).edges;
        MyLinkedList<Edge> edgesB = actors.get(b).edges;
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
    public Actor getActor(int id) { return people.get(id); }
    public Movie getMovie(int id) { return films.get(id); }
    public int movieCount() { return films.size(); }
    public Iterable<Actor> getActors() { return orderedActors; }

    private String key(String name) {
        return name.strip().toLowerCase(java.util.Locale.ROOT);
    }

    // Returns every actor matching the given name (case-insensitive, trimmed).
    public MyLinkedList<Actor> findActors(String name) {
        MyLinkedList<Actor> matches = names.get(key(name));
        return matches == null ? new MyLinkedList<>() : matches;
    }

    // Register one credit. Actor IDs distinguish people with the same name.
    boolean addCredit(int mid, String title, int year, int aid, String name) {
        Movie movie = films.get(mid);
        if (movie == null) {
            movie = new Movie(mid, title, year);
            films.put(mid, movie);
        }
        Actor actor = people.get(aid);
        if (actor == null) {
            addActor(aid);
            actor = new Actor(aid, name);
            people.put(aid, actor);
            orderedActors.add(actor);
            String normalized = key(name);
            MyLinkedList<Actor> group = names.get(normalized);
            if (group == null) {
                group = new MyLinkedList<>();
                names.put(normalized, group);
            }
            group.add(actor);
        }
        return movie.addActor(actor);
    }

    // Run once after reading the complete cast of each film.
    // Each actor builds one direction. Count a pair only on the smaller ID.
    void connectCasts() {
        for (Actor actor : orderedActors) {
            int a = actor.getId();
            MyLinkedList<Edge> list = neighbors(a);
            MyHashTable<Integer, Edge> seen = new MyHashTable<>();
            for (Edge existing : list) seen.put(existing.getNeighborId(), existing);
            for (Movie movie : actor.getMovies()) {
                for (Actor other : movie.getCast()) {
                    int b = other.getId();
                    if (a == b) continue;
                    Edge edge = seen.get(b);
                    if (edge == null) {
                        edge = new Edge(b, movie.getId());
                        seen.put(b, edge);
                        list.add(edge);
                        if (a < b) edgeCount++;
                    } else {
                        edge.addMovie(movie.getId());
                    }
                }
            }
        }
    }
}
