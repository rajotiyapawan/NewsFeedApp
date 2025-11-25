package com.rajotiyapawan.newsfeedapp.presentation.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.rajotiyapawan.newsfeedapp.domain.model.NewsArticle
import com.rajotiyapawan.newsfeedapp.presentation.SharedPlayerManager
import com.rajotiyapawan.newsfeedapp.presentation.viewmodel.NewsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NewsItemUI(
    modifier: Modifier = Modifier,
    article: NewsArticle,
    exoPlayer: ExoPlayer,
    currentPlayingIndex: Boolean,
    onLikeToggle: (id: Int, isLiked: Boolean) -> Unit,
) {
    val isLiked = remember { mutableStateOf(article.isLiked) }
    val likeCount = remember { mutableIntStateOf(article.likes) }
    val commentCount = remember { mutableIntStateOf(article.comments) }

    val showCommentDialog = remember { mutableStateOf(false) }

    // Animation scale for like button
    val scaleAnim = animateFloatAsState(
        targetValue = if (isLiked.value) 1.2f else 1f,
        animationSpec = tween(200), label = ""
    )

    Column(modifier.padding(8.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(article.title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(article.publishedAt, fontSize = 14.sp)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {

            if (article.videoUrl != null && currentPlayingIndex) {
                DisposableEffect(article.videoUrl) {
                    println("DEBUG — Setting video: ${article.videoUrl}")
                    exoPlayer.setMediaItem(MediaItem.fromUri(article.videoUrl))
                    exoPlayer.prepare()
                    println("DEBUG — Player state: ${exoPlayer.playbackState}")
                    exoPlayer.play()

                    onDispose {
                        exoPlayer.stop()
                    }
                }
                // Attach player only when this item is the active video
                VideoPlayerContainer(
                    modifier = Modifier.fillMaxSize(),
                    exoPlayer = exoPlayer
                )
            } else {
                // Show thumbnail fallback
                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Text(article.description, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 8.dp))
        Text(article.author, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp))

        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // ❤️ LIKE BUTTON
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .scale(scaleAnim.value)
                    .clickable {
                        isLiked.value = !isLiked.value

                        // Update count
                        likeCount.intValue += if (isLiked.value) 1 else -1

                        // Update DB
                        onLikeToggle(article.id, isLiked.value)
                    }
            ) {
                Icon(
                    imageVector = if (isLiked.value) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked.value) Color.Red else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
                Text(" ${likeCount.intValue}", fontSize = 16.sp)
            }

            // 💬 COMMENT BUTTON
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable {
                    showCommentDialog.value = true
                }
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Comment,
                    contentDescription = "Comment",
                    tint = Color.Gray,
                    modifier = Modifier.size(26.dp)
                )
                Text(" ${commentCount.intValue}", fontSize = 16.sp)
            }
        }
    }

    if (showCommentDialog.value) {
        CommentInputDialog(
            articleId = article.id,
            onDismiss = { showCommentDialog.value = false },
            onAdded = { commentCount.intValue += 1 }
        )
    }
}

@Composable
fun CommentInputDialog(
    articleId: Int,
    viewModel: NewsViewModel = hiltViewModel(),
    onDismiss: () -> Unit,
    onAdded: () -> Unit
) {
    LaunchedEffect(articleId) {
        viewModel.loadComments(articleId)
    }

    val comments by viewModel.comments.collectAsState()
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Comment") },
        text = {
            Column {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(comments) { comment ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                            Text(
                                text = comment.comment,
                                modifier = Modifier.padding(4.dp)
                            )
                            Text(
                                text = comment.timestamp.toRelativeTime(),
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Write something...") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (text.isNotBlank()) {
                    viewModel.onAddComment(articleId, text)
                    onAdded()
                    text = ""
                }
            }) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun Long.toDateTimeString(): String {
    val date = Date(this)
    val format = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return format.format(date)
}

fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this

    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 60 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        hours < 24 -> "$hours hrs ago"
        days == 1L -> "Yesterday"
        days < 7 -> "$days days ago"
        else -> this.toDateTimeString() // fallback to full date
    }
}

