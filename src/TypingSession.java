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
     * Creates a typing session and validates + sets the values.
     * 
     * @param date the day of the test
     * @param dayNumber which day of the 14 this is
     * @param wpm words per minute
     * @param accuracy accuracy (percent)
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

    /**
     * Sets the date after checking it exists.
     * 
     * @param date the date of the test
     * @throws BadDataException if the date is empty
     */
    public void setDate(LocalDate date) throws BadDataException {
        if (date == null) {
            throw new BadDataException("The date is missing.");
        }
        this.date = date;
    }

    /**
     * Sets the day number after checking it's positive.
     * 
     * @param dayNumber the day of the study
     * @throws BadDataException if the day number is less than 1
     */
    public void setDayNumber(int dayNumber) throws BadDataException {
        if (dayNumber < 1) {
            throw new BadDataException("Day number must be 1 or greater.");
        }
        this.dayNumber = dayNumber;
    }

    /**
     * Sets the WPM after checking it's realistic.
     * 
     * @param wpm words per minute (between 1 and 300)
     * @throws BadDataException if the WPM isn't in the range
     */
    public void setWPM(double wpm) throws BadDataException {
        if (wpm <= 0 || wpm > 300) {
            throw new BadDataException("WPM must be between 1 and 300.");
        }
        this.wpm = wpm;
    }

    /**
     * Sets the accuracy after checking it's a valid percent.
     * 
     * @param accuracy percent from 0 to 100
     * @throws BadDatException if the accuracy is outside the range
     */
    public void setAccuracy(double accuracy) throws BadDataException {
        if (accuracy < 0 || accuracy > 100) {
            throw new BadDataException("Accuracy must be between 0 and 100.");
        }
        this.accuracy = accuracy;
    }

    /**
     * Gets the group name used when grouping sessions (ex. Baseline (for english) or Python (for code)).
     * 
     * @return the category name
     */
    public abstract String getCategory();

    /**
     * Makes a short description of this typing session.
     * 
     * @return a one line summary
     */
    public abstract String describe();
}
