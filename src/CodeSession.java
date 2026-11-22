import java.time.LocalDate;

/**
 * A code typing test in 1 language on 1 task.
 * Reuses everything in TypingSession.
 * 
 * @author Oishani Dey
 * @version 11/22/26
 */
public class CodeSession extends TypingSession {
    private String language;
    private String task;

    /**
     * Creates a code session.
     * 
     * @param date the day of the test
     * @param dayNumber which day of the 14 this is
     * @param language programming language (Python or Java)
     * @param task the task name (ex. binary_search)
     * @param wpm words per minute
     * @param accuracy accuracy as a percent
     * @throws BadDataException if any value is invalid
     */
    public CodeSession(LocalDate date, int dayNumber, String language, String task, double wpm, double accuracy) throws BadDataException {
        super(date, dayNumber, wpm, accuracy);
        setLanguage(language);
        setTask(task);
    }

    /**
     * Gets the programming language.
     * 
     * @return Python or Java
     */
    public String getLanguage() { return language; }

    /**
     * Gets the task name.
     * 
     * @return the task name
     */
    public String getTask() { return task; }

    /**
     * Sets the language after checking it is Python or Java
     * 
     * @param language Python or Java
     * @throws BadDataException if it is neither
     */
    public void setLanguage(String language) throws BadDataException {
        if (!"Python".equals(language) && !"Java".equals(language)) {
            throw new BadDataException("Language must be Python or Java.");
        }
        this.language = language;
    }

    /**
     * Sets the task name after checking it's not blank.
     * 
     * @param task the task name
     * @throws BadDataException if the task is null or blank
     */
    public void setTask(String task) throws BadDataException {
        if (task == null || task.isBlank()) {
            throw new BadDataException("Task name is missing.");
        }
        this.task = task;
    }

    /**
     * Returns the language as the group name.
     * 
     * @return Python or Java
     */
    @Override 
    public String getCategory() { return language; }

    /**
     * Builds a short description of this code session.
     * 
     * @return a one line summary
     */
    @Override 
    public String describe() {
        return language + " " + task + ": " + getWPM() + " WPM, " + getAccuracy() + "%";
    }
}