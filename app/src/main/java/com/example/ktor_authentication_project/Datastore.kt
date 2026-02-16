package com.example.ktor_authentication_project

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.datastore by preferencesDataStore("auth_prefs")
class DatastoreManager(private val context:Context){
    companion object{
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
    }
    suspend fun savetoken(token:String){
        context.datastore.edit { prefs->
            prefs[TOKEN_KEY] = token
        }
    }

    val getToken:Flow<String?> = context.datastore.data.map{
        prefs->
        prefs[TOKEN_KEY]
    }

    suspend fun cleartoken(){
        context.datastore.edit {
            prefs->
            prefs.remove(TOKEN_KEY)
        }
    }
}