// Stores one actor's id, name and the movies they appeared in.
public class Actor {

    private final int id;
    private final String name;
    private final MyLinkedList<Movie> movies;

    public Actor(int id, String name) {
        this.id = id;
        this.name = name;
        this.movies = new MyLinkedList<>();
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MyLinkedList<Movie> getMovies() {
        return movies;
    }

    // Called from Movie.addActor so both sides stay linked.
    public void addMovie(Movie movie) {
        movies.add(movie);
    }
}