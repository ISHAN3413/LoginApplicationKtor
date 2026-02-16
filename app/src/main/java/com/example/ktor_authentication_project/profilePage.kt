package com.example.ktor_authentication_project
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp


@Composable
fun profilePage(modifier: Modifier = Modifier, navController: NavController, authViewModel: authViewModel) {
    val authstate = authViewModel.authState.observeAsState()
    val context = LocalContext.current
    LaunchedEffect(authstate.value) {
        when (val state = authstate.value) {
            is AuthState.unauthenticated -> {
                Toast.makeText(context,"Log out successful", Toast.LENGTH_SHORT).show()
                navController.navigate("login"){
                    popUpTo("home"){inclusive = true}
                    launchSingleTop = true
                }

            }
            is AuthState.error -> Toast.makeText(context, state.reason, Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }
    val profile = authViewModel.profile.collectAsState().value
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp) ,
        verticalArrangement = Arrangement.Center ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        profile?.let { Text(it.name) }
        profile?.let { Text(it.about) }
        profile?.let { Text(it.email) }
        profile?.let { Text(it.id.toString()) }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            onClick = {
                authViewModel.logout()
            }
        ) {
            Text(text = "Log out")
        }
    }


}