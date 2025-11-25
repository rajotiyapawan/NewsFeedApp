package com.rajotiyapawan.newsfeedapp.domain.use_case

import com.rajotiyapawan.newsfeedapp.domain.repository.NewsRepository
import javax.inject.Inject

class AddCommentUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(id: Int, comment: String) {
        repository.insertComment(id, comment)
    }
}
