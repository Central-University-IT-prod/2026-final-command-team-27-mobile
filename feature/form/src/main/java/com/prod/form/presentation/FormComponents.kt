package com.prod.form.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.prod.designkit.DesignKitTheme
import com.prod.designkit.components.buttons.DesignKitButton
import com.prod.designkit.components.buttons.DesignKitOutlineButton
import com.prod.form.R

internal const val ERROR_ANIM_DURATION = 200
internal const val DEFAULT_BIRTH_YEAR_OFFSET = 20

@Composable
internal fun FormHeader(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = DesignKitTheme.typography.headlineLarge,
            color = DesignKitTheme.color.onBackground
        )

        Spacer(Modifier.height(DesignKitTheme.spacing.xs))

        Text(
            text = subtitle,
            style = DesignKitTheme.typography.bodyMedium,
            color = DesignKitTheme.color.onSurfaceVariant
        )
    }
}

@Composable
internal fun FormBottomBar(
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = DesignKitTheme.spacing.xl,
                bottom = DesignKitTheme.spacing.screenVertical
            ),
        horizontalArrangement = Arrangement.spacedBy(
            DesignKitTheme.spacing.sm
        )
    ) {
        if (onBack != null) {
            DesignKitOutlineButton(
                text = stringResource(R.string.form_button_back),
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .testTag(FormTestTags.BACK_BUTTON)
            )
        }

        DesignKitButton(
            text = stringResource(R.string.form_button_next),
            onClick = onNext,
            modifier = Modifier
                .weight(1f)
                .testTag(FormTestTags.NEXT_BUTTON)
        )
    }
}
