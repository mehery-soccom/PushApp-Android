package com.mehery.pushapp_android.ui

import android.app.Activity
import android.util.Log
import android.widget.FrameLayout
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mehery.pushapp.PushApp
import com.mehery.pushapp.PushAppEvents
import com.mehery.pushapp.PushAppPlaceHolderView
import com.mehery.pushapp.TooltipEvent
import com.mehery.pushapp_android.data.Catalog
import com.mehery.pushapp_android.data.Product
import com.mehery.pushapp_android.data.StoreState
import com.mehery.pushapp_android.ui.theme.MykaaBlush
import com.mehery.pushapp_android.ui.theme.MykaaInk
import com.mehery.pushapp_android.ui.theme.MykaaLine
import com.mehery.pushapp_android.ui.theme.MykaaMuted
import com.mehery.pushapp_android.ui.theme.MykaaPink
import com.mehery.pushapp_android.ui.theme.MykaaSale
import com.mehery.pushapp_android.ui.theme.MykaaStar
import java.text.NumberFormat
import java.util.Locale

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("home", "Home", Icons.Filled.Home),
    Tab("categories", "Categories", Icons.Filled.Menu),
    Tab("offers", "Offers", Icons.Filled.Favorite),
    Tab("account", "Account", Icons.Filled.Person),
)

