
import java.awt.*;
import javax.swing.*;

// The window: choose an algorithm, type two actors, see the chain.
public class UserInterface extends JPanel {

    private Graph graph;
    private String[] labels;
    private SearchAlgorithm[] algorithms;

    JComboBox<String> choices = new JComboBox<>();
    JTextField from = new JTextField();
    JTextField to = new JTextField();
    JTextArea output = new JTextArea();

    // Builds the window.
    public UserInterface(Graph graph, String[] labels,
            SearchAlgorithm[] algorithms) {

        this.graph = graph;
        this.labels = labels;
        this.algorithms = algorithms;

        for (int i = 0; i < labels.length; i++) {
            choices.addItem(labels[i]);
        }

        JButton find = new JButton("Find chain");
        find.addActionListener(e -> runSearch());

        // Inputs are placed one under another.
        JPanel top = new JPanel(new GridLayout(0, 1));

        top.add(new JLabel("Algorithm:"));
        top.add(choices);

        top.add(new JLabel("From:"));
        top.add(from);

        top.add(new JLabel("To:"));
        top.add(to);

        top.add(find);

        output.setEditable(false);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);
    }

    // Runs when the button is clicked.
    void runSearch() {

        output.setText("");

        int start = findActor(from.getText());

        if (start == -1) {
            return;
        }

        int target = findActor(to.getText());

        if (target == -1) {
            return;
        }

        int chosen = choices.getSelectedIndex();

        SearchResult result = algorithms[chosen].search(
                graph, start, target);

        output.setText(format(graph, labels[chosen], result));

        // Shows the top of the result.
        output.setCaretPosition(0);
    }

    // Returns the actor ID, or -1 if there is a problem.
    private int findActor(String name) {

        name = name.trim();

        if (name.isEmpty()) {
            output.setText("Please enter both actor names.");
            return -1;
        }

        // Copies the matching actors' ids into an array.
        MyLinkedList<Actor> found = graph.findActors(name);
        int[] ids = new int[found.size()];
        int count = 0;

        for (Actor actor : found) {
            ids[count] = actor.getId();
            count++;
        }

        if (ids.length == 0) {
            output.setText("Actor not found: " + name);
            return -1;
        }

        if (ids.length == 1) {
            return ids[0];
        }

        // Several actors have the same name,
        // so the user picks one.
        String[] options = new String[ids.length];

        for (int i = 0; i < ids.length; i++) {
            options[i] = "ID " + ids[i]
                    + " - " + sampleMovie(ids[i]);
        }

        Object picked = JOptionPane.showInputDialog(
                this,
                "Which " + name + "?",
                "Select actor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        for (int i = 0; i < ids.length; i++) {
            if (options[i].equals(picked)) {
                return ids[i];
            }
        }

        output.setText("Search cancelled.");
        return -1;
    }

    // Turns the result into text.
    static String format(Graph graph, String algorithm,
            SearchResult result) {

        String text = algorithm + "\n\n";

        if (result.getStatus() == SearchResult.Status.INVALID_INPUT) {
            return text + "Invalid actor ID.";
        }

        if (result.getStatus() == SearchResult.Status.NOT_FOUND) {

            text += "No connection between these actors.\n";

        } else {

            text += "Chain length: " + result.getLinkCount() + "\n\n";

            text += actorName(graph, result.getActorPath()[0]) + "\n";

            for (int i = 0; i < result.getLinkCount(); i++) {

                text += " -> " + movieTitle(graph, result.getMoviePath()[i]);

                text += " -> "
                        + actorName(graph, result.getActorPath()[i + 1])
                        + "\n";
            }
        }

        // Converts nanoseconds to milliseconds.
        double time = result.getElapsedNanos() / 1000000.0;

        text += "\nExplored actors: " + result.getExpandedNodes();
        text += "\nExecution time: " + time + " ms";

        return text;
    }

    // Returns the actor's name from its id.
    private static String actorName(Graph graph, int id) {
        return graph.getActor(id).getName();
    }

    // Returns the movie's title from its id.
    private static String movieTitle(Graph graph, int id) {
        return graph.getMovie(id).getTitle();
    }

    // Returns one movie of the actor, to tell same-name actors apart.
    private String sampleMovie(int id) {
        for (Movie movie : graph.getActor(id).getMovies()) {
            return movie.getTitle() + " (" + movie.getYear() + ")";
        }
        return "no movie";
    }
}
