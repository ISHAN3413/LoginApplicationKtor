package com.example.ktor_authentication_project

import android.health.connect.changelog.ChangeLogTokenResponse
import kotlinx.serialization.Serializable

@Serializable
data class registerResponse(val token: String)

@Serializable
data class loginRequest(val email: String, val password:String)

@Serializable
data class signupRequest(
    val password:String,
    val email: String,
    val name: String,
    val about: String,
    val profileImage:String?
)

@Serializable
data class userProfile(
    val id:Int,
    val email: String,
    val name: String,
    val about: String,
    val profileImage:String?
)

sealed class AuthState{
    object authenticated:AuthState()
    object unauthenticated:AuthState()
    object loading:AuthState()
    data class error(val reason:String):AuthState()
}