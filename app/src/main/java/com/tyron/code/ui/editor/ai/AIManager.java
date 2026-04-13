package com.tyron.code.ui.editor.ai;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import androidx.preference.PreferenceManager;

import com.tyron.common.SharedPreferenceKeys;

public class AIManager {

    private static AIManager instance;
    private final Context context;

    private AIManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public static synchronized AIManager getInstance(Context context) {
        if (instance == null) {
            instance = new AIManager(context);
        }
        return instance;
    }

    public AIProvider getSelectedProvider() {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String providerType = prefs.getString(SharedPreferenceKeys.AI_PROVIDER, "openai");

        if ("openai".equals(providerType)) {
            String apiKey = prefs.getString(SharedPreferenceKeys.AI_OPENAI_API_KEY, "");
            String model = prefs.getString(SharedPreferenceKeys.AI_OPENAI_MODEL, "gpt-3.5-turbo");
            if (TextUtils.isEmpty(apiKey)) return null;
            return new OpenAIProvider(apiKey, model);
        } else if ("gemini".equals(providerType)) {
            String apiKey = prefs.getString(SharedPreferenceKeys.AI_GEMINI_API_KEY, "");
            String model = prefs.getString(SharedPreferenceKeys.AI_GEMINI_MODEL, "gemini-pro");
            if (TextUtils.isEmpty(apiKey)) return null;
            return new GeminiProvider(apiKey, model);
        }
        return null;
    }

    public String getSelectedProviderName() {
         SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
         return prefs.getString(SharedPreferenceKeys.AI_PROVIDER, "openai");
    }
}
