package com.tyron.code.ui.editor.ai;

import androidx.annotation.NonNull;

public interface AIProvider {

    interface Callback {
        void onSuccess(String response);
        void onError(String error);
    }

    void sendMessage(@NonNull String message, @NonNull Callback callback);

    String getName();
}
