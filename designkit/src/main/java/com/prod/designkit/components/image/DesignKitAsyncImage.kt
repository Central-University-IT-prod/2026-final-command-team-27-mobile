package com.prod.designkit.components.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.effects.DesignKitShimmerEffect

@Composable
fun DesignKitAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    shape: Shape? = null
) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale
    ) {
        when (painter.state) {
            is AsyncImagePainter.State.Loading -> {
                DesignKitShimmerEffect(
                    modifier = Modifier.matchParentSize(),
                    shape = shape ?: RoundedCornerShape(DesignKitTheme.radius.md)
                )
            }
            is AsyncImagePainter.State.Error -> {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(DesignKitTheme.color.surfaceVariant)
                )
            }
            else -> {
                SubcomposeAsyncImageContent()
            }
        }
    }
}
