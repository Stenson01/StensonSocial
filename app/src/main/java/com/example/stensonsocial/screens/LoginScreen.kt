package com.example.stensonsocial.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.stensonsocial.AuthResultState
import com.example.stensonsocial.AuthViewModel
import com.example.stensonsocial.FirestoreViewModel
import com.example.stensonsocial.Routes
import com.example.stensonsocial.data.User
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.launch
import java.nio.file.WatchEvent

@Composable
fun LoginScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    firestoreViewModel: FirestoreViewModel
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    val authState by authViewModel.authUiState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = currentUser?.uid
    var firestoreUser by remember { mutableStateOf(User()) }
    val fireBaseUserId = firestoreUser.userId

//
    LaunchedEffect(userId) {
        if (userId != null){
            firestoreViewModel.getUser(userId) {
                user ->
                firestoreUser = user !!
            }
        }
    }




    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text("Login", fontSize = 24.sp)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(30.dp))



        Button(
            onClick = {
            if (email.isNotEmpty() && password.isNotEmpty()) {
                scope.launch {
                    authViewModel.signInWithEmail(email, password)
                }
            }
            }, modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("Login")
        }


        Text("ou")

        Button(
            onClick = {
            navController.navigate(Routes.SignUpScreen.route)
            }, modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text(" Pas de compte, Register")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = {
                scope.launch {
                    authViewModel.signOut()
                }
            }
        ) {
            Text("Logout")
        }
    }

    // 🎯 Réagir à l’état de l’authentification
    when (authState) {
        is AuthResultState.Success -> {
            if (fireBaseUserId.isNotEmpty()){
                LaunchedEffect(Unit) {
                    Toast.makeText(
                    context, "Connexion réussie",
                    Toast.LENGTH_SHORT
                ).show()
                     navController.navigate(Routes.HomeScreen.route)
                }
            } else {
                LaunchedEffect(Unit) {
                    Toast.makeText(
                        context, "Connexion réussie",
                        Toast.LENGTH_SHORT
                    ).show()
                    navController.navigate(Routes.MoreInfo.route)
                }
            }
        }
        is AuthResultState.Failure -> {
            val error = (authState as AuthResultState.Failure).error
            LaunchedEffect(error) {
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            }
        }
        AuthResultState.Loading -> {
            // Optional: add loading UI
        }
        AuthResultState.Idle -> Unit
    }
}


//import android.widget.Toast
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.material3.Button
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.navigation.NavHostController
//import com.example.stensonsocial.AuthViewModel
//import com.example.stensonsocial.Routes
//
//@Composable
//fun LoginScreen(
//    navController: NavHostController,
//    authViewModel: AuthViewModel
//) {
//
//    //var name by remember { mutableStateOf("") }
//    var email by remember { mutableStateOf("") }
//    var password by remember { mutableStateOf("") }
//   // var verifyPassword by remember { mutableStateOf("") }
//    val context = LocalContext.current
//
//
//
//    Column (
//        modifier =Modifier.fillMaxSize(),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally
//    ){
//        OutlinedTextField(
//            value = email,
//            onValueChange = {
//                newEmail ->
//                email = newEmail
//            },
//            label = { Text("Email") },
//            modifier = Modifier.fillMaxWidth(0.8f)
//
//        )
//
//        OutlinedTextField(
//            value = password,
//            onValueChange = {
//                newPassword ->
//                password = newPassword
//            },
//            label = { Text("Password") },
//            modifier = Modifier.fillMaxWidth(0.8f)
//        )
//
////        OutlinedTextField(
////            value = password,
////            onValueChange = {
////                newPassword ->
////                password = newPassword
////            },
////            label = { Text("Name") },
////            modifier = Modifier.fillMaxWidth(0.8f)
////        )
//
////        OutlinedTextField(
////            value = verifyPassword,
////            onValueChange = {
////                    newVerifyPassword ->
////                verifyPassword = newVerifyPassword
////            },
////            label = { Text("Name") },
////            modifier = Modifier.fillMaxWidth(0.8f)
////        )
//
//        Button(
//            onClick = {
//                if (email.isNotEmpty() && password.isNotEmpty()){
//
//                    authViewModel.signInWithEmail(
//                    email = email,
//                    password = password
//                )
//                    if () {
//                    navController.navigate(Routes.HomeScreen.route)
//                    Toast.makeText(context, "Connexion réussie", Toast.LENGTH_SHORT).show()}
//                } else {
//                    Toast.makeText(context, "Veuillez renseigner les champs", Toast.LENGTH_SHORT).show()
//                }
//
//            }
//        ){
//            Text("Login")
//        }
//
//        Text("Or")
//
//        Button(
//            onClick = {
//
//                navController.navigate(Routes.SignUpScreen.route)
//            }
//        ) {
//            Text("Register")
//        }
//    }
//}


