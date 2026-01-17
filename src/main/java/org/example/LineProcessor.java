package org.example;
import java.io.*;
import java.util.*;
public class LineProcessor {
    public static List<Line> readLinesFromFile(String filename) throws IOException {
        List<Line> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\s+");
                if (parts.length != 3) {
                    throw new IllegalArgumentException("Некорректный формат строки: " + line);
                }
                double a = Double.parseDouble(parts[0]);
                double b = Double.parseDouble(parts[1]);
                double c = Double.parseDouble(parts[2]);
                lines.add(new Line(a, b, c));
            }
        }
        return lines;
    }
    public static void writeLinesToFile(List<Line> lines, String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (Line line : lines) {
                pw.println(line.a + " " + line.b + " " + line.c);
            }
        }
    }
    public static String[][] linesToStringArray(List<Line> lines) {
        String[][] data = new String[lines.size()][3];
        for (int i = 0; i < lines.size(); i++) {
            Line l = lines.get(i);
            data[i][0] = String.valueOf(l.a);
            data[i][1] = String.valueOf(l.b);
            data[i][2] = String.valueOf(l.c);
        }
        return data;
    }

    public static List<Line> stringArrayToLines(String[][] data) {
        List<Line> lines = new ArrayList<>();
        if (data == null) return lines;
        for (String[] row : data) {
            if (row == null || row.length != 3) continue;
            try {
                double a = Double.parseDouble(row[0].trim());
                double b = Double.parseDouble(row[1].trim());
                double c = Double.parseDouble(row[2].trim());
                lines.add(new Line(a, b, c));
            } catch (NumberFormatException ignored) {
            }
        }
        return lines;
    }
    public static List<Integer> findMaxParallelGroup(List<Line> lines) {
        if (lines == null || lines.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, List<Integer>> groups = new HashMap<>();
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            double[] dir = line.getDirectionVector();
            String key;
            if (Math.abs(dir[1]) < 1e-9) {
                key = "VERTICAL";
            } else {
                double ratio = Math.round(dir[0] * 1e10) / 1e10;
                key = String.valueOf(ratio);
            }
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(i);
        }
        List<Integer> maxGroup = new ArrayList<>();
        for (List<Integer> group : groups.values()) {
            if (group.size() > maxGroup.size()) {
                maxGroup = group;
            }
        }
        return maxGroup;
    }
}