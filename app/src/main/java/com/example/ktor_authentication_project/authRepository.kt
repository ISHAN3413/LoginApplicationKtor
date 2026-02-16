package com.example.ktor_authentication_project

import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.accept
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess

class authRepository {
    private val client = ktorclient.client
    private val baseurl = "https://ktor-authentication.onrender.com"
    suspend fun signup( signupRequest: signupRequest ): String {
        val response: HttpResponse = client.submitFormWithBinaryData(
            url = "$baseurl/auth/signup",
            formData = formData{
                append("name", signupRequest.name)
                append("email",signupRequest.email)
                append("about",signupRequest.about)
                append("password",signupRequest.password)
                if(signupRequest.profileImage!=null){
                    append("profileImage" , signupRequest.profileImage ,
                        Headers.build {
                            append(HttpHeaders.ContentType, "image/jpeg")
                            append(HttpHeaders.ContentDisposition, "filename=avatar.jpg")
                        })
                }
            }
        ).body()
        return response.bodyAsText()
    }
    suspend fun login(loginRequest: loginRequest): String {
        val response : HttpResponse = client.post("$baseurl/auth/login"){
            contentType(ContentType.Application.Json)
            setBody(loginRequest)
        }.body()
        return response.bodyAsText()
    }
    suspend fun getProfile(token:String):userProfile {
        Log.d("loginerror","Bearer $token")
        val response = client.get("$baseurl/user/me"){
            headers{
                append(HttpHeaders.Authorization, "Bearer $token")
                accept(ContentType.Application.Json)
            }
        }
        if(response.status.isSuccess()){
           return response.body<userProfile>()
        }
        else{
            val errorBody = response.bodyAsText()
            throw Exception("Failed to fetch profile: ${response.status} - $errorBody")
        }
    }

}