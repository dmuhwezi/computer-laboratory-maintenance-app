package com.example.test

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.text.input.VisualTransformation
import android.os.Bundle
import android.content.Context
import android.app.Activity
import android.util.Patterns
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit
import com.google.firebase.firestore.FirebaseFirestore

private fun homeScreenForRole(role: String): String = when (role.trim().lowercase()) {
    "administrator" -> "dashboard"
    "lab attendant" -> "labAttendantDashboard"
    "technician" -> "technicianDashboard"
    else -> "login"
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        setContent {
            var currentScreen by remember { mutableStateOf("login") }
            var currentRole by remember { mutableStateOf("") }

            fun returnToRoleDashboard() {
                currentScreen = homeScreenForRole(currentRole)
            }

            fun signOutToLogin() {
                FirebaseAuth.getInstance().signOut()
                currentRole = ""
                currentScreen = "login"
            }

            when (currentScreen) {
                "login" -> {
                    LoginScreen(
                        onLoginSuccess = { role ->
                            currentRole = role
                            currentScreen = homeScreenForRole(role)
                        },
                        onForgotEmail = { currentScreen = "forgotEmail" }
                    )
                }

                "dashboard" -> {
                    if (currentRole.equals("Administrator", ignoreCase = true)) {
                        DashboardScreen(
                            onReportFault = { currentScreen = "report" },
                            onAddEquipment = { currentScreen = "addEquipment" },
                            onLinkPhone = { currentScreen = "linkPhone" },
                            onManageUsers = { currentScreen = "userManagement" },
                            onSignOut = { signOutToLogin() }
                        )
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "labAttendantDashboard" -> {
                    if (currentRole.equals("Lab Attendant", ignoreCase = true)) {
                        LabAttendantDashboardScreen(
                            onReportFault = { currentScreen = "report" },
                            onLinkPhone = { currentScreen = "linkPhone" },
                            onSignOut = { signOutToLogin() }
                        )
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "technicianDashboard" -> {
                    if (currentRole.equals("Technician", ignoreCase = true)) {
                        TechnicianDashboardScreen(
                            onLinkPhone = { currentScreen = "linkPhone" },
                            onSignOut = { signOutToLogin() }
                        )
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "userManagement" -> {
                    if (currentRole.equals("Administrator", ignoreCase = true)) {
                        UserManagementScreen(
                            activity = this@MainActivity,
                            onBack = { returnToRoleDashboard() }
                        )
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "report" -> {
                    if (currentRole.equals("Administrator", ignoreCase = true) ||
                        currentRole.equals("Lab Attendant", ignoreCase = true)) {
                        ReportFaultScreen(onBack = { returnToRoleDashboard() })
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "addEquipment" -> {
                    if (currentRole.equals("Administrator", ignoreCase = true)) {
                        AddEquipmentScreen(onBack = { returnToRoleDashboard() })
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "forgotEmail" -> {
                    ForgotEmailScreen(
                        activity = this@MainActivity,
                        onBackToLogin = { currentScreen = "login" }
                    )
                }

                "linkPhone" -> {
                    LinkRecoveryPhoneScreen(
                        activity = this@MainActivity,
                        onBack = { returnToRoleDashboard() }
                    )
                }

                else -> {
                    AccessDeniedScreen(onSignOut = { signOutToLogin() })
                }
            }
        }
    }
}


// --------------------------------------------------
// LOGIN SCREEN
// --------------------------------------------------

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    onForgotEmail: () -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    var emailError by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var showResetPassword by remember { mutableStateOf(false) }

    val auth = FirebaseAuth.getInstance()

    if (showResetPassword) {

        ResetPasswordScreen(
            auth = auth,
            onBackToLogin = {
                showResetPassword = false
                message = ""
            }
        )

    } else {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.clms_logo),
                contentDescription = "CLMS Logo",
                modifier = Modifier.size(120.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "CLMS",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Computer Lab Maintenance System"
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Login to your account"
            )

            Spacer(modifier = Modifier.height(30.dp))


            // EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = false
                    message = ""
                },
                label = {
                    Text("Email")
                },
                isError = emailError,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(15.dp))


            // PASSWORD
            var passwordVisible by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = false
                    message = ""
                },
                label = {
                    Text("Password")
                },
                isError = passwordError,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Hide password"
                            } else {
                                "Show password"
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )

            // LOGIN BUTTON
            Button(
                onClick = {

                    val cleanEmail = email.trim()
                    emailError = cleanEmail.isEmpty()
                    passwordError = password.isEmpty()

                    if (emailError || passwordError) {
                        message = when {
                            emailError && passwordError ->
                                "Please enter your email and password."
                            emailError ->
                                "Please enter your email address."
                            else ->
                                "Please enter your password."
                        }
                    } else if (
                        !Patterns.EMAIL_ADDRESS
                            .matcher(cleanEmail)
                            .matches()
                    ) {
                        emailError = true
                        message = "Please enter a valid email address."
                    } else {
                        emailError = false
                        passwordError = false
                        isLoading = true
                        message = ""

                        auth.signInWithEmailAndPassword(
                            cleanEmail,
                            password
                        )
                            .addOnCompleteListener { task ->
                                if (!task.isSuccessful) {
                                    isLoading = false
                                    // Firebase may not reveal which credential is incorrect,
                                    // so mark both fields and show a clear red error.
                                    emailError = true
                                    passwordError = true
                                    message =
                                        "Incorrect email or password. Please check your details and try again."
                                    return@addOnCompleteListener
                                }

                                val signedInUser = auth.currentUser
                                val uid = signedInUser?.uid
                                if (uid.isNullOrBlank()) {
                                    auth.signOut()
                                    isLoading = false
                                    emailError = true
                                    passwordError = true
                                    message = "We could not identify your account. Please try again."
                                    return@addOnCompleteListener
                                }

                                // Determine the dashboard from the trusted profile stored in Firestore.
                                FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(uid)
                                    .get()
                                    .addOnSuccessListener { profile ->
                                        if (!profile.exists()) {
                                            auth.signOut()
                                            isLoading = false
                                            emailError = true
                                            message = "Your CLMS profile is not set up. Please contact the administrator."
                                            return@addOnSuccessListener
                                        }

                                        val activeValue = profile.get("active")
                                        val isActive = when (activeValue) {
                                            is Boolean -> activeValue
                                            is String -> activeValue.equals("true", ignoreCase = true)
                                            else -> false
                                        }
                                        if (!isActive) {
                                            auth.signOut()
                                            isLoading = false
                                            emailError = true
                                            message = "Your CLMS account is inactive. Please contact the administrator."
                                            return@addOnSuccessListener
                                        }

                                        val rawRole = profile.getString("role")?.trim()
                                        val canonicalRole = when (rawRole?.lowercase()) {
                                            "administrator" -> "Administrator"
                                            "lab attendant" -> "Lab Attendant"
                                            "technician" -> "Technician"
                                            else -> null
                                        }

                                        if (canonicalRole == null) {
                                            auth.signOut()
                                            isLoading = false
                                            emailError = true
                                            message = "Your account does not have a valid CLMS role. Please contact the administrator."
                                        } else {
                                            isLoading = false
                                            message = ""
                                            emailError = false
                                            passwordError = false
                                            onLoginSuccess(canonicalRole)
                                        }
                                    }
                                    .addOnFailureListener { error ->
                                        auth.signOut()
                                        isLoading = false
                                        message = "Could not verify your CLMS profile. Check your internet connection or contact the administrator."
                                        emailError = true
                                    }
                            }
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = !isLoading
            ) {

                if (isLoading) {

                    Text("Logging in...")

                } else {

                    Text("LOGIN")
                }
            }


            Spacer(modifier = Modifier.height(10.dp))


            // FORGOT PASSWORD
            TextButton(
                onClick = {
                    showResetPassword = true
                    emailError = false
                    passwordError = false
                    message = ""
                }
            ) {
                Text("Forgot Password?")
            }

            TextButton(
                onClick = onForgotEmail
            ) {
                Text("Forgot Email?")
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (message.isNotBlank()) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


// --------------------------------------------------
// ACCESS DENIED FALLBACK
// --------------------------------------------------

@Composable
fun AccessDeniedScreen(onSignOut: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Access denied",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Your account is not allowed to open this screen. Sign out and log in again with your assigned CLMS account.")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("LOG OUT")
        }
    }
}


// --------------------------------------------------
// LAB ATTENDANT DASHBOARD
// --------------------------------------------------

@Composable
fun LabAttendantDashboardScreen(
    onReportFault: () -> Unit,
    onLinkPhone: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F7FA))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "CLMS",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Lab Attendant Dashboard",
            style = MaterialTheme.typography.titleMedium
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Welcome, Lab Attendant",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Use this dashboard to report faulty computers and equipment in your laboratory.")
            }
        }
        Button(
            onClick = onReportFault,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("REPORT FAULTY EQUIPMENT")
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Your responsibilities", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Report equipment faults clearly.\n" +
                            "• Include the computer or asset number.\n" +
                            "• Wait for the technician to handle the repair."
                )
            }
        }
        TextButton(onClick = onLinkPhone, modifier = Modifier.fillMaxWidth()) {
            Text("Set up recovery phone")
        }
        TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("LOG OUT")
        }
    }
}


