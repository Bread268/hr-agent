package com.hragent.utils;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DateParser {
    public static LocalDate parseDate(String input) {
        input = input.toLowerCase();

        if (input.contains("besok")) {
            return LocalDate.now().plusDays(1);
        }
        if (input.contains("hari ini")) {
            return LocalDate.now();
        }

        // Format dd/MM/yyyy
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d/M/yyyy", Locale.ENGLISH);
            return LocalDate.parse(input, formatter);
        } catch (Exception ignored) {}

        // Format dd MMM yyyy (contoh: 3 Okt 2025)
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy", new Locale("id", "ID"));
            return LocalDate.parse(input, formatter);
        } catch (Exception ignored) {}

        return null; // jika gagal
    }
}
