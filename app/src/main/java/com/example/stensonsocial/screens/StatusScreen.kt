package com.example.stensonsocial.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.example.stensonsocial.AuthViewModel
import com.example.stensonsocial.FirestoreViewModel
import com.example.stensonsocial.LocationViewModel
import com.example.stensonsocial.data.Message
import com.example.stensonsocial.haversineDistance
import kotlinx.coroutines.launch

@Composable
fun StatusScreen(
    navController: NavHostController,
    driverId: String?,
    authViewModel: AuthViewModel,
    firestoreViewModel: FirestoreViewModel,
    locationViewModel: LocationViewModel,
    //checkDriverStatus : (String) -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = currentUser?.uid

    val userLat by locationViewModel.latitude.collectAsState()
    val userLng by locationViewModel.longitude.collectAsState()
    val scope = rememberCoroutineScope ()
    var enableButton by remember { mutableStateOf(false) }
    val context = LocalContext.current

    var driverLat by remember { mutableDoubleStateOf(0.0) }
    var driverLng by remember { mutableDoubleStateOf(0.0) }
    var driverImage by remember { mutableStateOf("") }
    var driverName by remember { mutableStateOf("") }
    var vehicleColor by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("") }

    val message by remember { mutableStateOf(Message()) }
    val messageId = "${userId}_${driverId}"
    var driverStatus by remember { mutableStateOf("") }



    val distance = haversineDistance(
        lat1 = driverLat,
        lon1 = driverLng,
        lat2 = userLat !!,
        lon2 = userLng !!
    )

    val status = when {
        distance >= 100  -> Status.Start.value//fetchDistance
        distance >= 50 -> Status.DriverMoving.value
        distance >= 10 -> Status.DriverIsNext.value
        distance < 10 -> Status.DriverIsArriving.value
        else -> "Attendez ..."
    }

    LaunchedEffect(userId, driverId) {
        if (driverId != null) {
            firestoreViewModel.getUser(driverId ) { driver ->
                driverLat = driver?.userLatitude ?: 0.0
                driverLng = driver?.userLongitude ?: 0.0
                driverImage = driver?.photoProfile ?: ""
                driverName = driver?.name ?: ""
                vehicleColor = driver?.vehicleColor ?: ""
                vehicleType = driver?.vehicleType ?: ""
            }
        }
    }

    LaunchedEffect(messageId) {
        firestoreViewModel.listenToMessage(
            messageId,
            onMessageReceived = {
                    receivedMessage ->

                message.content = receivedMessage.content
                message.price = receivedMessage.price
                enableButton = !receivedMessage.start
                driverStatus = receivedMessage.status
            }
        )

    }

  //  checkDriverStatus(driverStatus)



//        DisposableEffect(Unit) {
//            onDispose {
//                locationViewModel.stopLocationUpdates()
//            }
//        }

    LaunchedEffect(status) {
        if (status in listOf(
                Status.Start.value,
                Status.DriverMoving.value,
                Status.DriverIsNext.value,
                Status.DriverIsArriving.value
            ) && enableButton
        ) {
            scope.launch {
                firestoreViewModel.updateStatus(messageId, status)
            }
        }
    }




    Column (
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment =  Alignment.CenterHorizontally
    ){
        Text("Status Screen", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))

        AsyncImage(
            model = driverImage ,
            contentDescription = "Photo de profil",
            modifier = Modifier.size(200.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Nom du chauffeur : $driverName")
        Text("Couleur du vehicule : $vehicleColor")
        Text("Type de vehicule : $vehicleType")

        Text("Statut :  $status")
        Text("Driver Status : $driverStatus")
        //Text(distance.toString())
        Text("Distance : " + "%.2f".format(distance) + " metres")

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp)
        ) {
            Column (
                modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end=10.dp, top = 5.dp, bottom = 5.dp),
            ) {
                message.let {
                Text(it.content)
                    if (it.price < 10){
                        Text("Attends le prix du chauffeur .... ")
                    } else {
                        Text(" Prix de la course : $" + it.price.toString())
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row (
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Button(
                onClick = {
                    scope.launch {
                        if (message.price > 10){
                        firestoreViewModel.updateStartToMessage(
                            start = true,
                            userId = userId !!,
                            driverId = driverId !!,
                        )
                        } else {
                            Toast.makeText(context, "Attendez le prix", Toast.LENGTH_LONG).show()
                        }
                    }

                },
                enabled = enableButton
            ) {
                Text("Commencer")
            }

            Button(
                onClick = {

                }
            ) {
                Text("Terminer")
            }
        }
    }
}

sealed class Status (val value : String){
    data object Start : Status ("course demarree")
    data object DriverMoving : Status("Chauffeur deplase")
    data object DriverIsNext : Status ("Chauffeur proche")
    data object DriverIsArriving : Status ("Chauffeur arrive")
}