// --------------------------------------------------
// TECHNICIAN DASHBOARD
// --------------------------------------------------

@Composable
fun TechnicianDashboardScreen(
    onLinkPhone: () -> Unit,
    onSignOut: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F7FA))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "CLMS",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Technician Dashboard",
            style = MaterialTheme.typography.titleMedium
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Welcome, Technician",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("This area is reserved for your assigned maintenance tasks and repair updates.")
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Repair tasks", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("The repair-task list and repair-completion form will be connected to Firestore in the next stage. No tasks are loaded yet.")
            }
        }
        TextButton(onClick = onLinkPhone, modifier = Modifier.fillMaxWidth()) {
            Text("Set up recovery phone")
        }
        TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
            Text("LOG OUT")
        }
    }
}


// --------------------------------------------------
// RESET PASSWORD SCREEN
// --------------------------------------------------

@Composable
fun ResetPasswordScreen(
    auth: FirebaseAuth,
    onBackToLogin: () -> Unit
) {

    var email by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

    var emailSent by remember { mutableStateOf(false) }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Reset Your Password",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(15.dp))


        if (!emailSent) {

            Text(
                text =
                    "Enter your registered email address and " +
                            "we will send you a secure password reset link."
            )

            Spacer(modifier = Modifier.height(25.dp))


            // EMAIL
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },
                label = {
                    Text("Email")
                },
                modifier = Modifier.fillMaxWidth(),

                enabled = !isLoading
            )

            Spacer(modifier = Modifier.height(20.dp))


            // SEND RESET LINK
            Button(
                onClick = {

                    val cleanEmail = email.trim()

                    if (cleanEmail.isEmpty()) {

                        message =
                            "Please enter your email address."

                    } else if (
                        !Patterns.EMAIL_ADDRESS
                            .matcher(cleanEmail)
                            .matches()
                    ) {

                        message =
                            "Please enter a valid email address."

                    } else {

                        isLoading = true
                        message = ""

                        auth.sendPasswordResetEmail(
                            cleanEmail
                        )
                            .addOnCompleteListener { task ->

                                isLoading = false

                                if (task.isSuccessful) {

                                    emailSent = true

                                    message =
                                        "Password reset email sent."

                                } else {

                                    message =
                                        task.exception?.message
                                            ?: "Could not send reset email."
                                }
                            }
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                enabled = !isLoading
            ) {

                if (isLoading) {

                    Text("Sending...")

                } else {

                    Text("SEND RESET LINK")
                }
            }


            Spacer(modifier = Modifier.height(15.dp))


            TextButton(
                onClick = {
                    onBackToLogin()
                }
            ) {

                Text("Back to Login")
            }


            Spacer(modifier = Modifier.height(10.dp))


            Text(
                text = message
            )

        } else {

            // SUCCESS MESSAGE

            Text(
                text = "✓ Reset Link Sent",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text =
                    "We have sent a password reset link to:"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = email
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text =
                    "Check your email inbox and follow the " +
                            "CLMS password reset link to create a new password."
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text =
                    "If you don't see the email, check your Spam or Junk folder."
            )

            Spacer(modifier = Modifier.height(25.dp))

            Button(
                onClick = {
                    onBackToLogin()
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text("BACK TO LOGIN")
            }
        }
    }
}


