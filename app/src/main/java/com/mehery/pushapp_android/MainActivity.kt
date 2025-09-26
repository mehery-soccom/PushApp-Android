package com.mehery.pushapp_android

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.mehery.pushapp.PushApp
import com.mehery.pushapp.PushAppEvents
import com.mehery.pushapp.TooltipEvent
import com.mehery.pushapp_android.ui.theme.PushAppAndroidTheme
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.mehery.pushapp.PushAppPlaceHolderView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PushApp.getInstance().initialize(this, "demo#demo_1753805479315", sandbox = true)

        enableEdgeToEdge()
        setContent {
            PushAppAndroidTheme {
                AppNavigator()
            }
        }
    }
}

@Composable
fun AppNavigator() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val startDestination = if (loadPref(context, "username") != null) "dashboard" else "login"
    if(startDestination == "dashboard"){
        PushApp.getInstance().sendEvent("widget_open", mapOf("compare" to "center"))
    }

    NavHost(navController, startDestination = startDestination) {
        composable("login") { LoginScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController) {
    val context = LocalContext.current
    var domain by remember { mutableStateOf(loadPref(context, "domain") ?: "") }
    var username by remember { mutableStateOf(loadPref(context, "username") ?: "") }
    var password by remember { mutableStateOf("") }

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("Login") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = domain,
                onValueChange = { domain = it },
                label = { Text("Domain") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (domain.isNotEmpty() && username.isNotEmpty() && password.isNotEmpty()) {
                        savePref(context, "domain", domain)
                        savePref(context, "username", username)

                        PushApp.getInstance().login(username)
                        PushApp.getInstance().sendEvent(
                            "EVENT_LOGIN_SUCCESS",
                            mapOf("user_name" to username, "domain" to domain)
                        )

                        Toast.makeText(context, "Login Success", Toast.LENGTH_SHORT).show()
                        PushApp.getInstance().sendEvent("widget_open", mapOf("compare" to "center"))
                        navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
                    } else {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
        }
    }
}

@Composable
fun DashboardScreen(navController: NavHostController) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var tooltipEvent by remember { mutableStateOf<TooltipEvent?>(null) }
    val context = LocalContext.current
    val activity = context as? Activity

    // Collect tooltip events from SDK
    LaunchedEffect(Unit) {
        activity?.let { PushApp.getInstance().setPageName(it, "login") }
        PushAppEvents.tooltipFlow
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .collect { event ->
                tooltipEvent = event
                Log.d("PushAppUI", "Received tooltip event: $event")
            }
    }

    DisposableEffect(Unit) {
        onDispose {
            PushApp.getInstance().destroyPageName("login")
        }
    }

    // Button position/state
    var buttonSize by remember { mutableStateOf(IntSize.Zero) }
    var buttonOffset by remember { mutableStateOf(Offset.Zero) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dashboard content
        Text(
            text = "Welcome to Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
        )

        // Center button
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .onGloballyPositioned { coords ->
                    buttonSize = coords.size
                    buttonOffset = coords.positionInRoot()
                }
        ) {
            Button(onClick = { /* your action */ }) {
                Text("C")
            }
        }

        // Tooltip overlay
        if (tooltipEvent != null && tooltipEvent?.target.equals("center", ignoreCase = true)
            && buttonSize.width > 0 && buttonSize.height > 0
        ) {
            TooltipOverlay(
                tooltipEvent = tooltipEvent!!,
                buttonOffset = buttonOffset,
                buttonSize = buttonSize
            )
        }

        // ------------------------------
        // Add PushAppPlaceHolderView as banner
        // ------------------------------
        AndroidView(
            factory = { ctx ->
                PushAppPlaceHolderView(ctx).apply {
                    placeholderId = "login_banner" // your placeholder ID
                    setBackgroundColor(android.graphics.Color.TRANSPARENT) // <-- added background
                    layoutParams = FrameLayout.LayoutParams(
                        300,
                        200 // height in pixels
                    ).apply {
                        gravity = android.view.Gravity.TOP
                    }
                }
            },
            modifier = Modifier
                .width(300.dp)
                .height(200.dp)
                .align(Alignment.TopCenter)
        )

    }
}


