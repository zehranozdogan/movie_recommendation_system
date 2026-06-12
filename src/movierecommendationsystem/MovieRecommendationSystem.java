package movierecommendationsystem;

import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class MovieRecommendationSystem {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) {
        }
        SwingUtilities.invokeLater(MovieRecommendationSystem::launch);
    }

    private static void launch() {
        DataLoader data = new DataLoader();

        // CSV'ler bulunamazsa kullaniciya klasor sectir
        while (!tryLoad(data)) {
            int choice = JOptionPane.showConfirmDialog(null,
                    "Could not find the data files (main_data.csv, target_user.csv, movies.csv).\n"
                    + "Would you like to locate the folder that contains them?",
                    "Data files not found",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                System.exit(0);
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select the folder containing the CSV files");
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                DataLoader.setBaseDir(chooser.getSelectedFile());
            } else {
                System.exit(0);
            }
        }

        Recommender recommender = new Recommender(data);
        new MainFrame(data, recommender).setVisible(true);
    }

    private static boolean tryLoad(DataLoader data) {
        try {
            data.loadAll();
            return true;
        } catch (IOException e) {
            return false;
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "The data files could not be read:\n" + e.getMessage(),
                    "Error reading data", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
