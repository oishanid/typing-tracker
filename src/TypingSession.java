import java.time.LocalDate;

/**
 * Abstract base class for one typing test. Fields are
 * private and every setter validates its input.
 * 
 * @author Oishani Dey
 */
public abstract class TypingSession {
    private LocalDate date;
    private int dayNumber;
    private double wpm;
    private double accuracy;

    /**
     * Creates a typing session and validates the values.
     * 
     * @param date the day of the test
     * @param dayNumber which day of the 14 this is
     * @param wpm words per minute
     * @param accuracy accuracy (percent from 0-100)
     * @throws BadDataException if any value is out of range
     */
    public TypingSession(LocalDate date, int dayNumber, double wpm, double accuracy) throws BadDataException {
        //setDate(date);
        //setDayNumber(dayNumber);
        //setWPM(wpm);
        //setAccuracy(accuracy);
    }

    /**
     * Gets the date of the test.
     * 
     * @return the date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Gets the day number of the test.
     * 
     * @return the day number
     */
    public int getDayNumber() {
        return dayNumber;
    }

    /**
     * Gets the typing speed.
     * 
     * @return words per minute
     */
    public double getWPM() {
        return wpm;
    }

    /**
     * Gets the typing accuracy.
     * 
     * @return accuracy as a percent
     */
    public double getAccuracy() {
        return accuracy;
    }

    // TODO: Set date

    // TODO: Set day number

    // TODO: Set WPM

    // TODO: Set accuracy

    /**
     * Gets the group name used when grouping sessions (ex. Baseline or Python).
     * 
     * @return the category name
     */
    public abstract String getCategory();

    /**
     * Builds a short description of this typing session.
     * 
     * @return a one line summary
     */
    public abstract String describe();
}
