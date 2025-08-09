package com.example.stensonsocial.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.navigation.NavHostController
import com.example.stensonsocial.AuthViewModel
import com.example.stensonsocial.FirestoreViewModel
import com.example.stensonsocial.Routes
import com.example.stensonsocial.data.User
import kotlinx.coroutines.launch
//
//@Composable
//fun MoreInfo(
//    navController: NavHostController,
//    authViewModel : AuthViewModel,
//    firestoreViewModel: FirestoreViewModel
//) {
//    val currentUser by authViewModel.currentUser.collectAsState()
//    val userId = currentUser?.uid
//    var name by remember { mutableStateOf("") }
//    var phoneNumber by remember { mutableStateOf("") }
//    val scope = rememberCoroutineScope ()
//    val context = LocalContext.current
//
//    var vehicleColor by remember { mutableStateOf("")}
//    var vehicleType by remember { mutableStateOf("")}
//
//
//
//    Column(
//        modifier = Modifier.fillMaxSize(),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally
//
//    ) {
//        OutlinedTextField(
//            value = name,
//            onValueChange = {
//                newName ->
//                name = newName
//            }, label = { Text("enter your name") }
//        )
//        Spacer(modifier = Modifier.height(10.dp))
//
//        OutlinedTextField(
//            value = phoneNumber,
//            onValueChange = {
//                    newPhoneNumber ->
//                phoneNumber  = newPhoneNumber
//            }, label = { Text("enter your name") }
//        )
//        Spacer(modifier = Modifier.height(10.dp))
//
//
//
//
//
//        OutlinedTextField(
//            value = vehicleColor,
//            onValueChange = {
//                newVehicleColor ->
//                vehicleColor = newVehicleColor
//            }
//        )
//
//        OutlinedTextField(
//            value = vehicleType,
//            onValueChange = {
//                    newVehicleType ->
//                vehicleType = newVehicleType
//            }
//        )
//
//        OutlinedButton(
//            onClick = {
//                if (
//                    userId != null
//                    && !name.isEmpty()
//                    && !phoneNumber.isEmpty()
//                ){
//                    scope.launch {
//                        firestoreViewModel.addUser(
//                            User(
//                                userId = userId,
//                                name = name,
//                                phoneNumber = phoneNumber
//                            )
//                        )
//                    }
//
//                    Toast.makeText(context, "User Added", Toast.LENGTH_SHORT).show()
//
//                } else {
//
//                    Toast.makeText(context, "input are Empty", Toast.LENGTH_SHORT).show()
//                }
//
//            }
//        ) {
//            Text("Add more Info")
//
//        }
//
//        OutlinedButton(
//            onClick = {
//                if (
//                    userId != null
//                    && !vehicleColor.isEmpty()
//                    && !vehicleType.isEmpty()
//                ){
//                    scope.launch {
//                        firestoreViewModel.addUser(
//                            User(
//                                vehicleColor = vehicleColor,
//                                vehicleType = vehicleType
//                            )
//                        )
//                    }
//                } else {
//                    Toast.makeText(context, "input are Empty", Toast.LENGTH_SHORT).show()
//                }
//
//            }
//        ) {
//            Text("Add more Info")
//
//        }
//
//
//
//
//    }
//
//}


@Composable
fun MoreInfo(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    firestoreViewModel: FirestoreViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = currentUser?.uid
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var vehicleColor by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Complete Your Profile", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )  
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            label = { Text("Phone Number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = vehicleColor,
            onValueChange = { vehicleColor = it },
            label = { Text("Vehicle Color") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = vehicleType,
            onValueChange = { vehicleType = it },
            label = { Text("Vehicle Type") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                if (
                    userId != null &&
                    name.isNotBlank() &&
                    phoneNumber.isNotBlank() &&
                    vehicleColor.isNotBlank() &&
                    vehicleType.isNotBlank() && currentUser!!.email?.isNotBlank() == true
                ) {
                    scope.launch {
                        firestoreViewModel.addUser(
                            User(
                                userId = userId,
                                name = name,
                                phoneNumber = phoneNumber,
                                vehicleColor = vehicleColor,
                                vehicleType = vehicleType,
                                email = currentUser?.email ?: "",
                               // photoProfile = currentUser?.photoUrl.toString(),
                                isAvailable = false,
                                messageSenderId = "",
                                isDriver = false,
                            )
                        )
                    }
                    Toast.makeText(context, "Your info has been saved!", Toast.LENGTH_SHORT).show()
                    navController.navigate(Routes.HomeScreen.route)
                } else {
                    Toast.makeText(context, "Please fill all fields.", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Information")
        }
    }
}
