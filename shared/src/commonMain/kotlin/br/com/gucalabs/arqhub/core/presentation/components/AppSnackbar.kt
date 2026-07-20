package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme

enum class AppSnackBarType {
    Success,
    Error,
    Warning,
    Info
}

data class AppSnackBarVisuals(
    override val message: String,
    override val actionLabel: String? = null,
    override val duration: androidx.compose.material3.SnackbarDuration = androidx.compose.material3.SnackbarDuration.Short,
    override val withDismissAction: Boolean = false,
    val title: String? = null,
    val type: AppSnackBarType = AppSnackBarType.Info
) : SnackbarVisuals

@Composable
fun AppSnackBar(
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    type: AppSnackBarType = AppSnackBarType.Info,
    closeSnackBar: () -> Unit
) {
    val backgroundColor = when (type) {
        AppSnackBarType.Success -> AppTheme.colors.success
        AppSnackBarType.Error -> AppTheme.colors.danger
        AppSnackBarType.Warning -> AppTheme.colors.warning
        AppSnackBarType.Info -> AppTheme.colors.info
    }

    val contentColor = when (type) {
        AppSnackBarType.Info -> AppTheme.colors.onSurface
        else -> Color.White
    }

    val icon: ImageVector = when (type) {
        AppSnackBarType.Success -> AppTheme.icons.circleCheck
        AppSnackBarType.Error -> AppTheme.icons.warning // Often a triangle for danger
        AppSnackBarType.Warning -> AppTheme.icons.warning
        AppSnackBarType.Info -> AppTheme.icons.info
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = contentColor
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = AppTheme.typography.bodyBold,
                    color = contentColor
                )
            }
            Text(
                text = message,
                style = AppTheme.typography.small,
                color = contentColor
            )
        }

        Icon(
            modifier = Modifier.size(20.dp).clickable(onClick = { closeSnackBar() }),
            imageVector = AppTheme.icons.times,
            contentDescription = null,
            tint = contentColor
        )
    }
}

@Preview
@Composable
fun AppSnackBarPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppSnackBar(
                title = "Success message",
                message = "The action was completed successfully",
                type = AppSnackBarType.Success,
                closeSnackBar = {}
            )
            AppSnackBar(
                title = "Error message",
                message = "Something went wrong. Please try again.",
                type = AppSnackBarType.Error,
                closeSnackBar = {}
            )
            AppSnackBar(
                title = "Warning message",
                message = "This action may have side effects.",
                type = AppSnackBarType.Warning,
                closeSnackBar = {}
            )
            AppSnackBar(
                title = "Info message",
                message = "Here is some useful information.",
                type = AppSnackBarType.Info,
                closeSnackBar = {}
            )
        }
    }
}
