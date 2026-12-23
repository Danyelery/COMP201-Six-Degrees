import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

// Runs DFS, BFS and bidirectional BFS on the three movie graphs using the shared pairs list.
// Writes each timed run to raw_results.csv and the per-query averages to query_summary.csv.
public class Benchmark {

    private static final int WARMUP_RUNS = 1;
    private static final int MEASURED_RUNS = 5;

    public static class ActorPair {
        int startId;
        int targetId;
        String category;

        public ActorPair(int startId, int targetId, String category) {
            this.startId = startId;
            this.targetId = targetId;
            this.category = category;
        }
    }

    // Reads start_id,target_id,category rows into a growing plain array (no ArrayList).
    public static ActorPair[] loadPairs(String path) throws IOException {
        ActorPair[] pairs = new ActorPair[64];
        int count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    continue;
                }
                int startId = Integer.parseInt(parts[0].trim());
                int targetId = Integer.parseInt(parts[1].trim());
                String category = parts[2].trim();

                if (count == pairs.length) {
                    ActorPair[] bigger = new ActorPair[pairs.length * 2];
                    System.arraycopy(pairs, 0, bigger, 0, count);
                    pairs = bigger;
                }
                pairs[count++] = new ActorPair(startId, targetId, category);
            }
        }

        ActorPair[] result = new ActorPair[count];
        System.arraycopy(pairs, 0, result, 0, count);
        return result;
    }

    public static void writeHeaders(PrintWriter rawOut, PrintWriter summaryOut) {
        rawOut.println("dataset,start_id,target_id,category,algorithm,run,status,link_count,expanded_nodes,elapsed_nanos,elapsed_ms");
        summaryOut.println("dataset,start_id,target_id,category,algorithm,status,link_count,avg_expanded_nodes,avg_elapsed_nanos,avg_elapsed_ms");
    }

    // Runs every pair and algorithm on one graph and records raw and averaged results.
    public static void runSuite(
            String datasetName,
            Graph graph,
            ActorPair[] pairs,
            SearchAlgorithm[] algorithms,
            String[] algoNames,
            PrintWriter rawOut,
            PrintWriter summaryOut) {
        for (int p = 0; p < pairs.length; p++) {
            ActorPair pair = pairs[p];
            if (!graph.hasActor(pair.startId) || !graph.hasActor(pair.targetId)) {
                continue;
            }

            SearchResult.Status bfsStatus = null;
            int bfsLinks = -1;
            SearchResult.Status bidirStatus = null;
            int bidirLinks = -1;

            for (int a = 0; a < algorithms.length; a++) {
                SearchAlgorithm algo = algorithms[a];
                String algoName = algoNames[a];

                // Unmeasured warm-up run so the JVM finishes JIT compiling before timing.
                for (int w = 0; w < WARMUP_RUNS; w++) {
                    algo.search(graph, pair.startId, pair.targetId);
                }

                long totalExpanded = 0;
                long totalNanos = 0;
                SearchResult.Status lastStatus = null;
                int lastLinks = -1;
                String linkText = "";

                for (int r = 1; r <= MEASURED_RUNS; r++) {
                    SearchResult res = algo.search(graph, pair.startId, pair.targetId);
                    lastStatus = res.getStatus();
                    lastLinks = res.getLinkCount();
                    // Keep link_count blank for unreachable pairs as agreed in the project plan.
                    if (lastStatus == SearchResult.Status.FOUND) {
                        linkText = String.valueOf(lastLinks);
                    } else {
                        linkText = "";
                    }

                    totalExpanded += res.getExpandedNodes();
                    totalNanos += res.getElapsedNanos();

                    // Use Locale.US so decimals always use a dot instead of a comma.
                    rawOut.printf(
                            Locale.US,
                            "%s,%d,%d,%s,%s,%d,%s,%s,%d,%d,%.6f%n",
                            datasetName,
                            pair.startId,
                            pair.targetId,
                            pair.category,
                            algoName,
                            r,
                            lastStatus.name(),
                            linkText,
                            res.getExpandedNodes(),
                            res.getElapsedNanos(),
                            res.getElapsedMillis());
                }

                if ("BFS".equals(algoName)) {
                    bfsStatus = lastStatus;
                    bfsLinks = lastLinks;
                } else if ("BidirectionalBFS".equals(algoName)) {
                    bidirStatus = lastStatus;
                    bidirLinks = lastLinks;
                }

                double avgExpanded = (double) totalExpanded / MEASURED_RUNS;
                double avgNanos = (double) totalNanos / MEASURED_RUNS;
                double avgMillis = avgNanos / 1_000_000.0;

                summaryOut.printf(
                        Locale.US,
                        "%s,%d,%d,%s,%s,%s,%s,%.2f,%.2f,%.6f%n",
                        datasetName,
                        pair.startId,
                        pair.targetId,
                        pair.category,
                        algoName,
                        lastStatus.name(),
                        linkText,
                        avgExpanded,
                        avgNanos,
                        avgMillis);
            }

            // Sanity check: BFS and bidirectional BFS should always agree on shortest distance.
            if (bfsStatus != null && bidirStatus != null
                    && (bfsStatus != bidirStatus || bfsLinks != bidirLinks)) {
                System.err.printf(
                        "Mismatch on %s (%d -> %d): BFS=%s(%d) vs BidirectionalBFS=%s(%d)%n",
                        datasetName,
                        pair.startId,
                        pair.targetId,
                        bfsStatus,
                        bfsLinks,
                        bidirStatus,
                        bidirLinks);
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Path tsvPath = Paths.get(args.length > 0 ? args[0] : "data/credits_clean.tsv");
        String pairsPath = args.length > 1 ? args[1] : "pairs.csv";

        ActorPair[] pairs = loadPairs(pairsPath);

        SearchAlgorithm[] algorithms = new SearchAlgorithm[]{
                new DFS(),
                new BFS(),
                new BidirectionalBFS()
        };
        String[] algoNames = new String[]{
                "DFS",
                "BFS",
                "BidirectionalBFS"
        };

        // Load each year snapshot with a fresh DatasetLoader so graphs stay independent.
        Graph g2010 = new DatasetLoader().load(tsvPath, 2010);
        Graph g2000 = new DatasetLoader().load(tsvPath, 2000);
        Graph gAll = new DatasetLoader().load(tsvPath);

        try (PrintWriter rawOut = new PrintWriter(new FileWriter("raw_results.csv"));
             PrintWriter summaryOut = new PrintWriter(new FileWriter("query_summary.csv"))) {
            writeHeaders(rawOut, summaryOut);
            runSuite("after_2010", g2010, pairs, algorithms, algoNames, rawOut, summaryOut);
            runSuite("after_2000", g2000, pairs, algorithms, algoNames, rawOut, summaryOut);
            runSuite("all_movies", gAll, pairs, algorithms, algoNames, rawOut, summaryOut);
        }

        System.out.println("Benchmark completed: raw_results.csv and query_summary.csv created.");
    }
}
