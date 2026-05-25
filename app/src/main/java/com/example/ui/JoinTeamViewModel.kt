package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.UserEntity
import com.example.data.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.util.UUID

enum class AppRoute {
    LANDING,
    STRIPE_CHECKOUT,
    SUCCESS,
    CANCEL,
    LOGIN,
    MEMBER_DASHBOARD
}

data class DeveloperNotification(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val type: String, // "API_REQUEST" or "WEBHOOK_RECEIVED" or "DB_WRITE"
    val message: String,
    val payload: String
)

data class JoinTeamUiState(
    val currentRoute: AppRoute = AppRoute.LANDING,
    
    // Registration Form
    val fullNameInput: String = "",
    val emailInput: String = "",
    val passwordInput: String = "",
    val isRegistering: Boolean = false,
    val registrationError: String? = null,
    
    // Login Form (for logging in after active)
    val loginEmailInput: String = "",
    val loginPasswordInput: String = "",
    val isLoggingIn: Boolean = false,
    val loginError: String? = null,
    
    // Payment Simulation (Ghana Cedis MOMO)
    val activePaymentUserId: Int = -1,
    val activePaymentEmail: String = "",
    val isProcessingPayment: Boolean = false,
    val paymentError: String? = null,
    
    // Mobile Money Fields
    val momoNetwork: String = "MTN", // "MTN" or "VODAFONE"
    val momoNumber: String = "",
    val momoAmount: String = "100.00", // Range: GHS 50 to 500
    val momoPin: String = "",
    val showMomoPromptDialog: Boolean = false,
    val isWaitingForMomoUssdApproval: Boolean = false,
    val selectedGateway: String = "Paystack", // "Paystack", "Hubtel", "Flutterwave", "ExpressPay", "DIRECT_API",
    
    // Successful Account
    val activeUser: UserEntity? = null,
    
    // Developer Logs / Webhook trace helper
    val logs: List<DeveloperNotification> = emptyList()
)

class JoinTeamViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = UserRepository(database.userDao())
    private var paymentSimulationJob: kotlinx.coroutines.Job? = null
    
    private val _uiState = MutableStateFlow(JoinTeamUiState())
    val uiState: StateFlow<JoinTeamUiState> = _uiState.asStateFlow()

    init {
        // Clear old database records for demo freshness
        viewModelScope.launch {
            repository.clearAll()
            addLog(
                type = "DATABASE_RESET",
                message = "Demo room database successfully initialized and cleared.",
                payload = "No pre-existing records."
            )
        }
    }

    // Input handlers
    fun updateFullName(value: String) = _uiState.update { it.copy(fullNameInput = value, registrationError = null) }
    fun updateEmail(value: String) = _uiState.update { it.copy(emailInput = value, registrationError = null) }
    fun updatePassword(value: String) = _uiState.update { it.copy(passwordInput = value, registrationError = null) }
    
    fun updateLoginEmail(value: String) = _uiState.update { it.copy(loginEmailInput = value, loginError = null) }
    fun updateLoginPassword(value: String) = _uiState.update { it.copy(loginPasswordInput = value, loginError = null) }

    fun updateMomoNetwork(value: String) = _uiState.update { it.copy(momoNetwork = value, paymentError = null) }
    fun updateSelectedGateway(value: String) = _uiState.update { it.copy(selectedGateway = value, paymentError = null) }
    fun updateMomoNumber(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(momoNumber = cleaned, paymentError = null) }
    }
    fun updateMomoAmount(value: String) {
        val cleaned = value.filter { it.isDigit() || it == '.' }
        _uiState.update { it.copy(momoAmount = cleaned, paymentError = null) }
    }
    fun updateMomoPin(value: String) {
        val cleaned = value.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(momoPin = cleaned, paymentError = null) }
    }
    fun setShowMomoPrompt(show: Boolean) = _uiState.update { it.copy(showMomoPromptDialog = show, momoPin = "") }

    private fun addLog(type: String, message: String, payload: String) {
        val log = DeveloperNotification(type = type, message = message, payload = payload)
        _uiState.update {
            it.copy(logs = listOf(log) + it.logs.take(49)) // Log limit
        }
    }

    fun navigateTo(route: AppRoute) {
        _uiState.update { it.copy(currentRoute = route) }
        // Clear login errors when shifting
        if (route == AppRoute.LOGIN) {
            _uiState.update { it.copy(loginError = null) }
        }
    }

    // Hash Helper
    private fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(input.toByteArray())
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    // Primary Register Flow
    fun registerAndRedirect() {
        val state = _uiState.value
        val name = state.fullNameInput.trim()
        val email = state.emailInput.trim()
        val password = state.passwordInput

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(registrationError = "Please fill in all registration fields.") }
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _uiState.update { it.copy(registrationError = "Please provide a valid email format.") }
            return
        }

        if (password.length < 6) {
            _uiState.update { it.copy(registrationError = "Password must be at least 6 characters.") }
            return
        }

        _uiState.update { it.copy(isRegistering = true, registrationError = null) }

        viewModelScope.launch {
            try {
                // Check if user already exists
                val existing = repository.getUserByEmail(email)
                if (existing != null) {
                    _uiState.update { 
                        it.copy(
                            isRegistering = false, 
                            registrationError = "This email is already registered."
                        ) 
                    }
                    return@launch
                }

                // Create pending user records (hashing password)
                val hashedPassword = sha256(password)
                val user = UserEntity(
                    fullName = name,
                    email = email,
                    passwordHash = hashedPassword,
                    paymentStatus = "pending"
                )

                val generatedId = repository.insertUser(user)
                
                addLog(
                    type = "DB_WRITE",
                    message = "User registered with 'pending' payment status.",
                    payload = "ID: $generatedId, Name: '$name', Email: '$email', HashedPassword: '${hashedPassword.take(16)}...'"
                )

                delay(1000) // Simulating network lag

                _uiState.update {
                    it.copy(
                        isRegistering = false,
                        activePaymentUserId = generatedId.toInt(),
                        activePaymentEmail = email,
                        currentRoute = AppRoute.STRIPE_CHECKOUT // Re-using route name to prevent nav crashes
                    )
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isRegistering = false, 
                        registrationError = "Registration failed: ${e.localizedMessage}"
                    ) 
                }
            }
        }
    }

    // Mobile Money payment initiation (GHS 50 - 500)
    fun initiateMomoPayment() {
        val state = _uiState.value
        val networkName = state.momoNetwork
        val number = state.momoNumber
        val amountStr = state.momoAmount
        val gateway = state.selectedGateway

        // Validate GHS number
        if (number.length != 10 || !number.startsWith("0")) {
            _uiState.update { it.copy(paymentError = "Please enter a valid 10-digit Ghana mobile number starting with 0.") }
            return
        }

        // Validate Amount GHS 50 - 500
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount < 50.0 || amount > 500.0) {
            _uiState.update { it.copy(paymentError = "Payment amount must be between GHS 50 and GHS 500.") }
            return
        }

        _uiState.update { it.copy(isProcessingPayment = true, paymentError = null) }

        paymentSimulationJob = viewModelScope.launch {
            try {
                val userId = state.activePaymentUserId
                val userEmail = state.activePaymentEmail
                val randomUuid = UUID.randomUUID().toString().replace("-", "").take(8)

                // Generate rich gateway-specific payloads for the logs trace
                val (apiUrl, apiPayload) = when (gateway) {
                    "Paystack" -> {
                        val pesewas = (amount * 100).toInt()
                        "POST https://api.paystack.co/charge" to """
                            {
                              "email": "$userEmail",
                              "amount": $pesewas,
                              "currency": "GHS",
                              "mobile_money": {
                                "phone": "$number",
                                "provider": "${if (networkName == "MTN") "mtn" else "voda"}"
                              },
                              "metadata": {
                                "userId": "$userId",
                                "platform": "Android"
                              }
                            }
                        """.trimIndent()
                    }
                    "Hubtel" -> {
                        "POST https://api.hubtel.com/v1/merchantaccount/merchants/200983/receive/mobilemoney" to """
                            {
                              "CustomerName": "${state.fullNameInput.ifBlank { "Ghana Core Subscriber" }}",
                              "CustomerMsisdn": "$number",
                              "CustomerEmail": "$userEmail",
                              "Amount": ${"%.2f".format(amount)},
                              "Channel": "${if (networkName == "MTN") "mtn-gh" else "telecel-gh"}",
                              "CallbackUrl": "https://jointeam.app/api/webhooks/momo",
                              "Description": "Join the Team Membership Registration"
                            }
                        """.trimIndent()
                    }
                    "Flutterwave" -> {
                        "POST https://api.flutterwave.com/v3/charges?type=mobile_money_ghana" to """
                            {
                              "amount": "${"%.2f".format(amount)}",
                              "currency": "GHS",
                              "phone_number": "$number",
                              "network": "${if (networkName == "MTN") "MTN" else "TELECEL"}",
                              "email": "$userEmail",
                              "tx_ref": "flw-ghs-$randomUuid",
                              "customizations": {
                                "title": "Join the Team Membership Fee"
                              },
                              "meta": {
                                "userId": "$userId"
                              }
                            }
                        """.trimIndent()
                    }
                    "ExpressPay" -> {
                        "POST https://api.expresspaygh.com/v1/web/payment" to """
                            {
                              "merchantId": "EP-9988-1",
                              "apiKey": "exp_sec_pk_test_${randomUuid}",
                              "amount": "${"%.2f".format(amount)}",
                              "currency": "GHS",
                              "phoneNumber": "$number",
                              "network": "${if (networkName == "MTN") "mtn" else "vodafone"}",
                              "orderId": "ep-ord-$randomUuid",
                              "userName": "$userEmail"
                            }
                        """.trimIndent()
                    }
                    else -> { // DIRECT_API / Operators
                        if (networkName == "MTN") {
                            "POST https://sandbox.momodeveloper.mtn.com/collection/v1_0/requesttopay" to """
                                {
                                  "amount": "${"%.2f".format(amount)}",
                                  "currency": "GHS",
                                  "externalId": "mtn-tx-$randomUuid",
                                  "payer": {
                                    "partyIdType": "MSISDN",
                                    "partyId": "233${number.substring(1)}"
                                  },
                                  "payerMessage": "Join the Team Registration Fee",
                                  "payeeNote": "Out-of-band direct carrier USSD prompt confirmation"
                                }
                            """.trimIndent()
                        } else {
                            "POST https://api.telecel.com.gh/v1/payments/requesttopay" to """
                                {
                                  "amount": "${"%.2f".format(amount)}",
                                  "currency": "GHS",
                                  "external_id": "telecel-tx-$randomUuid",
                                  "wallet_number": "$number",
                                  "merchant_id": "TC-MERCH-81",
                                  "callback_url": "https://jointeam.app/api/webhooks/momo"
                                }
                            """.trimIndent()
                        }
                    }
                }

                // Log outbound backend connection to payment processor
                addLog(
                    type = "GATEWAY_ROUTING",
                    message = "Backend dispatching transaction request to Gateway Provider: $gateway",
                    payload = "Using secure service headers for merchant identification. Destination URL: $apiUrl"
                )

                delay(800)

                addLog(
                    type = "API_REQUEST",
                    message = "$apiUrl (Charging mobile money wallet)",
                    payload = apiPayload
                )

                delay(1500) // Processing delay

                // Log STK Push trigger
                val carrierText = if (networkName == "MTN") "MTN MoMo API (Direct)" else "Telecel Cash API (Direct)"
                addLog(
                    type = "GATEWAY_STK_PUSH",
                    message = "Gateway successful response. Handset USSD STK Push triggered via $carrierText Gateway.",
                    payload = "Prompt requested on mobile phone: $number. Instructing user to input MoMo PIN on their overlay hardware interface."
                )

                _uiState.update {
                    it.copy(
                        isProcessingPayment = false,
                        isWaitingForMomoUssdApproval = true
                    )
                }

                // Simulate waiting for user to enter PIN on their physical phone outside the app
                delay(4500)

                val webhookEventId = "momo_evt_" + UUID.randomUUID().toString().replace("-", "").take(14)

                addLog(
                    type = "WEBHOOK_RECEIVED",
                    message = "POST /api/webhooks/momo (Instant Network IPN Callback Triggered!)",
                    payload = """
                        {
                          "id": "$webhookEventId",
                          "gateway_provider": "$gateway",
                          "object": "event",
                          "type": "charge.success",
                          "data": {
                            "status": "success",
                            "currency": "GHS",
                            "amount": ${"%.2f".format(amount)},
                            "network": "$networkName",
                            "mobile_number": "$number",
                            "settlement_destination": "Mobile Money Settlement Bank Vault",
                            "metadata": {
                              "userId": "$userId",
                              "userEmail": "$userEmail"
                            }
                          },
                          "verification_signature": "momo_sec_${UUID.randomUUID().toString().take(12)}"
                        }
                    """.trimIndent()
                )

                // Update database
                repository.updateUserStatus(userId, "active")

                addLog(
                    type = "DB_WRITE",
                    message = "User paymentStatus updated from 'pending' to 'active'. Gateway direct settlement completed.",
                    payload = "ID: $userId, Email: '$userEmail', Status: 'active', Currency: GHS"
                )

                delay(1200)

                _uiState.update {
                    it.copy(
                        isWaitingForMomoUssdApproval = false,
                        momoNumber = "",
                        currentRoute = AppRoute.SUCCESS
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessingPayment = false,
                        isWaitingForMomoUssdApproval = false,
                        paymentError = "USSD prompt failed or was cancelled: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    // Cancel / Dismiss payment
    fun cancelCheckout() {
        paymentSimulationJob?.cancel()
        val email = _uiState.value.activePaymentEmail
        addLog(
            type = "API_REQUEST",
            message = "Mobile Money payment flow abandoned by user request.",
            payload = "Email: '$email' (Left in 'pending' status in database)"
        )
        _uiState.update {
            it.copy(
                momoNumber = "",
                momoPin = "",
                showMomoPromptDialog = false,
                isWaitingForMomoUssdApproval = false,
                currentRoute = AppRoute.CANCEL
            )
        }
    }

    // Try again from Cancel Screen
    fun returnToLanding() {
        _uiState.update {
            it.copy(
                currentRoute = AppRoute.LANDING,
                registrationError = null
            )
        }
    }

    // Login for successfully activated accounts
    fun login() {
        val state = _uiState.value
        val email = state.loginEmailInput.trim()
        val password = state.loginPasswordInput

        if (email.isEmpty() || password.isEmpty()) {
            _uiState.update { it.copy(loginError = "Please enter both credentials.") }
            return
        }

        _uiState.update { it.copy(isLoggingIn = true, loginError = null) }

        viewModelScope.launch {
            try {
                val user = repository.getUserByEmail(email)
                delay(800) // Realistic auth timing

                if (user == null) {
                    _uiState.update { 
                        it.copy(isLoggingIn = false, loginError = "Account with this email does not exist.") 
                    }
                    return@launch
                }

                val hashedInput = sha256(password)
                if (user.passwordHash != hashedInput) {
                    _uiState.update { 
                        it.copy(isLoggingIn = false, loginError = "Invalid credentials. Please attempt again.") 
                    }
                    return@launch
                }

                if (user.paymentStatus != "active") {
                    _uiState.update { 
                        it.copy(
                            isLoggingIn = false, 
                            loginError = "Your account is currently 'pending' due to uncompleted payment."
                        ) 
                    }
                    return@launch
                }

                // Successful login
                addLog(
                    type = "AUTH_LOGIN",
                    message = "Active user verified. Session token established.",
                    payload = "ID: ${user.id}, Email: '${user.email}'"
                )

                _uiState.update {
                    it.copy(
                        isLoggingIn = false,
                        activeUser = user,
                        currentRoute = AppRoute.MEMBER_DASHBOARD
                    )
                }

            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(isLoggingIn = false, loginError = "Auth system exception: ${e.localizedMessage}") 
                }
            }
        }
    }

    // Log-out
    fun logout() {
        _uiState.update {
            it.copy(
                activeUser = null,
                loginEmailInput = "",
                loginPasswordInput = "",
                currentRoute = AppRoute.LANDING
            )
        }
    }
}
