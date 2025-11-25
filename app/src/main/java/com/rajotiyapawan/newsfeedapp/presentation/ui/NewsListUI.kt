package com.rajotiyapawan.newsfeedapp.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.presentation.SharedPlayerManager
import com.rajotiyapawan.newsfeedapp.presentation.viewmodel.NewsViewModel
import kotlin.math.max
import kotlin.math.min

@Composable
fun NewsListUI(
    articles: LazyPagingItems<NewsArticle>,
    viewModel: NewsViewModel = hiltViewModel()
) {
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val exoPlayer = remember { SharedPlayerManager.getInstance(context) }

    val currentPlayingIndex = remember { mutableStateOf<Int?>(null) }

    // Detect visible item reliably
    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemScrollOffset }
            .collect {
                val newIndex = getFirstVisibleVideoItemIndex(listState) { index -> articles[index]?.videoUrl != null }
                if (newIndex != currentPlayingIndex.value) {
                    currentPlayingIndex.value = newIndex
                }
            }
    }

    Box(Modifier) {
        when (val refresh = articles.loadState.refresh) {

            is LoadState.Loading -> ShimmerListUI()

            is LoadState.Error -> ErrorStateUI(
                message = refresh.error.localizedMessage ?: "Something went wrong",
                onRetry = { articles.retry() }
            )

            is LoadState.NotLoading -> {
                if (articles.itemCount == 0) {
                    EmptyStateUI()
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xfff2f2f2)),
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        items(
                            count = articles.itemCount,
                            key = { index -> articles[index]?.id ?: index }
                        ) { index ->
                            val item = articles[index]
                            if (item != null) {
                                NewsItemUI(
                                    article = item,
                                    exoPlayer = exoPlayer,
                                    currentPlayingIndex = currentPlayingIndex.value == index,
                                    onLikeToggle = { id, liked -> viewModel.onLikeToggle(id, liked) }
                                )
                            }
                        }

                        when (articles.loadState.append) {
                            is LoadState.Loading -> item { PaginationLoadingUI() }
                            is LoadState.Error -> item {
                                RetryAppendUI(
                                    message = (articles.loadState.append as LoadState.Error).error.localizedMessage
                                        ?: "Error loading more",
                                    onRetry = { articles.retry() }
                                )
                            }

                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}

fun getFirstVisibleVideoItemIndex(
    listState: LazyListState,
    videoItems: (index: Int) -> Boolean // returns true if item has video
): Int? {
    val layoutInfo = listState.layoutInfo
    val visibleItems = layoutInfo.visibleItemsInfo

    // Sort items by vertical position so first visible is checked first
    val sortedVisible = visibleItems.sortedBy { it.offset }

    for (item in sortedVisible) {

        // Skip items without video
        if (!videoItems(item.index)) continue

        // Calculate visible height
        val itemStart = item.offset
        val itemEnd = item.offset + item.size

        val viewportStart = layoutInfo.viewportStartOffset
        val viewportEnd = layoutInfo.viewportEndOffset

        val visibleTop = max(itemStart, viewportStart)
        val visibleBottom = min(itemEnd, viewportEnd)

        val visibleHeight = visibleBottom - visibleTop

        if (visibleHeight <= 0) continue

        val ratio = visibleHeight / item.size.toFloat()

        if (ratio >= 0.40f) {
            return item.index
        }
    }

    return null
}


