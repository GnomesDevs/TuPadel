package com.example.tupadel

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.os.Bundle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tupadel.ui.theme.TuPadelTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.sp
import com.example.tupadel.ui.theme.TuPadelColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TuPadelTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = TuPadelColors.Background
                ) { innerPadding ->
                    // Contenedor que respeta los bordes de la pantalla del móvil
                    Box(modifier = Modifier.padding(innerPadding)) {
                        var currentScreen by remember { mutableStateOf(AuthScreen.LOGIN) }
                        var registerSuccessMessage by remember { mutableStateOf<String?>(null) }

                        when (currentScreen) {
                            AuthScreen.LOGIN -> LoginScreen(
                                successMessage = registerSuccessMessage,
                                onNavigateToRegister = {
                                    registerSuccessMessage = null
                                    currentScreen = AuthScreen.REGISTER
                                }
                            )
                            AuthScreen.REGISTER -> RegisterScreen(
                                onNavigateBackToLogin = { currentScreen = AuthScreen.LOGIN },
                                onRegisterSuccess = { msg ->
                                    registerSuccessMessage = msg
                                    currentScreen = AuthScreen.LOGIN
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
// Conecta la navegación entre Login y Registro en MainActivity.kt
private enum class AuthScreen { LOGIN, REGISTER }

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(),
    successMessage: String? = null,
    onNavigateToRegister: () -> Unit = {}
) {
    var showPassword by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val isLoading = viewModel.uiState is LoginUiState.Loading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TuPadelColors.Background)
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // Cabecera de marca (mismo estilo que Register, sin flecha de volver)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo_tupadel),
                contentDescription = "Logo de TuPadel",
                modifier = Modifier.size(32.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "TuPadel",
                color = TuPadelColors.Navy,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Iniciar sesión",
            color = TuPadelColors.Navy,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Accede a tu cuenta para consultar y reservar pistas en tu municipio o comunidad.",
            color = TuPadelColors.TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Banner de éxito tras volver del registro
        if (!successMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                color = TuPadelColors.SuccessBackground
            ) {
                Text(
                    text = successMessage,
                    color = TuPadelColors.SuccessText,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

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
                    value = viewModel.email,
                    onValueChange = { viewModel.email = it },
                    label = "Correo electrónico",
                    errorMessage = null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                TuPadelTextField(
                    value = viewModel.password,
                    onValueChange = { viewModel.password = it },
                    label = "Contraseña",
                    errorMessage = null,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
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

                if (viewModel.uiState is LoginUiState.Error) {
                    val errorMsg = (viewModel.uiState as LoginUiState.Error).message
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

                if (viewModel.uiState is LoginUiState.Success) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = TuPadelColors.SuccessBackground
                    ) {
                        Text(
                            text = "Sesión iniciada correctamente.",
                            color = TuPadelColors.SuccessText,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { viewModel.onLoginClick() },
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
                            text = "Iniciar sesión",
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
                text = "¿No tienes cuenta?",
                color = TuPadelColors.TextSecondary,
                fontSize = 14.sp
            )
            TextButton(onClick = onNavigateToRegister) {
                Text(
                    text = "Regístrate",
                    color = TuPadelColors.Navy,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}