import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.Locale;

// Finds the most central actors of a sample and the Bacon numbers.
//
// Sample: Kevin Bacon and the actors with the most co-stars among everyone he
// can reach. Running a full BFS from every actor would be too slow, and actors
// with many co-stars are good candidates for a low average distance.
// The ranking is therefore only valid inside the sample, not for all actors.
public class HollywoodAnalysis {

    public static final int DEFAULT_SAMPLE_SIZE = 50;
    private static final int TOP_COUNT = 10;

    // An actor with the number of co-stars. More co-stars come first.
    private static class Popular implements Comparable<Popular> {
        final int actorId;
        final int coStars;

        Popular(int actorId, int coStars) {
            this.actorId = actorId;
            this.coStars = coStars;
        }

        @Override
        public int compareTo(Popular other) {
            if (coStars != other.coStars) {
                return Integer.compare(other.coStars, coStars);
            }
            return Integer.compare(actorId, other.actorId);
        }
    }

    // A sample actor with the average distance. The lowest average comes first.
    // Equal averages are ordered by actor ID, so the ranking never changes.
    public static class Candidate implements Comparable<Candidate> {
        final int actorId;
        final double average;
        final int reached;

        Candidate(int actorId, double average, int reached) {
            this.actorId = actorId;
            this.average = average;
            this.reached = reached;
        }

        @Override
        public int compareTo(Candidate other) {
            int byAverage = Double.compare(average, other.average);
            return byAverage != 0 ? byAverage : Integer.compare(actorId, other.actorId);
        }
    }

    private final Graph graph;
    private final BFS bfs = new BFS();

    public HollywoodAnalysis(Graph graph) {
        this.graph = graph;
    }

    // Returns the IDs of the sample. The center (Kevin Bacon) is always first.
    public int[] chooseSample(int centerId, int sampleSize) {
        Object[] reachable = bfs.distancesFrom(graph, centerId).keys();
        MyBinaryHeap<Popular> heap = new MyBinaryHeap<>();

        for (Object key : reachable) {
            int id = (Integer) key;
            if (id != centerId) {
                heap.insert(new Popular(id, graph.neighbors(id).size()));
            }
        }

        int[] sample = new int[Math.min(sampleSize, reachable.length)];
        sample[0] = centerId;
        for (int i = 1; i < sample.length; i++) {
            sample[i] = heap.removeMin().actorId;
        }
        return sample;
    }

    // Calculates the average distance from one actor to the others it can reach.
    // Returns null if nobody can be reached, because there is no average then.
    public Candidate averageDistance(int actorId) {
        MyHashTable<Integer, Integer> distances = bfs.distancesFrom(graph, actorId);

        // The actor is also in the table with distance 0, so it is not counted.
        int reached = distances.size() - 1;
        if (reached == 0) {
            return null;
        }

        long total = 0;
        for (Object key : distances.keys()) {
            total += distances.get((Integer) key);
        }
        return new Candidate(actorId, (double) total / reached, reached);
    }

    // Returns the sample ordered from the lowest average to the highest.
    public Candidate[] rank(int[] sample) {
        MyBinaryHeap<Candidate> heap = new MyBinaryHeap<>();

        for (int id : sample) {
            Candidate candidate = averageDistance(id);
            if (candidate != null) {
                heap.insert(candidate);
            }
        }

        Candidate[] ranking = new Candidate[heap.size()];
        for (int i = 0; i < ranking.length; i++) {
            ranking[i] = heap.removeMin();
        }
        return ranking;
    }

    // Counts the actors at each distance. Index 0 is the center itself.
    public int[] distanceCounts(int centerId) {
        MyHashTable<Integer, Integer> distances = bfs.distancesFrom(graph, centerId);
        Object[] keys = distances.keys();

        int farthest = 0;
        for (Object key : keys) {
            farthest = Math.max(farthest, distances.get((Integer) key));
        }

        int[] counts = new int[farthest + 1];
        for (Object key : keys) {
            counts[distances.get((Integer) key)]++;
        }
        return counts;
    }

    // Runs the whole analysis, prints it and writes the three CSV files.
    public void run(int centerId, int sampleSize) throws IOException {
        int[] sample = chooseSample(centerId, sampleSize);
        Candidate[] ranking = rank(sample);

        System.out.println("Sample size: " + sample.length);
        System.out.println("Lowest average distances in the sample:");

        try (PrintWriter top = new PrintWriter("centrality_top10.csv", "UTF-8");
             PrintWriter all = new PrintWriter("sample.csv", "UTF-8")) {
            top.println("rank,actor_id,name,average_distance,reached_actors");
            all.println("rank,actor_id,name,co_stars,average_distance,reached_actors");

            for (int i = 0; i < ranking.length; i++) {
                Candidate c = ranking[i];
                String name = graph.getActor(c.actorId).getName();
                String average = String.format(Locale.US, "%.4f", c.average);

                all.println((i + 1) + "," + c.actorId + "," + quote(name) + ","
                        + graph.neighbors(c.actorId).size() + "," + average + "," + c.reached);

                if (i < TOP_COUNT) {
                    top.println((i + 1) + "," + c.actorId + "," + quote(name) + ","
                            + average + "," + c.reached);
                    System.out.println((i + 1) + ". " + name + " (ID " + c.actorId + ") "
                            + average + ", reached " + c.reached);
                }
                if (c.actorId == centerId) {
                    System.out.println("   " + name + " is number " + (i + 1)
                            + " of " + ranking.length + " in the sample.");
                }
            }
        }

        int[] counts = distanceCounts(centerId);
        int unreachable = graph.actorCount();

        System.out.println("Distances from " + graph.getActor(centerId).getName() + ":");

        try (PrintWriter out = new PrintWriter("bacon_distribution.csv", "UTF-8")) {
            out.println("distance,actor_count");
            for (int d = 0; d < counts.length; d++) {
                out.println(d + "," + counts[d]);
                System.out.println(d + ": " + counts[d]);
                unreachable -= counts[d];
            }
            out.println("unreachable," + unreachable);
            System.out.println("unreachable: " + unreachable);
        }
    }

    // Puts a name in quotes, because names can contain commas.
    private static String quote(String text) {
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    // Finds the only actor with this name. Stops if the name is missing or shared,
    // because the analysis must not use the wrong person.
    private static Actor findOnlyActor(Graph graph, String name) {
        MyLinkedList<Actor> matches = graph.findActors(name);
        if (matches.size() != 1) {
            throw new IllegalStateException(
                    "Expected one actor named " + name + ", found " + matches.size());
        }
        return matches.iterator().next();
    }

    // Uses all movies. Another file path can be given as the first argument.
    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length == 0 ? "data/credits_clean.tsv" : args[0]);
        Graph graph = new DatasetLoader().load(file);
        Actor bacon = findOnlyActor(graph, "Kevin Bacon");

        System.out.println(bacon.getName() + " has ID " + bacon.getId());

        long begin = System.nanoTime();
        new HollywoodAnalysis(graph).run(bacon.getId(), DEFAULT_SAMPLE_SIZE);
        System.out.println("Analysis time: " + (System.nanoTime() - begin) / 1_000_000 + " ms");
    }
}