@Composable
fun TooltipOverlay(
    tooltipEvent: TooltipEvent,
    buttonOffset: Offset,
    buttonSize: IntSize
) {
    val density = LocalDensity.current
    val screenWidthPx = LocalConfiguration.current.screenWidthDp.dp
    val tooltipWidthPx = with(density) { (screenWidthPx * tooltipEvent.widthPercent / 100).toPx() }

    Box(modifier = Modifier.fillMaxSize()) {
        var tooltipHeightPx by remember { mutableStateOf(0f) }

        Box(
            modifier = Modifier
                .onGloballyPositioned { coords ->
                    tooltipHeightPx = coords.size.height.toFloat()
                }
                .absoluteOffset {
                    val marginPx = with(density) { 8.dp.toPx() }

                    val x = (buttonOffset.x + buttonSize.width / 2 - tooltipWidthPx / 2).toInt()

                    val isAbove = buttonOffset.y > tooltipHeightPx + marginPx
                    val y = if (isAbove)
                        (buttonOffset.y - tooltipHeightPx - marginPx).toInt()
                    else
                        (buttonOffset.y + buttonSize.height + marginPx).toInt()

                    IntOffset(x, y)
                }
        ) {
            CustomTooltip(
                title = tooltipEvent.title,
                message = tooltipEvent.message,
                icon = tooltipEvent.icon, // <-- pass the icon here
                onDismiss = { /* hide tooltip */ },
                width = with(density) { tooltipWidthPx.toDp() },
                isAbove = buttonOffset.y > tooltipHeightPx + with(density) { 8.dp.toPx() },
                caretFraction = 0.5f
            )
        }
    }
}

@Composable
fun CustomTooltip(
    title: String,
    message: String,
    icon: String? = null,
    titleFontSize: TextUnit = 14.sp,
    messageFontSize: TextUnit = 12.sp,
    onDismiss: () -> Unit,
    width: Dp,
    isAbove: Boolean = true,
    caretFraction: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.width(width)) {
        Box(
            modifier = Modifier
                .background(color = Color.Black, shape = RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                // Title row with optional icon and dismiss button
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!icon.isNullOrBlank()) {
                            Text(
                                text = icon,
                                fontSize = titleFontSize,
                                color = Color.White,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        Text(
                            text = title,
                            fontSize = titleFontSize,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(24.dp)
                            .background(color = Color.Black, shape = CircleShape)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✕", color = Color.White, fontSize = 14.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message,
                    fontSize = messageFontSize,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Tooltip caret
        Canvas(
            modifier = Modifier
                .size(16.dp)
                .align(if (isAbove) Alignment.BottomStart else Alignment.TopStart)
                .offset(
                    x = with(LocalDensity.current) { (width.toPx() * caretFraction - 8.dp.toPx()).toDp() },
                    y = if (isAbove) 8.dp else (-8).dp
                )
        ) {
            val path = Path().apply {
                if (isAbove) {
                    moveTo(0f, 0f)
                    lineTo(size.width, 0f)
                    lineTo(size.width / 2f, size.height)
                } else {
                    moveTo(size.width / 2f, 0f)
                    lineTo(0f, size.height)
                    lineTo(size.width, size.height)
                }
                close()
            }
            drawPath(path, color = Color.Black)
        }
    }
}




// SharedPreferences Helpers
fun savePref(context: Context, key: String, value: String) {
    val prefs = context.getSharedPreferences("PushAppPrefs", Context.MODE_PRIVATE)
    prefs.edit().putString(key, value).apply()
}

fun loadPref(context: Context, key: String): String? {
    val prefs = context.getSharedPreferences("PushAppPrefs", Context.MODE_PRIVATE)
    return prefs.getString(key, null)
}
