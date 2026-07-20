package br.com.gucalabs.arqhub.features.admin.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.components.CardButton
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.colors
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.icons
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.spacing
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme.typography
import br.com.gucalabs.arqhub.features.admin.presentation.preview.AdminPreviewParameterProvider
import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminIntent
import br.com.gucalabs.arqhub.features.admin.presentation.viewmodel.AdminState

@Composable
fun AdminContent(
    state: AdminState,
    onIntent: (AdminIntent) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(all = spacing.s4),
        verticalArrangement = Arrangement.spacedBy(spacing.s4)
    ) {
        item {
            Text(
                text = "Painel administrativo",
                style = typography.titleSemiBold,
                color = colors.onBackground
            )
        }

        item {
            SectionTitle(title = "Resumo")
            SummaryCard(state = state)
        }

        item {
            SectionTitle(title = "Ações rápidas")
            QuickActionsContainer {
                QuickActionButton(
                    icon = icons.personAdd,
                    text = "Criar usuário",
                    onClick = { onIntent(AdminIntent.OnCreateUserClicked) }
                )
                HorizontalDivider(color = colors.light)
                QuickActionButton(
                    icon = icons.paid,
                    text = "Criar tarifa",
                    onClick = { onIntent(AdminIntent.OnCreateTariffClicked) }
                )
            }
        }

        item {
            SectionTitle(title = "Gestão")
            Column(verticalArrangement = Arrangement.spacedBy(spacing.s3)) {
                CardButton(
                    title = "Usuários",
                    subtitle = "Gerencie acessos e permissões",
                    icon = icons.personOutline,
                    onClick = { onIntent(AdminIntent.OnUsersManagementClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
                CardButton(
                    title = "Tarifas",
                    subtitle = "Gerencie as tarifas",
                    icon = icons.paid,
                    onClick = { onIntent(AdminIntent.OnTariffsManagementClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
                CardButton(
                    title = "Estações",
                    subtitle = "Gerencie as estações da conta",
                    icon = icons.plantOutline,
                    onClick = { onIntent(AdminIntent.OnStationsManagementClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
                CardButton(
                    title = "Controladores",
                    subtitle = "Gerencie os controaldores da conta",
                    icon = icons.cpu,
                    onClick = { onIntent(AdminIntent.OnControllersManagementClicked) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = typography.bodySemiBold,
        color = colors.onBackground,
        modifier = Modifier.padding(bottom = spacing.s3)
    )
}

@Composable
private fun SummaryCard(state: AdminState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = colors.light, shape = RoundedCornerShape(8.dp))
            .padding(vertical = 10.dp)
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryItem(
            modifier = Modifier.weight(1f),
            value = state.areasCount.toString(),
            label = "Áreas"
        )
        VerticalDivider()
        SummaryItem(
            modifier = Modifier.weight(1f),
            value = state.usersCount.toString(),
            label = "Usuários"
        )
        VerticalDivider()
        SummaryItem(
            modifier = Modifier.weight(1f),
            value = state.stationsCount.toString(),
            label = "Estações"
        )
    }
}

@Composable
private fun SummaryItem(
    modifier: Modifier = Modifier,
    value: String,
    label: String
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = value, style = typography.bodyBold, color = colors.onBackground)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = typography.small, color = colors.textMuted)
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .fillMaxHeight()
            .padding(vertical = 4.dp)
            .background(colors.light)
    )
}

@Composable
private fun QuickActionsContainer(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = colors.light, shape = RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp)),
        content = content
    )
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(colors.primaryContainer, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = colors.primary
            )
        }
        Text(
            text = text,
            style = typography.small,
            color = colors.onBackground,
            modifier = Modifier.weight(1f)
        )
    }
}

@Preview
@Composable
fun AdminContentPreview(
    @PreviewParameter(AdminPreviewParameterProvider::class) state: AdminState
) {
    AppPreview {
        AdminContent(
            state = state,
            onIntent = {}
        )
    }
}
