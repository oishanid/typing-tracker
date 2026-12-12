import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

/**
 * Shows the typing tracker form and the charts made from saved results.
 * The form lets a student add or update one day's typing practice.
 *
 * @author Oishani Dey
 * @version 12/6/26
 */
public class TrackerGUI {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-M-d");
    private static final String[] TESTS = { "baseline", "hard", "punct", "quote", "Python", "Java" };
    private static final Color BACKGROUND = new Color(255, 249, 252);
    private static final Color PINK = new Color(250, 222, 234);
    private static final Color LAVENDER = new Color(230, 222, 246);
    private static final Color BAR_PINK = new Color(235, 174, 202);
    private static final Color BAR_LAVENDER = new Color(190, 174, 226);
    private static final Color DARK_PINK = new Color(197, 119, 154);
    private static final Color DARK_LAVENDER = new Color(139, 113, 179);
    private static final Color PLUM = new Color(89, 66, 104);

    static {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", PLUM);
        UIManager.put("Button.background", PINK);
        UIManager.put("Button.foreground", PLUM);
        UIManager.put("TabbedPane.background", LAVENDER);
        UIManager.put("TabbedPane.selected", PINK);
        UIManager.put("CheckBox.background", BACKGROUND);
        UIManager.put("TableHeader.background", LAVENDER);
        UIManager.put("TableHeader.foreground", PLUM);
        UIManager.put("Table.selectionBackground", PINK);
        UIManager.put("Table.gridColor", LAVENDER);
    }

    private final DataStore dataStore;
    private final JFrame frame = new JFrame("Typing Tracker");
    private final JTextField dateField = new JTextField(12);
    private final JTextField dayNumberField = new JTextField(5);
    private final JTextField orderField = new JTextField(6);
    private final JComboBox<String> taskBox = new JComboBox<>(new String[] { "binary_search" });
    private final JTextArea notesArea = new JTextArea(3, 30);
    private final JCheckBox pythonCheck = new JCheckBox("Python", true);
    private final JCheckBox javaCheck = new JCheckBox("Java", true);
    private final DefaultTableModel resultModel;
    private final JTable resultTable;
    private final JTextArea analysisSummary = new JTextArea();
    private ChartPanel englishChart;
    private ChartPanel languageChart;
    private ChartPanel practiceChart;

