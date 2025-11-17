package com.example.ecommerce.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ecommerce.model.Product
import com.example.ecommerce.screen.*
import com.example.ecommerce.viewModel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

object Destinations {
    const val LOGIN = "login"
    const val SIGNUP = "signup"
    const val HOME = "home"
    const val CART = "cart"
    const val PRODUCT_DETAIL = "product_detail"
    const val PROFILE="profile"
    const val ORDER_HISTORY = "order_history"
    const val ORDER_DETAIL = "order_detail"
    const val CHECKOUT="checkout"

    fun productDetailRoute(productId: String) = "product_detail/$productId"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    // Check if user is already logged in
    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            navController.navigate(Destinations.HOME) {
                popUpTo(Destinations.LOGIN) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Destinations.LOGIN
    ) {
        composable(Destinations.LOGIN) {
            LoginScreen(
                onSignupClick = {
                    navController.navigate(Destinations.SIGNUP)
                },
                onLoginSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Destinations.SIGNUP) {
            SignUpScreen(
                onLoginClick = {
                    navController.navigate(Destinations.LOGIN) {
                        popUpTo(Destinations.SIGNUP) { inclusive = true }
                    }
                },
                onSignUpSuccess = {
                    navController.navigate(Destinations.HOME) {
                        popUpTo(Destinations.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Destinations.HOME) {
            HomeScreen(navController = navController)
        }

        composable(Destinations.CART) {
            CartScreen(navController = navController)
        }

        composable(Destinations.PRODUCT_DETAIL) {
            val product = navController
                .previousBackStackEntry
                ?.savedStateHandle
                ?.get<Product>("product")

            if (product != null) {
                ProductDetailScreen(
                    product = product,
                    navController = navController,

                )
            }
            else {
                // Fallback if product not found
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Product not found")
                }
            }
        }
        composable(Destinations.PROFILE){
            ProfileScreen(navController)
        }

        composable(Destinations.ORDER_HISTORY){
            OrderHistoryScreen(navController = navController)
        }

        composable(Destinations.ORDER_DETAIL){
            OrderDetailScreen(navController=navController)
        }
        composable(Destinations.CHECKOUT){
            CheckOutScreen(navController = navController)
        }
    }
}