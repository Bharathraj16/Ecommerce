package com.example.ecommerce.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecommerce.model.CartItem
import com.example.ecommerce.model.Product
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : ViewModel() {
    private val uid = auth.currentUser?.uid ?: ""

    private val cartRef = firestore.collection("users").document(uid).collection("cart")

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _cartCount = MutableStateFlow(0)
    val cartCount: StateFlow<Int> = _cartCount.asStateFlow()

    init {
        listenToCart()
    }

    private fun listenToCart() {
        cartRef.addSnapshotListener { snapshot, _ ->
            val items = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(CartItem::class.java)?.copy(productId = doc.id)
            } ?: emptyList()
            _cartItems.value = items
            _cartCount.value = items.sumOf { it.quantity }
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            val existing = _cartItems.value.find { it.productId == product.id }
            if (existing != null) {
                updateQuantity(product.id, existing.quantity + 1)
            } else {
                cartRef.document(product.id).set(
                    CartItem(
                        productId = product.id,
                        name = product.name,
                        price = product.price,
                        imageUrl = product.imageUrl,
                        quantity = 1
                    )
                )
            }
        }
    }

    fun updateQuantity(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            if (newQuantity <= 0) {
                removeFromCart(productId)
            } else {
                cartRef.document(productId).update("quantity", newQuantity)
            }
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            cartRef.document(productId).delete()
        }
    }

    fun checkout() {
        viewModelScope.launch {
            val batch = firestore.batch()
            _cartItems.value.forEach { item ->
                val orderItem = hashMapOf(
                    "productId" to item.productId,
                    "name" to item.name,
                    "price" to item.price,
                    "imageUrl" to item.imageUrl,
                    "quantity" to item.quantity,
                    "timestamp" to Timestamp.now()
                )
                val orderRef = firestore.collection("users").document(uid).collection("orders").document()
                batch.set(orderRef, orderItem)
                batch.delete(cartRef.document(item.productId))
            }
            batch.commit()
        }
    }

    fun placeOrder(name :String, phone: String,address:String,paymentMethod:String,amount: Double){
        viewModelScope.launch {
            val batch=firestore.batch()
            val uid=auth.currentUser?.uid!!

            _cartItems.value.forEach { item ->
                val orderItem = hashMapOf(
                    "productId" to item.productId,
                    "name" to item.name,
                    "price" to item.price,
                    "imageUrl" to item.imageUrl,
                    "quantity" to item.quantity,
                    "timestamp" to com.google.firebase.Timestamp.now(),
                    "customerName" to name,
                    "phone" to phone,
                    "address" to address,
                    "paymentMethod" to paymentMethod,
                    "totalAmount" to amount
                )
                val orderRef=firestore.collection("users").document(uid).collection("orders").document()
                batch.set(orderRef,orderItem)
                batch.delete(cartRef.document(item.productId))
            }
            batch.commit()
        }
    }
}