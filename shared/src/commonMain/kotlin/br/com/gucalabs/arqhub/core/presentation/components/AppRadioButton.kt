package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.utils.shimmer

@Composable
fun AppRadioButton(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    val borderColor = AppTheme.colors.light
    val titleColor = if (enabled) AppTheme.colors.onSurface else AppTheme.colors.onDisabledContainer
    val subtitleColor = if (enabled) AppTheme.colors.textMuted else AppTheme.colors.onDisabledContainer

    val shape = RoundedCornerShape(8.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(
                if (isLoading) Modifier.shimmer()
                else Modifier.background(if (!enabled) AppTheme.colors.disabledContainer else Color.Transparent)
            )
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled && !isLoading, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (!isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selected,
                    onClick = null, // Handled by parent container
                    enabled = enabled,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = AppTheme.colors.success,
                        unselectedColor = AppTheme.colors.disabled,
                        disabledSelectedColor = AppTheme.colors.onDisabledContainer,
                        disabledUnselectedColor = AppTheme.colors.onDisabledContainer
                    ),
                    modifier = Modifier.size(20.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = title,
                        style = AppTheme.typography.body,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Spacer(modifier = Modifier.size(size = 4.dp))
                        Text(
                            text = subtitle,
                            style = AppTheme.typography.small,
                            color = subtitleColor,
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
fun AppRadioButtonPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppRadioButton(
                selected = true,
                onClick = {},
                title = "State=Rest, Checked=True",
                subtitle = "Subtitle description goes here"
            )
            AppRadioButton(
                selected = false,
                onClick = {},
                title = "State=Rest, Checked=False",
                subtitle = "Subtitle description goes here"
            )
            AppRadioButton(
                selected = true,
                onClick = {},
                enabled = false,
                title = "State=Disabled, Checked=True",
                subtitle = "Subtitle description goes here"
            )
            AppRadioButton(
                selected = true,
                onClick = {},
                title = "Only Title Example"
            )
            AppRadioButton(
                selected = true,
                onClick = {},
                isLoading = true,
                title = "Loading state"
            )
        }
    }
}
