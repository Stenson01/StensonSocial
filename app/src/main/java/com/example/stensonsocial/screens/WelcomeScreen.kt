package com.example.stensonsocial.screens

import android.widget.MediaController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.stensonsocial.Routes

@Composable
fun WelcomeScreen(
    naController : NavHostController
){
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text("Bienvenue sur TaxiPlus")
        Text("choisir entre utilisateur et chauffeur")

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = {
                naController.navigate(Routes.HomeScreen.route)
            }
        ) {
            Text("Je suis Utilisateur")
        }
        Spacer(modifier =  Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                naController.navigate(Routes.DriverHomeScreen.route)
            }
        ) {
            Text("Je suis Chauffeur")
        }
    }
}

