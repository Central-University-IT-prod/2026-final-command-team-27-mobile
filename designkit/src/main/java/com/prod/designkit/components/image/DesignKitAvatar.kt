package com.prod.designkit.components.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import coil3.compose.AsyncImagePainter
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.effects.DesignKitShimmerEffect
import com.prod.designkit.tokens.ComponentDefaults

@Composable
fun DesignKitAvatar(
    photoUrl: String?,
    modifier: Modifier = Modifier,
    name: String? = null,
    contentDescription: String? = name
) {
    val hasUrl = !photoUrl.isNullOrBlank()

    if (hasUrl) {
        SubcomposeAsyncImage(
            model = photoUrl,
            contentDescription = contentDescription,
            modifier = modifier.clip(CircleShape),
            contentScale = ContentScale.Crop
        ) {
            when (painter.state) {
                is AsyncImagePainter.State.Loading -> {
                    DesignKitShimmerEffect(
                        modifier = Modifier.matchParentSize(),
                        shape = CircleShape
                    )
                }
                is AsyncImagePainter.State.Error -> {
                    AvatarPlaceholder(name = name, modifier = Modifier.matchParentSize())
                }
                else -> {
                    SubcomposeAsyncImageContent()
                }
            }
        }
    } else {
        AvatarPlaceholder(name = name, modifier = modifier)
    }
}

@Composable
private fun AvatarPlaceholder(
    name: String?,
    modifier: Modifier = Modifier
) {
    val initial = name?.firstOrNull()?.uppercase()

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(DesignKitTheme.color.surfaceVariant, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (initial != null) {
            Text(
                text = initial,
                style = DesignKitTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = DesignKitTheme.color.onSurfaceVariant
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                modifier = Modifier.size(ComponentDefaults.Avatar.size / 2),
                tint = DesignKitTheme.color.onSurfaceVariant
            )
        }
    }
}
