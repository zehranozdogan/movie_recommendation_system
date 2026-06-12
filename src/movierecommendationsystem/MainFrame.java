package movierecommendationsystem;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

// 2 sekmeli ana pencere: hedef kullaniciya gore ve film puanlarina gore oneri
public class MainFrame extends JFrame {

    private static final int MOVIE_SLOTS = 5;
    private static final int COMBO_CHOICES = 10;

    private final DataLoader data;
    private final Recommender recommender;

    private JComboBox<Integer> targetCombo;
    private JTextField xFieldA;
    private JTextField kFieldA;
    private JTextArea outputA;

    private final List<JComboBox<MovieItem>> movieCombos = new ArrayList<>();
    private final List<JTextField> ratingFields = new ArrayList<>();
    private JTextField xFieldB;
    private JTextField kFieldB;
    private JTextArea outputB;

    public MainFrame(DataLoader data, Recommender recommender) {
        this.data = data;
        this.recommender = recommender;

        setTitle("Movie Recommendation System - Heap-Based Collaborative Filtering");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Get Recommendations by Target User", buildTargetUserPanel());
        tabs.addTab("Get Recommendations by Movies", buildMovieRatingPanel());
        add(tabs);

        setSize(760, 600);
        setMinimumSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
    }

    // Sekme A: hedef kullaniciya gore
    private JPanel buildTargetUserPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.add(new JLabel("Target User:"));
        targetCombo = new JComboBox<>();
        for (User u : data.getTargetUsers()) {
            targetCombo.addItem(u.getId());
        }
        controls.add(targetCombo);

        controls.add(new JLabel("X (users):"));
        xFieldA = new JTextField("3", 4);
        controls.add(xFieldA);

        controls.add(new JLabel("K (movies/user):"));
        kFieldA = new JTextField("5", 4);
        controls.add(kFieldA);

        JButton getBtn = new JButton("Get Recommendations");
        getBtn.addActionListener(e -> onRecommendByTargetUser());
        controls.add(getBtn);

        panel.add(controls, BorderLayout.NORTH);

