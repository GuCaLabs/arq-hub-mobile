package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.utils.shimmer

@Composable
fun OptionItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    statusLabel: String? = null,
    isActive: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    height: Dp = 60.dp
) {
    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .then(
                if (isLoading) Modifier.shimmer()
                else Modifier.background(Color.Transparent)
            )
            .border(1.dp, AppTheme.colors.light, shape)
            .then(
                if (onClick != null && !isLoading) Modifier.clickable(onClick = onClick)
                else Modifier
            )
            .padding(horizontal = 12.dp, vertical = if (subtitle != null) 10.dp else 0.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (!isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Optional Icon Container
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppTheme.colors.success.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = AppTheme.colors.success
                        )
                    }
                }

                // Text Content
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        style = AppTheme.typography.bodySemiBold,
                        color = AppTheme.colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = AppTheme.typography.small,
                            color = AppTheme.colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Status Chip
                if (statusLabel != null) {
                    AppChip(
                        label = statusLabel,
                        style = if (isActive) AppChipStyle.Primary else AppChipStyle.Disabled
                    )
                }

                // Chevron
                Icon(
                    imageVector = AppTheme.icons.chevronRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = AppTheme.colors.textMuted
                )
            }
        }
    }
}

@Preview
@Composable
fun OptionItemPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OptionItem(
                title = "Caio Gonçalves",
                subtitle = "Administrador",
                statusLabel = "Ativo",
                isActive = true,
                icon = AppTheme.icons.personOutline
            )
            OptionItem(
                title = "João Silva",
                subtitle = "Operador",
                statusLabel = "Inativo",
                isActive = false,
                icon = AppTheme.icons.personOutline
            )
            OptionItem(
                title = "Skeleton Item",
                subtitle = "Loading state",
                isLoading = true
            )
        }
    }
}
