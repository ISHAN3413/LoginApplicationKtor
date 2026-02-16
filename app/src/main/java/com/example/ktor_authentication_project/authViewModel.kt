package com.example.ktor_authentication_project

import android.util.Base64
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

class authViewModel(private val dataStore:DatastoreManager):ViewModel(){
    private val rep = authRepository()
    private val _token = MutableStateFlow<String?>(null)
    val token = _token.asStateFlow()
    private val _authState = MutableLiveData<AuthState>(AuthState.unauthenticated)
    val authState: LiveData<AuthState> = _authState

    private val _profile = MutableStateFlow<userProfile?>(null)
    val profile = _profile.asStateFlow()

    init {
        viewModelScope.launch {
            dataStore.getToken.collect { token ->
                if (token != null && isnotexpired(token)) {
                    try{
                        _authState.value = AuthState.authenticated
                        _token.value = token
                        _profile.value = rep.getProfile(token)
                    }catch(e:Exception){
                        _authState.value = AuthState.error("Some Network Issue : $e")
                    }
                } else {
                    _authState.value = AuthState.unauthenticated
                }
            }
        }
    }
    fun signup(signupRequest: signupRequest){
        viewModelScope.launch {
            _authState.value = AuthState.loading
            try {
                val t = rep.signup(signupRequest)
                _token.value = t
                dataStore.savetoken(t)
                _authState.value = AuthState.authenticated
                _profile.value = rep.getProfile(t)

            }catch (e:Exception){
                _authState.value = AuthState.error(reason = e.toString())
            }
        }
    }

    fun login(loginRequest: loginRequest){
        Log.d("loginerror",loginRequest.password)
        viewModelScope.launch {
            _authState.value = AuthState.loading
            try {
                val t = rep.login(loginRequest)
                _token.value = t
                dataStore.savetoken(t)
                _authState.value = AuthState.authenticated
                _profile.value = rep.getProfile(t)

                Log.d("loginerror",profile.toString())
            }catch (e:Exception){
                Log.d("loginerror",e.toString())
                _authState.value = AuthState.error(reason = e.toString())
            }
        }
    }
     fun logout(){
        viewModelScope.launch{
            try{
                dataStore.cleartoken()
                _profile.value = null
                _authState.value = AuthState.unauthenticated
            }catch (e:Exception){
                _authState.value = AuthState.error(reason = e.toString())
            }


        }
    }
   private fun isnotexpired(token:String):Boolean{
       return try {
           val parts = token.split(".")
           if (parts.size != 3) return false

           val payloadJson = String(Base64.decode(parts[1], Base64.URL_SAFE))
           val payload = JSONObject(payloadJson)

           val exp = payload.getLong("exp") * 1000
           val now = System.currentTimeMillis()

           now < exp
       } catch (e: Exception) {
           false
       }
    }

}