package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

// Professional Polish Light Theme Colors
val ThemeDarkBg = Color(0xFFFBF8FD)      // Soft Light Lavender-Beige Bg
val ThemeCardBg = Color(0xFFF3F0F5)      // Slightly darker lavender-gray container
val ThemePrimary = Color(0xFF6750A4)     // Material M3 Purple Accent
val ThemeSecondary = Color(0xFF001D36)   // Deep Dark Navy
val ThemeAccent = Color(0xFF6750A4)      // Action Accent
val ThemeTextPrimary = Color(0xFF1C1B1F)  // Charcoal Primary Text
val ThemeTextSecondary = Color(0xFF49454F)// Gray/Slate Secondary Text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JoinTeamAppScreen(
    viewModel: JoinTeamViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(ThemeDarkBg),
        containerColor = ThemeDarkBg,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Team Logo",
                            tint = ThemePrimary,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "JOIN THE TEAM",
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.SansSerif,
                            color = ThemeTextPrimary,
                            letterSpacing = 1.sp,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    if (state.currentRoute != AppRoute.LANDING && state.currentRoute != AppRoute.STRIPE_CHECKOUT) {
                        TextButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier.testTag("nav_home_button")
                        ) {
                            Text("Reset App", color = ThemeAccent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeDarkBg,
                    titleContentColor = ThemeTextPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Responsive Content Switcher
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = state.currentRoute,
                    transitionSpec = {
                        scaleIn() + fadeIn() togetherWith scaleOut() + fadeOut()
                    },
                    label = "RouteTransition"
                ) { route ->
                    when (route) {
                        AppRoute.LANDING -> LandingScreen(
                            state = state,
                            onNameChange = { viewModel.updateFullName(it) },
                            onEmailChange = { viewModel.updateEmail(it) },
                            onPasswordChange = { viewModel.updatePassword(it) },
                            onSubmit = { 
                                focusManager.clearFocus()
                                viewModel.registerAndRedirect() 
                            },
                            onGoToLogin = { viewModel.navigateTo(AppRoute.LOGIN) }
                        )
                        AppRoute.STRIPE_CHECKOUT -> MobileMoneyCheckoutScreen(
                            state = state,
                            onNetworkChange = { viewModel.updateMomoNetwork(it) },
                            onGatewayChange = { viewModel.updateSelectedGateway(it) },
                            onNumberChange = { viewModel.updateMomoNumber(it) },
                            onAmountChange = { viewModel.updateMomoAmount(it) },
                            onPay = { 
                                focusManager.clearFocus()
                                viewModel.initiateMomoPayment() 
                            },
                            onCancel = { viewModel.cancelCheckout() }
                        )
                        AppRoute.SUCCESS -> SuccessScreen(
                            onGoToLogin = { viewModel.navigateTo(AppRoute.LOGIN) }
                        )
                        AppRoute.CANCEL -> CancelScreen(
                            onReturnHome = { viewModel.returnToLanding() }
                        )
                        AppRoute.LOGIN -> LoginScreen(
                            state = state,
                            onEmailChange = { viewModel.updateLoginEmail(it) },
                            onPasswordChange = { viewModel.updateLoginPassword(it) },
                            onLoginSubmit = { 
                                focusManager.clearFocus()
                                viewModel.login() 
                            },
                            onGoToRegister = { viewModel.navigateTo(AppRoute.LANDING) }
                        )
                        AppRoute.MEMBER_DASHBOARD -> MemberDashboardScreen(
                            state = state,
                            onLogout = { viewModel.logout() }
                        )
                    }
                }
            }

            // Realtime Developer Event Feed / Webhook Monitor
            Divider(color = SlateBorderColor, thickness = 1.dp)
            WebhookLogPanel(logs = state.logs)
        }
    }
}

