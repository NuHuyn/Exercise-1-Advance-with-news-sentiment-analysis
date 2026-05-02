package com.example.newsapi;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import androidx.paging.Pager;
import androidx.paging.PagingConfig;
import androidx.paging.PagingData;
import androidx.paging.PagingLiveData;

import retrofit2.Retrofit;
import retrofit2.adapter.guava.GuavaCallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class NewsViewModel extends ViewModel {
    private final LiveData<PagingData<Article>> articleLiveData;
    private final String NEWS_API_KEY = "2c8326d02e314e6d8f83d8e67e4d2cfe";

    public NewsViewModel() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://newsapi.org/")
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(GuavaCallAdapterFactory.create())
                .build();

        NewsApiService apiService = retrofit.create(NewsApiService.class);

        Pager<Integer, Article> pager = new Pager<>(
                new PagingConfig(20, 5, false),
                () -> new NewsPagingSource(apiService, "android", NEWS_API_KEY)
        );

        articleLiveData = PagingLiveData.getLiveData(pager);
    }

    public LiveData<PagingData<Article>> getArticleLiveData() {
        return articleLiveData;
    }
}
