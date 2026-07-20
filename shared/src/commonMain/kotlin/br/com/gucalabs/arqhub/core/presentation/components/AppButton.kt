package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.utils.shimmer

enum class AppButtonStyle {
    Primary,
    Tonal,
    Danger,
    Ghost
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: AppButtonStyle = AppButtonStyle.Primary,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
) {
    val backgroundColor = when {
        isLoading -> Color.Transparent
        !enabled -> colors.disabledContainer
        style == AppButtonStyle.Primary -> colors.primary
        style == AppButtonStyle.Tonal -> colors.primaryContainer
        style == AppButtonStyle.Danger -> Color.Transparent
        style == AppButtonStyle.Ghost -> Color.Transparent
        else -> colors.primary
    }

    val contentColor = when {
        isLoading -> Color.Transparent
        !enabled -> colors.onDisabledContainer
        style == AppButtonStyle.Primary -> colors.onPrimary
        style == AppButtonStyle.Tonal -> colors.primary
        style == AppButtonStyle.Danger -> colors.danger
        style == AppButtonStyle.Ghost -> colors.primary
        else -> colors.onPrimary
    }

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(shape)
            .then(
                if (isLoading) Modifier.shimmer()
                else Modifier.background(backgroundColor)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = if (style == AppButtonStyle.Primary) colors.primary else colors.success,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = contentColor
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Text(
                    text = text,
                    style = AppTheme.typography.body,
                    color = contentColor,
                    textAlign = TextAlign.Center
                )

                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = contentColor
                    )
                }
            }
        }
    }
}

@Preview
@Composable
fun AppButtonPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppButton(
                text = "Primary Button",
                onClick = {}
            )
            AppButton(
                text = "Loading Button",
                onClick = {},
                isLoading = true
            )
            AppButton(
                text = "Tonal Button",
                onClick = {},
                style = AppButtonStyle.Tonal,
                leadingIcon = AppTheme.icons.check
            )
            AppButton(
                text = "Danger Button",
                onClick = {},
                style = AppButtonStyle.Danger,
                leadingIcon = AppTheme.icons.delete
            )
            AppButton(
                text = "Disabled Button",
                onClick = {},
                enabled = false
            )
        }
    }
}
