import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * This class keeps my typing results in a CSV file.
 * It loads each day and lets me add or update its test results.
 * 
 * @author Oishani Dey
 * @version 12/5/26
 */
public class DataStore {
    private final String filePath;
    // ArrayList makes it easy to go through all the tests during analysis.
    private final List<TypingSession> sessions = new ArrayList<>();
    // HashMap lets me find a day's row by its date.
    private final Map<LocalDate, String[]> dailyRows = new HashMap<>();
    // TreeSet keeps the dates sorted and removes duplicates.
    private final Set<LocalDate> uniqueDates = new TreeSet<>();
    // HashSet keeps each test category only once.
    private final Set<String> categories = new HashSet<>();

    /**
     * Creates a data store for the given CSV file.
     *
     * @param filePath path to the data file
     */
    public DataStore(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            throw new IllegalArgumentException("A CSV file path is required.");
        }
        this.filePath = filePath;
    }

    /**
     * Loads saved rows. Missing test results are allowed so a day can be completed later.
     *
     * @throws IOException if the file cannot be created or read
     * @throws BadDataException if the header or a saved row is invalid
     */
    public void load() throws IOException, BadDataException {
        String headerText = getHeader();
        int columnCount = headerText.split(",").length;
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-M-d");
        File file = new File(filePath);
        if (!file.exists()) {
            writeRows(new HashMap<>());
        }

        Map<LocalDate, String[]> loadedRows = new HashMap<>();
        Set<Integer> dayNumbers = new HashSet<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String savedHeader = reader.readLine();
            if (!headerText.equals(savedHeader)) {
                throw new BadDataException("The CSV is empty or has an unexpected header.");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }

                String[] columns = line.split(",", -1);
                if (columns.length > columnCount || columns.length < 3) {
                    throw new BadDataException("Row " + lineNumber + " must have 3 to "
                            + columnCount + " comma-separated columns.");
                }
                String[] row = new String[columnCount];
                Arrays.fill(row, "");
                for (int i = 0; i < columns.length; i++) {
                    row[i] = columns[i].trim();
                }

                try {
                    LocalDate date = LocalDate.parse(row[0], dateFormat);
                    int dayNumber = Integer.parseInt(row[1]);
                    validateDayNumber(dayNumber);
                    validateOrder(row[2]);
                    if (loadedRows.containsKey(date)) {
                        throw new BadDataException("Duplicate date: " + date);
                    }
                    if (!dayNumbers.add(dayNumber)) {
                        throw new BadDataException("Duplicate study day number.");
                    }
                    // Keep the day even if some of its test results are still blank.
                    loadedRows.put(date, row);
                } catch (DateTimeParseException | NumberFormatException e) {
                    throw new BadDataException("Invalid date or day number on row " + lineNumber + ".");
                } catch (BadDataException e) {
                    throw new BadDataException("Row " + lineNumber + ": " + e.getMessage());
                }
            }
        }

        dailyRows.clear();
        dailyRows.putAll(loadedRows);
        rebuildSessions();
    }

    /**
     * Adds test results to a day or updates that day's row without discarding existing results.
     *
     * @param date date of the tests
     * @param dayNumber numbered day of the study, from 1 to 14
     * @param order order in which the English tests were taken
     * @param daySessions measured sessions for this day; omitted tests remain blank
     * @param notes optional note without commas
     * @throws BadDataException if the day, order, notes, or sessions are invalid
     * @throws IOException if the CSV cannot be saved
     */
    public void saveDay(LocalDate date, int dayNumber, String order,
                        List<TypingSession> daySessions, String notes)
            throws BadDataException, IOException {
        int columnCount = getHeader().split(",").length;
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-M-d");
        if (date == null) {
            throw new BadDataException("The date is missing.");
        }
        validateDayNumber(dayNumber);
        validateOrder(order);
        if (daySessions == null || daySessions.isEmpty()) {
            throw new BadDataException("Enter at least one test result.");
        }
        String cleanNotes = "";
        if (notes != null) {
            cleanNotes = notes.trim();
        }
        if (cleanNotes.contains(",")) {
            throw new BadDataException("Notes cannot contain commas.");
        }

        String[] oldRow = dailyRows.get(date);
        String[] updatedRow;
        if (oldRow == null) {
            updatedRow = new String[columnCount];
            Arrays.fill(updatedRow, "");
        } else {
            updatedRow = oldRow.clone();
        }
        updatedRow[0] = date.format(dateFormat);
        updatedRow[1] = Integer.toString(dayNumber);
        updatedRow[2] = order.trim().toUpperCase();
        updatedRow[16] = cleanNotes;

        Set<String> updatedCategories = new HashSet<>();
        String codeTask = updatedRow[11];
        for (TypingSession session : daySessions) {
            if (session == null || !date.equals(session.getDate())
                    || session.getDayNumber() != dayNumber) {
                throw new BadDataException("Every test must use the selected date and day number.");
            }
            if (!Double.isFinite(session.getWPM()) || !Double.isFinite(session.getAccuracy())) {
                throw new BadDataException("Test results must be finite numbers.");
            }
            String category = session.getCategory();
            if (!updatedCategories.add(category)) {
                throw new BadDataException("Only one result per test category can be saved.");
            }

            int wpmColumn = getWpmColumn(category);
            updatedRow[wpmColumn] = Double.toString(session.getWPM());
            updatedRow[wpmColumn + 1] = Double.toString(session.getAccuracy());
            if (session instanceof CodeSession) {
                String task = ((CodeSession) session).getTask();
                if (!codeTask.isBlank() && !codeTask.equals(task)
                        && hasSavedCodeResult(updatedRow)) {
                    throw new BadDataException("The code task cannot change after code results are saved.");
                }
                codeTask = task;
            }
        }
        updatedRow[11] = codeTask;

        for (LocalDate savedDate : uniqueDates) {
            String[] savedRow = dailyRows.get(savedDate);
            if (!savedDate.equals(date) && Integer.parseInt(savedRow[1]) == dayNumber) {
                throw new BadDataException("Study day " + dayNumber + " is already assigned to " + savedDate + ".");
            }
        }

        Map<LocalDate, String[]> updatedRows = new HashMap<>(dailyRows);
        updatedRows.put(date, updatedRow);
        writeRows(updatedRows);
        dailyRows.clear();
        dailyRows.putAll(updatedRows);
        rebuildSessions();
    }

    /**
     * Returns all saved test sessions in date order.
     *
     * @return an unmodifiable snapshot of the sessions
     */
    public List<TypingSession> getSessions() {
        return List.copyOf(sessions);
    }

    /**
     * Returns the saved sessions for one date.
     *
     * @param date date to find
     * @return sessions for the date, or an empty list
     */
    public List<TypingSession> getSessionsForDate(LocalDate date) {
        List<TypingSession> result = new ArrayList<>();
        Iterator<TypingSession> iterator = sessions.iterator();
        while (iterator.hasNext()) {
            TypingSession session = iterator.next();
            if (session.getDate().equals(date)) {
                result.add(session);
            }
        }
        return List.copyOf(result);
    }

    /**
     * Returns the dates present in the CSV, including days with no results yet.
     *
     * @return a sorted snapshot of saved dates
     */
    public Set<LocalDate> getDates() {
        return Collections.unmodifiableSet(new TreeSet<>(uniqueDates));
    }

    /**
     * Returns the unique test categories found in saved results.
     *
     * @return an unmodifiable set of categories
     */
    public Set<String> getCategories() {
        return Set.copyOf(categories);
    }

    /**
     * Gets the study day number saved for a date.
     *
     * @param date date to find
     * @return the day number, or zero if the date is not saved
     */
    public int getDayNumber(LocalDate date) {
        String[] row = dailyRows.get(date);
        if (row == null) {
            return 0;
        }
        return Integer.parseInt(row[1]);
    }

    /**
     * Gets the English test order saved for a date.
     *
     * @param date date to find
     * @return the order, or an empty string if the date is not saved
     */
    public String getOrder(LocalDate date) {
        String[] row = dailyRows.get(date);
        if (row == null) {
            return "";
        }
        return row[2];
    }

    /**
     * Gets the code task saved for a date.
     *
     * @param date date to find
     * @return the task, or an empty string if none is saved
     */
    public String getCodeTask(LocalDate date) {
        String[] row = dailyRows.get(date);
        if (row == null) {
            return "";
        }
        return row[11];
    }

    /**
     * Gets the note saved for a date.
     *
     * @param date date to find
     * @return the note, or an empty string if none is saved
     */
    public String getNotes(LocalDate date) {
        String[] row = dailyRows.get(date);
        if (row == null) {
            return "";
        }
        return row[16];
    }

    private void rebuildSessions() throws BadDataException {
        sessions.clear();
        uniqueDates.clear();
        categories.clear();
        String[] names = { "baseline", "hard", "punct", "quote", "Python", "Java" };
        int[] columns = { 3, 5, 7, 9, 12, 14 };
        for (LocalDate date : new TreeSet<>(dailyRows.keySet())) {
            String[] row = dailyRows.get(date);
            int dayNumber = Integer.parseInt(row[1]);
            for (int i = 0; i < names.length; i++) {
                double[] results = readPair(row, columns[i], columns[i] + 1, names[i]);
                if (results == null) {
                    continue;
                }
                if (i < 4) {
                    addIfPresent(new EnglishSession(date, dayNumber, names[i], results[0], results[1]));
                } else {
                    if (row[11].isBlank()) {
                        throw new BadDataException("A code task is required when code results are present.");
                    }
                    addIfPresent(new CodeSession(date, dayNumber, names[i], row[11],
                            results[0], results[1]));
                }
            }
            uniqueDates.add(date);
        }
    }

    private double[] readPair(String[] row, int wpmColumn, int accuracyColumn, String label)
            throws BadDataException {
        String wpmValue = row[wpmColumn];
        String accuracyValue = row[accuracyColumn];
        if (wpmValue.isBlank() && accuracyValue.isBlank()) {
            return null;
        }
        if (wpmValue.isBlank() || accuracyValue.isBlank()) {
            throw new BadDataException("Both WPM and accuracy are required for " + label + ".");
        }
        try {
            double wpm = Double.parseDouble(wpmValue);
            double accuracy = Double.parseDouble(accuracyValue);
            if (!Double.isFinite(wpm) || !Double.isFinite(accuracy)) {
                throw new BadDataException("Results for " + label + " must be finite numbers.");
            }
            return new double[] { wpm, accuracy };
        } catch (NumberFormatException e) {
            throw new BadDataException("Invalid WPM or accuracy for " + label + ".");
        }
    }

    private void addIfPresent(TypingSession session) {
        // POLYMORPHISM: this superclass reference calls the category method for its actual subclass.
        sessions.add(session);
        categories.add(session.getCategory());
    }

    private int getWpmColumn(String category) throws BadDataException {
        return switch (category) {
            case "baseline" -> 3;
            case "hard" -> 5;
            case "punct" -> 7;
            case "quote" -> 9;
            case "Python" -> 12;
            case "Java" -> 14;
            default -> throw new BadDataException("Unknown test category: " + category);
        };
    }

    private boolean hasSavedCodeResult(String[] row) {
        return !row[12].isBlank() || !row[14].isBlank();
    }

    private void validateDayNumber(int dayNumber) throws BadDataException {
        if (dayNumber < 1 || dayNumber > 14) {
            throw new BadDataException("Day number must be from 1 to 14.");
        }
    }

    private void validateOrder(String order) throws BadDataException {
        if (order == null || order.trim().length() != 4) {
            throw new BadDataException("Order must contain B, H, P, and Q once each.");
        }
        Set<Character> letters = new HashSet<>();
        for (char letter : order.trim().toUpperCase().toCharArray()) {
            if ("BHPQ".indexOf(letter) < 0 || !letters.add(letter)) {
                throw new BadDataException("Order must contain B, H, P, and Q once each.");
            }
        }
    }

    private void writeRows(Map<LocalDate, String[]> rows) throws IOException {
        String header = getHeader();
        File file = new File(filePath);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Could not create data folder: " + parent);
        }

        File temporaryFile = new File(filePath + ".tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(temporaryFile))) {
            writer.write(header);
            for (LocalDate date : new TreeSet<>(rows.keySet())) {
                writer.newLine();
                writer.write(String.join(",", rows.get(date)));
            }
        }
        // Replace the CSV only after the new copy is fully written.
        Files.move(temporaryFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    private String getHeader() {
        return "date,dayNumber,order,baseWPM,baseAcc,hardWPM,hardAcc,"
                + "punctWPM,punctAcc,quoteWPM,quoteAcc,codeTask,pythonWPM,pythonAcc,javaWPM,javaAcc,notes";
    }
}