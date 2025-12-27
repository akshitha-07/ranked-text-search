import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Main {

    static class LineEntry {
        int lineNumber;
        String text;

        LineEntry(int lineNumber, String text) {
            this.lineNumber = lineNumber;
            this.text = text;
        }
    }
    static class SearchResult {
        int lineNumber;
        String text;
        int score;

        SearchResult(int lineNumber, String text, int score) {
            this.lineNumber = lineNumber;
            this.text = text;
            this.score = score;
        }
    }

    static List<LineEntry> loadNotes() {
        List<LineEntry> list = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(
                new FileReader("../data/notes.txt")
            );
            String line;
            int lineNumber = 1;

            while ((line = br.readLine()) != null) {
                list.add(new LineEntry(lineNumber, line));
                lineNumber++;
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error reading notes file");
        }
        return list;
    }

    public static void main(String[] args) {

        if (args.length == 0) {
            System.out.println("Usage: add \"note\" | read | search \"query\"");
            return;
        }

        String command = args[0];

        // ADD
        if (command.equals("add")) {
            if (args.length < 2) {
                System.out.println("Usage: add \"note\"");
                return;
            }
            try {
                FileWriter fw = new FileWriter("../data/notes.txt", true);
                fw.write(args[1] + "\n");
                fw.close();
                System.out.println("Note added successfully");
            } catch (IOException e) {
                System.out.println("Error writing note");
            }
        }

        // READ
        else if (command.equals("read")) {
            try {
                BufferedReader br = new BufferedReader(
                    new FileReader("../data/notes.txt")
                );
                String line;
                while ((line = br.readLine()) != null) {
                    System.out.println(line);
                }
                br.close();
            } catch (IOException e) {
                System.out.println("Error reading notes");
            }
        }

        // SEARCH 
        else if (command.equals("search")) {
            if (args.length < 2) {
                System.out.println("Usage: search \"query\"");
                return;
            }

            String query = args[1].toLowerCase().trim();
            List<LineEntry> notes = loadNotes();
            List<SearchResult> results = new ArrayList<>();

            for (LineEntry note : notes) {
                String text = note.text.toLowerCase();
                int score = 0;

                int index = text.indexOf(query);
                while (index != -1) {
                    score++;
                    index = text.indexOf(query, index + query.length());
                }

                if (score > 0) {
                    results.add(new SearchResult(
                        note.lineNumber,
                        note.text,
                        score
                    ));
                }
            }

            if (results.isEmpty()) {
                System.out.println("No matches found for \"" + query + "\"");
                return;
            }

            // Sort by score desc, then line number asc
            results.sort((a, b) -> {
                if (b.score != a.score) {
                    return b.score - a.score;
                }
                return a.lineNumber - b.lineNumber;
            });

            int maxScore = results.get(0).score;

            System.out.println("Top results for \"" + query + "\":\n");

            int count = 1;
            for (SearchResult r : results) {
                // only strongest matches
                if (r.score != maxScore) {
                    break;
                }

                System.out.println(
                    count + ". [Line " + r.lineNumber + "] (score=" + r.score + ")\n" +
                    "   " + r.text
                );
                System.out.println();
                count++;
            }
        }

        else {
            System.out.println("Unknown command");
        }
    }
}
