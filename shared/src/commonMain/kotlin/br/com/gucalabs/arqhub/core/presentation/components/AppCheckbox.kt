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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.utils.shimmer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false
) {
    val backgroundColor = when {
        loading -> Color.Transparent
        !enabled -> AppTheme.colors.disabledContainer
        else -> Color.Transparent
    }

    val borderColor = AppTheme.colors.light

    val textColor = when {
        !enabled -> AppTheme.colors.onDisabledContainer
        else -> AppTheme.colors.onBackground
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(AppTheme.shapes.r2)
            .then(
                if (loading) Modifier.shimmer()
                else Modifier.background(backgroundColor)
            )
            .border(1.dp, borderColor, AppTheme.shapes.r2)
            .clickable(enabled = enabled && !loading) {
                onCheckedChange(!checked)
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.alpha(if (loading) 0f else 1f)
        ) {
            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = null, // Click handled by parent Box
                    enabled = enabled,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AppTheme.colors.primary,
                        uncheckedColor = AppTheme.colors.disabled,
                        checkmarkColor = AppTheme.colors.white,
                        disabledCheckedColor = AppTheme.colors.onDisabledContainer,
                        disabledUncheckedColor = AppTheme.colors.onDisabledContainer
                    ),
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = label,
                style = AppTheme.typography.body,
                color = textColor
            )
        }
    }
}

@Composable
@Preview
fun AppCheckboxPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppCheckbox(
                checked = true,
                onCheckedChange = {},
                label = "Checked"
            )
            AppCheckbox(
                checked = false,
                onCheckedChange = {},
                label = "Unchecked"
            )
            AppCheckbox(
                checked = true,
                onCheckedChange = {},
                label = "Disabled Checked",
                enabled = false
            )
            AppCheckbox(
                checked = false,
                onCheckedChange = {},
                label = "Disabled Unchecked",
                enabled = false
            )
            AppCheckbox(
                checked = true,
                onCheckedChange = {},
                label = "Loading",
                loading = true
            )
        }
    }
}
