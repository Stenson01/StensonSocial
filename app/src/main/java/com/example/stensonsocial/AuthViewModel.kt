package com.example.stensonsocial

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    // État de l'utilisateur connecté
    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser

    // État de l'authentification (utile pour UI)
    private val _authUiState = MutableStateFlow<AuthResultState>(AuthResultState.Idle)
    val authUiState: StateFlow<AuthResultState> = _authUiState

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _currentUser.value = user
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }



    fun signOut() {
        auth.signOut()
        _currentUser.value = null
        _authUiState.value = AuthResultState.Idle
    }

    fun signInWithEmail(email: String, password: String) {
        _authUiState.value = AuthResultState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authUiState.value = AuthResultState.Success(auth.currentUser!!)
                } else {
                    _authUiState.value = AuthResultState.Failure(task.exception?.message ?: "Erreur inconnue")
                }
            }
    }



    fun signUpWithEmail(email: String, password: String) {
        _authUiState.value = AuthResultState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authUiState.value = AuthResultState.Success(auth.currentUser!!)
                } else {
                    _authUiState.value = AuthResultState.Failure(task.exception?.message ?: "Erreur inconnue")
                }
                }
    }


    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }
}

// Pour gérer l’état de connexion dans l’UI
sealed class AuthResultState {
    object Idle : AuthResultState()
    object Loading : AuthResultState()
    data class Success(val user: FirebaseUser) : AuthResultState()
    data class Failure(val error: String) : AuthResultState()
}
