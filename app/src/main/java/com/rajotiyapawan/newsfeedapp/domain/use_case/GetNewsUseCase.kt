package com.rajotiyapawan.newsfeedapp.domain.use_case

import androidx.paging.PagingData
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNewsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(): Flow<PagingData<NewsArticle>> {
        return repository.getNewsArticles()
    }
}
