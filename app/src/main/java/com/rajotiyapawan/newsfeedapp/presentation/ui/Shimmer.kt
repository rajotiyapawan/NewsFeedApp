package com.rajotiyapawan.newsfeedapp.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.rajotiyapawan.newsfeedapp.shimmerEffect

@Composable
fun ShimmerListUI() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(6) {
            ShimmerItem()
        }
    }
}

@Composable
fun ShimmerItem() {
    Column(Modifier.padding(12.dp)) {

        // Title shimmer
        Box(
            Modifier
                .fillMaxWidth()
                .height(20.dp)
                .shimmerEffect()
        )

        Spacer(Modifier.height(12.dp))

        // Image shimmer
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(8.dp))
                .shimmerEffect()
        )

        Spacer(Modifier.height(12.dp))

        // Description shimmer
        Box(
            Modifier
                .fillMaxWidth()
                .height(16.dp)
                .shimmerEffect()
        )
    }
}

