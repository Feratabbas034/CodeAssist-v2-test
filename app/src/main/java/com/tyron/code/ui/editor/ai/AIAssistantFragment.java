package com.tyron.code.ui.editor.ai;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.tyron.code.R;

public class AIAssistantFragment extends Fragment {

    private TextView chatTextView;
    private EditText inputEditText;
    private Button sendButton;
    private ProgressBar progressBar;
    private ScrollView scrollView;

    public static AIAssistantFragment newInstance() {
        return new AIAssistantFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.ai_assistant_fragment, container, false);
        chatTextView = view.findViewById(R.id.chat_text_view);
        inputEditText = view.findViewById(R.id.ai_input_edit_text);
        sendButton = view.findViewById(R.id.ai_send_button);
        progressBar = view.findViewById(R.id.ai_progress_bar);
        scrollView = view.findViewById(R.id.chat_scroll_view);

        sendButton.setOnClickListener(v -> sendMessage());

        return view;
    }

    private void sendMessage() {
        String message = inputEditText.getText().toString();
        if (TextUtils.isEmpty(message)) return;

        appendChat("You: " + message);
        inputEditText.setText("");

        AIProvider provider = AIManager.getInstance(requireContext()).getSelectedProvider();
        if (provider == null) {
            String providerName = AIManager.getInstance(requireContext()).getSelectedProviderName();
            appendChat("System: " + getString(R.string.ai_assistant_no_key, providerName));
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        sendButton.setEnabled(false);

        provider.sendMessage(message, new AIProvider.Callback() {
            @Override
            public void onSuccess(String response) {
                if (isAdded()) {
                    progressBar.setVisibility(View.GONE);
                    sendButton.setEnabled(true);
                    appendChat(provider.getName() + ": " + response);
                }
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    progressBar.setVisibility(View.GONE);
                    sendButton.setEnabled(true);
                    appendChat("System: " + getString(R.string.ai_assistant_error, error));
                }
            }
        });
    }

    private void appendChat(String text) {
        chatTextView.append("\n" + text + "\n");
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }
}
