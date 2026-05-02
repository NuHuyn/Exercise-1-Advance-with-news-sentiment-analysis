package com.example.newsapi;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {
    private NewsAdapter adapter;
    private GeminiService geminiService;

    // TODO: Thay API Key của bạn vào đây
    private final String GEMINI_API_KEY = "AIzaSyBVUQyundP0StCaWxQTOhDbR97tH-KkCv8";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initGeminiService();
        initRecyclerView();
        initViewModel();
    }

    private void initRecyclerView() {
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        adapter = new NewsAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        adapter.setOnAnalyzeClickListener((article, sentimentTextView) -> {
            String textToAnalyze = article.getTitle();
            if (article.getDescription() != null) {
                textToAnalyze += " " + article.getDescription();
            }
            analyzeTextSentiment(textToAnalyze, sentimentTextView);
        });
    }

    private void initGeminiService() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://generativelanguage.googleapis.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        geminiService = retrofit.create(GeminiService.class);
    }

    private void initViewModel() {
        NewsViewModel viewModel = new ViewModelProvider(this).get(NewsViewModel.class);
        viewModel.getArticleLiveData().observe(this, pagingData -> adapter.submitData(getLifecycle(), pagingData));
    }

    private void analyzeTextSentiment(String text, TextView sentimentTextView) {
        sentimentTextView.setVisibility(View.VISIBLE);
        sentimentTextView.setText("Analyzing...");
        sentimentTextView.setTextColor(Color.GRAY);

        String prompt = "Analyze the sentiment of this text and reply with only one word, either POSITIVE or NEGATIVE: " + text;
        GeminiRequest request = new GeminiRequest(prompt);

        geminiService.generateContent(GEMINI_API_KEY, request).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<GeminiResponse> call, @NonNull Response<GeminiResponse> response) {
                if (response.isSuccessful() && response.body() != null 
                        && response.body().getCandidates() != null && !response.body().getCandidates().isEmpty()) {
                    
                    String label = response.body().getCandidates().get(0).getContent().getParts().get(0).getText().trim();
                    
                    String displayMessage = "Sentiment: " + label;
                    sentimentTextView.setText(displayMessage);

                    if (label.toUpperCase().contains("POSITIVE")) {
                        sentimentTextView.setTextColor(Color.GREEN);
                    } else if (label.toUpperCase().contains("NEGATIVE")) {
                        sentimentTextView.setTextColor(Color.RED);
                    }
                } else {
                    String errorMsg = "Analysis failed (Gemini)";
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += ": " + response.errorBody().string();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    sentimentTextView.setText(errorMsg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<GeminiResponse> call, @NonNull Throwable t) {
                sentimentTextView.setText("Error: " + t.getMessage());
            }
        });
    }
}