// --------------------------------------------------
// DASHBOARD
// --------------------------------------------------

// --------------------------------------------------
// ADMINISTRATOR DASHBOARD
// --------------------------------------------------

@Composable
fun DashboardScreen(
    onReportFault: () -> Unit,
    onAddEquipment: () -> Unit,
    onLinkPhone: () -> Unit,
    onManageUsers: () -> Unit,
    onSignOut: () -> Unit
) {

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // --------------------------------------------------
        // TOP HEADER
        // --------------------------------------------------

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {
                        // Menu will be added later
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = "Menu"
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "CLMS",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Administrator Dashboard",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                IconButton(
                    onClick = {
                        // Notifications will be added later
                    }
                ) {

                    Icon(
                        imageVector = Icons.Filled.Notifications,
                        contentDescription = "Notifications"
                    )
                }

                IconButton(
                    onClick = onLinkPhone
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Set up recovery phone"
                    )
                }
            }
        }


        item {
            TextButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("LOG OUT")
            }
        }

        // --------------------------------------------------
        // WELCOME
        // --------------------------------------------------

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "Welcome, Administrator 👋",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text = "Monitor laboratories, equipment, faults and maintenance activities from one place."
                    )
                }
            }
        }


        // --------------------------------------------------
        // STATISTICS TITLE
        // --------------------------------------------------

        item {

            Text(
                text = "Equipment Overview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }


        // --------------------------------------------------
        // STATISTICS CARDS
        // --------------------------------------------------

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                DashboardStatCard(
                    title = "Total Labs",
                    value = "3",
                    icon = Icons.Filled.Computer,
                    modifier = Modifier.weight(1f)
                )

                DashboardStatCard(
                    title = "Equipment",
                    value = "120",
                    icon = Icons.Filled.Computer,
                    modifier = Modifier.weight(1f)
                )
            }
        }


        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                DashboardStatCard(
                    title = "Working",
                    value = "94",
                    icon = Icons.Filled.CheckCircle,
                    modifier = Modifier.weight(1f)
                )

                DashboardStatCard(
                    title = "Faulty",
                    value = "15",
                    icon = Icons.Filled.Warning,
                    modifier = Modifier.weight(1f)
                )
            }
        }


        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                DashboardStatCard(
                    title = "Under Repair",
                    value = "8",
                    icon = Icons.Filled.Build,
                    modifier = Modifier.weight(1f)
                )

                DashboardStatCard(
                    title = "Retired",
                    value = "3",
                    icon = Icons.Filled.Computer,
                    modifier = Modifier.weight(1f)
                )
            }
        }


        // --------------------------------------------------
        // PIE CHART
        // --------------------------------------------------

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "Equipment Condition",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    EquipmentPieChart()

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )

                    EquipmentLegend()
                }
            }
        }


        // --------------------------------------------------
        // NOTIFICATIONS
        // --------------------------------------------------

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = null
                        )

                        Spacer(
                            modifier = Modifier.width(10.dp)
                        )

                        Text(
                            text = "Recent Notifications",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    NotificationRow(
                        title = "New Fault Report",
                        message = "PC-023 in Lab 2 has been reported faulty.",
                        icon = Icons.Filled.Warning
                    )

                    NotificationRow(
                        title = "Repair Completed",
                        message = "PC-014 has been repaired by the technician.",
                        icon = Icons.Filled.CheckCircle
                    )

                    NotificationRow(
                        title = "Maintenance Request",
                        message = "PC-031 is waiting for technician assignment.",
                        icon = Icons.Filled.Build
                    )
                }
            }
        }


        // --------------------------------------------------
        // LABORATORIES
        // --------------------------------------------------

        item {

            Text(
                text = "Laboratory Overview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }


        item {

            LabOverviewCard(
                labName = "Lab 1",
                computers = "40",
                faulty = "4"
            )
        }


        item {

            LabOverviewCard(
                labName = "Lab 2",
                computers = "40",
                faulty = "7"
            )
        }


        item {

            LabOverviewCard(
                labName = "Lab 3",
                computers = "40",
                faulty = "4"
            )
        }


        // --------------------------------------------------
        // QUICK ACTIONS
        // --------------------------------------------------

        item {

            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }


        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                QuickActionCard(
                    title = "Add Equipment",
                    icon = Icons.Filled.Add,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onAddEquipment()
                    }
                )

                QuickActionCard(
                    title = "Fault Reports",
                    icon = Icons.Filled.Warning,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onReportFault()
                    }
                )
            }
        }


        item {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                QuickActionCard(
                    title = "Technicians",
                    icon = Icons.Filled.People,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        // Technician screen later
                    }
                )

                QuickActionCard(
                    title = "Users",
                    icon = Icons.Filled.Group,
                    modifier = Modifier.weight(1f),
                    onClick = onManageUsers
                )
            }
        }


        // --------------------------------------------------
        // REPORTS
        // --------------------------------------------------

        item {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Filled.Report,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(12.dp)
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Reports",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Generate equipment and maintenance reports."
                        )
                    }

                    TextButton(
                        onClick = {
                            // Reports screen later
                        }
                    ) {

                        Text("VIEW")
                    }
                }
            }
        }
    }
}


