package com.example.newsapi;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.paging.ListenableFuturePagingSource;
import androidx.paging.PagingSource;
import androidx.paging.PagingState;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class NewsPagingSource extends ListenableFuturePagingSource<Integer, Article> {

    private final NewsApiService apiService;
    private final String query;
    private final String apiKey;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public NewsPagingSource(NewsApiService apiService, String query, String apiKey) {
        this.apiService = apiService;
        this.query = query;
        this.apiKey = apiKey;
    }

    @Nullable
    @Override
    public Integer getRefreshKey(@NonNull PagingState<Integer, Article> pagingState) {
        return pagingState.getAnchorPosition();
    }

    @NonNull
    @Override
    public ListenableFuture<PagingSource.LoadResult<Integer, Article>> loadFuture(@NonNull PagingSource.LoadParams<Integer> loadParams) {
        int page = loadParams.getKey() != null ? loadParams.getKey() : 1;
        int pageSize = loadParams.getLoadSize();

        ListenableFuture<NewsResponse> responseFuture = apiService.getEverything(query, page, pageSize, apiKey);

        return Futures.transform(responseFuture, response -> {
            if (response != null && response.getArticles() != null) {
                return new PagingSource.LoadResult.Page<>(
                        response.getArticles(),
                        page == 1 ? null : page - 1,
                        response.getArticles().isEmpty() ? null : page + 1
                );
            } else {
                return new PagingSource.LoadResult.Page<>(
                        java.util.Collections.emptyList(),
                        null,
                        null
                );
            }
        }, executor);
    }
}
