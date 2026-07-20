package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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

enum class AppChipStyle {
    Primary,
    Secondary,
    Disabled,
    OutlineUnselected,
    OutlineSelected,
    Warning,
    Danger
}

@Composable
fun AppChip(
    label: String,
    modifier: Modifier = Modifier,
    style: AppChipStyle = AppChipStyle.Primary,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null
) {
    val backgroundColor = when (style) {
        AppChipStyle.Primary -> Color(0xFFD7E6D8) // Figma Primary Container
        AppChipStyle.Secondary -> Color(0xFFD4E5F1) // Figma Secondary Container
        AppChipStyle.Disabled -> AppTheme.colors.disabledContainer
        AppChipStyle.OutlineUnselected -> AppTheme.colors.light
        AppChipStyle.OutlineSelected -> Color(0xFFD7E6D8) // Figma Primary Container
        AppChipStyle.Warning -> AppTheme.colors.warning.copy(alpha = 0.7f)
        AppChipStyle.Danger -> AppTheme.colors.danger.copy(alpha = 0.6f)
    }
    
    val contentColor = when (style) {
        AppChipStyle.Primary, 
        AppChipStyle.Secondary, 
        AppChipStyle.Warning, 
        AppChipStyle.Danger -> Color(0xFF252525) // Figma On Background
        AppChipStyle.Disabled -> AppTheme.colors.onDisabledContainer
        AppChipStyle.OutlineUnselected -> AppTheme.colors.textMuted
        AppChipStyle.OutlineSelected -> Color(0xFF3F6B4B) // Figma Primary
    }

    val borderColor = when (style) {
        AppChipStyle.OutlineUnselected -> Color(0xFFE4E7E9)
        AppChipStyle.OutlineSelected -> Color(0xFF3F6B4B) // Figma Primary
        else -> Color.Transparent
    }

    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .height(24.dp)
            .clip(shape)
            .background(backgroundColor)
            .then(
                if (style == AppChipStyle.OutlineUnselected || style == AppChipStyle.OutlineSelected) {
                    Modifier.border(1.dp, borderColor, shape)
                } else Modifier
            )
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = contentColor
            )
        }

        Text(
            text = label,
            style = AppTheme.typography.smallSemiBold,
            color = contentColor
        )
    }
}

@Preview
@Composable
fun AppChipPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppChip(label = "Primary", style = AppChipStyle.Primary, icon = AppTheme.icons.check)
                AppChip(label = "Secondary", style = AppChipStyle.Secondary, icon = AppTheme.icons.check)
                AppChip(label = "Disabled", style = AppChipStyle.Disabled, icon = AppTheme.icons.check)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppChip(label = "Outline", style = AppChipStyle.OutlineUnselected, icon = AppTheme.icons.check)
                AppChip(label = "Selected", style = AppChipStyle.OutlineSelected, icon = AppTheme.icons.check)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppChip(label = "Warning", style = AppChipStyle.Warning, icon = AppTheme.icons.check)
                AppChip(label = "Danger", style = AppChipStyle.Danger, icon = AppTheme.icons.check)
            }
        }
    }
}