// --------------------------------------------------
// STATISTIC CARD
// --------------------------------------------------

@Composable
fun DashboardStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(15.dp)
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


// --------------------------------------------------
// EQUIPMENT PIE CHART
// --------------------------------------------------

@Composable
fun EquipmentPieChart() {

    val working = 94f
    val faulty = 15f
    val underRepair = 8f
    val retired = 3f

    val total =
        working +
                faulty +
                underRepair +
                retired

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        contentAlignment = Alignment.Center
    ) {

        Canvas(
            modifier = Modifier.size(190.dp)
        ) {

            val strokeWidth = 55f

            var startAngle = -90f

            val workingAngle =
                (working / total) * 360f

            val faultyAngle =
                (faulty / total) * 360f

            val repairAngle =
                (underRepair / total) * 360f

            val retiredAngle =
                (retired / total) * 360f

            drawArc(
                color = Color(0xFF4CAF50),
                startAngle = startAngle,
                sweepAngle = workingAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )

            startAngle += workingAngle

            drawArc(
                color = Color(0xFFE53935),
                startAngle = startAngle,
                sweepAngle = faultyAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )

            startAngle += faultyAngle

            drawArc(
                color = Color(0xFFFFA000),
                startAngle = startAngle,
                sweepAngle = repairAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )

            startAngle += repairAngle

            drawArc(
                color = Color(0xFF757575),
                startAngle = startAngle,
                sweepAngle = retiredAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
        }
    }
}


// --------------------------------------------------
// PIE CHART LEGEND
// --------------------------------------------------

@Composable
fun EquipmentLegend() {

    Column {

        LegendItem(
            color = Color(0xFF4CAF50),
            label = "Working — 94"
        )

        LegendItem(
            color = Color(0xFFE53935),
            label = "Faulty — 15"
        )

        LegendItem(
            color = Color(0xFFFFA000),
            label = "Under Repair — 8"
        )

        LegendItem(
            color = Color(0xFF757575),
            label = "Retired — 3"
        )
    }
}


@Composable
fun LegendItem(
    color: Color,
    label: String
) {

    Row(
        modifier = Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )

        Spacer(
            modifier = Modifier.width(10.dp)
        )

        Text(text = label)
    }
}


// --------------------------------------------------
// NOTIFICATION ROW
// --------------------------------------------------

@Composable
fun NotificationRow(
    title: String,
    message: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null
        )

        Spacer(
            modifier = Modifier.width(12.dp)
        )

        Column {

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}


// --------------------------------------------------
// LAB OVERVIEW CARD
// --------------------------------------------------

