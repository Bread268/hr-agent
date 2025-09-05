package com.hragent.agent;

public class IntentClassifier {
    public boolean isQuery(String input) {
        input = input.toLowerCase();

        // Jika pertanyaan (mengandung kata tanya)
        if (input.contains("siapa") ||
            input.contains("berapa") ||
            input.contains("status") ||
            input.contains("jabatan")) {
            return true;
        }

        // Default → dianggap sebagai perintah
        return false;
    }
}