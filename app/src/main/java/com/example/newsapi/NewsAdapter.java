package com.example.newsapi;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.paging.PagingDataAdapter;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import coil.Coil;
import coil.request.ImageRequest;


public class NewsAdapter extends PagingDataAdapter<Article, NewsAdapter.NewsViewHolder> {

    private OnAnalyzeClickListener analyzeClickListener;

    public interface OnAnalyzeClickListener {
        void onAnalyzeClick(Article article, TextView sentimentText);
    }

    public void setOnAnalyzeClickListener(OnAnalyzeClickListener listener) {
        this.analyzeClickListener = listener;
    }

    public NewsAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.news_item, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        Article article = getItem(position);
        if (article != null) {
            holder.title.setText(article.getTitle());
            holder.description.setText(article.getDescription());
            holder.sentimentText.setVisibility(View.GONE);

            if (article.getUrlToImage() != null) {
                ImageRequest request = new ImageRequest.Builder(holder.itemView.getContext())
                        .data(article.getUrlToImage())
                        .target(holder.image)
                        .build();
                Coil.imageLoader(holder.itemView.getContext()).enqueue(request);
            } else {
                holder.image.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            holder.btnAnalyze.setOnClickListener(v -> {
                if (analyzeClickListener != null) {
                    analyzeClickListener.onAnalyzeClick(article, holder.sentimentText);
                }
            });
        }
    }

    public static class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView title, description, sentimentText;
        ImageView image;
        Button btnAnalyze;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.text_view_title);
            description = itemView.findViewById(R.id.text_view_description);
            sentimentText = itemView.findViewById(R.id.text_view_sentiment);
            image = itemView.findViewById(R.id.image_view_news);
            btnAnalyze = itemView.findViewById(R.id.button_analyze);
        }
    }

    private static final DiffUtil.ItemCallback<Article> DIFF_CALLBACK = new DiffUtil.ItemCallback<>() {
        @Override
        public boolean areItemsTheSame(@NonNull Article oldItem, @NonNull Article newItem) {
            return Objects.equals(oldItem.getUrl(), newItem.getUrl());
        }

        @Override
        public boolean areContentsTheSame(@NonNull Article oldItem, @NonNull Article newItem) {
            return Objects.equals(oldItem.getTitle(), newItem.getTitle());
        }
    };
}