@Composable
fun LabOverviewCard(
    labName: String,
    computers: String,
    faulty: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Filled.Computer,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(12.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = labName,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$computers computers"
                )

                Text(
                    text = "$faulty faulty",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}


// --------------------------------------------------
// QUICK ACTION CARD
// --------------------------------------------------

@Composable
fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        onClick = onClick
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = title,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
// --------------------------------------------------
// REPORT FAULT SCREEN
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportFaultScreen(
    onBack: () -> Unit
) {

    var lab by remember { mutableStateOf("") }

    var computerNumber by remember {
        mutableStateOf("")
    }

    var problemType by remember {
        mutableStateOf("")
    }

    var description by remember {
        mutableStateOf("")
    }

    var priority by remember {
        mutableStateOf("")
    }


    var labExpanded by remember {
        mutableStateOf(false)
    }

    var problemExpanded by remember {
        mutableStateOf(false)
    }

    var priorityExpanded by remember {
        mutableStateOf(false)
    }


    var message by remember {
        mutableStateOf("")
    }


    val labs = listOf(
        "Lab 1",
        "Lab 2",
        "Lab 3"
    )

    val problemTypes = listOf(
        "Hardware",
        "Software",
        "Network",
        "Power"
    )

    val priorities = listOf(
        "Low",
        "Medium",
        "High"
    )


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Report a Fault",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))


        // LAB DROPDOWN
        ExposedDropdownMenuBox(
            expanded = labExpanded,

            onExpandedChange = {
                labExpanded = !labExpanded
            }
        ) {

            OutlinedTextField(
                value = lab,

                onValueChange = {},

                readOnly = true,

                label = {
                    Text("Lab")
                },

                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = labExpanded
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )


            ExposedDropdownMenu(
                expanded = labExpanded,

                onDismissRequest = {
                    labExpanded = false
                }
            ) {

                labs.forEach { selectedLab ->

                    DropdownMenuItem(

                        text = {
                            Text(selectedLab)
                        },

                        onClick = {

                            lab = selectedLab

                            labExpanded = false
                        }
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(12.dp))


        // COMPUTER NUMBER
        OutlinedTextField(
            value = computerNumber,

            onValueChange = {
                computerNumber = it
            },

            label = {
                Text("Computer Number")
            },

            modifier = Modifier.fillMaxWidth()
        )


        Spacer(modifier = Modifier.height(12.dp))


        // PROBLEM TYPE
        ExposedDropdownMenuBox(
            expanded = problemExpanded,

            onExpandedChange = {
                problemExpanded = !problemExpanded
            }
        ) {

            OutlinedTextField(
                value = problemType,

                onValueChange = {},

                readOnly = true,

                label = {
                    Text("Problem Type")
                },

                trailingIcon = {

                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = problemExpanded
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )


            ExposedDropdownMenu(
                expanded = problemExpanded,

                onDismissRequest = {
                    problemExpanded = false
                }
            ) {

                problemTypes.forEach { type ->

                    DropdownMenuItem(

                        text = {
                            Text(type)
                        },

                        onClick = {

                            problemType = type

                            problemExpanded = false
                        }
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(12.dp))


        // DESCRIPTION
        OutlinedTextField(

            value = description,

            onValueChange = {
                description = it
            },

            label = {
                Text("Describe the problem")
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )


        Spacer(modifier = Modifier.height(12.dp))


        // PRIORITY
        ExposedDropdownMenuBox(

            expanded = priorityExpanded,

            onExpandedChange = {
                priorityExpanded = !priorityExpanded
            }
        ) {

            OutlinedTextField(

                value = priority,

                onValueChange = {},

                readOnly = true,

                label = {
                    Text("Priority")
                },

                trailingIcon = {

                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = priorityExpanded
                    )
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )


            ExposedDropdownMenu(

                expanded = priorityExpanded,

                onDismissRequest = {
                    priorityExpanded = false
                }
            ) {

                priorities.forEach { selectedPriority ->

                    DropdownMenuItem(

                        text = {
                            Text(selectedPriority)
                        },

                        onClick = {

                            priority = selectedPriority

                            priorityExpanded = false
                        }
                    )
                }
            }
        }


        Spacer(modifier = Modifier.height(20.dp))


        // SUBMIT
        Button(

            onClick = {

                if (
                    lab.isNotEmpty() &&
                    computerNumber.isNotEmpty() &&
                    problemType.isNotEmpty() &&
                    description.isNotEmpty() &&
                    priority.isNotEmpty()
                ) {

                    message =
                        "Fault report submitted successfully!"

                } else {

                    message =
                        "Please fill in all fields."
                }
            },

            modifier = Modifier.fillMaxWidth()
        ) {

            Text("SUBMIT REPORT")
        }


        Spacer(modifier = Modifier.height(10.dp))


        Text(
            text = message
        )


        Spacer(modifier = Modifier.height(10.dp))


        TextButton(
            onClick = {
                onBack()
            }
        ) {

            Text("Back to Dashboard")
        }
    }
}


// --------------------------------------------------
// ADD EQUIPMENT SCREEN
// --------------------------------------------------

@Composable
fun AddEquipmentScreen(
    onBack: () -> Unit
) {

    var equipmentName by remember { mutableStateOf("") }
    var assetNumber by remember { mutableStateOf("") }
    var equipmentType by remember { mutableStateOf("") }
    var lab by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Working") }
    var dateAcquired by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    var message by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }

    val db = FirebaseFirestore.getInstance()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Add New Equipment",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(text = "Enter the details of the equipment.")

        OutlinedTextField(
            value = equipmentName,
            onValueChange = { equipmentName = it },
            label = { Text("Equipment Name *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = assetNumber,
            onValueChange = { assetNumber = it.uppercase() },
            label = { Text("Asset Number *") },
            placeholder = { Text("e.g. PC-001") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = equipmentType,
            onValueChange = { equipmentType = it },
            label = { Text("Equipment Type *") },
            placeholder = { Text("Desktop, Monitor, Printer") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = lab,
            onValueChange = { lab = it },
            label = { Text("Laboratory *") },
            placeholder = { Text("e.g. Lab 1") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = serialNumber,
            onValueChange = { serialNumber = it },
            label = { Text("Serial Number") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = condition,
            onValueChange = { condition = it },
            label = { Text("Equipment Condition *") },
            placeholder = { Text("Working, Faulty, Under Repair, or Retired") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = dateAcquired,
            onValueChange = { dateAcquired = it },
            label = { Text("Date Acquired") },
            placeholder = { Text("e.g. 2026-10-09") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isSaving
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            enabled = !isSaving
        )

        Button(
            onClick = {
                val cleanAssetNumber = assetNumber.trim().uppercase()

                if (
                    equipmentName.isBlank() ||
                    cleanAssetNumber.isBlank() ||
                    equipmentType.isBlank() ||
                    lab.isBlank() ||
                    condition.isBlank()
                ) {
                    isSuccess = false
                    message = "Please fill in all required fields marked with *."
                } else {
                    isSaving = true
                    isSuccess = false
                    message = "Checking asset number..."

                    val equipmentRef = db.collection("equipment").document(cleanAssetNumber)

                    equipmentRef.get()
                        .addOnSuccessListener { document ->
                            if (document.exists()) {
                                isSaving = false
                                isSuccess = false
                                message = "This asset number is already registered. Use a different one."
                            } else {
                                val equipment = hashMapOf(
                                    "equipmentName" to equipmentName.trim(),
                                    "assetNumber" to cleanAssetNumber,
                                    "equipmentType" to equipmentType.trim(),
                                    "lab" to lab.trim(),
                                    "serialNumber" to serialNumber.trim(),
                                    "condition" to condition.trim(),
                                    "dateAcquired" to dateAcquired.trim(),
                                    "description" to description.trim(),
                                    "createdAtMillis" to System.currentTimeMillis()
                                )

                                equipmentRef.set(equipment)
                                    .addOnSuccessListener {
                                        isSaving = false
                                        isSuccess = true
                                        message = "Equipment saved successfully!"
                                        equipmentName = ""
                                        assetNumber = ""
                                        equipmentType = ""
                                        lab = ""
                                        serialNumber = ""
                                        condition = "Working"
                                        dateAcquired = ""
                                        description = ""
                                    }
                                    .addOnFailureListener { error ->
                                        isSaving = false
                                        isSuccess = false
                                        message = "Could not save equipment: ${error.localizedMessage ?: "Please try again."}"
                                    }
                            }
                        }
                        .addOnFailureListener { error ->
                            isSaving = false
                            isSuccess = false
                            message = "Could not check asset number: ${error.localizedMessage ?: "Please try again."}"
                        }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text(if (isSaving) "SAVING..." else "ADD EQUIPMENT")
        }

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = if (isSuccess) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
            )
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving
        ) {
            Text("Back to Dashboard")
        }
    }
}


// --------------------------------------------------
// FORGOT EMAIL: VERIFY PHONE, THEN SHOW THE LINKED EMAIL
// --------------------------------------------------

@Composable
fun ForgotEmailScreen(
    activity: Activity,
    onBackToLogin: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }

    var phoneNumber by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var verificationSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var recoveredEmail by remember { mutableStateOf<String?>(null) }

    fun completeRecovery(credential: PhoneAuthCredential) {
        isLoading = true
        message = "Verifying your phone number..."

        auth.signInWithCredential(credential)
            .addOnCompleteListener(activity) { task ->
                if (!task.isSuccessful) {
                    isLoading = false
                    message = task.exception?.localizedMessage
                        ?: "Verification failed. Check the code and try again."
                    return@addOnCompleteListener
                }

                val result = task.result
                val user = result?.user
                val isNewAccount = result?.additionalUserInfo?.isNewUser == true
                val email = user?.email

                if (isNewAccount) {
                    // Do not leave a separate phone-only account behind during email recovery.
                    user?.delete()?.addOnCompleteListener(activity) {
                        auth.signOut()
                        isLoading = false
                        message = "This phone number is not linked to an existing CLMS account. Sign in with your email first, then open Settings to link your recovery phone."
                    } ?: run {
                        auth.signOut()
                        isLoading = false
                        message = "This phone number is not linked to an existing CLMS account. Sign in with your email first, then link your recovery phone in Settings."
                    }
                } else if (email.isNullOrBlank()) {
                    auth.signOut()
                    isLoading = false
                    message = "This phone number is verified, but the account has no email address linked to it. Please contact the CLMS administrator."
                } else {
                    // Keep the email locally for display, then sign out so the user returns to normal login.
                    recoveredEmail = email
                    auth.signOut()
                    isLoading = false
                    verificationSent = false
                    message = "Phone number verified. Your registered email address is:"
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Recover Your Email",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Enter the phone number already linked to your CLMS account. We will ask Firebase to verify it with an SMS code."
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (recoveredEmail == null) {
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Registered phone number") },
                placeholder = { Text("+2567XXXXXXXX") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isLoading && !verificationSent
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!verificationSent) {
                Button(
                    onClick = {
                        val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' }
                        if (!cleanPhone.startsWith("+") || cleanPhone.count { it.isDigit() } < 8) {
                            message = "Enter the phone number in international format, including + and the country code."
                        } else {
                            isLoading = true
                            message = "Requesting verification code..."

                            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                    completeRecovery(credential)
                                }

                                override fun onVerificationFailed(e: FirebaseException) {
                                    isLoading = false
                                    message = e.localizedMessage
                                        ?: "Phone verification failed. Check the number and try again."
                                }

                                override fun onCodeSent(
                                    id: String,
                                    token: PhoneAuthProvider.ForceResendingToken
                                ) {
                                    verificationId = id
                                    verificationSent = true
                                    isLoading = false
                                    message = "Code requested. For the Firebase test number, enter the test code you configured in Firebase Console."
                                }
                            }

                            val options = PhoneAuthOptions.newBuilder(auth)
                                .setPhoneNumber(cleanPhone)
                                .setTimeout(60L, TimeUnit.SECONDS)
                                .setActivity(activity)
                                .setCallbacks(callbacks)
                                .build()

                            PhoneAuthProvider.verifyPhoneNumber(options)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "REQUESTING CODE..." else "SEND VERIFICATION CODE")
                }
            } else {
                OutlinedTextField(
                    value = smsCode,
                    onValueChange = { smsCode = it.filter(Char::isDigit).take(6) },
                    label = { Text("SMS verification code") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isLoading
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val id = verificationId
                        if (id.isNullOrBlank() || smsCode.length != 6) {
                            message = "Enter the 6-digit verification code."
                        } else {
                            completeRecovery(PhoneAuthProvider.getCredential(id, smsCode))
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "VERIFYING..." else "VERIFY AND RECOVER EMAIL")
                }

                TextButton(
                    onClick = {
                        verificationSent = false
                        verificationId = null
                        smsCode = ""
                        message = ""
                    },
                    enabled = !isLoading
                ) {
                    Text("Use a different phone number")
                }
            }
        } else {
            Text(
                text = "Your registered email address is:",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = recoveredEmail.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Return to the login screen and use this email with your password.")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = if (recoveredEmail != null) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onBackToLogin,
            enabled = !isLoading
        ) {
            Text("Back to Login")
        }
    }
}


// --------------------------------------------------
// LINK A RECOVERY PHONE TO THE CURRENT EMAIL ACCOUNT
// --------------------------------------------------

@Composable
fun LinkRecoveryPhoneScreen(
    activity: Activity,
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }

    var phoneNumber by remember { mutableStateOf("") }
    var smsCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var verificationSent by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isLinked by remember { mutableStateOf(false) }

    val signedInUser = auth.currentUser

    fun linkPhoneCredential(credential: PhoneAuthCredential) {
        val user = auth.currentUser
        if (user == null) {
            isLoading = false
            message = "Your session has expired. Sign in with your email and password again, then link the phone number."
            return
        }

        isLoading = true
        message = "Linking recovery phone to ${user.email ?: "your account"}..."

        user.linkWithCredential(credential)
            .addOnCompleteListener(activity) { task ->
                isLoading = false
                if (task.isSuccessful) {
                    isLinked = true
                    verificationSent = false
                    message = "Recovery phone linked successfully. You can now use Forgot Email? on the login screen."
                } else {
                    message = task.exception?.localizedMessage
                        ?: "Could not link this phone number. It may already be linked to another account."
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Set Up Recovery Phone",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (signedInUser == null) {
            Text("Please return to login and sign in with your existing email and password before linking a recovery phone.")
        } else {
            Text("Signed in account: ${signedInUser.email ?: "Email not available"}")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Link a phone number to this account. Later, that number can verify your identity if you forget your email.")

            Spacer(modifier = Modifier.height(20.dp))

            if (!isLinked) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Phone number") },
                    placeholder = { Text("+2567XXXXXXXX") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !isLoading && !verificationSent
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (!verificationSent) {
                    Button(
                        onClick = {
                            val cleanPhone = phoneNumber.filter { it.isDigit() || it == '+' }
                            if (!cleanPhone.startsWith("+") || cleanPhone.count { it.isDigit() } < 8) {
                                message = "Enter the phone number in international format, including + and the country code."
                            } else {
                                isLoading = true
                                message = "Requesting verification code..."

                                val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                                        linkPhoneCredential(credential)
                                    }

                                    override fun onVerificationFailed(e: FirebaseException) {
                                        isLoading = false
                                        message = e.localizedMessage
                                            ?: "Phone verification failed. Check the number and try again."
                                    }

                                    override fun onCodeSent(
                                        id: String,
                                        token: PhoneAuthProvider.ForceResendingToken
                                    ) {
                                        verificationId = id
                                        verificationSent = true
                                        isLoading = false
                                        message = "Code requested. For the Firebase test number, enter the test code you configured in Firebase Console."
                                    }
                                }

                                val options = PhoneAuthOptions.newBuilder(auth)
                                    .setPhoneNumber(cleanPhone)
                                    .setTimeout(60L, TimeUnit.SECONDS)
                                    .setActivity(activity)
                                    .setCallbacks(callbacks)
                                    .build()

                                PhoneAuthProvider.verifyPhoneNumber(options)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Text(if (isLoading) "REQUESTING CODE..." else "SEND VERIFICATION CODE")
                    }
                } else {
                    OutlinedTextField(
                        value = smsCode,
                        onValueChange = { smsCode = it.filter(Char::isDigit).take(6) },
                        label = { Text("SMS verification code") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isLoading
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val id = verificationId
                            if (id.isNullOrBlank() || smsCode.length != 6) {
                                message = "Enter the 6-digit verification code."
                            } else {
                                linkPhoneCredential(PhoneAuthProvider.getCredential(id, smsCode))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        Text(if (isLoading) "LINKING..." else "VERIFY AND LINK PHONE")
                    }

                    TextButton(
                        onClick = {
                            verificationSent = false
                            verificationId = null
                            smsCode = ""
                            message = ""
                        },
                        enabled = !isLoading
                    ) {
                        Text("Use a different phone number")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (message.isNotBlank()) {
            Text(
                text = message,
                color = if (isLinked) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onBack,
            enabled = !isLoading
        ) {
            Text("Back to Dashboard")
        }
    }
}


// --------------------------------------------------
// USER MANAGEMENT AND REGISTRATION
// --------------------------------------------------

data class ClmsUserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: String = "Lab Attendant"
)

private const val CLMS_SECONDARY_AUTH_APP = "CLMSUserRegistration"

private fun getClmsSecondaryAuth(context: Context): FirebaseAuth {
    val secondaryApp = try {
        FirebaseApp.getInstance(CLMS_SECONDARY_AUTH_APP)
    } catch (e: IllegalStateException) {
        FirebaseApp.initializeApp(
            context.applicationContext,
            FirebaseApp.getInstance().options,
            CLMS_SECONDARY_AUTH_APP
        ) ?: throw IllegalStateException("Could not initialize Firebase for user registration.")
    }
    return FirebaseAuth.getInstance(secondaryApp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    activity: Activity,
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val secondaryAuth = remember { getClmsSecondaryAuth(activity) }
    val currentUser = auth.currentUser

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var temporaryPassword by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Lab Attendant") }
    var roleMenuExpanded by remember { mutableStateOf(false) }

    var isAdmin by remember { mutableStateOf(false) }
    var isCheckingPermission by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var isLoadingUsers by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("") }
    var messageIsSuccess by remember { mutableStateOf(false) }
    var users by remember { mutableStateOf<List<ClmsUserProfile>>(emptyList()) }
    var reloadUsers by remember { mutableStateOf(0) }

    LaunchedEffect(currentUser?.uid, reloadUsers) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            isAdmin = false
            isCheckingPermission = false
            isLoadingUsers = false
            message = "Please sign in before opening User Management."
        } else {
            isCheckingPermission = true
            isLoadingUsers = true
            db.collection("users").document(uid).get()
                .addOnSuccessListener { profile ->
                    isAdmin = profile.getString("role") == "Administrator"
                    isCheckingPermission = false
                    if (!isAdmin) {
                        isLoadingUsers = false
                        message = "Only an authorized Administrator can register and view users. Set up your administrator profile in Firestore first."
                    } else {
                        db.collection("users").get()
                            .addOnSuccessListener { result ->
                                users = result.documents.map { doc ->
                                    ClmsUserProfile(
                                        uid = doc.id,
                                        fullName = doc.getString("fullName") ?: "",
                                        email = doc.getString("email") ?: "",
                                        phoneNumber = doc.getString("phoneNumber") ?: "",
                                        role = doc.getString("role") ?: "Unassigned"
                                    )
                                }.sortedBy { it.fullName.lowercase() }
                                isLoadingUsers = false
                            }
                            .addOnFailureListener { error ->
                                isLoadingUsers = false
                                message = "Could not load users: ${error.localizedMessage ?: "Please check Firestore rules."}"
                                messageIsSuccess = false
                            }
                    }
                }
                .addOnFailureListener { error ->
                    isAdmin = false
                    isCheckingPermission = false
                    isLoadingUsers = false
                    message = "Could not check administrator access: ${error.localizedMessage ?: "Check Firestore rules."}"
                    messageIsSuccess = false
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F7FA))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "User Management",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text("Register CLMS lab attendants and technicians, then view their account profiles.")

        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Dashboard")
        }

        if (isCheckingPermission) {
            Text("Checking administrator permissions...")
        } else if (!isAdmin) {
            Text(
                text = message.ifBlank { "Only an authorized Administrator can use this screen." },
                color = MaterialTheme.colorScheme.error
            )
            Text("Before using this screen, create a users document for your own account in Firestore with role set to Administrator and publish the user-management security rules.")
        } else {
            Text(
                text = "Register New User",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; message = "" },
                label = { Text("Full name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.trim(); message = "" },
                label = { Text("Email address *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it; message = "" },
                label = { Text("Phone number") },
                placeholder = { Text("e.g. +2567XXXXXXXX") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !isSaving
            )
            Text(
                text = "The phone number is saved as contact information. The user must verify/link it separately before it can be used for account recovery.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedTextField(
                value = temporaryPassword,
                onValueChange = { temporaryPassword = it; message = "" },
                label = { Text("Temporary password * (at least 6 characters)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                enabled = !isSaving
            )

            ExposedDropdownMenuBox(
                expanded = roleMenuExpanded,
                onExpandedChange = { if (!isSaving) roleMenuExpanded = !roleMenuExpanded }
            ) {
                OutlinedTextField(
                    value = selectedRole,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("User role *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleMenuExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    enabled = !isSaving
                )
                ExposedDropdownMenu(
                    expanded = roleMenuExpanded,
                    onDismissRequest = { roleMenuExpanded = false }
                ) {
                    listOf("Lab Attendant", "Technician").forEach { role ->
                        DropdownMenuItem(
                            text = { Text(role) },
                            onClick = {
                                selectedRole = role
                                roleMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val cleanName = fullName.trim()
                    val cleanEmail = email.trim()
                    val cleanPhone = phoneNumber.trim()
                    when {
                        cleanName.isBlank() -> {
                            message = "Please enter the user's full name."
                            messageIsSuccess = false
                        }
                        !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                            message = "Please enter a valid email address."
                            messageIsSuccess = false
                        }
                        temporaryPassword.length < 6 -> {
                            message = "The temporary password must contain at least 6 characters."
                            messageIsSuccess = false
                        }
                        cleanPhone.isNotBlank() && !cleanPhone.startsWith("+") -> {
                            message = "Enter the phone number in international format, for example +256..."
                            messageIsSuccess = false
                        }
                        else -> {
                            isSaving = true
                            message = "Creating user account..."
                            messageIsSuccess = false

                            // A separate FirebaseApp prevents the new user's creation from signing out the administrator.
                            secondaryAuth.createUserWithEmailAndPassword(cleanEmail, temporaryPassword)
                                .addOnCompleteListener(activity) { createTask ->
                                    if (!createTask.isSuccessful) {
                                        isSaving = false
                                        message = createTask.exception?.localizedMessage
                                            ?: "Could not create the account. Check whether the email is already registered."
                                        messageIsSuccess = false
                                        secondaryAuth.signOut()
                                    } else {
                                        val createdUser = secondaryAuth.currentUser
                                        val newUid = createdUser?.uid
                                        if (newUid.isNullOrBlank()) {
                                            isSaving = false
                                            message = "The account was created, but its user ID could not be read. Contact the app developer before retrying."
                                            messageIsSuccess = false
                                            secondaryAuth.signOut()
                                        } else {
                                            val profile = hashMapOf(
                                                "uid" to newUid,
                                                "fullName" to cleanName,
                                                "email" to cleanEmail,
                                                "phoneNumber" to cleanPhone,
                                                "role" to selectedRole,
                                                "active" to true,
                                                "createdAtMillis" to System.currentTimeMillis(),
                                                "createdByUid" to (auth.currentUser?.uid ?: "")
                                            )
                                            db.collection("users").document(newUid).set(profile)
                                                .addOnSuccessListener {
                                                    secondaryAuth.signOut()
                                                    isSaving = false
                                                    fullName = ""
                                                    email = ""
                                                    phoneNumber = ""
                                                    temporaryPassword = ""
                                                    selectedRole = "Lab Attendant"
                                                    message = "User registered successfully. Give the user their temporary password securely."
                                                    messageIsSuccess = true
                                                    reloadUsers++
                                                }
                                                .addOnFailureListener { error ->
                                                    // Avoid leaving a half-created Auth user if the profile could not be saved.
                                                    createdUser.delete().addOnCompleteListener(activity) {
                                                        secondaryAuth.signOut()
                                                        isSaving = false
                                                        message = "Could not save the user profile: ${error.localizedMessage ?: "Check Firestore rules."} The new authentication account was rolled back where possible."
                                                        messageIsSuccess = false
                                                    }
                                                }
                                        }
                                    }
                                }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                Text(if (isSaving) "REGISTERING USER..." else "REGISTER USER")
            }

            if (message.isNotBlank()) {
                Text(
                    text = message,
                    color = if (messageIsSuccess) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Registered Users",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { reloadUsers++ },
                    enabled = !isSaving && !isLoadingUsers
                ) { Text("Refresh") }
            }

            if (isLoadingUsers) {
                Text("Loading users...")
            } else if (users.isEmpty()) {
                Text("No user profiles have been registered yet.")
            } else {
                users.forEach { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(user.fullName.ifBlank { "Name not provided" }, fontWeight = FontWeight.Bold)
                            Text(user.email)
                            if (user.phoneNumber.isNotBlank()) Text("Phone: ${user.phoneNumber}")
                            Text("Role: ${user.role}")
                            if (user.uid == currentUser?.uid) Text("Your account")
                        }
                    }
                }
            }
        }
    }
}