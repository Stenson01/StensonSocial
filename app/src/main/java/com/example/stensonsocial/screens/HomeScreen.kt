package com.example.stensonsocial.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.stensonsocial.R
import com.example.stensonsocial.Routes
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavHostController
) {
    var start by rememberSaveable { mutableStateOf("")}
    var end by rememberSaveable {mutableStateOf("")}
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    var isBottomSheetVisible by remember { mutableStateOf(false) }
    val context = LocalContext.current



    if (isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = {
                scope.launch {
                    sheetState.hide()
                    isBottomSheetVisible = false
                }
            },
            sheetState = sheetState,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text("Message a envoyer :", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Veuillez remplir correctement, afin que le chauffeur puisse te prendre sans probleme ", fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))

                Text("Lieu de depart : $start \nLieu d'arrivee : $end", fontSize = 16.sp)

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                sheetState.hide()
                                isBottomSheetVisible = false
                            }
                        }
                    ) {
                        Text("Fermer")
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                sheetState.hide()
                                isBottomSheetVisible = false
                                navController.navigate(Routes.DriverListScreen.route + "/$start/$end")
                            }
                        }
                    ) {
                        Text("Confirmer")
                    }
                }
            }
        }
    }







    Column (modifier = Modifier.fillMaxSize().statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        //Text("Welcome to TaxiPlus")
        Spacer(modifier = Modifier.height(16.dp))

        Image(
            painter = painterResource(id = R.drawable.taxi_plus2),
            contentDescription = "Logo",
            modifier = Modifier
                .height(140.dp)
                .padding(bottom = 16.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = start,
            onValueChange = { newStart ->
                start = newStart
            },
            label = { Text("Depart") },

        )
        Spacer(modifier = Modifier.height(16.dp))


        OutlinedTextField(
            value = end,
            onValueChange = { newEnd ->
                end = newEnd
            },
            label = { Text("Arrivee") },

        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                scope.launch {
                    if (start.isNotEmpty() && end.isNotEmpty()) {
                    sheetState.show()
                    isBottomSheetVisible = true
                    }else{
                    Toast.makeText(context, "Veuillez renseigner les champs", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        ) { Text("Chercher une course") }

       // Button(onClick = {scope.launch { sheetState.show() }} ) { }


    }

}