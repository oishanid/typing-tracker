import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Starts the student typing tracker.
 * 
 * @author Oishani Dey
 * @version 11/19/26
 */
public class Main {
    /**
     * Loads the CSV file and opens the tracker window.
     *
     * @param args CSV file path that defaults to data/typing.csv
     */
    public static void main(String[] args) {
        String filePath = "data/typing.csv";
        if (args.length > 0) {
            filePath = args[0];
        }
        DataStore dataStore = new DataStore(filePath);
        try {
            dataStore.load();
        } catch (IOException | BadDataException e) {
            // ooh lambdas
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null, e.getMessage(), "Couldn't load typing data", JOptionPane.ERROR_MESSAGE));
            return;
        }
        SwingUtilities.invokeLater(() -> new TrackerGUI(dataStore).show());
    }
}