    /**
     * Sets up the entry form and trend charts with the loaded typing data.
     *
     * @param dataStore the file-backed data the window will display and update
     */
    public TrackerGUI(DataStore dataStore) {
        this.dataStore = dataStore;
        resultModel = new DefaultTableModel(new Object[][] {
                { "baseline", "", "" },
                { "hard", "", "" },
                { "punct", "", "" },
                { "quote", "", "" },
                { "Python", "", "" },
                { "Java", "", "" }
        }, new String[] { "Test", "WPM", "Accuracy" }) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column > 0;
            }
        };
        resultTable = new JTable(resultModel);
        resultTable.setRowHeight(24);
        resultTable.setGridColor(LAVENDER);
        resultTable.setSelectionBackground(PINK);
        resultTable.getTableHeader().setBackground(LAVENDER);
        resultTable.getTableHeader().setForeground(PLUM);
        taskBox.setEditable(true);
        buildWindow();
        updateCharts();
    }

    /**
     * Opens the tracker window so the user can enter results or view charts.
     */
    public void show() {
        frame.setVisible(true);
    }

    private void buildWindow() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(850, 700);
        frame.setMinimumSize(new Dimension(700, 560));
        frame.setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add a day", createEntryPanel());
        tabs.addTab("My trends", createAnalysisPanel());
        tabs.setBackground(LAVENDER);
        frame.setContentPane(tabs);
    }

    private JPanel createEntryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel fields = new JPanel(new java.awt.GridLayout(0, 2, 8, 6));
        fields.add(new JLabel("Date (yyyy-M-d):"));
        fields.add(dateField);
        fields.add(new JLabel("Study day (1-14):"));
        fields.add(dayNumberField);
        fields.add(new JLabel("English test order (B/H/P/Q):"));
        fields.add(orderField);
        fields.add(new JLabel("Code task:"));
        fields.add(taskBox);
        panel.add(fields, BorderLayout.NORTH);

        panel.add(new JScrollPane(resultTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        JPanel notePanel = new JPanel(new BorderLayout(4, 4));
        notePanel.add(new JLabel("Notes (commas are not allowed):"), BorderLayout.NORTH);
        notePanel.add(new JScrollPane(notesArea), BorderLayout.CENTER);
        bottom.add(notePanel, BorderLayout.CENTER);

        JButton loadButton = new JButton("Load this day");
        JButton saveButton = new JButton("Save this day");
        loadButton.addActionListener(event -> loadDate());
        saveButton.addActionListener(event -> saveDay());
        JPanel buttons = new JPanel();
        buttons.add(loadButton);
        buttons.add(saveButton);
        bottom.add(buttons, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createAnalysisPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel codeFilters = new JPanel();
        codeFilters.add(new JLabel("Show code results for:"));
        codeFilters.add(pythonCheck);
        codeFilters.add(javaCheck);
        pythonCheck.addActionListener(event -> updateCharts());
        javaCheck.addActionListener(event -> updateCharts());
        panel.add(codeFilters, BorderLayout.NORTH);

        JTabbedPane charts = new JTabbedPane();
        englishChart = new ChartPanel(ChartType.ENGLISH);
        languageChart = new ChartPanel(ChartType.LANGUAGE);
        practiceChart = new ChartPanel(ChartType.PRACTICE);
        charts.addTab("English WPM", englishChart);
        charts.addTab("Python vs Java", languageChart);
        charts.addTab("First vs second try", practiceChart);
        charts.addTab("Summary", createAnalysisSummaryPanel());
        panel.add(charts, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAnalysisSummaryPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JLabel heading = new JLabel("Your results at a glance");
        heading.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        analysisSummary.setEditable(false);
        analysisSummary.setLineWrap(true);
        analysisSummary.setWrapStyleWord(true);
        analysisSummary.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        analysisSummary.setForeground(PLUM);
        analysisSummary.setBackground(BACKGROUND);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(new JScrollPane(analysisSummary), BorderLayout.CENTER);
        return panel;
    }

    private void loadDate() {
        try {
            LocalDate date = parseDate();
            int savedDayNumber = dataStore.getDayNumber(date);
            if (savedDayNumber == 0) {
                dayNumberField.setText("");
            } else {
                dayNumberField.setText(Integer.toString(savedDayNumber));
            }
            orderField.setText(dataStore.getOrder(date));
            taskBox.setSelectedItem(dataStore.getCodeTask(date));
            notesArea.setText(dataStore.getNotes(date));
            for (int row = 0; row < TESTS.length; row++) {
                resultModel.setValueAt("", row, 1);
                resultModel.setValueAt("", row, 2);
            }
            for (TypingSession session : dataStore.getSessionsForDate(date)) {
                int row = findTestRow(session.getCategory());
                resultModel.setValueAt(session.getWPM(), row, 1);
                resultModel.setValueAt(session.getAccuracy(), row, 2);
            }
        } catch (DateTimeParseException e) {
            showError("Enter a valid date, such as 2026-11-20.");
        }
    }

    private void saveDay() {
        try {
            LocalDate date = parseDate();
            int dayNumber = Integer.parseInt(dayNumberField.getText().trim());
            String order = orderField.getText().trim();
            Object taskValue = taskBox.getEditor().getItem();
            String task = "";
            if (taskValue != null) {
                task = taskValue.toString().trim();
            }
            List<TypingSession> daySessions = new ArrayList<>();

            for (int row = 0; row < TESTS.length; row++) {
                String category = TESTS[row];
                String wpmText = cellText(row, 1);
                String accuracyText = cellText(row, 2);
                if (wpmText.isEmpty() && accuracyText.isEmpty()) {
                    continue;
                }
                if (wpmText.isEmpty() || accuracyText.isEmpty()) {
                    throw new BadDataException("Enter both WPM and accuracy for " + category + ".");
                }
                double wpm = Double.parseDouble(wpmText);
                double accuracy = Double.parseDouble(accuracyText);
                if (category.equals("Python") || category.equals("Java")) {
                    daySessions.add(new CodeSession(date, dayNumber, category, task, wpm, accuracy));
                } else {
                    daySessions.add(new EnglishSession(date, dayNumber, category, wpm, accuracy));
                }
            }

            dataStore.saveDay(date, dayNumber, order, daySessions, notesArea.getText());
            updateCharts();
            JOptionPane.showMessageDialog(frame, "Your results were saved.", "Day saved",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            showError("Enter numbers for the study day, WPM, and accuracy.");
        } catch (DateTimeParseException e) {
            showError("Enter a valid date, such as 2026-11-20.");
        } catch (BadDataException | java.io.IOException e) {
            showError(e.getMessage());
        }
    }

    private void updateCharts() {
        if (englishChart != null) {
            englishChart.repaint();
        }
        if (languageChart != null) {
            languageChart.repaint();
        }
        if (practiceChart != null) {
            practiceChart.repaint();
        }
        updateAnalysisSummary();
    }

    private void updateAnalysisSummary() {
        Analyzer analyzer = new Analyzer(dataStore.getSessions());
        Map<String, Double> averageWPM = analyzer.getAverageWPMByCategory();
        Map<String, Double> averageAccuracy = analyzer.getAverageAccuracyByCategory();
        StringBuilder summary = new StringBuilder();

        if (averageWPM.isEmpty()) {
            summary.append("No typing results have been saved yet.\n");
        } else {
            summary.append(String.format("Overall average: %.1f WPM%n%n", analyzer.getAverageWPM()));
            summary.append("Average by test:\n");
            for (Map.Entry<String, Double> entry : averageWPM.entrySet()) {
                double accuracy = averageAccuracy.get(entry.getKey());
                summary.append(String.format("- %s: %.1f WPM, %.1f%% accuracy%n",
                        entry.getKey(), entry.getValue(), accuracy));
            }
        }

        summary.append("\nBest English day: ").append(analyzer.getBestDay());
        summary.append("\nSlowest English day: ").append(analyzer.getWorstDay());
        summary.append("\n\nCorrelations (Pearson r):\n");
        for (Map.Entry<String, Double> entry : analyzer.getCorrelations().entrySet()) {
            summary.append(entry.getKey()).append(": ");
            if (Double.isNaN(entry.getValue())) {
                summary.append("not enough matching results\n");
            } else {
                summary.append(String.format("%.2f%n", entry.getValue()));
            }
        }
        analysisSummary.setText(summary.toString());
        analysisSummary.setCaretPosition(0);
    }

    private LocalDate parseDate() {
        return LocalDate.parse(dateField.getText().trim(), DATE_FORMAT);
    }

    private String cellText(int row, int column) {
        Object value = resultModel.getValueAt(row, column);
        if (value == null) {
            return "";
        }
        return value.toString().trim();
    }

    private int findTestRow(String category) {
        for (int row = 0; row < TESTS.length; row++) {
            if (TESTS[row].equals(category)) {
                return row;
            }
        }
        return 0;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Check your entry",
                JOptionPane.ERROR_MESSAGE);
    }

    /** The chart currently being drawn on the trends tab. */
    private enum ChartType {
        ENGLISH, LANGUAGE, PRACTICE
    }

    /**
     * Draws one of the charts in the trends tab.
     */
    private class ChartPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final ChartType chartType;

        private ChartPanel(ChartType chartType) {
            this.chartType = chartType;
            setBackground(BACKGROUND);
            setPreferredSize(new Dimension(700, 480));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(PLUM);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));

            switch (chartType) {
                case ENGLISH -> {
                    g.drawString("English WPM over study days", 20, 28);
                    drawEnglishProgress(g);
                }
                case LANGUAGE -> {
                    g.drawString("Python and Java WPM by code task", 20, 28);
                    drawLanguageComparison(g);
                }
                case PRACTICE -> {
                    g.drawString("First and second code task attempts", 20, 28);
                    drawPracticeComparison(g);
                }
            }
            g.dispose();
        }

        private void drawEnglishProgress(Graphics2D g) {
            Map<String, TreeMap<Integer, Double>> results = new LinkedHashMap<>();
            for (int i = 0; i < 4; i++) {
                results.put(TESTS[i], new TreeMap<>());
            }
            for (TypingSession session : dataStore.getSessions()) {
                if (session instanceof EnglishSession) {
                    EnglishSession english = (EnglishSession) session;
                    results.get(english.getCondition()).put(english.getDayNumber(), english.getWPM());
                }
            }

            boolean hasResults = false;
            double minimum = Double.POSITIVE_INFINITY;
            double maximum = 0;
            for (Map.Entry<String, TreeMap<Integer, Double>> entry : results.entrySet()) {
                if (!entry.getValue().isEmpty()) {
                    hasResults = true;
                }
                for (double wpm : entry.getValue().values()) {
                    if (wpm < minimum) {
                        minimum = wpm;
                    }
                    if (wpm > maximum) {
                        maximum = wpm;
                    }
                }
            }
            if (!hasResults) {
                drawNoData(g, "No English results to draw yet.");
                return;
            }

            minimum = Math.floor(minimum / 20) * 20;
            maximum = roundUp(maximum);
            if (maximum <= minimum) {
                maximum = minimum + 20;
            }
            int left = 60;
            int right = getWidth() - 25;
            int top = 88;
            int bottom = getHeight() - 65;
            drawWpmAxis(g, left, right, top, bottom, minimum, maximum);

            List<String> conditions = new ArrayList<>(results.keySet());
            drawLegend(g, conditions, 52);
            for (String condition : conditions) {
                TreeMap<Integer, Double> values = results.get(condition);
                Integer previousDay = null;
                Double previousWpm = null;
                g.setColor(seriesColor(condition));
                for (Map.Entry<Integer, Double> entry : values.entrySet()) {
                    int day = entry.getKey();
                    double wpm = entry.getValue();
                    int x = left + (int) ((day - 1) * (right - left) / 13.0);
                    int y = bottom - (int) ((wpm - minimum) * (bottom - top) / (maximum - minimum));
                    if (previousDay != null) {
                        int previousX = left + (int) ((previousDay - 1) * (right - left) / 13.0);
                        int previousY = bottom - (int) ((previousWpm - minimum)
                                * (bottom - top) / (maximum - minimum));
                        g.drawLine(previousX, previousY, x, y);
                    }
                    g.fillOval(x - 4, y - 4, 8, 8);
                    previousDay = day;
                    previousWpm = wpm;
                }
            }
            drawDayLabels(g, left, right, bottom);
        }

        private void drawLanguageComparison(Graphics2D g) {
            List<String> series = new ArrayList<>();
            if (pythonCheck.isSelected()) {
                series.add("Python");
            }
            if (javaCheck.isSelected()) {
                series.add("Java");
            }

            Map<String, List<CodeSession>> results = getCodeResultsByTask();
            Map<String, Map<String, Double>> averages = new LinkedHashMap<>();
            for (Map.Entry<String, List<CodeSession>> task : results.entrySet()) {
                Map<String, Double> taskAverages = new LinkedHashMap<>();
                for (String language : series) {
                    Double average = getTaskAverage(task.getValue(), language);
                    if (average != null) {
                        taskAverages.put(language, average);
                    }
                }
                if (!taskAverages.isEmpty()) {
                    averages.put(task.getKey(), taskAverages);
                }
            }
            drawGroupedBars(g, averages, series, "No code results to compare yet.",
                    "For each task, there's Python and Java bars for the average WPM across its days.");
        }

        private void drawPracticeComparison(Graphics2D g) {
            List<String> series = new ArrayList<>();
            if (pythonCheck.isSelected()) {
                series.add("Python first");
                series.add("Python second");
            }
            if (javaCheck.isSelected()) {
                series.add("Java first");
                series.add("Java second");
            }

            Map<String, List<CodeSession>> results = getCodeResultsByTask();
            Map<String, Map<String, Double>> attempts = new LinkedHashMap<>();
            for (Map.Entry<String, List<CodeSession>> task : results.entrySet()) {
                Map<String, Double> values = new LinkedHashMap<>();
                List<CodeSession> pythonResults = new ArrayList<>();
                List<CodeSession> javaResults = new ArrayList<>();
                for (CodeSession result : task.getValue()) {
                    if (result.getLanguage().equals("Python")) {
                        pythonResults.add(result);
                    } else {
                        javaResults.add(result);
                    }
                }
                addAttempts(values, "Python first", "Python second", pythonResults);
                addAttempts(values, "Java first", "Java second", javaResults);

                Map<String, Double> selectedValues = new LinkedHashMap<>();
                for (String name : series) {
                    Double wpm = values.get(name);
                    if (wpm != null) {
                        selectedValues.put(name, wpm);
                    }
                }
                if (!selectedValues.isEmpty()) {
                    attempts.put(task.getKey(), selectedValues);
                }
            }
            drawGroupedBars(g, attempts, series, "No repeated code tasks to compare yet.",
                    "First vs. second try for each code task in each language.");
        }

        private Map<String, List<CodeSession>> getCodeResultsByTask() {
            Map<String, List<CodeSession>> results = new LinkedHashMap<>();
            for (TypingSession session : dataStore.getSessions()) {
                if (session instanceof CodeSession) {
                    CodeSession code = (CodeSession) session;
                    if (!results.containsKey(code.getTask())) {
                        results.put(code.getTask(), new ArrayList<>());
                    }
                    results.get(code.getTask()).add(code);
                }
            }
            for (List<CodeSession> taskResults : results.values()) {
                taskResults.sort((first, second) ->
                        Integer.compare(first.getDayNumber(), second.getDayNumber()));
            }
            return results;
        }

        private Double getTaskAverage(List<CodeSession> results, String language) {
            double total = 0;
            int count = 0;
            for (CodeSession result : results) {
                if (result.getLanguage().equals(language)) {
                    total += result.getWPM();
                    count++;
                }
            }
            if (count == 0) {
                return null;
            }
            return total / count;
        }

        private void addAttempts(Map<String, Double> values, String firstLabel, String secondLabel,
                                 List<CodeSession> results) {
            if (results.size() >= 2) {
                values.put(firstLabel, results.get(0).getWPM());
                values.put(secondLabel, results.get(results.size() - 1).getWPM());
            }
        }

        private void drawGroupedBars(Graphics2D g, Map<String, Map<String, Double>> data,
                                     List<String> series, String emptyMessage, String caption) {
            if (data.isEmpty() || series.isEmpty()) {
                drawNoData(g, emptyMessage);
                return;
            }

            double maximum = 0;
            for (Map<String, Double> values : data.values()) {
                for (Double wpm : values.values()) {
                    if (wpm > maximum) {
                        maximum = wpm;
                    }
                }
            }
            maximum = roundUp(maximum);
            int left = 60;
            int right = getWidth() - 25;
            int top = 88;
            int bottom = getHeight() - 70;
            drawWpmAxis(g, left, right, top, bottom, maximum);
            drawLegend(g, series, 52);

            int groupWidth = (right - left) / data.size();
            int barWidth = Math.max(12, Math.min(28, groupWidth / (series.size() + 2)));
            int gap = 4;
            int groupNumber = 0;
            for (Map.Entry<String, Map<String, Double>> task : data.entrySet()) {
                int totalWidth = series.size() * barWidth + (series.size() - 1) * gap;
                int x = left + groupNumber * groupWidth + (groupWidth - totalWidth) / 2;
                for (String name : series) {
                    Double wpm = task.getValue().get(name);
                    if (wpm != null) {
                        int height = (int) (wpm * (bottom - top) / maximum);
                        int y = bottom - height;
                        g.setColor(seriesColor(name));
                        g.fillRoundRect(x, y, barWidth, height, 10, 10);
                        g.setColor(PLUM);
                        g.drawRoundRect(x, y, barWidth, height, 10, 10);
                        g.drawString(String.format("%.0f", wpm), x - 2, y - 5);
                    }
                    x += barWidth + gap;
                }
                String taskName = task.getKey().replace('_', ' ');
                int labelWidth = g.getFontMetrics().stringWidth(taskName);
                int labelX = left + groupNumber * groupWidth + (groupWidth - labelWidth) / 2;
                g.setColor(PLUM);
                g.drawString(taskName, labelX, bottom + 20);
                groupNumber++;
            }
            drawCaption(g, caption);
        }

        private void drawWpmAxis(Graphics2D g, int left, int right, int top, int bottom, double maximum) {
            drawWpmAxis(g, left, right, top, bottom, 0, maximum);
        }

        private void drawWpmAxis(Graphics2D g, int left, int right, int top, int bottom,
                                 double minimum, double maximum) {
            for (int i = 0; i <= 4; i++) {
                int y = bottom - i * (bottom - top) / 4;
                double label = minimum + (maximum - minimum) * i / 4;
                g.setColor(LAVENDER);
                g.drawLine(left, y, right, y);
                g.setColor(PLUM);
                g.drawString(String.format("%.0f", label), left - 32, y + 4);
            }
            g.drawString("WPM", 18, top - 8);
        }

        private void drawDayLabels(Graphics2D g, int left, int right, int bottom) {
            int[] days = { 1, 7, 14 };
            for (int day : days) {
                int x = left + (int) ((day - 1) * (right - left) / 13.0);
                g.drawString(Integer.toString(day), x - 3, bottom + 18);
            }
            g.drawString("Study day", (left + right) / 2 - 30, bottom + 38);
        }

        private void drawLegend(Graphics2D g, List<String> names, int y) {
            int x = 62;
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            for (String name : names) {
                g.setColor(seriesColor(name));
                g.fillRoundRect(x, y - 9, 13, 13, 5, 5);
                g.setColor(PLUM);
                g.drawString(name, x + 18, y + 2);
                x += g.getFontMetrics().stringWidth(name) + 48;
            }
        }

        private Color seriesColor(String name) {
            if (name.startsWith("Python")) {
                if (name.endsWith("second")) {
                    return DARK_PINK;
                }
                return BAR_PINK;
            }
            if (name.startsWith("Java")) {
                if (name.endsWith("second")) {
                    return DARK_LAVENDER;
                }
                return BAR_LAVENDER;
            }
            if (name.equals("baseline")) {
                return PLUM;
            }
            if (name.equals("hard")) {
                return BAR_PINK;
            }
            if (name.equals("punct")) {
                return BAR_LAVENDER;
            }
            return DARK_LAVENDER;
        }

        private double roundUp(double maximum) {
            double rounded = Math.ceil(maximum / 20) * 20;
            if (rounded < 20) {
                return 20;
            }
            return rounded;
        }

        private void drawNoData(Graphics2D g, String message) {
            g.setColor(PLUM);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
            g.drawString(message, 25, 70);
        }

        private void drawCaption(Graphics2D g, String caption) {
            g.setColor(PLUM);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
            g.drawString(caption, 20, getHeight() - 14);
        }
    }
}