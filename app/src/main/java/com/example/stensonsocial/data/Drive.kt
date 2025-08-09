//package com.example.stensonsocial.data
//
//import com.firebase.geofire.GeoLocation
//
//data class Drive (
//    val driverId: String = "",
//    val userId : String = "",
//    val startLocation : GeoLocation = GeoLocation(0.0, 0.0),
//    val endLocation: GeoLocation = GeoLocation(0.0, 0.0),
//    val timestamp: Long = System.currentTimeMillis(),
//    val price : Double = 0.0,
//    val status : String = "",
//    val driveState : String = " ",
//    val driveStart : Boolean = false,
//    val endDrive : Boolean = false
//)
//
//sealed class DriveState(val state : String){
//    object Start : DriveState("le client accepte de commencer")
//    object RideToClient : DriveState(" le se chauffeur deplace")
//    object FindClient : DriveState("le chauffeur vient d'arriver")
//    object StartDrive : DriveState("la course debute")
//    object Driving : DriveState("Course en cours")
//    object EndDrive : DriveState("course terminee")
//    object Idle : DriveState(" ne peut pas determiner l'etat")
//
//
//
//
//}