import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Reads credits_clean.tsv, applies an optional year cutoff and builds a Graph.
public class DatasetLoader {
    private static final String HEADER =
        "movie_id\tmovie_title\tyear\tactor_id\tactor_name\tbilling_order";

    private int rows, invalid, duplicates;

    public int rows() { return rows; }
    public int invalid() { return invalid; }
    public int duplicates() { return duplicates; }

    public Graph load(Path file) throws IOException {
        return load(file, 0);
    }

    // A strict cutoff of 2010 includes 2011 onwards.
    public Graph load(Path file, int afterYear) throws IOException {
        rows = invalid = duplicates = 0;
        Graph graph = new Graph(Integer.MAX_VALUE);
        try (BufferedReader input = Files.newBufferedReader(file)) {
            // Strip a UTF-8 BOM if present before validating the column header.
            String header = input.readLine();
            if (header == null || !HEADER.equals(header.replace("\uFEFF", ""))) {
                throw new IOException("Expected the six columns of credits_clean.tsv");
            }
            String line;
            while ((line = input.readLine()) != null) {
                rows++;
                // Keep empty fields so malformed lines are counted properly.
                String[] fields = line.split("\t", -1);
                if (fields.length != 6 || fields[1].isBlank() || fields[4].isBlank()) {
                    invalid++;
                    continue;
                }
                try {
                    int movieId = Integer.parseInt(fields[0].strip());
                    int year = Integer.parseInt(fields[2].strip());
                    int actorId = Integer.parseInt(fields[3].strip());
                    int order = Integer.parseInt(fields[5].strip());
                    if (movieId < 0 || actorId < 0 || year <= 0 || order < 0) {
                        invalid++;
                        continue;
                    }
                    if (year <= afterYear) continue;
                    boolean added = graph.addCredit(movieId, fields[1].strip(),
                            year, actorId, fields[4].strip());
                    if (!added) duplicates++;
                } catch (NumberFormatException badNumber) {
                    invalid++;
                }
            }
        }
        // Build all co-star edges once every film's cast is loaded.
        graph.connectCasts();
        return graph;
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length == 0 ? "data/credits_clean.tsv" : args[0]);
        int cutoff = args.length > 1 ? Integer.parseInt(args[1]) : 0;
        DatasetLoader loader = new DatasetLoader();
        long start = System.nanoTime();
        Graph graph = loader.load(file, cutoff);
        long elapsed = System.nanoTime() - start;
        System.out.println("Rows: " + loader.rows());
        System.out.println("Invalid: " + loader.invalid());
        System.out.println("Duplicates: " + loader.duplicates());
        System.out.println("Movies: " + graph.movieCount());
        System.out.println("Actors: " + graph.actorCount());
        System.out.println("Edges: " + graph.edgeCount());
        System.out.println("Load and build (ms): " + elapsed / 1_000_000);
        for (Actor actor : graph.findActors("Kevin Bacon")) {
            System.out.println(actor.getName() + " (" + actor.getId() + "), neighbors: "
                    + graph.neighbors(actor.getId()).size());
        }
    }
}
