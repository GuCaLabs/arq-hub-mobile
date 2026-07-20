package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors

enum class AppTopBarStyle {
    Primary,
    Secondary,
    Stepper
}

@Composable
fun AppTopBar(
    modifier: Modifier = Modifier,
    title: String? = null,
    style: AppTopBarStyle = AppTopBarStyle.Primary,
    navigationIcon: ImageVector? = null,
    onNavigationClick: (() -> Unit)? = null,
    actionIcon: ImageVector? = null,
    onActionClick: (() -> Unit)? = null,
    currentStep: Int = 0,
    totalSteps: Int = 0
) {
    val backgroundColor = when (style) {
        AppTopBarStyle.Primary, AppTopBarStyle.Stepper -> colors.background
        AppTopBarStyle.Secondary -> colors.primary
    }

    val contentColor = when (style) {
        AppTopBarStyle.Primary, AppTopBarStyle.Stepper -> colors.onBackground
        AppTopBarStyle.Secondary -> colors.onPrimary
    }

    val iconContainerColor = when (style) {
        AppTopBarStyle.Primary, AppTopBarStyle.Stepper -> colors.disabledContainer
        AppTopBarStyle.Secondary -> Color.Transparent
    }

    val iconTint = when (style) {
        AppTopBarStyle.Primary, AppTopBarStyle.Stepper -> colors.textMuted
        AppTopBarStyle.Secondary -> colors.onPrimary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(backgroundColor),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Navigation Icon
        Box(
            modifier = Modifier
                .width(56.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            if (navigationIcon != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconContainerColor)
                        .clickable(enabled = onNavigationClick != null) { onNavigationClick?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = navigationIcon,
                        contentDescription = "Navigation",
                        modifier = Modifier.size(24.dp),
                        tint = iconTint
                    )
                }
            }
        }

        // Center Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            if (style == AppTopBarStyle.Stepper && totalSteps > 0) {
                StepperProgress(
                    currentStep = currentStep,
                    totalSteps = totalSteps,
                    modifier = Modifier.width(160.dp).height(4.dp)
                )
            } else if (title != null) {
                Text(
                    text = title,
                    style = AppTheme.typography.bodySemiBold,
                    color = contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Action Icon
        Box(
            modifier = Modifier
                .width(56.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            if (actionIcon != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(color = colors.primaryContainer)
                        .clickable(enabled = onActionClick != null) { onActionClick?.invoke() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = "Action",
                        modifier = Modifier.size(24.dp),
                        tint = iconTint
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperProgress(
    currentStep: Int,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(colors.success.copy(alpha = 0.15f)), // Primary Container
        horizontalArrangement = Arrangement.Start
    ) {
        repeat(totalSteps) { step ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (step < currentStep) colors.primary
                        else Color.Transparent
                    )
            )
        }
    }
}

@Preview
@Composable
fun AppTopBarPreview() {
    AppPreview {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppTopBar(
                title = "Estação de Irrigação",
                style = AppTopBarStyle.Secondary,
                navigationIcon = AppTheme.icons.chevronLeft,
                onNavigationClick = {}
            )
            AppTopBar(
                title = "Configurações",
                style = AppTopBarStyle.Primary,
                navigationIcon = AppTheme.icons.chevronLeft,
                onNavigationClick = {},
                actionIcon = AppTheme.icons.settings,
                onActionClick = {}
            )
            AppTopBar(
                style = AppTopBarStyle.Stepper,
                navigationIcon = AppTheme.icons.chevronLeft,
                onNavigationClick = {},
                currentStep = 2,
                totalSteps = 4
            )
        }
    }
}
