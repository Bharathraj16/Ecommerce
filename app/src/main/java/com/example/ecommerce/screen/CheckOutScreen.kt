package com.example.ecommerce.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.ecommerce.nav.Destinations
import com.example.ecommerce.viewModel.CartViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckOutScreen(
    navController: NavController,
    cartViewModel: CartViewModel= hiltViewModel()
) {


    val cartItems by cartViewModel.cartItems.collectAsState()
    val total=cartItems.sumOf { it.price*it.quantity }
    val scope= rememberCoroutineScope()
    val snackbarHostState= remember{ SnackbarHostState() }
    val context=LocalContext.current

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {Text("Checkout")},
                navigationIcon = {
                    IconButton(
                        onClick = {navController.popBackStack()}

                    ) {
                        Icon(Icons.Filled.ArrowBack,"Back")
                    }
                }
            )
        },
        snackbarHost = {SnackbarHost(hostState = snackbarHostState) }
    ){paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Delivery Address", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(value = name,onValueChange = {
                        name=it
                    }, label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = phone,onValueChange = {
                        phone=it
                    }, label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = address,onValueChange = {
                        address=it
                    }, label = { Text("Address") },
                        modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = city,onValueChange = {
                        city=it
                    }, label = { Text("City") },
                        modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = state,onValueChange = {
                        state=it
                    }, label = { Text("State") },
                        modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = pincode,onValueChange = {
                        pincode=it
                    }, label = { Text("Pincode") },
                        modifier = Modifier.fillMaxWidth())

                }
            }
            Spacer(Modifier.height(16.dp))

            //Payment Method and design
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) { RadioButton(selected = paymentMethod=="cod", onClick = {paymentMethod="cod"})
                        Text("Cash on Delivery")  }
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) { RadioButton(selected = paymentMethod=="upi", onClick = {paymentMethod="upi"})
                        Text("UPI (Google Pay)")  }
                }
            }
            Spacer(Modifier.height(16.dp))
            //Order Summary
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column (
                    modifier = Modifier.padding(16.dp)
                ){
                    Text("Order Summary",style = MaterialTheme.typography.titleMedium)
                    cartItems.forEach { item ->
                        Row (modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween){
                            Text("${item.name} × ${item.quantity}")
                            Text("₹${String.format("%.2f", item.price * item.quantity)}")
                        }
                    }
                    Divider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total", fontWeight = FontWeight.Bold)
                        Text("₹${String.format("%.2f", total)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            //Place order button
            Button(
                onClick = {
                    when(paymentMethod){
                        "cod" -> {
                            cartViewModel.placeOrder(
                                name = name,
                                phone = phone,
                                address = "$address, $city - $pincode",
                                paymentMethod = "cod",
                                amount = total
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("Order Placed! Cash on Delivery.")
                                navController.navigate(Destinations.ORDER_HISTORY){
                                    popUpTo(Destinations.HOME){inclusive=false}
                                }
                            }
                        }
                        "upi" -> {
                            startUpiPayment(context,total,name,phone)
                        }
                    }
                },
                enabled = name.isNotBlank() && phone.isNotBlank() && address.isNotBlank()&& city.isNotBlank() && pincode.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Place Order")
            }

        }
    }
}
private fun startUpiPayment(context: Context,amount: Double, name: String, phone: String){
    val upiId="nandhinisankar2411@oksbi"
    val note="E-Shop Order"
    val uri= Uri.parse("upi://pay")
        .buildUpon()
        .appendQueryParameter("pa",upiId)
        .appendQueryParameter("pn","E-Shop")
        .appendQueryParameter("tn",note)
        .appendQueryParameter("am",String.format("%.2f",amount))
        .appendQueryParameter("cu","INR")
        .build()
    val intent= Intent(Intent.ACTION_VIEW,uri)
    intent.setPackage("com.google.android.apps.nbu.paisa.user")
    try {
        context.startActivity(intent)
    }catch (e: Exception){
        val fallbackIntent= Intent(Intent.ACTION_VIEW,uri)
        context.startActivity(fallbackIntent)
    }
}