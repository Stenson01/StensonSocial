package com.example.stensonsocial.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.stensonsocial.AuthViewModel
import com.example.stensonsocial.FirestoreViewModel
import com.example.stensonsocial.LocationViewModel
import com.example.stensonsocial.Routes
import com.example.stensonsocial.data.Message
import com.example.stensonsocial.data.User
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

fun hasLocationPermission(context: Context): Boolean {
    val fine = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    val coarse = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    return fine || coarse
}

@SuppressLint("MissingPermission")
@Composable
fun DriverListScreen(
    navController: NavHostController,
    start: String?,
    end: String?,
    firestoreViewModel: FirestoreViewModel,
    locationViewModel: LocationViewModel,
    authViewModel: AuthViewModel
) {
    val scope = rememberCoroutineScope ()
    val currentUser by authViewModel.currentUser.collectAsState()
    val userId = currentUser?.uid
    val context = LocalContext.current
    val deviceLat by locationViewModel.latitude.collectAsState()
    val deviceLong by locationViewModel.longitude.collectAsState()
    val driverList = remember { mutableStateListOf<User>() }
//    var isLoading by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locationViewModel.startLocationUpdates()
        } else {
            locationViewModel.stopLocationUpdates()
            Toast.makeText(context, "Permissions requises pour la localisation", Toast.LENGTH_LONG).show()
        }
    }

    // Demander la permission une seule fois au début
    LaunchedEffect(Unit) {
        if (!hasLocationPermission(context)) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            locationViewModel.startLocationUpdates()
        }
    }


    LaunchedEffect(Unit) {
        firestoreViewModel.readUser{
            driverList.addAll(it.mapNotNull { document ->
                document.toObject(User::class.java)
            }
            )
        }

    }


    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {

        Row (
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ){

            Text(
                text = "Liste des chauffeurs", fontSize = 16.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ){
                Icon(Icons.Default.AccountCircle, " ",
                    modifier = Modifier.clickable(
                        onClick = {
                            scope.launch {
                                authViewModel.signOut()
                                Toast.makeText(context, "Déconnexion réussie", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ))

            }
        }
        Text(text = "$start et $end", style = MaterialTheme.typography.titleMedium)
        Text("$deviceLat $deviceLong")
        Text("$userId")


//        if (isLoading) {
//            Spacer(modifier = Modifier.height(32.dp))
//            CircularProgressIndicator()
//        } else {
//            if (driverList.isEmpty()) {
//                Spacer(modifier = Modifier.height(24.dp))
//                Text("Aucun chauffeur trouvé à proximité.")
//            } else {
                LazyColumn {
                    items(driverList) { driver ->
                        UserCard(
                            driver, start, end,
                            firestoreviewModel = firestoreViewModel,
                            senderId = userId,
                            navController = navController
                        )
                    }
                }
            }
//        }
//    }
}




@Composable
fun UserCard(
    user: User,
    start: String?,
    end: String?,
    firestoreviewModel : FirestoreViewModel,
    senderId: String ?,
    navController : NavHostController
) {
    val scope = rememberCoroutineScope ()
    val content = "Je pars de: $start \npour aller a : $end \ncombien ca va couter ? "
    val driverId = user.userId

    val message  = Message(
        senderId = senderId !!,
        content = content,
        timestamp = System.currentTimeMillis(),
        receiverId = driverId,
        status = ""
    )

    Card(
        onClick = {
            scope.launch{
                firestoreviewModel.setMessage(message)
                navController.navigate(Routes.StatusScreen.route + "/${driverId}")
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photo profil
            val painter = if (user.photoProfile.isNotBlank()) {
                rememberAsyncImagePainter(user.photoProfile)
            } else {
                rememberAsyncImagePainter("https://via.placeholder.com/150") // image placeholder
            }

            Image(
                painter = painter,
                contentDescription = "Photo de ${user.name}",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Gray),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.name.trim().ifEmpty { "Nom inconnu" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Text(
                    text = "Téléphone : ${user.phoneNumber}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "Véhicule : ${user.vehicleColor} ${user.vehicleType} (${user.vehicleNumber})",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = if (user.isAvailable) "Disponible" else "Indisponible",
                    color = if (user.isAvailable) Color(0xFF4CAF50) else Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = "Note : ${"%.1f".format(user.rate)} / 5.0",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
