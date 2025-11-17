package com.example.ecommerce.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth
): ViewModel() {

    private val _authState=MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email:String, password: String){
        viewModelScope.launch {
            _authState.value= AuthState.Loading
            auth.signInWithEmailAndPassword(email,password).addOnCompleteListener { task ->
                if(task.isSuccessful){
                    _authState.value= AuthState.Success
                }else{
                    _authState.value= AuthState.Error(task.exception?.message.toString())
                }
            }
        }
    }
    fun signUp(email: String,password: String){
        viewModelScope.launch {
            _authState.value= AuthState.Loading
            auth.createUserWithEmailAndPassword(email,password).addOnCompleteListener{ task ->
                if(task.isSuccessful){
                    _authState.value= AuthState.Success
                }else{
                    _authState.value= AuthState.Error(task.exception?.message?:"Signup failed")
                }

            }
        }
    }
    fun resetState(){
        _authState.value= AuthState.Idle
    }
    val currentUser: FirebaseUser? get()=auth.currentUser

    fun logout(){
        auth.signOut()
        _authState.value= AuthState.Idle
    }
}

sealed class AuthState{
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}