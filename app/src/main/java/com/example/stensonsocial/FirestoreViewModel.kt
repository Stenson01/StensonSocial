package com.example.stensonsocial

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.stensonsocial.data.Message
import com.example.stensonsocial.data.User
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class FirestoreViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val usersCollection = db.collection("users")
    private val messageCollection = db.collection("messages")


    //fun searchNearbyDriver()

    fun addUser(user: User){
        db.collection("users")
            .document(user.userId)
            .set(user)
            .addOnCompleteListener {
                Log.d("FirestoreViewModel", "User added successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error adding user", e)
            }

    }


    fun getUser(
        userId: String?,
        onResult: (User?) -> Unit
    ) {
        db.collection("users")
            .whereEqualTo("userId", userId)
            .limit(1)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && !snapshot.isEmpty) {
                    val user = snapshot.documents.first().toObject(User::class.java)
                    onResult(user)
                } else {
                    onResult(null) // user not found
                }
            }
//            .addOnCompleteListener { task ->
//                if (task.isSuccessful) {
//                    val users = task.result.toObjects(User::class.java)
//                    onResult(users.firstOrNull()) // returns the first user or null
//                } else {
//                    onResult(null) // failed to get user
//                }
//            }
    }



    fun readUser(
        onResult: (List<DocumentSnapshot>) -> Unit
    ){
        db.collection("users")
            .get()
            .addOnCompleteListener {
                if (it.isSuccessful){
                    for (document in it.result){
                        Log.d("FirestoreViewModel", "${document.id} => ${document.data}")
                    }
                }
                onResult(it.result.documents)
            }
    }



//
//    fun listenToNearbyDrivers(
//        latitude: Double,
//        longitude: Double,
//        radiusInMeters: Double,
//        onDriversFound: (List<User>) -> Unit
//    ): ListenerRegistration {
//        val center = GeoLocation(latitude, longitude)
//        val bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInMeters)
//        val matchingDrivers = mutableListOf<Pair<User, Double>>()
//        val listeners = mutableListOf<ListenerRegistration>()
//
//        bounds.forEach { bound ->
//            val listener = db.collection("users")
//                .orderBy("geoHash")
//                .startAt(bound.startHash)
//                .endAt(bound.endHash)
//                .addSnapshotListener { snapshot, _ ->
//                    if (snapshot != null) {
//                        matchingDrivers.clear()
//                        for (doc in snapshot.documents) {
//                            val driver = doc.toObject(User::class.java) ?: continue
//                            if (driver.isAvailable && driver.isDriver) {
//                                val distance = haversineDistance(
//                                    latitude, longitude,
//                                    driver.userLatitude, driver.userLongitude
//                                )
//                                if (distance <= radiusInMeters) {
//                                    matchingDrivers.add(driver to distance)
//                                }
//                            }
//                        }
//                        val topDrivers = matchingDrivers
//                            .sortedBy { it.second }
//                            .take(5)
//                            .map { it.first }
//                        onDriversFound(topDrivers)
//                    }
//                }
//
//            listeners.add(listener)
//        }
//
//        // Optional: return a dummy listener if multiple are used
//        return ListenerRegistration { listeners.forEach { it.remove() } }
//    }

