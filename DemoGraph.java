public class DemoGraph {

    public static Graph build() {

        Graph graph = new Graph(24);

        // Add actors A to H
        for (int i = 1; i <= 8; i++) {
            graph.addActor(i);
        }

        // Add isolated actor X
        graph.addActor(24);

        // Actors A, B and C played in M1
        graph.addEdge(1, 2, 1);
        graph.addEdge(1, 3, 1);
        graph.addEdge(2, 3, 1);

        // Add remaining connections
        graph.addEdge(1, 8, 2);
        graph.addEdge(2, 4, 3);
        graph.addEdge(3, 5, 4);
        graph.addEdge(4, 5, 5);
        graph.addEdge(8, 7, 6);
        graph.addEdge(5, 7, 7);
        graph.addEdge(7, 6, 8);

        return graph;
    }

    public static void main(String[] args) {

        Graph graph = build();

        System.out.println("Actor count: " + graph.actorCount());
        System.out.println("Edge count: " + graph.edgeCount());

        System.out.println("\nAdjacency List:");

        for (int i = 1; i <= 24; i++) {

            if (!graph.hasActor(i)) {
                continue;
            }

            char actorName = (char) ('A' + i - 1);

            System.out.print(actorName + " -> ");

            for (Edge edge : graph.neighbors(i)) {

                char neighborName =
                    (char) ('A' + edge.getNeighborId() - 1);

                System.out.print(neighborName + " (");

                for (int movieId : edge.getMovieIds()) {
                    System.out.print("M" + movieId);
                }

                System.out.print(") ");
            }

            System.out.println();
        }

        System.out.println("\nTest Results:");

        System.out.println("A neighbor count: "
                + graph.neighbors(1).size());

        System.out.println("X neighbor count: "
                + graph.neighbors(24).size());

        System.out.println("A-B connection: "
                + (graph.findEdge(1, 2) != null));

        System.out.println("A-F direct connection: "
                + (graph.findEdge(1, 6) != null));
    }
}
