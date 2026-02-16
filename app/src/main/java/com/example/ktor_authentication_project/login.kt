package com.example.ktor_authentication_project

import android.widget.Toast
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@Composable
fun LoginPage( modifier: Modifier = Modifier , navController: NavController , authViewModel: authViewModel ){
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val authstate = authViewModel.authState.observeAsState()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    LaunchedEffect(authstate.value) {
        when (val state = authstate.value) {
            is AuthState.authenticated -> {
                Toast.makeText(context,authViewModel.token.toString(), Toast.LENGTH_SHORT).show()
                navController.navigate("home"){
                    popUpTo("login"){inclusive = true}
                    launchSingleTop = true
                }

            }
            is AuthState.error -> Toast.makeText(context, state.reason, Toast.LENGTH_SHORT).show()
            else -> Unit
        }
    }
    LazyColumn (
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){

        item{
            Text(text="Login",
            textAlign = TextAlign.Center,
            textDecoration = TextDecoration.None,
            fontSize = 20.sp
        )
            Spacer(modifier = Modifier.height(20.dp))
        }

        item{
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },
                label = {
                    Text("Email")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
        item{
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                },
                label = {
                    Text("password")
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
        item {
            Box {
                when (authstate.value) {
                    is AuthState.loading -> {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    else -> {
                        Button(
                            onClick = {
                                authViewModel.login(loginRequest(email, password))
                                focusManager.clearFocus()
                            },
                            enabled = email.isNotBlank() && password.isNotBlank()
                        ) {
                            Text(text = "Login")
                        }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(20.dp))
            TextButton(onClick = {
                navController.navigate("signup")
            }) {
                Text(text = "Don't have an account ?,SignUp ")
            }
        }

    }
}
