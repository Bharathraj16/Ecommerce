package com.example.ecommerce.viewModel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.ecommerce.model.Order
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class OrderViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
): ViewModel(){

    private val uid=auth.currentUser?.uid?:""

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val order: StateFlow<List<Order>> = _orders

    init {
        listenToOrders()
    }

    private val _orderCount= MutableStateFlow(0)
    val orderCOunt: StateFlow<Int> = _orderCount.asStateFlow()

    private fun listenToOrders(){
        firestore.collection("users").document(uid).collection("orders")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(Order::class.java)
                } ?: emptyList()
                _orders.value = list
            }
    }
}