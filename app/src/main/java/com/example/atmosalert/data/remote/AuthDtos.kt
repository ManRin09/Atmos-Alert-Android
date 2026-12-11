package com.example.atmosalert.data.remote

data class AuthCredentialsRequestDto(
    val email: String,
    val password: String,
)

data class UserDto(
    val id: String = "",
    val email: String = "",
    val name: String? = null,
)

data class AuthResponseDto(
    val token: String = "",
    val user: UserDto? = null,
    val message: String? = null,
)
