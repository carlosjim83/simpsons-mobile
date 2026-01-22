package com.carlosjimenez.bigschoolexample.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun CharacterCardSkeleton(
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
) {
    Card(
        modifier = if (isCompact) {
            modifier
                .fillMaxWidth()
                .aspectRatio(0.7f)
        } else {
            modifier.fillMaxWidth()
        },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = if (isCompact) {
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .shimmer()
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .shimmer()
                    }
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (isCompact) 8.dp else 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(if (isCompact) 14.dp else 20.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                    )

                    Spacer(modifier = Modifier.height(if (isCompact) 4.dp else 8.dp))

                    Box(
                        modifier = Modifier
                            .width(if (isCompact) 60.dp else 80.dp)
                            .height(if (isCompact) 12.dp else 16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                    )

                    if (!isCompact) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmer()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.7f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .shimmer()
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .width(if (isCompact) 60.dp else 70.dp)
                    .height(if (isCompact) 20.dp else 24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .shimmer()
            )
        }
    }
}
