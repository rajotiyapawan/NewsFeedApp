package com.rajotiyapawan.newsfeedapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.domain.use_case.AddCommentUseCase
import com.rajotiyapawan.newsfeedapp.domain.use_case.GetCommentsUseCase
import com.rajotiyapawan.newsfeedapp.domain.use_case.GetNewsUseCase
import com.rajotiyapawan.newsfeedapp.domain.use_case.UpdateLikeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    getNewsUseCase: GetNewsUseCase,
    private val updateLikeUseCase: UpdateLikeUseCase,
    private val addCommentUseCase: AddCommentUseCase,
    private val getCommentsUseCase: GetCommentsUseCase
) : ViewModel() {

    val newsArticles: Flow<PagingData<NewsArticle>> = getNewsUseCase()
        .cachedIn(viewModelScope)

    fun onLikeToggle(id: Int, liked: Boolean) {
        viewModelScope.launch {
            updateLikeUseCase(id, liked)
        }
    }

    fun onAddComment(id: Int, comment: String) {
        viewModelScope.launch {
            addCommentUseCase(id, comment)
        }
    }

    private val _articleId = MutableStateFlow<Int?>(null)

    val comments = _articleId
        .filterNotNull()
        .flatMapLatest { id ->
            getCommentsUseCase(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun loadComments(articleId: Int) {
        _articleId.value = articleId
    }
}