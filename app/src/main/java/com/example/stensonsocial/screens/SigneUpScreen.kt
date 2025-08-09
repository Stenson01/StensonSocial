
package com.example.stensonsocial.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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

@Composable
fun SignUpScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    firestoreViewModel: FirestoreViewModel
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val context = LocalContext.current
    val authState by authViewModel.authUiState.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    val userId = currentUser?.uid
    var firestoreUser by remember { mutableStateOf(User()) }





    LaunchedEffect(authState, userId) {
        if (userId != null) {
            firestoreViewModel.getUser(userId) { user ->
                if (user != null) {
                    firestoreUser = user
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text ("Sign Up Screen", fontSize =  24.sp)
        Spacer(modifier = Modifier.height(20.dp))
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
            label = { Text("Mot de passe") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirmer le mot de passe") },
            modifier = Modifier.fillMaxWidth(0.8f)
        )

        Spacer(modifier =Modifier.height(30.dp))

        Button(
            onClick = {
            if (email.isNotEmpty() && password.isNotEmpty() && confirmPassword == password) {
                authViewModel.signUpWithEmail(email, password)

            } else {
                Toast.makeText(context, "Champs vides ou mot de passe non confirmé", Toast.LENGTH_SHORT).show()
            }
        }, modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("Créer un compte")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("ou")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
            navController.popBackStack()
        }, modifier = Modifier.fillMaxWidth(0.8f)
        ) {
            Text("Déjà inscrit ? Se connecter")
        }
    }

    // Gestion des états (comme LoginScreen)
    when (authState) {
        is AuthResultState.Success -> {
            LaunchedEffect(Unit) {
                Toast.makeText(context, "Inscription réussie", Toast.LENGTH_SHORT).show()
                if(!firestoreUser.userId.isEmpty()){
                navController.navigate(Routes.HomeScreen.route)
                } else {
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
            // Optional: loading spinner
        }
        AuthResultState.Idle -> Unit
    }
}


