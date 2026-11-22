import java.time.LocalDate;

/**
 * Entry point of the typing tracker
 * 
 * @author Oishani Dey
 * @version 11/19/26
 */
public class Main {

    /**
     * Starts the program.
     * 
     * @param args command-line arguments (CSV filename)
     */
    public static void main(String[] args) {
        try {
            TypingSession s = new EnglishSession(LocalDate.of(2026, 12, 6), 1, "baseline", 153, 98);
            System.out.println(s.describe());
            new CodeSession(LocalDate.of(2026, 12, 6), 1, "Java", "binary_search", -5, 97);
        } catch (BadDataException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }
}