        outputA = newOutputArea();
        panel.add(new JScrollPane(outputA), BorderLayout.CENTER);
        return panel;
    }

    private void onRecommendByTargetUser() {
        Integer targetId = (Integer) targetCombo.getSelectedItem();
        if (targetId == null) {
            return;
        }
        int x = readPositiveInt(xFieldA, "X");
        int k = readPositiveInt(kFieldA, "K");
        if (x < 0 || k < 0) {
            return;
        }
        User target = data.getTargetUser(targetId);
        List<Recommender.UserMovies> groups =
                recommender.recommendDetailed(target.getRatings(), x, k);
        outputA.setText(formatRecommendations("Target User " + targetId, x, k, groups));
        outputA.setCaretPosition(0);
    }

    // Sekme B: film puanlarina gore
    private JPanel buildMovieRatingPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JLabel hint = new JLabel("Select 5 different movies and rate each from 1 to 5:");
        hint.setAlignmentX(LEFT_ALIGNMENT);
        top.add(hint);
        top.add(Box.createVerticalStrut(6));

        // 5 satir: her satirda film combo + puan alani
        List<MovieItem> choices = pickRandomMovies(COMBO_CHOICES);
        JPanel grid = new JPanel(new GridLayout(MOVIE_SLOTS, 2, 6, 4));
        grid.setAlignmentX(LEFT_ALIGNMENT);
        for (int i = 0; i < MOVIE_SLOTS; i++) {
            JComboBox<MovieItem> combo = new JComboBox<>();
            for (MovieItem m : choices) {
                combo.addItem(m);
            }
            if (i < combo.getItemCount()) {
                combo.setSelectedIndex(i);
            }
            movieCombos.add(combo);

            JTextField rating = new JTextField(4);
            ratingFields.add(rating);

            JPanel ratingCell = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            ratingCell.add(new JLabel("Rating [1-5]:"));
            ratingCell.add(rating);

            grid.add(combo);
            grid.add(ratingCell);
        }
        top.add(grid);
        top.add(Box.createVerticalStrut(8));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        controls.add(new JLabel("X (users):"));
        xFieldB = new JTextField("3", 4);
        controls.add(xFieldB);
        controls.add(new JLabel("K (movies/user):"));
        kFieldB = new JTextField("5", 4);
        controls.add(kFieldB);

        JButton getBtn = new JButton("Get Recommendations");
        getBtn.addActionListener(e -> onRecommendByMovies());
        controls.add(getBtn);

        JButton shuffleBtn = new JButton("Shuffle Movies");
        shuffleBtn.addActionListener(e -> reshuffleMovieCombos());
        controls.add(shuffleBtn);

        controls.setAlignmentX(LEFT_ALIGNMENT);
        top.add(controls);

        panel.add(top, BorderLayout.NORTH);

        outputB = newOutputArea();
        panel.add(new JScrollPane(outputB), BorderLayout.CENTER);
        return panel;
    }

    private void onRecommendByMovies() {
        int[] selectedIds = new int[MOVIE_SLOTS];
        int[] selectedRatings = new int[MOVIE_SLOTS];
        Set<Integer> seen = new HashSet<>();

        for (int i = 0; i < MOVIE_SLOTS; i++) {
            MovieItem item = (MovieItem) movieCombos.get(i).getSelectedItem();
            if (item == null) {
                showError("Please select a movie in every row.");
                return;
            }
            if (!seen.add(item.getMovieId())) {
                showError("Please select 5 DIFFERENT movies (row " + (i + 1)
                        + " repeats an earlier choice).");
                return;
            }
            int rating;
            try {
                rating = Integer.parseInt(ratingFields.get(i).getText().trim());
            } catch (NumberFormatException ex) {
                showError("Rating in row " + (i + 1) + " must be an integer.");
                return;
            }
            if (rating < 1 || rating > 5) {
                showError("Rating in row " + (i + 1) + " must be between 1 and 5.");
                return;
            }
            selectedIds[i] = item.getMovieId();
            selectedRatings[i] = rating;
        }

        int x = readPositiveInt(xFieldB, "X");
        int k = readPositiveInt(kFieldB, "K");
        if (x < 0 || k < 0) {
            return;
        }

        int[] vector = recommender.buildUserVector(selectedIds, selectedRatings);
        List<Recommender.UserMovies> groups = recommender.recommendDetailed(vector, x, k);
        outputB.setText(formatRecommendations("Your Ratings", x, k, groups));
        outputB.setCaretPosition(0);
    }

    private void reshuffleMovieCombos() {
        List<MovieItem> choices = pickRandomMovies(COMBO_CHOICES);
        for (int i = 0; i < movieCombos.size(); i++) {
            JComboBox<MovieItem> combo = movieCombos.get(i);
            combo.removeAllItems();
            for (MovieItem m : choices) {
                combo.addItem(m);
            }
            if (i < combo.getItemCount()) {
                combo.setSelectedIndex(i);
            }
        }
    }

    // movies.csv'den n rastgele film sec
    private List<MovieItem> pickRandomMovies(int n) {
        List<MovieItem> all = new ArrayList<>();
        for (Map.Entry<Integer, String> e : data.getMovieTitles().entrySet()) {
            if (e.getValue() != null && !e.getValue().isEmpty()) {
                all.add(new MovieItem(e.getKey(), e.getValue()));
            }
        }
        Collections.shuffle(all);
        return new ArrayList<>(all.subList(0, Math.min(n, all.size())));
    }

    private JTextArea newOutputArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        return area;
    }

    private String formatRecommendations(String who, int x, int k,
                                         List<Recommender.UserMovies> groups) {
        StringBuilder sb = new StringBuilder();
        sb.append("Top ").append(x).append(" * ").append(k)
          .append(" Recommendations for ").append(who).append(":\n\n");

        int index = 1;
        int total = 0;
        for (Recommender.UserMovies g : groups) {
            sb.append(String.format("From most similar user %d (similarity = %.4f):%n",
                    g.userId, g.similarity));
            for (String movie : g.movies) {
                sb.append(String.format("   %2d. %s%n", index++, movie));
                total++;
            }
            sb.append('\n');
        }

        if (total == 0) {
            sb.append("(No recommendations - try different X/K or ratings.)\n");
        } else {
            // FIX: beklenen X*K'dan az film geldiyse kullaniciya acikla
            sb.append("Total: ").append(total).append(" movies");
            if (total < x * k) {
                sb.append(" (Note: some users had fewer than K unwatched movies with known titles)");
            } else {
                sb.append(" (X * K = ").append(x * k).append(")");
            }
            sb.append(".\n");
        }
        return sb.toString();
    }

    private int readPositiveInt(JTextField field, String label) {
        int value;
        try {
            value = Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException ex) {
            showError(label + " must be a whole number.");
            return -1;
        }
        if (value <= 0) {
            showError(label + " must be greater than 0.");
            return -1;
        }
        return value;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid input",
                JOptionPane.WARNING_MESSAGE);
    }
}