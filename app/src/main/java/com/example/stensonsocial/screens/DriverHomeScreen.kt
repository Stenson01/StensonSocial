package com.example.stensonsocial.screens//package com.example.stensonsocial.screens
//

//package com.example.stensonsocial.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.stensonsocial.AuthViewModel
import com.example.stensonsocial.FirestoreViewModel
import com.example.stensonsocial.data.Message
import com.example.stensonsocial.data.User
import kotlinx.coroutines.launch

@Composable
fun DriverHomeScreen(
    authViewModel: AuthViewModel,
    firestoreViewModel: FirestoreViewModel,
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val driverId = currentUser?.uid
    val scope = rememberCoroutineScope()

    var firebaseDriver by remember { mutableStateOf(User()) }
    var firestoreUser by remember { mutableStateOf(User()) }
    var firestoreMessage by remember { mutableStateOf(Message()) }
    var addPrice by remember { mutableDoubleStateOf(0.0) }
    var priceInput by remember { mutableStateOf("") }
    val messageId = "${firestoreUser.userId}_${firebaseDriver.userId}"

    val context = LocalContext.current
    var availability by remember { mutableStateOf(false) }
    availability = firebaseDriver.isAvailable



    LaunchedEffect(driverId) {
        scope.launch { firestoreViewModel.updateIsDriver(driverId !!, true) }
    }


    // Regroupé dans un seul LaunchedEffect
    LaunchedEffect(driverId) {
        if (driverId != null) {
            firestoreViewModel.getUser(driverId) { driver ->
                driver?.let {
                    firebaseDriver = it

                    firestoreViewModel.getUser(it.messageSenderId) { user ->
                        user?.let { firestoreUser = it }
                    }

                    val conversationId = "${it.messageSenderId}_$driverId"

                    firestoreViewModel.listenToMessage(conversationId) { message ->
                        firestoreMessage = message
                    }
                }
            }
        }
    }

    if(availability){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = firestoreUser.photoProfile ?: "https://example.com/default.png",
            contentDescription = "Photo de profil",
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(firestoreUser.name)
        Text(firebaseDriver.isAvailable.toString())
        Text("Distance : ...")
        Text("Statut du Chauffeur : ${firestoreMessage.status}")
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(0.8f),
        ) {
            Text("Message du client : ", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(firestoreMessage.content)
            Spacer(modifier = Modifier.width(8.dp))
            Text("${firestoreMessage.price} $")

        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = priceInput,
            onValueChange = { input ->
                priceInput = input
                addPrice = input.toDoubleOrNull() ?: 0.0
            },
            label = { Text("Ajouter le prix !") },
            enabled = firestoreMessage.price < 10,
            modifier = Modifier.fillMaxWidth(0.8f),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Envoyer",
                    modifier = Modifier.clickable {
                        if (addPrice > 10) {
                            scope.launch {
                                firestoreViewModel.addPriceToMessage(
                                    messageId , addPrice

                                )
                                Toast.makeText(context, "Prix envoyé", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "Le prix est trop bas", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        driverId?.let {
            Button(
                onClick = {
                    scope.launch {
                        //!availability = !availability
                        firestoreViewModel.updateIsAvailable(driverId, availability)
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                    Text("En Ligne ...")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (firestoreMessage.start) {
                        scope.launch {
                            val conversationId = "${firebaseDriver.messageSenderId}_$driverId"
                            firestoreViewModel.updateStatus(conversationId, "en cours")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Text("Accepter la course")
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    firestoreMessage = Message()
                    firestoreUser = User()
                    addPrice = 0.0
                    priceInput = ""
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Text("Terminer la course")
            }
        }
    }
    }else{
        Column(
            modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally

        ){
            Image(
                painter = painterResource(id = com.example.stensonsocial.R.drawable.taxi_plus2),
                contentDescription = "Logo",
                modifier = Modifier
                    .height(140.dp)
                    .padding(bottom = 16.dp)
            )
            Spacer(modifier =Modifier.height(20.dp))
            Button(
                onClick = {
                    scope.launch {
                        firestoreViewModel.updateIsAvailable(driverId !!, availability)
                    }
                },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {

                    Text("Passer en Ligne ...")


            }
        }

    }
}

//import android.widget.Toast
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.statusBarsPadding
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Send
//import androidx.compose.material3.Button
//import androidx.compose.material3.ButtonColors
//import androidx.compose.material3.Icon
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableDoubleStateOf
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.remember
//import androidx.compose.runtime.rememberCoroutineScope
//import androidx.compose.runtime.setValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import coil.compose.AsyncImage
//import com.example.stensonsocial.AuthViewModel
//import com.example.stensonsocial.FirestoreViewModel
//import com.example.stensonsocial.data.Message
//import com.example.stensonsocial.data.User
//import kotlinx.coroutines.launch
//
//@Composable
//fun DriverHomeScreen(
//    authViewModel: AuthViewModel,
//    firestoreViewModel: FirestoreViewModel,
//
//){
//    val currentUser by authViewModel.currentUser.collectAsState()
//    val driverId = currentUser?.uid
//    val scope = rememberCoroutineScope ()
//    var firebaseDriver by remember { mutableStateOf(User()) }
//    var firestoreUser by remember { mutableStateOf(User()) }
//    var firestoreMessage by remember { mutableStateOf(Message()) }
//    var addPrice by remember { mutableDoubleStateOf(0.0) }
//    val context = LocalContext.current
//    val message = Message(price = addPrice)
//    val availability = !firebaseDriver.isAvailable
//
//
//    LaunchedEffect(driverId, ) {
//        scope.launch {
//            firestoreViewModel.getUser(
//                driverId ,
//                onResult = {
//                    driver ->
//                    firebaseDriver = driver !!
//                }
//            )
//        }
//
//    }
//
//
//
//    LaunchedEffect(driverId, ) {
//        scope.launch {
//            firestoreViewModel.getUser(
//                firebaseDriver.messageSenderId,
//                onResult = {
//                        user ->
//                    firestoreUser = user !!
//
//                }
//            )
//
//        }
//
//    }
//
//    LaunchedEffect(driverId, ) {
//        scope.launch {
//            firestoreViewModel.listenToMessage(
//                "${firebaseDriver.messageSenderId}_$driverId",
//                onMessageReceived = {
//                        message ->
//                    firestoreMessage = message
//                }
//
//            )
//
//        }
//
//    }
//
//
//
//
//
//
//
//    Column(
//        modifier = Modifier.fillMaxSize().statusBarsPadding(),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally
//    ){
//        AsyncImage(
//            model = firestoreUser.photoProfile ?: "https://example.com/default.png",
//            contentDescription = "Photo de profil",
//            modifier = Modifier
//                .size(30.dp)
//                .clip(CircleShape)
//        )
//
//        Spacer(modifier = Modifier.height(24.dp))
//        Text(firestoreUser.name)
//        Text("distance : ")
//        Text("Statut du client : ...")
//        Spacer(modifier = Modifier.height(24.dp))
//
//
//        Row(
//            modifier = Modifier.fillMaxWidth(0.8f),
//            horizontalArrangement = Arrangement.Center
//        ){
//            Text("Message du client", fontSize = 20.sp)
//            Text(firestoreMessage.content)
//            Text(firestoreMessage.price.toString())
//        }
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//        OutlinedTextField(
//            value = addPrice.toString(),
//            onValueChange = {
//                newPrice ->
//                addPrice = newPrice.toDoubleOrNull() ?: 0.0
//
//            },
//            label={Text("ajouter le prix !")},
//            enabled = firestoreMessage.price < 10,
//            modifier = Modifier.fillMaxWidth(0.8f),
//            trailingIcon = {
//                Icon(Icons.Default.Send, " ",
//                    modifier = Modifier.clickable(
//                        onClick = {
//                            if (addPrice > 10){
//                                scope.launch {
//                                    firestoreViewModel.setMessage(message)
//                                }
//                            }else{
//                                Toast.makeText(context, "price is too low", Toast.LENGTH_SHORT).show()
//
//                            }
//                        }
//                    )
//
//                )
//            }
//        )
//
//        Spacer(modifier = Modifier.height(24.dp))
//
//
//
//
//        Button(
//            onClick = {
//                scope.launch {
//                    firestoreViewModel.updateIsAvailable(
//                        driverId !!,
//                        availability
//                    )
//                }
//            },
//            modifier = Modifier.fillMaxWidth(0.8f),
//
//        ) {
//            if (availability){
//            Text(" En Ligne ...", fontSize = 18.sp)
//            } else{
//                Text(" Passer en Ligne ...", fontSize = 18.sp)
//            }
//        }
//        Spacer(modifier = Modifier.height(10.dp))
//
//        Button(
//            onClick = {
//                if (firestoreMessage.start){
//                    scope.launch {
//                        firestoreViewModel.updateStatus(
//                            "${firebaseDriver.messageSenderId}_$driverId",
//                            "en cours"
//                        )
//                    }
//
//                }
//            },
//            modifier = Modifier.fillMaxWidth(0.8f)
//        ) {
//            Text("Accepter la course")
//        }
//
//        Spacer(modifier = Modifier.height(10.dp))
//
//        Button(
//            onClick = {},
//            modifier = Modifier.fillMaxWidth(0.8f)
//        ) {
//            Text("Terminer la course")// reset everything
//        }
//
//
//
//
//
//
//
//    }
//}
//
