package com.example.tupadel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.io.IOException

sealed class RegisterUiState {
    object Idle : RegisterUiState()
    object Loading : RegisterUiState()
    object Success : RegisterUiState()
    data class Error(val message: String) : RegisterUiState()
}

data class RegisterFieldErrors(
    val nombre: String? = null,
    val apellido1: String? = null,
    val apellido2: String? = null,
    val correo: String? = null,
    val dni: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null
) {
    fun hasErrors(): Boolean = listOf(
        nombre, apellido1, apellido2, correo, dni, password, confirmPassword
    ).any { it != null }
}

class RegisterViewModel : ViewModel() {

    companion object {
        // 60 según migración V4 / OpenAPI 1.1; usa 20 si tu rama aún tiene v1.0
        private const val MAX_NOMBRE_APELLIDO = 60
        private const val MAX_CORREO = 254
        private const val MAX_DNI = 20
        private const val MIN_PASSWORD = 8
        private const val MAX_PASSWORD = 72
    }

    var nombre by mutableStateOf("")
        private set
    var apellido1 by mutableStateOf("")
        private set
    var apellido2 by mutableStateOf("")
        private set
    var correo by mutableStateOf("")
        private set
    var dni by mutableStateOf("")
        private set
    var password by mutableStateOf("")
        private set
    var confirmPassword by mutableStateOf("")
        private set

    var fieldErrors by mutableStateOf(RegisterFieldErrors())
        private set
    var uiState by mutableStateOf<RegisterUiState>(RegisterUiState.Idle)
        private set

    fun onNombreChange(value: String) {
        nombre = value
        fieldErrors = fieldErrors.copy(nombre = null)
        clearGeneralError()
    }

    fun onApellido1Change(value: String) {
        apellido1 = value
        fieldErrors = fieldErrors.copy(apellido1 = null)
        clearGeneralError()
    }

    fun onApellido2Change(value: String) {
        apellido2 = value
        fieldErrors = fieldErrors.copy(apellido2 = null)
        clearGeneralError()
    }

    fun onCorreoChange(value: String) {
        correo = value
        fieldErrors = fieldErrors.copy(correo = null)
        clearGeneralError()
    }

    fun onDniChange(value: String) {
        dni = value
        fieldErrors = fieldErrors.copy(dni = null)
        clearGeneralError()
    }

    fun onPasswordChange(value: String) {
        password = value
        fieldErrors = fieldErrors.copy(password = null)
        clearGeneralError()
    }

    fun onConfirmPasswordChange(value: String) {
        confirmPassword = value
        fieldErrors = fieldErrors.copy(confirmPassword = null)
        clearGeneralError()
    }

    private fun clearGeneralError() {
        if (uiState is RegisterUiState.Error) {
            uiState = RegisterUiState.Idle
        }
    }

    fun onRegisterClick() {
        if (uiState is RegisterUiState.Loading) return

        val errors = validateForm()
        if (errors.hasErrors()) {
            fieldErrors = errors
            return
        }

        fieldErrors = RegisterFieldErrors()
        uiState = RegisterUiState.Loading

        viewModelScope.launch {
            try {
                val request = RegisterRequest(
                    nombre = nombre.trim(),
                    apellido1 = apellido1.trim(),
                    apellido2 = apellido2.trim().ifBlank { null },
                    correo = correo.trim(),
                    dni = dni.trim().uppercase(),
                    password = password // sin trim para no alterar la clave elegida
                )

                val response = RetrofitClient.apiService.register(request)

                if (response.isSuccessful) {
                    uiState = RegisterUiState.Success
                } else {
                    val errorRaw = response.errorBody()?.string()
                    val msg = when (response.code()) {
                        409 -> parseErrorMessage(
                            errorRaw,
                            "Ya existe una cuenta con ese correo o DNI"
                        )
                        400 -> parseErrorMessage(
                            errorRaw,
                            "Revisa los datos introducidos: algún campo no es válido"
                        )
                        else -> parseErrorMessage(
                            errorRaw,
                            "Error del servidor (${response.code()})"
                        )
                    }
                    uiState = RegisterUiState.Error(msg)
                }
            } catch (_: IOException) {
                uiState = RegisterUiState.Error(
                    "Sin conexión con el servidor. Comprueba que Docker esté arrancado y accesible."
                )
            } catch (_: Exception) {
                uiState = RegisterUiState.Error(
                    "Ha ocurrido un error inesperado al crear la cuenta"
                )
            }
        }
    }

    fun consumeSuccess() {
        if (uiState is RegisterUiState.Success) {
            uiState = RegisterUiState.Idle
        }
    }

    private fun validateForm(): RegisterFieldErrors {
        val nombreTrim = nombre.trim()
        val apellido1Trim = apellido1.trim()
        val apellido2Trim = apellido2.trim()
        val correoTrim = correo.trim()
        val dniTrim = dni.trim()

        return RegisterFieldErrors(
            nombre = when {
                nombreTrim.isBlank() -> "El nombre es obligatorio"
                nombreTrim.length > MAX_NOMBRE_APELLIDO -> "Máximo $MAX_NOMBRE_APELLIDO caracteres"
                else -> null
            },
            apellido1 = when {
                apellido1Trim.isBlank() -> "El primer apellido es obligatorio"
                apellido1Trim.length > MAX_NOMBRE_APELLIDO -> "Máximo $MAX_NOMBRE_APELLIDO caracteres"
                else -> null
            },
            apellido2 = if (apellido2Trim.length > MAX_NOMBRE_APELLIDO) {
                "Máximo $MAX_NOMBRE_APELLIDO caracteres"
            } else null,
            correo = when {
                correoTrim.isBlank() -> "El correo es obligatorio"
                correoTrim.length > MAX_CORREO -> "Máximo $MAX_CORREO caracteres"
                !Patterns.EMAIL_ADDRESS.matcher(correoTrim).matches() -> "Introduce un correo válido"
                else -> null
            },
            dni = when {
                dniTrim.isBlank() -> "El DNI es obligatorio"
                dniTrim.length > MAX_DNI -> "Máximo $MAX_DNI caracteres"
                else -> null
            },
            password = when {
                password.length < MIN_PASSWORD -> "Mínimo $MIN_PASSWORD caracteres"
                password.length > MAX_PASSWORD -> "Máximo $MAX_PASSWORD caracteres"
                else -> null
            },
            confirmPassword = when {
                confirmPassword.isBlank() -> "Confirma tu contraseña"
                confirmPassword != password -> "Las contraseñas no coinciden"
                else -> null
            }
        )
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            Gson().fromJson(errorBody, ErrorDetalle::class.java)
                ?.mensaje
                ?.takeIf { it.isNotBlank() }
                ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}