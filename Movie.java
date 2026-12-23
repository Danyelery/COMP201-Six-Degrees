// Stores a movie's details and its unique cast list.
public class Movie {

    private final int id;
    private final String title;
    private final int year;
    private final MyLinkedList<Actor> cast;
    // Used to skip duplicate credits for the same actor in this movie.
    private final MyHashTable<Integer, Actor> members;

    public Movie(int id, String title, int year) {
        this.id = id;
        this.title = title;
        this.year = year;
        this.cast = new MyLinkedList<>();
        this.members = new MyHashTable<>();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public MyLinkedList<Actor> getCast() {
        return cast;
    }

    // Adds the actor if not already in the cast and updates the actor's movie list.
    public boolean addActor(Actor actor) {

        if (members.containsKey(actor.getId())) {
            return false;
        }

        members.put(actor.getId(), actor);
        cast.add(actor);
        actor.addMovie(this);

        return true;
    }
}