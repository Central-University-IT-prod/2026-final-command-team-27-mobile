package com.prod.designkit.components.layouts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.text.DesignKitText
import com.prod.designkit.layouts.DesignKitDivider
import com.prod.designkit.tokens.ComponentDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesignKitBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!visible) return

    key(visible) {
        val internalSheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        )

        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            sheetState = internalSheetState,
            shape = RoundedCornerShape(
                topStart = DesignKitTheme.radius.xl,
                topEnd = DesignKitTheme.radius.xl
            ),
            containerColor = DesignKitTheme.color.surface,
            scrimColor = DesignKitTheme.color.scrim.copy(
                alpha = ComponentDefaults.BottomSheet.scrimAlpha
            ),
            dragHandle = {
                DragHandle()
            }
        ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = DesignKitTheme.spacing.lg)
        ) {
            if (title != null) {
                SheetTitle(title = title)
            }

            content()
        }
    }
    }
}


@Composable
fun DesignKitBottomSheetSection(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = DesignKitTheme.spacing.md)
    ) {
        if (title != null) {
            DesignKitText(
                text = title,
                style = DesignKitTheme.typography.titleSmall,
                color = DesignKitTheme.color.onSurfaceVariant,
                modifier = Modifier.padding(
                    top = DesignKitTheme.spacing.md,
                    bottom = DesignKitTheme.spacing.xs
                )
            )
        }

        DesignKitCard(
            containerColor = DesignKitTheme.color.surfaceVariant
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    ComponentDefaults.BottomSheet.sectionItemSpacing
                )
            ) {
                content()
            }
        }
    }
}

@Composable
fun DesignKitBottomSheetItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.sm
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignKitTheme.spacing.sm)
    ) {
        leading?.invoke()

        Column(modifier = Modifier.weight(1f)) {
            DesignKitText(
                text = title,
                style = DesignKitTheme.typography.labelLarge,
                color = DesignKitTheme.color.onSurface
            )

            if (subtitle != null) {
                DesignKitText(
                    text = subtitle,
                    style = DesignKitTheme.typography.bodySmall,
                    color = DesignKitTheme.color.onSurfaceVariant
                )
            }
        }

        trailing?.invoke()
    }
}

@Composable
fun DesignKitBottomSheetDivider() {
    DesignKitDivider(
        modifier = Modifier.padding(horizontal = DesignKitTheme.spacing.md)
    )
}

@Composable
private fun DragHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = DesignKitTheme.spacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Spacer(
            modifier = Modifier
                .width(ComponentDefaults.BottomSheet.dragHandleWidth)
                .height(ComponentDefaults.BottomSheet.dragHandleHeight)
                .clip(
                    RoundedCornerShape(
                        ComponentDefaults.BottomSheet.dragHandleRadius
                    )
                )
                .background(
                    DesignKitTheme.color.outline.copy(
                        alpha = ComponentDefaults.BottomSheet.dragHandleAlpha
                    )
                )
        )
    }
}

@Composable
private fun SheetTitle(title: String) {
    DesignKitText(
        text = title,
        style = DesignKitTheme.typography.titleMedium,
        color = DesignKitTheme.color.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = DesignKitTheme.spacing.md,
                vertical = DesignKitTheme.spacing.xs
            ),
        textAlign = TextAlign.Center
    )
}
