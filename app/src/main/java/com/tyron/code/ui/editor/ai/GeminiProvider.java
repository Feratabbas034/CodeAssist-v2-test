package com.tyron.code.ui.editor.ai;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiProvider implements AIProvider {

    private static final String API_URL_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";
    private final String apiKey;
    private final String model;
    private final OkHttpClient client;
    private final Gson gson;
    private final Handler handler;

    public GeminiProvider(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.client = new OkHttpClient();
        this.gson = new Gson();
        this.handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void sendMessage(@NonNull String message, @NonNull Callback callback) {
        String url = API_URL_BASE + model + ":generateContent?key=" + apiKey;

        JsonObject jsonBody = new JsonObject();
        JsonArray contents = new JsonArray();
        JsonObject contentObj = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject partObj = new JsonObject();
        partObj.addProperty("text", message);
        parts.add(partObj);
        contentObj.add("parts", parts);
        contents.add(contentObj);
        jsonBody.add("contents", contents);

        RequestBody body = RequestBody.create(
                jsonBody.toString(),
                MediaType.parse("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();

        client.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                handler.post(() -> callback.onError(e.getMessage()));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                    handler.post(() -> callback.onError("Gemini error: " + response.code() + " " + errorBody));
                    return;
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                if (candidates != null && candidates.size() > 0) {
                    JsonObject candidate = candidates.get(0).getAsJsonObject();
                    JsonObject content = candidate.getAsJsonObject("content");
                    JsonArray parts = content.getAsJsonArray("parts");
                    if (parts != null && parts.size() > 0) {
                        String text = parts.get(0).getAsJsonObject().get("text").getAsString();
                        handler.post(() -> callback.onSuccess(text));
                    } else {
                        handler.post(() -> callback.onError("Empty parts in Gemini response"));
                    }
                } else {
                    handler.post(() -> callback.onError("Empty response from Gemini"));
                }
            }
        });
    }

    @Override
    public String getName() {
        return "Gemini";
    }
}
