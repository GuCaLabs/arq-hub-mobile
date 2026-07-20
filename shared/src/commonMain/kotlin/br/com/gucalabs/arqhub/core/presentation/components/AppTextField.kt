package br.com.gucalabs.arqhub.core.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.gucalabs.arqhub.core.presentation.theme.AppPreview
import br.com.gucalabs.arqhub.core.presentation.theme.AppTheme

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    helperText: String? = null,
    error: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val isFocused by interactionSource.collectIsFocusedAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    val labelColor =
        when {
            !enabled -> AppTheme.colors.disabled
            error -> AppTheme.colors.danger
            isFocused -> AppTheme.colors.primary
            else -> AppTheme.colors.textMuted
        }

    val iconColor =
        when {
            !enabled -> AppTheme.colors.disabled
            error -> AppTheme.colors.danger
            isFocused -> AppTheme.colors.primary
            else -> AppTheme.colors.textMuted
        }

    val borderColor =
        when {
            !enabled -> AppTheme.colors.disabledContainer
            error -> AppTheme.colors.danger
            isFocused -> AppTheme.colors.primary
            else -> AppTheme.colors.light
        }

    val textColor =
        if (enabled) {
            AppTheme.colors.onSurface
        } else {
            AppTheme.colors.onDisabledContainer
        }

    val currentVisualTransformation = when {
        isPassword && !passwordVisible -> PasswordVisualTransformation()
        isPassword && passwordVisible -> VisualTransformation.None
        else -> visualTransformation
    }

    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        // Label
        if (label != null) {
            Text(
                text = label,
                style = AppTheme.typography.small,
                color = labelColor,
                modifier = Modifier.padding(start = 16.dp),
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Text Field Box
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (enabled) AppTheme.colors.background else AppTheme.colors.disabledContainer,
                        shape = AppTheme.shapes.r2,
                    ).border(
                        width = 1.dp,
                        color = borderColor,
                        shape = AppTheme.shapes.r2,
                    ),
            enabled = enabled,
            textStyle = AppTheme.typography.body.copy(color = textColor),
            interactionSource = interactionSource,
            visualTransformation = currentVisualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            cursorBrush = SolidColor(AppTheme.colors.primary),
            decorationBox = { innerTextField ->
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .padding(start = 16.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = iconColor,
                        )
                    }

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = AppTheme.typography.body,
                                color = AppTheme.colors.disabled,
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword) {
                        val passwordIcon = if (passwordVisible) AppTheme.icons.eye else AppTheme.icons.eyeSlash
                        Icon(
                            imageVector = passwordIcon,
                            contentDescription = if (passwordVisible) "Esconder senha" else "Mostrar senha",
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { passwordVisible = !passwordVisible },
                            tint = iconColor
                        )
                    } else if (trailingIcon != null) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                            tint = iconColor,
                        )
                    }
                }
            },
        )

        // Helper/Error Text
        if (helperText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = helperText,
                style = AppTheme.typography.small,
                color = labelColor,
                modifier = Modifier.padding(start = 16.dp),
            )
        }
    }
}

@Composable
@Preview
fun AppTextFieldPreview() {
    AppPreview {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppTextField(
                value = "",
                onValueChange = {},
                label = "E-mail",
                placeholder = "exemplo@email.com",
                leadingIcon = AppTheme.icons.mail,
            )
            AppTextField(
                value = "Pesquisar...",
                onValueChange = {},
                placeholder = "Buscar no sistema",
                leadingIcon = AppTheme.icons.search,
                trailingIcon = AppTheme.icons.times,
            )
            AppTextField(
                value = "Senha protegida",
                onValueChange = {},
                label = "Senha",
                leadingIcon = AppTheme.icons.lock,
                trailingIcon = AppTheme.icons.info,
                visualTransformation =
                    androidx.compose.ui.text.input
                        .PasswordVisualTransformation(),
            )
            AppTextField(
                value = "(11) 99999-9999",
                onValueChange = {},
                label = "Telefone",
                leadingIcon = AppTheme.icons.call,
                helperText = "Informe seu número principal",
            )
            AppTextField(
                value = "Texto com erro",
                onValueChange = {},
                label = "Nome",
                error = true,
                helperText = "Este campo é obrigatório",
                leadingIcon = AppTheme.icons.personOutline,
                trailingIcon = AppTheme.icons.warning,
            )
            AppTextField(
                value = "Campo desabilitado",
                onValueChange = {},
                label = "ID do Usuário",
                enabled = false,
                leadingIcon = AppTheme.icons.id,
            )
            AppTextField(
                value = "Senha",
                onValueChange = {},
                label = "Senha",
                isPassword = true,
                leadingIcon = AppTheme.icons.lock,
            )
        }
    }
}
