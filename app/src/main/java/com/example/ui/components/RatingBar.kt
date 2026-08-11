package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.StarHalf
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.StarYellow

@Composable
fun StarRatingDisplay(
    rating: Float,
    totalRatings: Int = 0,
    modifier: Modifier = Modifier,
    starSize: Dp = 18.dp,
    showCount: Boolean = true
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val fullStars = rating.toInt()
        val hasHalf = (rating - fullStars) >= 0.4f

        for (i in 1..5) {
            val icon = when {
                i <= fullStars -> Icons.Filled.Star
                i == fullStars + 1 && hasHalf -> Icons.AutoMirrored.Filled.StarHalf
                else -> Icons.Outlined.Star
            }
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = StarYellow,
                modifier = Modifier.size(starSize)
            )
        }

        Text(
            text = String.format("%.1f", rating),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(start = 6.dp)
        )

        if (showCount && totalRatings > 0) {
            Text(
                text = "($totalRatings تقييم)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun InteractiveStarRating(
    rating: Int,
    onRatingSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    starSize: Dp = 36.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..5) {
            val isSelected = i <= rating
            Icon(
                imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.Star,
                contentDescription = "Star $i",
                tint = if (isSelected) StarYellow else Color.LightGray,
                modifier = Modifier
                    .size(starSize)
                    .padding(4.dp)
                    .clickable { onRatingSelected(i) }
                    .testTag("star_rating_$i")
            )
        }
    }
}
