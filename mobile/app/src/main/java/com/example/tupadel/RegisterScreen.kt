package com.example.tupadel

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tupadel.ui.theme.TuPadelColors
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

@Composable
fun RegisterScreen(
    onNavigateBackToLogin: () -> Unit,
    onRegisterSuccess: (String) -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val isLoading = viewModel.uiState is RegisterUiState.Loading

    LaunchedEffect(viewModel.uiState) {
        if (viewModel.uiState is RegisterUiState.Success) {
            viewModel.consumeSuccess()
            onRegisterSuccess("Cuenta creada correctamente. Ya puedes iniciar sesión.")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TuPadelColors.Background)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Cabecera compacta: botón volver + marca TuPadel
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onNavigateBackToLogin,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "←",
                    color = TuPadelColors.Navy,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_tupadel),
                    contentDescription = "Logo de TuPadel",
                    modifier = Modifier.size(32.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "TuPadel",
                color = TuPadelColors.Navy,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Crear cuenta",
            color = TuPadelColors.Navy,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Regístrate para consultar y reservar pistas en tu municipio o comunidad.",
            color = TuPadelColors.TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = TuPadelColors.Surface,
            border = BorderStroke(1.dp, TuPadelColors.Border),
            shadowElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TuPadelTextField(
                    value = viewModel.nombre,
                    onValueChange = viewModel::onNombreChange,
                    label = "Nombre *",
                    errorMessage = viewModel.fieldErrors.nombre,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                TuPadelTextField(
                    value = viewModel.apellido1,
                    onValueChange = viewModel::onApellido1Change,
                    label = "Primer apellido *",
                    errorMessage = viewModel.fieldErrors.apellido1,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                TuPadelTextField(
                    value = viewModel.apellido2,
                    onValueChange = viewModel::onApellido2Change,
                    label = "Segundo apellido (opcional)",
                    errorMessage = viewModel.fieldErrors.apellido2,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                TuPadelTextField(
                    value = viewModel.correo,
                    onValueChange = viewModel::onCorreoChange,
                    label = "Correo electrónico *",
                    errorMessage = viewModel.fieldErrors.correo,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                TuPadelTextField(
                    value = viewModel.dni,
                    onValueChange = viewModel::onDniChange,
                    label = "DNI / NIE *",
                    errorMessage = viewModel.fieldErrors.dni,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Next
                    )
                )

                TuPadelTextField(
                    value = viewModel.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = "Contraseña *",
                    errorMessage = viewModel.fieldErrors.password,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(
                                text = if (showPassword) "Ocultar" else "Ver",
                                color = TuPadelColors.Navy,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )

                TuPadelTextField(
                    value = viewModel.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChange,
                    label = "Confirmar contraseña *",
                    errorMessage = viewModel.fieldErrors.confirmPassword,
                    visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    trailingIcon = {
                        TextButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                            Text(
                                text = if (showConfirmPassword) "Ocultar" else "Ver",
                                color = TuPadelColors.Navy,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                )

                // Banner para errores del servidor (409, 400 o sin conexión)
                if (viewModel.uiState is RegisterUiState.Error) {
                    val errorMsg = (viewModel.uiState as RegisterUiState.Error).message
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = TuPadelColors.ErrorBackground
                    ) {
                        Text(
                            text = errorMsg,
                            color = TuPadelColors.ErrorText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { viewModel.onRegisterClick() },
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TuPadelColors.Lime,
                        contentColor = TuPadelColors.Navy,
                        disabledContainerColor = TuPadelColors.Lime.copy(alpha = 0.6f),
                        disabledContentColor = TuPadelColors.Navy.copy(alpha = 0.7f)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = TuPadelColors.Navy,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "Crear cuenta",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "¿Ya tienes cuenta?",
                color = TuPadelColors.TextSecondary,
                fontSize = 14.sp
            )
            TextButton(onClick = onNavigateBackToLogin) {
                Text(
                    text = "Inicia sesión",
                    color = TuPadelColors.Navy,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
internal fun TuPadelTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errorMessage: String?,
    keyboardOptions: KeyboardOptions,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = errorMessage != null,
        supportingText = errorMessage?.let { msg ->
            { Text(text = msg, color = TuPadelColors.ErrorText) }
        },
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = TuPadelColors.Navy,
            unfocusedBorderColor = TuPadelColors.Border,
            errorBorderColor = TuPadelColors.ErrorText,
            focusedLabelColor = TuPadelColors.Navy,
            unfocusedLabelColor = TuPadelColors.TextSecondary,
            cursorColor = TuPadelColors.Navy,
            focusedContainerColor = TuPadelColors.Surface,
            unfocusedContainerColor = TuPadelColors.Surface
        )
    )
}