@Composable
fun LandingScreen(
    state: JoinTeamUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onGoToLogin: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(ThemeCardBg)
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Empower the Future",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = ThemeSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Create your account and unlock exclusive access. Select a custom membership contribution from GHS 50 to GHS 500 to fund elite developer resources.",
                        fontSize = 14.sp,
                        color = ThemeTextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        // Registration Header
        item {
            Text(
                text = "Account Registration",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeSecondary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                textAlign = TextAlign.Start
            )
        }

        // Fields
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(ThemeCardBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = state.fullNameInput,
                    onValueChange = onNameChange,
                    label = { Text("Full Name", color = ThemePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    placeholder = { Text("Alex Rivera") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ThemePrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fullname_input"),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = textFieldColors()
                )

                TextField(
                    value = state.emailInput,
                    onValueChange = onEmailChange,
                    label = { Text("Email Address", color = ThemePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    placeholder = { Text("alex@example.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ThemePrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_input"),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = textFieldColors()
                )

                var passwordVisible by remember { mutableStateOf(false) }
                TextField(
                    value = state.passwordInput,
                    onValueChange = onPasswordChange,
                    label = { Text("Password", color = ThemePrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    placeholder = { Text("At least 6 characters") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ThemePrimary) },
                    trailingIcon = {
                        Text(
                            text = if (passwordVisible) "HIDE" else "SHOW",
                            color = ThemePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { passwordVisible = !passwordVisible }
                                .padding(12.dp)
                        )
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input"),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = textFieldColors()
                )
            }
        }

        // Secure Payment Badge
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFDDE1FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF001D36), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Secure lock icon",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "SECURE PAYMENT",
                            color = Color(0xFF001D36),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            "Direct Mobile Money Settlement",
                            color = Color(0xFF001D36).copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        "GHS 50-500",
                        color = Color(0xFF001D36),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Feedback / Errors
        if (state.registrationError != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECEE)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, "Error info icon", tint = Color(0xFFDD3344), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(state.registrationError, color = Color(0xFF991122), fontSize = 13.sp)
                    }
                }
            }
        }

        // Apply/Submit Button
        item {
            Button(
                onClick = onSubmit,
                enabled = !state.isRegistering,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("register_and_pay_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemePrimary,
                    contentColor = Color.White,
                    disabledContainerColor = ThemePrimary.copy(alpha = 0.5f)
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                contentPadding = PaddingValues()
            ) {
                if (state.isRegistering) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Register & Continue to Pay GHS",
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Forward arrow icon",
                            modifier = Modifier.size(18.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Uppercase footer label with spacing
        item {
            Text(
                text = "ONE-TIME MEMBERSHIP • SECURE VERIFICATION",
                color = Color(0xFF938F99),
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            )
        }

        // Existing User Login Link
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already a member? ", color = ThemeTextSecondary, fontSize = 14.sp)
                Text(
                    text = "Sign In",
                    color = ThemePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onGoToLogin() }
                        .padding(4.dp)
                        .testTag("goto_login_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileMoneyCheckoutScreen(
    state: JoinTeamUiState,
    onNetworkChange: (String) -> Unit,
    onGatewayChange: (String) -> Unit,
    onNumberChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onPay: () -> Unit,
    onCancel: () -> Unit
) {
    if (state.isWaitingForMomoUssdApproval) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ThemeDarkBg)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().animateContentSize()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
                        val pulseScale by infiniteTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.3f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1250, easing = LinearOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "Scale"
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .graphicsLayer(scaleX = pulseScale, scaleY = pulseScale)
                                .background(
                                    if (state.momoNetwork == "MTN") Color(0xFFFFD600).copy(alpha = 0.2f) else Color(0xFFE60000).copy(alpha = 0.2f),
                                    CircleShape
                                )
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(
                                    if (state.momoNetwork == "MTN") Color(0xFFFFD600) else Color(0xFFE60000),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Incoming USSD prompt",
                                tint = if (state.momoNetwork == "MTN") Color.Black else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    
                    Text(
                         text = "Awaiting Phone Authorization",
                         fontWeight = FontWeight.ExtraBold,
                         fontSize = 20.sp,
                         color = ThemeSecondary,
                         textAlign = TextAlign.Center
                    )
                     
                    Text(
                         text = "An over-the-air USSD SIM prompt has been pushed to your device.",
                         color = ThemeTextPrimary,
                         fontSize = 14.sp,
                         fontWeight = FontWeight.Medium,
                         textAlign = TextAlign.Center
                    )
                     
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ThemeDarkBg.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().border(BorderStroke(1.dp, SlateBorderColor), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Merchant Account", fontSize = 12.sp, color = ThemeTextSecondary)
                                Text("Join the Team Inc.", fontSize = 12.sp, color = ThemeSecondary, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Phone Number", fontSize = 12.sp, color = ThemeTextSecondary)
                                Text(state.momoNumber, fontSize = 12.sp, color = ThemeSecondary, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Amount", fontSize = 12.sp, color = ThemeTextSecondary)
                                Text("GHS ${state.momoAmount}", fontSize = 12.sp, color = ThemeSecondary, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Carrier Gateway", fontSize = 12.sp, color = ThemeTextSecondary)
                                Text(if (state.momoNetwork == "MTN") "MTN Mobile Money" else "Telecel / Vodafone Cash", fontSize = 12.sp, color = ThemeSecondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                     
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Please enter your Mobile Money PIN on your physical handset pop-up screen to complete the GHS ${state.momoAmount} payment.",
                            color = ThemeTextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "If the popup doesn't appear, dial *170# (MTN) or *110# (Telecel) on your dialer to approve.",
                            color = ThemeAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                     
                    Spacer(modifier = Modifier.height(12.dp))
                     
                    CircularProgressIndicator(
                        color = ThemePrimary,
                        modifier = Modifier.size(28.dp),
                        strokeWidth = 3.dp
                    )
                     
                    Spacer(modifier = Modifier.height(8.dp))
                     
                    OutlinedButton(
                        onClick = onCancel,
                        border = BorderStroke(1.dp, ThemePrimary.copy(alpha = 0.5f)),
                        shape = CircleShape,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ThemePrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Cancel & Stop Listening", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
            .background(ThemeDarkBg) 
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // MoMo Styled Header
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "🔒 Secure Payment",
                        tint = ThemePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Mobile Money Checkout",
                        color = ThemeSecondary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
                Text(
                     text = "Real-time direct settlement via instant approval prompts",
                     color = ThemeTextSecondary,
                     fontSize = 12.sp,
                     textAlign = TextAlign.Center
                )
            }
        }

        // Checkout Cart Info
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Join the Team Access", fontWeight = FontWeight.Bold, color = ThemeSecondary)
                        Text("GHS ${state.momoAmount}", fontWeight = FontWeight.Bold, color = ThemeSecondary)
                    }
                    Text("One-time membership contribution", color = ThemeTextSecondary, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color(0xFFE7E0EC))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Settlement Target", color = ThemeTextSecondary, fontSize = 12.sp)
                        Text("MoMo / Bank Account", color = ThemeSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Account Email", color = ThemeTextSecondary, fontSize = 12.sp)
                        Text(state.activePaymentEmail, color = ThemeSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Network Selection Chips & GHS details
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Payment credentials",
                        fontWeight = FontWeight.Bold,
                        color = ThemeSecondary,
                        fontSize = 15.sp
                    )

                    // Operators Selector
                    Text("Select Mobile Network", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeTextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // MTN Chip
                        val isMtn = state.momoNetwork == "MTN"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isMtn) Color(0xFFFFD600) else Color(0xFFE7E0EC).copy(alpha = 0.5f))
                                .border(
                                    BorderStroke(
                                        2.dp,
                                        if (isMtn) ThemePrimary else Color.Transparent
                                    ),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onNetworkChange("MTN") }
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "MTN MoMo",
                                color = if (isMtn) Color.Black else ThemeTextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        // Vodafone Chip
                        val isVoda = state.momoNetwork == "VODAFONE"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isVoda) Color(0xFFE60000) else Color(0xFFE7E0EC).copy(alpha = 0.5f))
                                .border(
                                    BorderStroke(
                                        2.dp,
                                        if (isVoda) ThemePrimary else Color.Transparent
                                    ),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { onNetworkChange("VODAFONE") }
                                .padding(14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Vodafone Cash",
                                color = if (isVoda) Color.White else ThemeTextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Select Gateway Routing Row
                    Text("Select Gateway API Routing", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ThemeTextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val gateways = listOf("Paystack", "Hubtel", "Flutterwave", "ExpressPay", "DIRECT_API")
                        gateways.forEach { gw ->
                            val isSelected = state.selectedGateway == gw
                            val label = when (gw) {
                                "DIRECT_API" -> "Direct Carrier API"
                                else -> gw
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) ThemePrimary else ThemeCardBg)
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isSelected) ThemePrimary else ThemePrimary.copy(alpha = 0.2f)
                                        ),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onGatewayChange(gw) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) Color.White else ThemeTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Text(
                        text = when (state.selectedGateway) {
                            "Paystack" -> "Routes via Paystack API (POST https://api.paystack.co/charge)"
                            "Hubtel" -> "Routes via Hubtel API (POST https://api.hubtel.com/v1/receive)"
                            "Flutterwave" -> "Routes via Flutterwave API (POST https://api.flutterwave.com/v3)"
                            "ExpressPay" -> "Routes via ExpressPay API (POST https://api.expresspaygh.com/v1)"
                            else -> "Direct Ericsson protocol: ${if (state.momoNetwork == "MTN") "MTN MoMo API (/collection/v1_0)" else "Telecel Cash API"}"
                        },
                        color = ThemePrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )

                    // Mobile money number
                    TextField(
                        value = state.momoNumber,
                        onValueChange = onNumberChange,
                        label = { Text("MoMo Wallet Number (10 Digits)", color = ThemePrimary, fontSize = 12.sp) },
                        placeholder = { Text("e.g. 0241234567") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = { Icon(Icons.Default.Phone, null, tint = ThemePrimary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("momo_number_input"),
                        maxLines = 1,
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                        colors = textFieldColors()
                    )

                    // Contribution Amount input validation GHS 50 - 500
                    TextField(
                        value = state.momoAmount,
                        onValueChange = onAmountChange,
                        label = { Text("Payment Amount (GHS 50 - 500)", color = ThemePrimary, fontSize = 12.sp) },
                        placeholder = { Text("100.00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        leadingIcon = { 
                            Text(
                                text = "₵ ",
                                color = ThemePrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("momo_amount_input"),
                        maxLines = 1,
                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                        colors = textFieldColors()
                    )
                }
            }
        }

        // Errors Display
        if (state.paymentError != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECEE)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = Color(0xFFDD3344), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(state.paymentError, color = Color(0xFF991122), fontSize = 12.sp)
                    }
                }
            }
        }

        // Action Buttons
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Submit Pay Button
                Button(
                    onClick = onPay,
                    enabled = !state.isProcessingPayment,
                    colors = ButtonDefaults.buttonColors(containerColor = ThemePrimary, contentColor = Color.White),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("momo_submit_pay_button")
                ) {
                    if (state.isProcessingPayment) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                    } else {
                        Text(
                            text = "Initiate GHS ${state.momoAmount} Payment",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                    }
                }

                // Cancel Button
                OutlinedButton(
                    onClick = onCancel,
                    border = BorderStroke(1.dp, ThemePrimary.copy(alpha = 0.5f)),
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ThemePrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("momo_cancel_pay_button")
                ) {
                    Text("Cancel Transaction", fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
            }
        }
    }
    }
}

@Composable
fun SuccessScreen(
    onGoToLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeDarkBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Celebrating visual
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(ThemePrimary.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Success check",
                tint = ThemePrimary,
                modifier = Modifier.size(64.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Payment Succeeded!",
            color = ThemeSecondary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("success_headline")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Thank you for joining the team. Your transaction is verified, and your account status is now 'active' in our global membership rolls.",
            color = ThemeTextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onGoToLogin,
            colors = ButtonDefaults.buttonColors(containerColor = ThemePrimary, contentColor = Color.White),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("success_login_redirect_button")
        ) {
            Text("Proceed to Login Account", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
        }
    }
}

@Composable
fun CancelScreen(
    onReturnHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeDarkBg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cancel Warning Graphic
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(Color(0xFFFFECEE), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Payment Canceled",
                tint = Color(0xFFDD3344),
                modifier = Modifier.size(54.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Payment Cancelled",
            color = ThemeSecondary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("cancel_headline")
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "The secure checkout transaction was aborted. No funds have been debited from your account. Your pending membership remains holding.",
            color = ThemeTextSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onReturnHome,
            colors = ButtonDefaults.buttonColors(containerColor = ThemeCardBg),
            shape = CircleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(BorderStroke(1.dp, ThemePrimary.copy(alpha = 0.5f)), CircleShape)
                .testTag("cancel_return_home_button")
        ) {
            Text("Try Registration Again", fontWeight = FontWeight.Bold, color = ThemePrimary, fontSize = 16.sp)
        }
    }
}

@Composable
fun LoginScreen(
    state: JoinTeamUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginSubmit: () -> Unit,
    onGoToRegister: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeDarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = ThemePrimary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Sign In to Member Portal", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ThemeSecondary)
                Text("Exclusively for active membership accounts", fontSize = 13.sp, color = ThemeTextSecondary)
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(ThemeCardBg)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextField(
                    value = state.loginEmailInput,
                    onValueChange = onEmailChange,
                    label = { Text("Active Email", color = ThemePrimary, fontSize = 12.sp) },
                    placeholder = { Text("member@gmail.com") },
                    leadingIcon = { Icon(Icons.Default.Email, null, tint = ThemePrimary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = textFieldColors()
                )

                var passwordVisible by remember { mutableStateOf(false) }
                TextField(
                    value = state.loginPasswordInput,
                    onValueChange = onPasswordChange,
                    label = { Text("Enter Password", color = ThemePrimary, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = ThemePrimary) },
                    trailingIcon = {
                        Text(
                            text = if (passwordVisible) "HIDE" else "SHOW",
                            color = ThemePrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { passwordVisible = !passwordVisible }
                                .padding(12.dp)
                        )
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp),
                    colors = textFieldColors()
                )
            }
        }

        if (state.loginError != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECEE)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = Color(0xFFDD3344), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(state.loginError, color = Color(0xFF991122), fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Button(
                onClick = onLoginSubmit,
                enabled = !state.isLoggingIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("login_submit_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ThemePrimary, contentColor = Color.White)
            ) {
                if (state.isLoggingIn) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Access Member Dashboard", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Need an account? ", color = ThemeTextSecondary, fontSize = 14.sp)
                Text(
                    text = "Register Now",
                    color = ThemePrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onGoToRegister() }
                        .padding(4.dp)
                        .testTag("goto_register_button")
                )
            }
        }
    }
}

@Composable
fun MemberDashboardScreen(
    state: JoinTeamUiState,
    onLogout: () -> Unit
) {
    val user = state.activeUser ?: return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ThemeDarkBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcome Header Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ThemeCardBg),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(ThemePrimary.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = ThemePrimary, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Welcome Back,", color = ThemeTextSecondary, fontSize = 12.sp)
                            Text(user.fullName, color = ThemeSecondary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Your account handles elite credentials and lifetime access tokens.",
                        color = ThemeTextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Active Membership Card Graphic
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ThemePrimary, Color(0xFF311B92), Color(0xFF001D36)),
                            start = androidx.compose.ui.geometry.Offset.Zero,
                            end = androidx.compose.ui.geometry.Offset.Infinite
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .padding(24.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TEAM MEMBER PASS",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp
                        )
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Column {
                        Text(
                            text = user.fullName.uppercase(Locale.getDefault()),
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "STATUS: ACTIVE MEMBER",
                            color = Color(0xFFD9F99D), // Light Lime
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("MEMBER ID", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                            Text("JTT-#%05d".format(user.id), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("JOIN DATE", color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                            val df = SimpleDateFormat("MMM yyyy", Locale.US)
                            Text(df.format(Date(user.createdAt)), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Action Options
        item {
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = ThemePrimary, contentColor = Color.White),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Log Out Profile Session", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun WebhookLogPanel(logs: List<DeveloperNotification>) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ThemeCardBg)
            .animateContentSize()
    ) {
        // Toggle Log Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(if (logs.isNotEmpty()) Color.Green else ThemeTextSecondary, CircleShape)
                )
                Text(
                    text = "Developer Traces (${logs.size} Capture)",
                    color = ThemeTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = if (expanded) "HIDE [-]" else "SHOW [+]",
                color = ThemeTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Expanded log panel list
        if (expanded) {
            if (logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No events logged yet. Try completing the landing page register form and processing a mock payment to observe the flows.",
                        color = ThemeTextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(ThemeDarkBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(logs, key = { it.id }) { log ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(BorderStroke(1.dp, SlateBorderColor), RoundedCornerShape(6.dp))
                                // Wait, simple border using BorderStroke
                                .background(ThemeCardBg)
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val tagColor = when (log.type) {
                                    "DB_WRITE" -> ThemePrimary
                                    "API_REQUEST", "WEB_POST" -> ThemeSecondary
                                    "WEBHOOK_RECEIVED" -> Color(0xFFEF4444)
                                    else -> ThemeTextSecondary
                                }

                                Text(
                                    text = log.type,
                                    color = tagColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(tagColor.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )

                                val df = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
                                Text(
                                    text = df.format(Date(log.timestamp)),
                                    color = ThemeTextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(log.message, color = ThemeTextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ThemeDarkBg)
                                    .padding(6.dp)
                            ) {
                                Text(
                                    text = log.payload,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF38BDF8),
                                    fontSize = 9.sp,
                                    maxLines = 15
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Custom TextField Colors
@Composable
fun textFieldColors() = TextFieldDefaults.colors(
    focusedTextColor = ThemeTextPrimary,
    unfocusedTextColor = ThemeTextPrimary,
    focusedContainerColor = Color(0xFFE7E0EC),
    unfocusedContainerColor = Color(0xFFE7E0EC),
    disabledContainerColor = Color(0xFFE7E0EC),
    focusedIndicatorColor = ThemePrimary,
    unfocusedIndicatorColor = ThemeTextSecondary.copy(alpha = 0.5f),
    cursorColor = ThemePrimary,
    focusedLabelColor = ThemePrimary,
    unfocusedLabelColor = ThemeTextSecondary
)

// Stripe Styled White-Theme TextFields
@Composable
fun stripeTextFieldColors() = TextFieldDefaults.colors(
    focusedTextColor = Color(0xFF32325D),
    unfocusedTextColor = Color(0xFF32325D),
    focusedContainerColor = Color(0xFFF3F4F6),
    unfocusedContainerColor = Color(0xFFF3F4F6),
    focusedIndicatorColor = Color(0xFF635BFF),
    unfocusedIndicatorColor = Color(0xFFE5E7EB),
    cursorColor = Color(0xFF635BFF),
    focusedLabelColor = Color(0xFF635BFF),
    unfocusedLabelColor = Color(0xFF6B7280)
)

val SlateBorderColor = Color(0xFFE7E0EC)
val ThemeTextBgColor = Color(0xFFFBF8FD)
