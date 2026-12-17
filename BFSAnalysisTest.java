import java.util.Arrays;
import java.util.Random;

// Tests for MyQueue, BFS, MyBinaryHeap and HollywoodAnalysis.
// Run with: java BFSAnalysisTest
public class BFSAnalysisTest {

    private static int passed;
    private static int failed;

    private static void check(String name, boolean ok) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    public static void main(String[] args) {
        testQueue();
        testHeap();
        testDemoGraph();
        testCentrality();
        testEqualPaths();
        testRandomGraphs();

        System.out.println("\nPassed: " + passed + ", failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testQueue() {
        MyQueue<String> queue = new MyQueue<>();
        queue.enqueue("A");
        queue.enqueue("B");
        queue.enqueue("C");
        check("queue returns A, B, C in order", queue.dequeue().equals("A")
                && queue.dequeue().equals("B") && queue.dequeue().equals("C"));
        check("queue is empty at the end", queue.isEmpty() && queue.size() == 0);

        queue.enqueue("D");
        queue.enqueue("E");
        check("queue works again after it was emptied", queue.size() == 2
                && queue.dequeue().equals("D") && queue.dequeue().equals("E"));

        boolean thrown = false;
        try {
            queue.dequeue();
        } catch (IllegalStateException e) {
            thrown = true;
        }
        check("dequeue on an empty queue gives an error", thrown);

        MyQueue<Integer> first = new MyQueue<>();
        MyQueue<Integer> second = new MyQueue<>();
        first.enqueue(1);
        second.enqueue(2);
        check("two queues do not share items", first.dequeue() == 1
                && first.isEmpty() && second.size() == 1 && second.dequeue() == 2);
    }

    private static void testHeap() {
        Random random = new Random(201);
        MyBinaryHeap<Integer> heap = new MyBinaryHeap<>();
        int[] expected = new int[500];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = random.nextInt(100);
            heap.insert(expected[i]);
        }
        Arrays.sort(expected);

        boolean sorted = true;
        for (int value : expected) {
            sorted &= heap.removeMin() == value;
        }
        check("heap removes 500 items in sorted order", sorted && heap.isEmpty());
    }

    private static void testDemoGraph() {
        Graph graph = DemoGraph.build();
        BFS bfs = new BFS();

        SearchResult result = bfs.search(graph, 1, 6);
        check("A to F is A-H-G-F", Arrays.equals(result.getActorPath(), new int[]{1, 8, 7, 6}));
        check("A to F uses M2, M6, M8", Arrays.equals(result.getMoviePath(), new int[]{2, 6, 8}));
        check("A to F has 3 links", result.getLinkCount() == 3);

        SearchResult same = bfs.search(graph, 1, 1);
        check("A to A has 0 links", same.isFound() && same.getLinkCount() == 0);
        check("A to X is not found",
                bfs.search(graph, 1, 24).getStatus() == SearchResult.Status.NOT_FOUND);
        check("unknown ID is invalid input",
                bfs.search(graph, 1, 20).getStatus() == SearchResult.Status.INVALID_INPUT);

        MyHashTable<Integer, Integer> distances = bfs.distancesFrom(graph, 1);
        check("distancesFrom(A) reaches 8 actors and not X", distances.size() == 8
                && !distances.containsKey(24) && distances.get(1) == 0 && distances.get(6) == 3);
    }

    private static void testCentrality() {
        // A - B - C
        Graph line = new Graph(3);
        for (int id = 1; id <= 3; id++) {
            line.addActor(id);
        }
        line.addEdge(1, 2, 1);
        line.addEdge(2, 3, 2);

        HollywoodAnalysis analysis = new HollywoodAnalysis(line);
        check("average of B is 1", analysis.averageDistance(2).average == 1.0);
        check("average of A is 1.5", analysis.averageDistance(1).average == 1.5);

        HollywoodAnalysis.Candidate[] ranking = analysis.rank(new int[]{3, 1, 2});
        check("equal averages are ordered by ID", ranking[0].actorId == 2
                && ranking[1].actorId == 1 && ranking[2].actorId == 3);

        Graph demo = DemoGraph.build();
        HollywoodAnalysis demoAnalysis = new HollywoodAnalysis(demo);
        check("isolated actor has no average", demoAnalysis.averageDistance(24) == null);
        check("Bacon counts of A are 1, 3, 3, 1", Arrays.equals(
                demoAnalysis.distanceCounts(1), new int[]{1, 3, 3, 1}));
        check("sample starts with the center", demoAnalysis.chooseSample(6, 3)[0] == 6
                && demoAnalysis.chooseSample(6, 3).length == 3);
    }

    // Two paths of the same length: 1-2-4 and 1-3-4.
    private static void testEqualPaths() {
        Graph graph = new Graph(4);
        for (int id = 1; id <= 4; id++) {
            graph.addActor(id);
        }
        graph.addEdge(1, 2, 1);
        graph.addEdge(1, 3, 2);
        graph.addEdge(2, 4, 3);
        graph.addEdge(3, 4, 4);
        check("two equal paths: BFS and bidirectional BFS both give 2",
                new BFS().search(graph, 1, 4).getLinkCount() == 2
                && new BidirectionalBFS().search(graph, 1, 4).getLinkCount() == 2);
    }

    // Compares both searches and distancesFrom for every pair in random graphs.
    private static void testRandomGraphs() {
        Random random = new Random(201);
        BFS bfs = new BFS();
        BidirectionalBFS bidirectional = new BidirectionalBFS();
        int pairs = 0;
        int different = 0;
        int badPaths = 0;

        for (int g = 0; g < 100; g++) {
            int n = 2 + random.nextInt(30);
            Graph graph = new Graph(n);
            for (int id = 1; id <= n; id++) {
                graph.addActor(id);
            }
            int edges = random.nextInt(2 * n);
            for (int i = 0; i < edges; i++) {
                graph.addEdge(1 + random.nextInt(n), 1 + random.nextInt(n), random.nextInt(50));
            }

            for (int a = 1; a <= n; a++) {
                MyHashTable<Integer, Integer> distances = bfs.distancesFrom(graph, a);
                for (int b = 1; b <= n; b++) {
                    SearchResult one = bfs.search(graph, a, b);
                    SearchResult two = bidirectional.search(graph, a, b);
                    int expected = distances.containsKey(b) ? distances.get(b) : -1;
                    pairs++;
                    if (one.getLinkCount() != expected || two.getLinkCount() != expected) {
                        different++;
                    }
                    if (one.isFound() && !validPath(graph, one, a, b)) {
                        badPaths++;
                    }
                }
            }
        }
        check("BFS and bidirectional BFS agree on " + pairs + " random pairs", different == 0);
        check("every BFS path uses real connections", badPaths == 0);
    }

    private static boolean validPath(Graph graph, SearchResult result, int start, int target) {
        int[] actors = result.getActorPath();
        int[] movies = result.getMoviePath();
        if (actors[0] != start || actors[actors.length - 1] != target
                || actors.length != movies.length + 1) {
            return false;
        }
        for (int i = 0; i < movies.length; i++) {
            Edge edge = graph.findEdge(actors[i], actors[i + 1]);
            if (edge == null || !edge.getMovieIds().contains(movies[i])) {
                return false;
            }
        }
        return true;
    }
}
