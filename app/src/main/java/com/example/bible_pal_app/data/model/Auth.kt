package com.example.bible_pal_app.data.model

import com.google.gson.annotations.SerializedName

// Request models
data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Response models
data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String
)

data class RegisterResponse(
    val message: String
)

data class AuthResponse(
    val accessToken: String,
    val tokenType: String,
    val user: User
)

// Auth state for UI
sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val user: User, val token: String) : AuthState()
    data class Error(val message: String) : AuthState()
}
