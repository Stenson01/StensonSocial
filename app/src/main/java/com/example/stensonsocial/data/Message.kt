package com.example.stensonsocial.data

data class Message(
    val senderId: String = "",
    var content: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val receiverId : String = "",
    val read : Boolean = false,
    var price : Double = 0.0,
    val documentId : String = " ",
    val start : Boolean = false,
    val driverLat: Double? = null,
    val driverLong: Double? = null,
    val status : String = "",
    val driveState : String = " ",
    val endDrive : Boolean = false
)
