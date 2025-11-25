package com.rajotiyapawan.newsfeedapp.domain.use_case

import com.rajotiyapawan.newsfeedapp.domain.repository.NewsRepository
import javax.inject.Inject

class UpdateLikeUseCase @Inject constructor(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(id: Int, liked: Boolean) {
        repository.updateLike(id, liked)
    }
}
