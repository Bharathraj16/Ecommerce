package com.example.ecommerce.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.ecommerce.model.Product
import com.example.ecommerce.nav.Destinations
import com.example.ecommerce.viewModel.CartViewModel
import com.example.ecommerce.viewModel.HomeUiState
import com.example.ecommerce.viewModel.HomeViewModel
import com.example.ecommerce.viewModel.OrderViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel()  ,
    orderViewModel: OrderViewModel = hiltViewModel()// <-- ONE instance
) {
    val uiState by homeViewModel.uiState.collectAsState()
    val cartCount by cartViewModel.cartCount.collectAsState()
    val orderCount by orderViewModel.orderCOunt.collectAsState()

    Scaffold(
        topBar = {
            HomeTopBar(
                navController = navController,
                cartCount = cartCount,
                orderCount = orderCount
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
        ) {

            // ---------- SEARCH ----------
            SearchBarSection(onQueryChange = homeViewModel::setSearchQuery)

            // ---------- CATEGORY ----------
            CategoryChipsSection(onCategorySelected = homeViewModel::setCategory)

            // ---------- PRODUCTS ----------
            when (uiState) {
                is HomeUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is HomeUiState.Success -> {
                    val products = (uiState as HomeUiState.Success).products
                    ProductGrid(products = products, navController = navController)
                }

                is HomeUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = (uiState as HomeUiState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                is HomeUiState.Empty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = (uiState as HomeUiState.Empty).message,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/* --------------------------------------------------------------
   TopBar – shows cart badge (no extra hiltViewModel() call)
   -------------------------------------------------------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(navController: NavController, cartCount: Int,orderCount:Int) {
    TopAppBar(
        title = { Text("E-Shop", fontWeight = FontWeight.Bold) },
        actions = {
            IconButton(
                onClick = {
                    navController.navigate(Destinations.PROFILE)
                }
            ){
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint= MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            IconButton(onClick = { navController.navigate(Destinations.CART) }) {
                BadgedBox(
                    badge = {
                        if (cartCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ) { Text("$cartCount") }
                        }
                    }
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = "Cart")
                }
            }
            IconButton(onClick = { navController.navigate(Destinations.ORDER_HISTORY) }) {
                BadgedBox(
                    badge = {
                        if (cartCount > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            ) { Text("$orderCount") }
                        }
                    }
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart")
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

/* --------------------------------------------------------------
   SearchBar
   -------------------------------------------------------------- */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchBarSection(onQueryChange: (String) -> Unit) {
    var query by remember { mutableStateOf("") }

            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    onQueryChange(it.trim())
                },
                placeholder = { Text("Search products...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )
}

/* --------------------------------------------------------------
   Category chips
   -------------------------------------------------------------- */
@Composable
private fun CategoryChipsSection(onCategorySelected: (String?) -> Unit) {
    val categories = listOf("All", "Electronics", "Clothing", "Books", "Home")
    var selected by remember { mutableStateOf("All") }

    Row(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { cat ->
            FilterChip(
                selected = selected == cat,
                onClick = {
                    selected = cat
                    onCategorySelected(if (cat == "All") null else cat)
                },
                label = { Text(cat) }
            )
        }
    }
}

/* --------------------------------------------------------------
   Product grid (inside Column → scrolls with search/chips)
   -------------------------------------------------------------- */
@Composable
private fun ProductGrid(products: List<Product>, navController: NavController) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(products) { product ->
            ProductCard(
                product = product,
                onClick = {
                    navController.currentBackStackEntry?.savedStateHandle?.set("product", product)
                    navController.navigate(Destinations.PRODUCT_DETAIL)
                }
            )
        }
    }
}

/* --------------------------------------------------------------
   Product card
   -------------------------------------------------------------- */
@Composable
private fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(androidx.core.R.drawable.ic_call_answer),
                error = painterResource(androidx.core.R.drawable.ic_call_answer)
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = product.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$${String.format("%.2f", product.price)}",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}