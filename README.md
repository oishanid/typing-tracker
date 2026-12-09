# Student Typing Tracker

This is my Java project for looking at how the kind of text I type affects my speed and accuracy. I tracked 14 study days and used the same four English typing conditions each day, plus a Python and Java typing task.

## What I wanted to find out

My question was: **How do text type and programming language change my typing speed and accuracy?**

Each row in `data/typing.csv` is one study day. It has the date and study-day number, the order I took the English tests in, WPM and accuracy for four English conditions (baseline, hard, punctuation, and quotes), the code task, Python and Java WPM and accuracy, and an optional note. WPM and accuracy are numbers; the date, test order, task name, and note are text or choices.

Before collecting the results, I expected baseline typing to be fastest, punctuation to be hardest, and Python to be about 5-10 WPM faster than Java. I also thought code would be slower than English and that I might get a little faster with practice. My original prediction is in `prediction.txt`.

## How the classes fit together

- `TypingSession` is the abstract parent class. It stores shared session details and checks values in its setters.
- `EnglishSession` and `CodeSession` inherit those shared details and add their own information. Each overrides `getCategory()`.
- `DataStore` reads and writes the CSV and creates the right session objects.
- `Analyzer` calculates averages, best and slowest English days, and Pearson correlations.
- `TrackerGUI` lets me edit a day and shows the English and code charts plus a summary of the analysis.
- `BadDataException` gives the program a clear way to report invalid entries.
- `Main` loads the data and opens the window.

## What the results show

My baseline English typing was fastest on average at **163.1 WPM**. Quotes averaged **155.6 WPM**, punctuation **149.3 WPM**, and the hard passages **143.4 WPM**. So baseline being fastest matched my prediction, but the hard passages, not punctuation, were slowest. Python averaged **81.4 WPM** and Java **80.2 WPM**, so Python was only about 1.2 WPM faster, not the 5-10 WPM I expected. My repeat code-task attempts were faster on average in both languages, though not on every task. My best English day was study day 12, at **158.5 WPM** average; my slowest was study day 1, at **142.5 WPM**.

The faster language changed depending on the task. Java was faster on binary search (**82.5** vs. **70.0 WPM**) and palindrome (**76.0** vs. **70.0 WPM**). Python was faster on gcd (**77.5** vs. **75.0 WPM**), factorial (**94.5** vs. **92.5 WPM**), bubble sort (**67.0** vs. **64.0 WPM**), fibonacci (**84.0** vs. **80.5 WPM**), and reverse a string (**107.0** vs. **91.0 WPM**). I think that happened because the tasks use different code patterns, and some may feel more familiar or natural to type in one language. There were only two tries for each task, though, so practice, focus, and small day-to-day differences could have affected the results too.

The app also shows correlations for matched days. For example, Python and Java WPM had a Pearson correlation of about **0.80**, while baseline and hard WPM were about **0.23**. Correlation only describes whether two measurements tended to move together in this small set of results; it does not show that one caused the other. My speed could also be affected by the passage, familiarity with a task, focus, or other things I did not measure.

## Run it

You need Java 17 or newer. From this folder, compile and run the program:

```sh
javac -d out src/*.java
java -cp out Main
```

By default, the app uses `data/typing.csv`. To use another CSV file, give its path as an argument:

```sh
java -cp out Main path/to/typing.csv
```

To generate the Javadocs:

```sh
javadoc -d docs src/*.java
```