//    fun listenToNearbyUsers(
//        latitude: Double,
//        longitude: Double,
//        radiusInMeters: Double,
//        onUsersFound: (List<DocumentSnapshot>) -> Unit
//    ): ListenerRegistration {
//        val center = GeoLocation(latitude, longitude)
//        val bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInMeters)
//
//        val firestore = FirebaseFirestore.getInstance()
//        val listeners = mutableListOf<ListenerRegistration>()
//        val allMatchingDocs = mutableSetOf<DocumentSnapshot>()
//
//        for (bound in bounds) {
//            val query = firestore.collection("users")
//                .orderBy("geohash")
//                .startAt(bound.startHash)
//                .endAt(bound.endHash)
//                .limit(5) // limit per bound
//
//            val listener = query.addSnapshotListener { snapshots, _ ->
//                if (snapshots != null) {
//                    for (doc in snapshots.documents) {
//                        val lat = doc.getDouble("lat") ?: continue
//                        val lng = doc.getDouble("lng") ?: continue
//                        val docLocation = GeoLocation(lat, lng)
//                        val distance = GeoFireUtils.getDistanceBetween(docLocation, center)
//                        if (distance <= radiusInMeters) {
//                            allMatchingDocs.add(doc)
//                        }
//                    }
//                    // Return only up to 5 closest
//                    val sorted = allMatchingDocs.take(5)
//                    onUsersFound(sorted)
//                }
//            }
//
//            listeners.add(listener)
//        }
//
//        // Return a single ListenerRegistration that can remove all
//        return ListenerRegistration {
//            listeners.forEach { it.remove() }
//        }
//    }



    fun listenToNearbyDrivers(
        latitude: Double,
        longitude: Double,
        radiusInMeters: Double,
        onDriversFound: (List<User>) -> Unit
    ) {
        val center = GeoLocation(latitude, longitude)
        val bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInMeters)
        val tasks = bounds.map { bound ->
            db.collection("users")
                .orderBy("geoHash")
                .startAt(bound.startHash)
                .endAt(bound.endHash)
                .get()
        }

        Tasks.whenAllComplete(tasks)
            .addOnSuccessListener { completedTasks ->
                val matchingDrivers = mutableListOf<Pair<User, Double>>()

                completedTasks.forEach { completedTask ->
                    @Suppress("UNCHECKED_CAST")
                    val snapshot = (completedTask.result as? QuerySnapshot) ?: return@forEach

                    for (doc in snapshot.documents) {
                        val driver = doc.toObject(User::class.java) ?: continue
                        if (driver.isAvailable && driver.isDriver) {
                            val distance = haversineDistance(
                                latitude, longitude,
                                driver.userLatitude, driver.userLongitude
                            )
                            if (distance <= radiusInMeters) {
                                matchingDrivers.add(driver to distance)
                            }
                        }
                    }
                }

                // Sort by distance and limit to 5
                val topDrivers = matchingDrivers
                    .sortedBy { it.second }
                    .take(5)
                    .map { it.first }

                onDriversFound(topDrivers)
            }
    }


    fun updateLocation(
        userId: String,
        latitude: Double,
        longitude: Double
    ) {
        val userRef = db.collection("users").document(userId)
        val geoLocation = GeoLocation(latitude, longitude)
        val geoHash = GeoFireUtils.getGeoHashForLocation(geoLocation)

        val updates = mapOf(
            "userLatitude" to latitude,
            "userLongitude" to longitude,
            "geoHash" to geoHash
        )

        userRef.update(updates)
            .addOnSuccessListener {
                Log.d("addLocation", "Location updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("addLocation", "Failed to update location", e)
            }
    }

    fun updateMessageSenderId(
        userId: String,
        messageSenderId: String
    ){
        db.collection("users")
            .document(userId)
            .update("messageSenderId", messageSenderId)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "Message sender ID updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating message sender ID", e)
            }
    }

    fun updateIsAvailable(
        userId: String,
        isAvailable: Boolean
    ){
        db.collection("users")
            .document(userId)
            .update("isAvailable", isAvailable)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "isAvailable updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating isAvailable", e)
            }
    }

    fun updateIsDriver(
        userId: String,
        isDriver: Boolean
    ){
        db.collection("users")
            .document(userId)
            .update("isDriver", isDriver)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "isAvailable updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating isAvailable", e)
            }
    }

    fun updateRate(
        userId: String,
        rate: Double) {
        db.collection("users")
            .document(userId)
            .update("rate", rate)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "rate updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating rate", e)
            }
    }

    fun setMessage(
        message: Message
    ){
        db.collection("messages")
            .document("${message.senderId}_${message.receiverId}")
            .set(message)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "Message added successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error adding message", e)
            }
    }

    fun updateStartToMessage(
        start : Boolean,
        userId: String,
        driverId : String
    ){
        db.collection("messages")
            .document(
                "${userId}_$driverId"
            )
            .update("start", start)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "Start updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating start", e)
            }

    }


    fun listenToMessage(
        messageId : String,
        onMessageReceived: (Message) -> Unit
    ){
        db.collection("messages")
            .document(messageId)
            .addSnapshotListener { snapshot, error ->
              if (error == null){
                  val message = snapshot?.toObject(Message::class.java)
                  if (message != null) {
                      onMessageReceived(message)
                  }
              } else {
                  Log.w("FirestoreViewModel", "Error listening to message", error)
              }
            }

    }




//    fun listenToSingleMessage(
//        senderId: String,
//        receiverId: String,
//        onMessageReceived: (Message?) -> Unit
//    ) {
//        val messageId = "${senderId}_$receiverId"
//
//        db.collection("messages")
//            .document(messageId)
//            .addSnapshotListener { snapshot, error ->
//                if (error != null) {
//                    Log.w("FirestoreViewModel", "Error listening to message", error)
//                    return@addSnapshotListener
//                }
//
//                val message = snapshot?.toObject(Message::class.java)
//                onMessageReceived(message)
//            }
//    }


    fun addPriceToMessage(
        messageId: String,
        price: Double
    ){
        db.collection("messages")
            .document(messageId)
            .update("price", price)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "Price updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating price", e)
            }
    }

    fun updateStatus(
        messageId: String,
        status: String
    ){
        db.collection("messages")
            .document(messageId)
            .update("status", status)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "Status updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating status", e)
            }

    }

    fun updateDriveState(
        messageId: String,
        driveState: String
    ){
        db.collection("messages")
            .document(messageId)
            .update("driveState", driveState)
            .addOnSuccessListener {
                Log.d("FirestoreViewModel", "driveState updated successfully")
            }
            .addOnFailureListener { e ->
                Log.w("FirestoreViewModel", "Error updating driveState", e)
            }
    }
}




fun haversineDistance(
    lat1: Double, lon1: Double,
    lat2: Double, lon2: Double
): Double {
    val R = 6371000.0 // Earth radius in meters
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return R * c // distance in meters
}

