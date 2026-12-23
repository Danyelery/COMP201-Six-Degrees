import java.nio.file.Files;
import java.nio.file.Path;

// Checks DatasetLoader and Graph on a small temp file and on all three real snapshots.
public class DatasetTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    // Tests bad rows, duplicate credits, same-name actors, isolated nodes and year cutoffs.
    private static void smallTest() throws Exception {
        Path file = Files.createTempFile(Path.of("."), "cast", ".tsv");
        try {
            Files.writeString(file, "movie_id\tmovie_title\tyear\tactor_id\tactor_name\tbilling_order\n"
                + "1\tA\t2010\t10\tAlex\t0\n"
                + "2\tB\t2011\t20\tAlex\t0\n"
                + "1\tA\t2010\t20\tAlex\t1\n"
                + "1\tA\t2010\t20\tAlex\t1\n"
                + "2\tB\t2011\t10\tAlex\t1\n"
                + "3\tC\t2000\t30\tSam\t0\n"
                + "bad row\n"
                + "3\tC\tbad\t30\tSam\t0\n");
            DatasetLoader loader = new DatasetLoader();
            Graph g = loader.load(file);
            check(loader.invalid() == 2 && loader.duplicates() == 1, "Bad rows");
            check(g.findActors(" alex ").size() == 2, "Names");
            check(g.neighbors(30).isEmpty() && g.edgeCount() == 1, "Isolated actor");
            check(g.findEdge(10, 20).getMovieIds().size() == 2, "Shared movies");
            check(g.findEdge(20, 10).getMovieIds().contains(1), "Reverse edge");
            check(loader.load(file, 2010).movieCount() == 1, "2010 boundary");
            check(loader.load(file, 2000).movieCount() == 2, "2000 boundary");
            check(g.movieCount() == 3, "Graph independence");
        } finally {
            Files.deleteIfExists(file);
        }
    }

    // Loads one year snapshot, verifies counts and returns one CSV row for graph_summary.csv.
    private static String measure(int cutoff, int movies, int actors, int edges, int credits)
            throws Exception {
        DatasetLoader loader = new DatasetLoader();
        long start = System.nanoTime();
        Graph g = loader.load(Path.of("data/credits_clean.tsv"), cutoff);
        long ms = (System.nanoTime() - start) / 1_000_000;
        check(loader.rows() == 106084 && loader.invalid() == 0 && loader.duplicates() == 0, "Rows");
        check(g.actorCount() == actors && g.movieCount() == movies && g.edgeCount() == edges, "Counts");
        int records = 0;
        int filmsOnEdges = 0;
        for (Actor actor : g.getActors()) {
            for (Edge e : g.neighbors(actor.getId())) {
                check(e.getNeighborId() != actor.getId(), "Self loop");
                records++;
                filmsOnEdges += e.getMovieIds().size();
            }
        }
        check(records == 2 * edges && filmsOnEdges == 2 * credits, "Adjacency totals");
        if (cutoff == 0) {
            check(g.findEdge(65731, 8691).getMovieIds().contains(19995), "Avatar");
            check(g.getMovie(19995).getTitle().equals("Avatar"), "Title");
            check(g.getActor(4724).getName().equals("Kevin Bacon"), "Actor");
        }
        return (cutoff == 0 ? "all" : "after_" + cutoff) + "," + movies + "," + actors
               + "," + edges + "," + records + "," + ms + "\n";
    }

    public static void main(String[] args) throws Exception {
        smallTest();
        String csv = "dataset,movies,actors,unique_edges,adjacency_records,load_and_build_ms\n";
        csv += measure(2010, 1200, 20578, 702125, 709421);
        csv += measure(2000, 3289, 39984, 1431240, 1457874);
        csv += measure(0, 4760, 54588, 1997843, 2035196);
        System.out.print(csv);
        Files.writeString(Path.of("graph_summary.csv"), csv);
        System.out.println("All dataset checks passed.");
    }
}
