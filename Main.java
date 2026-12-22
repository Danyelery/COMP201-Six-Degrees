import java.nio.file.Path;
import javax.swing.*;

// Loads the graph and starts the program.
public class Main {

    public static void main(String[] args) throws Exception {

        // Loads the real data.
        Graph graph = new DatasetLoader().load(Path.of("data/credits_clean.tsv"));

        // Names of the search algorithms.
        String[] labels = {"DFS", "BFS", "Bidirectional BFS"};

        // Creates the search algorithms.
        SearchAlgorithm[] algorithms = {
            new DFS(),
            new BFS(),
            new BidirectionalBFS()
        };

        // Creates the program window.
        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Six Degrees Explorer");

            frame.add(new UserInterface(graph, labels, algorithms));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(600, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
