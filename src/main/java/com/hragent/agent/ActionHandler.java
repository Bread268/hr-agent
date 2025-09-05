package com.hragent.agent;

import com.google.gson.*;

import io.github.cdimascio.dotenv.Dotenv;
import okhttp3.*;

import java.io.IOException;
import java.time.LocalDate;

public class ActionHandler {
    private static final Dotenv dotenv = Dotenv.load();
    private static final String API_KEY = dotenv.get("OPENROUTER_API_KEY");
    private static final String API_URL = "https://openrouter.ai/api/v1/chat/completions";

    private final HRFunctions hrFunctions;
    private final OkHttpClient client = new OkHttpClient();

    public ActionHandler(HRFunctions hrFunctions) {
        this.hrFunctions = hrFunctions;
    }

    public String execute(String userInput) {
        try {
            // 1. Kirim input user ke LLM
            String jsonResponse = callLLM(userInput);


            // 3. Parse hasil JSON
            JsonObject obj = JsonParser.parseString(jsonResponse).getAsJsonObject();
            String action = obj.has("action") ? obj.get("action").getAsString() : "unknown";

            if (action.equals("unknown")) {
                return "Maaf, saya tidak bisa memahami perintah Anda.";
            }

            // 4. Eksekusi berdasarkan action
            switch (action) {
                case "applyForLeave":
                    return hrFunctions.applyForLeave(
                            obj.get("nama").getAsString(),
                            obj.get("tipe").getAsString(),
                            LocalDate.parse(obj.get("mulai").getAsString()),
                            LocalDate.parse(obj.get("akhir").getAsString())
                    );

                case "schedulePerformanceReview":
                    return hrFunctions.schedulePerformanceReview(
                            obj.get("employee").getAsString(),
                            obj.get("reviewer").getAsString(),
                            LocalDate.parse(obj.get("tanggal").getAsString())
                    );

                case "checkLeaveRequestStatus":
                    return hrFunctions.checkLeaveRequestStatus(
                            obj.get("nama").getAsString()
                    );

                case "submitExpenseReport":
                    return hrFunctions.submitExpenseReport(
                            obj.get("nama").getAsString(),
                            obj.get("kategori").getAsString(),
                            obj.get("jumlah").getAsDouble()
                    );

                case "lookupColleagueInfo":
                    return hrFunctions.lookupColleagueInfo(
                            obj.get("nama").getAsString()
                    );

                default:
                    return "Perintah tidak dikenali.";
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Terjadi kesalahan saat memproses perintah.";
        }
    }
    
    private String callLLM(String userInput) throws IOException {
       
    JsonObject payload = new JsonObject();
    payload.addProperty("model", "deepseek/deepseek-chat-v3.1:free");

    JsonArray messages = new JsonArray();

    JsonObject sys = new JsonObject();
    sys.addProperty("role", "system");
    sys.addProperty("content",
            "Kamu adalah parser HR. Ubah input user menjadi JSON VALID sesuai format berikut.\n" +
            "Selalu output JSON valid tanpa teks tambahan.\n\n" +
            "{\n" +
            "  \"action\": \"applyForLeave\" | \"schedulePerformanceReview\" | \"checkLeaveRequestStatus\" | \"submitExpenseReport\" | \"lookupColleagueInfo\",\n" +
            "  \"nama\": \"\",\n" +
            "  \"tipe\": \"\",\n" +
            "  \"mulai\": \"YYYY-MM-DD\",\n" +
            "  \"akhir\": \"YYYY-MM-DD\",\n" +
            "  \"employee\": \"\",\n" +
            "  \"reviewer\": \"\",\n" +
            "  \"tanggal\": \"YYYY-MM-DD\",\n" +
            "  \"kategori\": \"\",\n" +
            "  \"jumlah\": 0\n" +
            "}\n" +
            "Jika field tidak ada, isi string kosong atau 0. Jangan sertakan backticks."
    );

    JsonObject usr = new JsonObject();
    usr.addProperty("role", "user");
    usr.addProperty("content", userInput);

    messages.add(sys);
    messages.add(usr);
    payload.add("messages", messages);

    RequestBody body = RequestBody.create(
            payload.toString(),
            MediaType.parse("application/json")
    );

    Request request = new Request.Builder()
            .url(API_URL)
            .header("Authorization", "Bearer " + API_KEY)
            .header("Content-Type", "application/json")
            .post(body)
            .build();

    try (Response response = client.newCall(request).execute()) {
        String responseBody = response.body().string();
        // System.out.println("DEBUG API Response: " + responseBody);

        JsonObject root;
        try {
            root = JsonParser.parseString(responseBody).getAsJsonObject();
        } catch (Exception e) {
            return "{ \"action\": \"unknown\", \"raw\": \"" +
                   responseBody.replace("\"", "'") + "\" }";
        }

        // kalau ada error
        if (root.has("error")) {
            return "{ \"action\": \"unknown\", \"raw\": \"" +
                   root.get("error").toString().replace("\"", "'") + "\" }";
        }

        // kalau tidak ada choices
        if (!root.has("choices") || root.getAsJsonArray("choices").size() == 0) {
            return "{ \"action\": \"unknown\", \"raw\": \"" +
                   responseBody.replace("\"", "'") + "\" }";
        }

        JsonObject firstChoice = root.getAsJsonArray("choices")
                .get(0).getAsJsonObject();

        if (!firstChoice.has("message") || !firstChoice.getAsJsonObject("message").has("content")) {
            return "{ \"action\": \"unknown\", \"raw\": \"" +
                   responseBody.replace("\"", "'") + "\" }";
        }

        return firstChoice.getAsJsonObject("message")
                .get("content").getAsString()
                .trim();
    }
  }
}


