package com.example.ecommerce.repo

import com.example.ecommerce.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import com.google.protobuf.LazyStringArrayList.emptyList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.emptyList


@Singleton
class ProductRepository @Inject constructor(
    private val fireStore: FirebaseFirestore
) {

     fun getAllProductsFlow(): Flow<List<Product>> = flow {
        try {
            val snapshot = fireStore.collection("products")
                .get().await()
            emit(snapshot.documents.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            })
        }catch (e:Exception){
            emptyList()
        }
    }
    suspend fun getAllProducts(): List<Product>{
        return try {
            val snapshot=fireStore.collection("products")
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Product::class.java)?.copy(id = doc.id)
            }
        }catch (e:Exception){
            emptyList()
        } as List<Product>
    }
}