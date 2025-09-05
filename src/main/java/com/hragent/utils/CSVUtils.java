package com.hragent.utils;

import java.io.*;
import java.util.*;

public class CSVUtils {

    public static List<String[]> readCSV(String path) {
        List<String[]> data = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean skipHeader = true;
            String delimiter = null;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (delimiter == null) delimiter = detectDelimiter(line);
                if (skipHeader) { skipHeader = false; continue; }
                data.add(line.split(delimiter, -1));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return data;
    }

    public static List<Map<String, String>> readCSVAsMap(String path) {
        List<Map<String, String>> result = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String headerLine = null;
            // skip blank leading lines and read header
            while ((headerLine = br.readLine()) != null && headerLine.trim().isEmpty()) { /* skip */ }
            if (headerLine == null) return result;

            String delimiter = detectDelimiter(headerLine);
            String[] headers = headerLine.split(delimiter, -1);
            for (int i = 0; i < headers.length; i++) headers[i] = headers[i].trim();

            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(delimiter, -1);
                Map<String, String> map = new LinkedHashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    String key = headers[i];
                    String val = i < values.length ? values[i].trim() : "";
                    map.put(key, val);
                }
                result.add(map);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    // Simple heuristic: tab if contains '\t' else comma
    private static String detectDelimiter(String line) {
        if (line.contains("\t")) return "\t";
        // if header contains comma but also semicolon? prefer comma
        if (line.contains(",")) return "\\s*,\\s*";
        return ","; // fallback
    }
}
