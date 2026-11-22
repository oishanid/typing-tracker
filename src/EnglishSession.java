import java.time.LocalDate;

/**
 * An English typing test under 1 of 4 conditions. Reuses
 * everything in TypingSession.
 * 
 * @author Oishani Dey
 */
public class EnglishSession extends TypingSession {
    private String condition;

    /**
     * Creates an English session.
     * 
     * @param date the day of the test
     * @param dayNumber which day of the study this is
     * @param condition baseline, hard, punct, or quote
     * @param wpm words per minute
     * @param accuracy accuracy as a percent
     * @throws BadDataException if any value is invalid
     */
    public EnglishSession(LocalDate date, int dayNumber, String condition, double wpm, double accuracy) throws BadDataException {
        super(date, dayNumber, wpm, accuracy);
        //setCondition(condition);
    }

    /**
     * Gets the test condition.
     * 
     * @return the condition name
     */
    public String getCondition() {
        return condition;
    }

    // TODO: Set condition

    /**
     * Returns the condition as the group name.
     * 
     * @return the condition name
     */
    @Override
    public String getCategory() {
        return condition;
    }

    /**
     * Builds a short description of this English session.
     * 
     * @return a one line summary
     */
    @Override 
    public String describe() {
        return "English (" + condition.toUpperCase() + "): " + getWPM() + " WPM, " + getAccuracy() + "%";
    }
}