@Composable
fun MykaaApp(startLoggedIn: Boolean, onSaveUser: (String) -> Unit, onClearUser: () -> Unit) {
    val nav = rememberNavController()
    val context = LocalContext.current
    val store = remember { StoreState(if (startLoggedIn) loadName(context) else null) }
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route?.substringBefore("/") ?: "login"
    val showBar = tabs.any { it.route == route }
    val activity = context as? Activity

    LaunchedEffect(route) {
        activity?.let { PushApp.getInstance().setPageName(it, route) }
    }

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = Color.White) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MykaaPink,
                                selectedTextColor = MykaaPink,
                                indicatorColor = MykaaBlush,
                                unselectedIconColor = MykaaMuted,
                                unselectedTextColor = MykaaMuted,
                            ),
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = if (startLoggedIn) "home" else "login",
            modifier = Modifier.padding(padding),
        ) {
            composable("login") {
                LoginScreen(
                    onSignedIn = { name ->
                        store.username = name
                        onSaveUser(name)
                        nav.navigate("home") { popUpTo("login") { inclusive = true } }
                    },
                )
            }
            composable("home") {
                HomeScreen(store, nav)
            }
            composable("categories") {
                CategoryScreen(store, nav)
            }
            composable("offers") {
                OffersScreen(store, nav)
            }
            composable("account") {
                AccountScreen(store, onLogout = {
                    store.bag.clear()
                    store.username = null
                    onClearUser()
                    nav.navigate("login") { popUpTo(0) }
                })
            }
            composable("bag") {
                BagScreen(store, onBack = { nav.popBackStack() })
            }
            composable(
                "product/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                val product = Catalog.byId(entry.arguments?.getString("id").orEmpty())
                if (product == null) {
                    nav.popBackStack()
                } else {
                    ProductScreen(product, store, nav, onBack = { nav.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun LoginScreen(onSignedIn: (String) -> Unit) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(72.dp))
        Text(
            "mykaa",
            color = MykaaPink,
            fontFamily = FontFamily.Serif,
            fontSize = 56.sp,
            fontWeight = FontWeight.Medium,
        )
        Text("Beauty, on your terms.", color = MykaaMuted, fontSize = 14.sp)
        Spacer(Modifier.height(36.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Username") },
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Demo store. Any username and password will sign you in.",
            color = MykaaMuted,
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = {
                if (username.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Enter a username and password", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                val name = username.trim()
                val pushApp = PushApp.getInstance()
                pushApp.login(name) { linked ->
                    Log.d("PushAppDemo", "login success=$linked")
                    if (linked) {
                        pushApp.createOrUpdateCustomerProfile(
                            code = name,
                            additionalInfo = mapOf("user_name" to name),
                            cohorts = emptyMap(),
                        ) { saved -> Log.d("PushAppDemo", "saveUserData success=$saved") }
                    }
                }
                pushApp.sendEvent("EVENT_LOGIN_SUCCESS", mapOf("user_name" to name))
                onSignedIn(name)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MykaaPink),
        ) {
            Text("LOGIN", letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HomeScreen(store: StoreState, nav: NavHostController) {
    var query by remember { mutableStateOf("") }
    var tooltip by remember { mutableStateOf<TooltipEvent?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val results = Catalog.search(query)

    LaunchedEffect(Unit) {
        PushAppEvents.tooltipFlow
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .collect { tooltip = it }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { TopBar(store, onBag = { nav.navigate("bag") }) }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text("Search for products, brands and more", color = MykaaMuted, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MykaaMuted) },
                singleLine = true,
                shape = RoundedCornerShape(8.dp),
            )
        }
        tooltip?.let { event ->
            item {
                Card(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MykaaInk),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(event.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(event.message, color = Color.White, fontSize = 13.sp)
                        TextButton(onClick = { tooltip = null }) { Text("Dismiss", color = MykaaPink) }
                    }
                }
            }
        }
        if (query.isBlank()) {
            item { BannerRow() }
            item { SectionTitle("Shop by category") }
            item { CategoryRow(nav) }
            item { SectionTitle("Bestsellers") }
            item { ProductRail(Catalog.products.take(4), store, nav) }
            item { CampaignSlot() }
            item { SectionTitle("Just in") }
            item { ProductRail(Catalog.products.drop(4), store, nav) }
        } else {
            item { SectionTitle(if (results.isEmpty()) "No matches" else "Results") }
            item { ProductGrid(results, store, nav) }
        }
    }
}

@Composable
private fun TopBar(
    store: StoreState,
    onBag: () -> Unit,
    title: String? = null,
    onBack: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
        Text(
            title ?: "mykaa",
            modifier = Modifier.weight(1f),
            color = if (title == null) MykaaPink else MykaaInk,
            fontFamily = if (title == null) FontFamily.Serif else FontFamily.Default,
            fontSize = if (title == null) 32.sp else 18.sp,
            fontWeight = if (title == null) FontWeight.Medium else FontWeight.SemiBold,
        )
        Box {
            IconButton(onClick = onBag) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = "Bag", tint = MykaaInk)
            }
            if (store.bagCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 6.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(MykaaPink),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${store.bagCount}", color = Color.White, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun BannerRow() {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Catalog.banners.forEach { banner ->
            Box(
                modifier = Modifier
                    .width(300.dp)
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                Image(
                    painterResource(banner.imageRes),
                    contentDescription = banner.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(banner.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(banner.subtitle, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun CategoryRow(nav: NavHostController) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Catalog.categories.forEach { category ->
            val sample = Catalog.products.first { it.category == category }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(72.dp)
                    .clickable { nav.navigate("categories") },
            ) {
                Image(
                    painterResource(sample.imageRes),
                    contentDescription = category,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .border(1.dp, MykaaLine, CircleShape),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.height(6.dp))
                Text(category, fontSize = 12.sp, color = MykaaInk, maxLines = 1)
            }
        }
    }
}

@Composable
private fun ProductRail(products: List<Product>, store: StoreState, nav: NavHostController) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        products.forEach { product ->
            ProductCard(product, store, nav, Modifier.width(168.dp))
        }
    }
}

@Composable
private fun ProductGrid(products: List<Product>, store: StoreState, nav: NavHostController) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        products.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { product ->
                    ProductCard(product, store, nav, Modifier.weight(1f))
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProductCard(product: Product, store: StoreState, nav: NavHostController, modifier: Modifier) {
    val context = LocalContext.current
    Card(
        modifier = modifier.clickable { nav.navigate("product/${product.id}") },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column {
            Image(
                painterResource(product.imageRes),
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.padding(10.dp)) {
                Text(product.brand.uppercase(), fontSize = 11.sp, color = MykaaMuted, fontWeight = FontWeight.SemiBold)
                Text(product.name, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MykaaInk)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = MykaaStar, modifier = Modifier.size(14.dp))
                    Text(" ${product.rating} (${product.reviews})", fontSize = 11.sp, color = MykaaMuted)
                }
                PriceRow(product)
                OutlinedButton(
                    onClick = {
                        store.add(product)
                        PushApp.getInstance().sendEvent("add_to_bag", mapOf("product" to product.id))
                        Toast.makeText(context, "Added to bag", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(4.dp),
                ) {
                    Text("ADD TO BAG", color = MykaaPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PriceRow(product: Product) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(rupee(product.price), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            rupee(product.mrp),
            color = MykaaMuted,
            fontSize = 12.sp,
            textDecoration = TextDecoration.LineThrough,
        )
        if (product.discountPercent > 0) {
            Spacer(Modifier.width(6.dp))
            Text("${product.discountPercent}% off", color = MykaaSale, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CampaignSlot() {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text("Offers for you", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(Modifier.height(8.dp))
        AndroidView(
            factory = { ctx ->
                PushAppPlaceHolderView(ctx).apply {
                    placeholderId = "home_banner"
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MykaaBlush),
        )
    }
}

@Composable
private fun CategoryScreen(store: StoreState, nav: NavHostController) {
    var selected by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        TopBar(store, onBag = { nav.navigate("bag") }, title = selected ?: "Categories")
        if (selected == null) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(Catalog.categories) { category ->
                    val sample = Catalog.products.first { it.category == category }
                    Card(
                        modifier = Modifier.clickable { selected = category },
                        colors = CardDefaults.cardColors(containerColor = MykaaBlush),
                    ) {
                        Column {
                            Image(
                                painterResource(sample.imageRes),
                                contentDescription = category,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                                contentScale = ContentScale.Crop,
                            )
                            Text(
                                category,
                                modifier = Modifier.padding(12.dp),
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
            ) {
                TextButton(onClick = { selected = null }) { Text("All categories", color = MykaaPink) }
                ProductGrid(
                    Catalog.products.filter { it.category == selected },
                    store,
                    nav,
                )
            }
        }
    }
}

@Composable
private fun OffersScreen(store: StoreState, nav: NavHostController) {
    val deals = Catalog.products.filter { it.discountPercent >= 20 }
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item { TopBar(store, onBag = { nav.navigate("bag") }, title = "Offers") }
        item {
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp)),
            ) {
                Image(
                    painterResource(Catalog.banners.first().imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Text(
                    "Extra savings on bestsellers",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                )
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item { ProductGrid(deals, store, nav) }
    }
}

@Composable
private fun ProductScreen(product: Product, store: StoreState, nav: NavHostController, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        TopBar(store, onBag = { nav.navigate("bag") }, title = product.brand, onBack = onBack)
        LazyColumn(Modifier.weight(1f)) {
            item {
                Image(
                    painterResource(product.imageRes),
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .background(MykaaBlush),
                    contentScale = ContentScale.Crop,
                )
            }
            item {
                Column(Modifier.padding(16.dp)) {
                    Text(product.brand.uppercase(), color = MykaaMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(product.name, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = MykaaInk)
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = MykaaStar, modifier = Modifier.size(16.dp))
                        Text(" ${product.rating}  ·  ${product.reviews} ratings", color = MykaaMuted, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    PriceRow(product)
                    Spacer(Modifier.height(16.dp))
                    Text("Shade", fontWeight = FontWeight.SemiBold)
                    Text(product.shade, color = MykaaMuted)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "A demo product for the beauty store. Shade, size, and price are sample data.",
                        color = MykaaMuted,
                        fontSize = 14.sp,
                    )
                }
            }
        }
        Button(
            onClick = {
                store.add(product)
                PushApp.getInstance().sendEvent("add_to_bag", mapOf("product" to product.id))
                Toast.makeText(context, "Added to bag", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MykaaPink),
        ) {
            Text("ADD TO BAG", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BagScreen(store: StoreState, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        TopBar(store, onBag = {}, title = "Bag", onBack = onBack)
        if (store.bag.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Your bag is empty", color = MykaaMuted)
            }
        } else {
            LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp)) {
                items(store.bag.size) { index ->
                    val line = store.bag[index]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(line.product.imageRes),
                            contentDescription = null,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)) {
                            Text(line.product.brand, fontSize = 11.sp, color = MykaaMuted)
                            Text(line.product.name, maxLines = 2, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                            Text(rupee(line.product.price), fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { store.changeQty(line.product.id, -1) }) { Text("-", color = MykaaPink) }
                            Text("${line.qty}")
                            TextButton(onClick = { store.changeQty(line.product.id, 1) }) { Text("+", color = MykaaPink) }
                        }
                    }
                    HorizontalDivider(color = MykaaLine, modifier = Modifier.padding(vertical = 8.dp))
                }
            }
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.SemiBold)
                    Text(rupee(store.bagTotal), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        store.bag.clear()
                        Toast.makeText(context, "Order placed. This checkout is a demo.", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MykaaPink),
                ) {
                    Text("PLACE ORDER", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun AccountScreen(store: StoreState, onLogout: () -> Unit) {
    val name = store.username ?: "Guest"
    Column(Modifier
        .fillMaxSize()
        .padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MykaaPink),
                contentAlignment = Alignment.Center,
            ) {
                Text(name.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.padding(start = 14.dp)) {
                Text(name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Text("Beauty profile", color = MykaaMuted, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
        listOf("Orders", "Addresses", "Mykaa Wallet", "Help").forEach { row ->
            Text(row, modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp), fontSize = 16.sp)
            HorizontalDivider(color = MykaaLine)
        }
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("LOG OUT", color = MykaaPink, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = MykaaInk,
    )
}

private fun rupee(amount: Int): String =
    NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(amount)

private fun loadName(context: android.content.Context): String? {
    return context.getSharedPreferences("PushAppPrefs", android.content.Context.MODE_PRIVATE)
        .getString("username", null)
}
