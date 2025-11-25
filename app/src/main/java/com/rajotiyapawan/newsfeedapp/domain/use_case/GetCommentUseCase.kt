package com.rajotiyapawan.newsfeedapp.domain.use_case

import com.rajotiyapawan.newsfeedapp.domain.model.CommentEntity
import com.rajotiyapawan.newsfeedapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCommentsUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    operator fun invoke(articleId: Int): Flow<List<CommentEntity>> {
        return repository.getComments(articleId)
    }
}
