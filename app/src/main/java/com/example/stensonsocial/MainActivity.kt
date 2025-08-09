package com.example.stensonsocial

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.stensonsocial.screens.DriverHomeScreen
import com.example.stensonsocial.screens.DriverListScreen
import com.example.stensonsocial.screens.HomeScreen
import com.example.stensonsocial.screens.LoginScreen
import com.example.stensonsocial.screens.MoreInfo
import com.example.stensonsocial.screens.SignUpScreen
import com.example.stensonsocial.screens.StatusScreen
import com.example.stensonsocial.screens.WelcomeScreen
import com.example.stensonsocial.ui.theme.StensonSocialTheme


class MainActivity : ComponentActivity() {



    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {



            StensonSocialTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel()
                val firestoreViewModel : FirestoreViewModel = viewModel()
                val locationViewModel: LocationViewModel = viewModel(
                    factory = ViewModelProvider.AndroidViewModelFactory(LocalContext.current.applicationContext as Application)
                )
                MyApp(navController, firestoreViewModel, locationViewModel, authViewModel)

            }
        }
    }
}

@Composable
fun MyApp(
    navController: NavHostController,
    firestoreViewModel: FirestoreViewModel,
    locationViewModel: LocationViewModel,
    authViewModel: AuthViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val startDestination = if (currentUser == null){
        Routes.LoginScreen.route
    } else {
        Routes.WelcomeScreen.route
    }

    NavHost(navController, startDestination = startDestination){

        composable(Routes.HomeScreen.route){
            HomeScreen(navController)
        }

        composable(Routes.DriverListScreen.route + "/{start}/{end}"){
            val start = it.arguments?.getString("start")
            val end = it.arguments?.getString("end")


            DriverListScreen(
                navController,
                start,
                end,
                firestoreViewModel,
                locationViewModel,
                authViewModel = authViewModel
            )
        }

        composable(Routes.StatusScreen.route + "/{driverId}"){
            val driverId = it.arguments?.getString("driverId")
            StatusScreen(
                navController,
                driverId = driverId,
                authViewModel = authViewModel,
                firestoreViewModel = firestoreViewModel,
                locationViewModel = locationViewModel,
                //checkDriverStatus = checkDriverStatus,
            )
        }
        composable(Routes.LoginScreen.route){
            LoginScreen(
                navController, authViewModel,
                firestoreViewModel = firestoreViewModel
            )
        }

        composable(Routes.SignUpScreen.route){
            SignUpScreen(
                navController, authViewModel,
                firestoreViewModel = firestoreViewModel
            )
        }

        composable(Routes.MoreInfo.route ){

            MoreInfo(navController, authViewModel, firestoreViewModel)
        }

        composable(Routes.DriverHomeScreen.route){
            DriverHomeScreen(
                authViewModel = authViewModel,
                firestoreViewModel = firestoreViewModel
            )
        }

        composable (Routes.WelcomeScreen.route){
            WelcomeScreen(
                naController = navController
            )
        }


    }

}

sealed class Routes(val route : String){
    object HomeScreen : Routes("home")
    object DriverListScreen : Routes("driverList")
    object StatusScreen : Routes("status")
    object LoginScreen : Routes("login")
    object SignUpScreen : Routes("register")
    object MoreInfo : Routes("moreInfo")
    object DriverHomeScreen : Routes("DriverHomeScreen")
    object WelcomeScreen : Routes("Welcome")
}

