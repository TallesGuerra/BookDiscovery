package com.bookdiscovery.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.bookdiscovery.ui.theme.BookFinderTheme

@Composable
private fun rememberShimmerBrush(): Brush {
    val base = MaterialTheme.colorScheme.surfaceContainerHighest
    val highlight = lerp(base, MaterialTheme.colorScheme.onSurface, 0.06f)
    val progress by rememberInfiniteTransition(label = "shimmer").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "shimmerProgress",
    )
    val x = -600f + progress * 1800f
    return Brush.linearGradient(
        listOf(base, highlight, base),
        start = Offset(x, 0f),
        end = Offset(x + 600f, 0f)
    )
}

/** Placeholder do BookListItem */
@Composable
fun BookListItemSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    val line = RoundedCornerShape(4.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier
                .size(width = 56.dp, height = 80.dp)
                .background(brush, RoundedCornerShape(8.dp))
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier
                .fillMaxWidth(0.75f)
                .height(16.dp)
                .background(brush, line))
            Box(Modifier
                .fillMaxWidth(0.45f)
                .height(12.dp)
                .background(brush, line))
            Box(Modifier
                .fillMaxWidth(0.30f)
                .height(10.dp)
                .background(brush, line))
        }
    }
}

/** Placeholder do BookCard (carrosséis horizontais). Mesma largura do BookCard. */
@Composable
fun BookCardSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberShimmerBrush()
    val line = RoundedCornerShape(4.dp)

    Column(
        modifier = modifier.width(128.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .background(brush, RoundedCornerShape(12.dp)),
        )
        Box(Modifier
            .fillMaxWidth(0.8f)
            .height(14.dp)
            .background(brush, line))
        Box(Modifier
            .fillMaxWidth(0.5f)
            .height(12.dp)
            .background(brush, line))
    }
}


@PreviewLightDark
@Composable
private fun BookListItemSkeletonPreview() {
    BookFinderTheme {
        Surface {
            Column { repeat(3) { BookListItemSkeleton() } }
        }
    }
}

@PreviewLightDark
@Composable
private fun BookCardSkeletonPreview() {
    BookFinderTheme {
        Surface {
            Row(
                modifier = Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) { repeat(2) { BookCardSkeleton() } }
        }
    }
}