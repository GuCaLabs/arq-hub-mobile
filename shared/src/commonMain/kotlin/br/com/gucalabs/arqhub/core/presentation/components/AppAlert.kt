package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

enum class AppAlertType {
    SUCCESS, ERROR, WARNING, INFO
}

@Composable
fun AppAlert(
    title: String? = null,
    body: String,
    type: AppAlertType,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val borderColor = when (type) {
        AppAlertType.SUCCESS -> AppTheme.colors.success
        AppAlertType.ERROR -> AppTheme.colors.danger
        AppAlertType.WARNING -> AppTheme.colors.warning
        AppAlertType.INFO -> AppTheme.colors.info
    }

    val iconTintColor = borderColor

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(AppTheme.shapes.r2)
            .border(1.dp, borderColor, AppTheme.shapes.r2)
            .background(Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Icon Area
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp),
                tint = iconTintColor
            )
        }

        // Content Area
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            title?.let {
                Text(
                    text = it,
                    style = AppTheme.typography.bodyBold,
                    color = AppTheme.colors.onSurface
                )
            }
            Text(
                text = body,
                style = AppTheme.typography.small,
                color = AppTheme.colors.textMuted
            )
        }
    }
}

@Composable
@Preview
fun AppAlertPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppAlert(
                title = "Sucesso",
                body = "Sua operação foi concluída com êxito.",
                type = AppAlertType.SUCCESS
            )
            AppAlert(
                title = "Erro",
                body = "Ocorreu um problema ao processar sua solicitação.",
                type = AppAlertType.ERROR
            )
            AppAlert(
                title = "Aviso",
                body = "Atenção aos dados informados no formulário.",
                type = AppAlertType.WARNING
            )
            AppAlert(
                title = "Informação",
                body = "Novas atualizações estão disponíveis para o sistema.",
                type = AppAlertType.INFO
            )
        }
    }
}
