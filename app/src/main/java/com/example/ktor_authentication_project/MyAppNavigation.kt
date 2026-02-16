package com.example.ktor_authentication_project

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import androidx.navigation.compose.rememberNavController

@Composable
fun MyAppNavigation(modifier:Modifier, viewModel: authViewModel) {
val navcontroller = rememberNavController()
    NavHost(navController = navcontroller , startDestination = "login" , builder = {
        composable("login") {
            LoginPage(modifier,navcontroller,viewModel)
        }
        composable("signup") {
            SignUpPage(modifier,navcontroller, viewModel)
        }
        composable("home") {
            profilePage(modifier,navcontroller, viewModel)
        }
    })
}