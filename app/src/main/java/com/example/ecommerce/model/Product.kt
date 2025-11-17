package com.example.ecommerce.model

import android.os.Parcelable
import com.google.firebase.firestore.PropertyName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",

    @PropertyName("category")
    @JvmField val category: String? = null,

    @PropertyName("description")
    @JvmField val description: String? = null
): Parcelable
