package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography

@Composable
fun AppFeedbackErrorState(
    headerText: String,
    title: String,
    subtitle: String = "Verifique sua conexão e tente novamente.\n\nSe o problema persistir, tente novamente mais tarde.",
    icon: ImageVector = AppTheme.icons.warning,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = spacing.s4),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = headerText,
            style = typography.titleSemiBold
        )

        Column(
            modifier = Modifier.weight(1f).padding(horizontal = spacing.s6),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = colors.primary.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(spacing.s6))

            Text(
                text = title,
                style = typography.subheading,
                color = colors.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(spacing.s2))

            Text(
                text = subtitle,
                style = typography.body,
                color = colors.textMuted,
                textAlign = TextAlign.Center
            )
        }

        if (actionText != null && onActionClick != null) {
            AppButton(
                text = actionText,
                onClick = onActionClick,
                modifier = Modifier.fillMaxWidth().padding(bottom = spacing.s8)
            )
        }
    }
}
