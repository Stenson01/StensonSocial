//package com.example.stensonsocial
//
//import android.util.Log
//import androidx.lifecycle.LiveData
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.ViewModel
//import com.example.stensonsocial.data.User
//import com.google.firebase.firestore.FirebaseFirestore
//
//class Firestore2ViewModel : ViewModel() {
//
//    private val db = FirebaseFirestore.getInstance()
//
//    private val _currentUser = MutableLiveData<User?>()
//    val currentUser: LiveData<User?> = _currentUser
//
//    private val _messages = MutableLiveData<List<User>>()
//    val messages: LiveData<List<User>> = _messages
//
//
//
//
//    fun listenToMessage(
//        userId: String,
//        driverId: String,
//    ){
//        db.collection("messages")
//            .whereIn("senderId", listOf(userId, driverId))
//            .addSnapshotListener {
//                snapshot, error ->
//                if (error != null) {
//
//                    Log.w("Firestore", "Error listening to messages", error)
//                    return@addSnapshotListener
//                }
//            }
//
//    }
//
//
//
//    fun searchForUserDetail(userId: String) {
//        db.collection("users")
//            .whereEqualTo("userId", userId) // Directly access document by its ID
//            .get()
//            .addOnSuccessListener { documentSnapshot ->
//                if (documentSnapshot.documents.isNotEmpty()) {
//                   val user = documentSnapshot.documents[0].toObject(User::class.java)
//                    _currentUser.value = user
//                } else {
//                    Log.d("FirestoreViewModel", "No such user found with ID: $userId")
//                    _currentUser.value = null // User not found
//                }
//            }
//            .addOnFailureListener { exception ->
//                Log.w("FirestoreViewModel", "Error getting user details for ID: $userId", exception)
//                _currentUser.value = null
//            }
//    }
//
//
//
//}