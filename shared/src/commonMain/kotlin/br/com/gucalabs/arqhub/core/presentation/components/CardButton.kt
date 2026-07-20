package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme

enum class CardButtonType {
    Horizontal,
    Vertical
}

@Composable
fun CardButton(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: CardButtonType = CardButtonType.Horizontal,
    badgeText: String? = null
) {
    val shape = RoundedCornerShape(8.dp)

    when (type) {
        CardButtonType.Horizontal -> {
            Row(
                modifier = modifier
                    .width(328.dp)
                    .height(76.dp)
                    .clip(shape)
                    .background(AppTheme.colors.background)
                    .border(1.dp, AppTheme.colors.light, shape)
                    .clickable(onClick = onClick)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Icon Container
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppTheme.colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = AppTheme.colors.primary
                    )
                }

                // Text Content
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            style = AppTheme.typography.bodyBold,
                            color = AppTheme.colors.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (badgeText != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(AppTheme.colors.primaryContainer)
                                    .border(1.dp, AppTheme.colors.primary, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = badgeText,
                                    style = AppTheme.typography.smallBold,
                                    color = AppTheme.colors.primary
                                )
                            }
                        }
                    }
                    subtitle?.let {
                        Text(
                            text = it,
                            style = AppTheme.typography.small,
                            color = AppTheme.colors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        CardButtonType.Vertical -> {
            Column(
                modifier = modifier
                    .width(96.dp)
                    .height(108.dp)
                    .clip(shape)
                    .background(AppTheme.colors.background)
                    .border(1.dp, AppTheme.colors.light, shape)
                    .clickable(onClick = onClick)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                // Icon Container
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppTheme.colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = AppTheme.colors.primary
                    )
                }

                // Text Content
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = AppTheme.typography.bodyBold,
                        color = AppTheme.colors.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    subtitle?.let {
                        Text(
                            text = it,
                            style = AppTheme.typography.small,
                            color = AppTheme.colors.textMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun CardButtonPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Horizontal", style = AppTheme.typography.title)
            CardButton(
                title = "Title",
                subtitle = "Body",
                icon = AppTheme.icons.check,
                onClick = {}
            )
            CardButton(
                title = "Title with Badge",
                subtitle = "Body",
                icon = AppTheme.icons.check,
                badgeText = "Badge",
                onClick = {}
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Vertical", style = AppTheme.typography.title)
            CardButton(
                title = "Title",
                subtitle = "Body",
                icon = AppTheme.icons.check,
                type = CardButtonType.Vertical,
                onClick = {}
            )
        }
    }
}
