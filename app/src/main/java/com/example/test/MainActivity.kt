package com.example.test

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.io.OutputStreamWriter

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Scaffold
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
                            onViewReports = { currentScreen = "reports" },
                            onOpenNotes = { currentScreen = "notes" },
                            onOpenLabs = { currentScreen = "labs" },
                            onOpenNotifications = { currentScreen = "notifications" },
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
                            onOpenNotes = { currentScreen = "notes" },
                            onOpenNotifications = { currentScreen = "notifications" },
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
                            onOpenNotes = { currentScreen = "notes" },
                            onOpenNotifications = { currentScreen = "notifications" },
                            onSignOut = { signOutToLogin() }
                        )
                    } else {
                        AccessDeniedScreen(onSignOut = { signOutToLogin() })
                    }
                }

                "notes" -> {
                    NotesDashboardScreen(onBack = { returnToRoleDashboard() })
                }

                "labs" -> {
                    LabsManagementScreen(onBack = { returnToRoleDashboard() })
                }

                "notifications" -> {
                    NotificationsScreen(onBack = { returnToRoleDashboard() })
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

                "reports" -> {
                    if (currentRole.equals("Administrator", ignoreCase = true)) {
                        AdminReportsScreen(onBack = { returnToRoleDashboard() })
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

                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),

                enabled = !isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {

                if (isLoading) {

                    Text("Logging in...")

                } else {

                    Text("LOGIN", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabAttendantDashboardScreen(
    onReportFault: () -> Unit,
    onLinkPhone: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser

    var userProfile by remember { mutableStateOf<ClmsUserProfile?>(null) }
    var reports by remember { mutableStateOf<List<FaultReport>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf("All") }
    var selectedReportForDetail by remember { mutableStateOf<FaultReport?>(null) }
    var menuExpanded by remember { mutableStateOf(false) }
    var unreadCount by remember { mutableStateOf(0) }

    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        var reg: com.google.firebase.firestore.ListenerRegistration? = null
        if (uid != null) {
            reg = db.collection("notifications")
                .whereEqualTo("recipientUid", uid)
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        unreadCount = snap.size()
                    }
                }
        }
        onDispose { reg?.remove() }
    }

    // Fetch Attendant User Profile
    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid != null) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        userProfile = ClmsUserProfile(
                            uid = doc.id,
                            fullName = doc.getString("fullName") ?: "",
                            email = doc.getString("email") ?: currentUser.email ?: "",
                            phoneNumber = doc.getString("phoneNumber") ?: "",
                            role = doc.getString("role") ?: "Lab Attendant"
                        )
                    }
                }
        }
    }

    // Real-time Snapshot Listener for Fault Reports
    DisposableEffect(Unit) {
        val listener = db.collection("fault_reports")
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.map { doc -> FaultReport.fromDocument(doc) }
                        .sortedByDescending { it.reportedDate }
                    reports = list
                }
                isLoading = false
            }
        onDispose { listener.remove() }
    }

    val attendantUid = currentUser?.uid ?: ""
    val attendantReports = reports.filter {
        attendantUid.isBlank() || it.reportedByUid == attendantUid || it.reportedByEmail.equals(currentUser?.email, ignoreCase = true)
    }

    val displayReportsList = if (attendantReports.isNotEmpty()) attendantReports else reports

    val filteredReports = displayReportsList.filter { r ->
        val matchesSearch = r.computerLabel.contains(searchQuery, ignoreCase = true) ||
                r.lab.contains(searchQuery, ignoreCase = true) ||
                r.description.contains(searchQuery, ignoreCase = true) ||
                r.problemType.contains(searchQuery, ignoreCase = true)

        val matchesTab = when (selectedTab) {
            "Pending" -> r.status == FaultReportStatus.PENDING_ASSIGNMENT
            "In Progress" -> r.status == FaultReportStatus.IN_PROGRESS || r.status == FaultReportStatus.ASSIGNED || r.status == FaultReportStatus.PENDING_PARTS
            "Completed" -> r.status == FaultReportStatus.COMPLETED
            else -> true
        }

        matchesSearch && matchesTab
    }

    val totalCount = displayReportsList.size
    val pendingCount = displayReportsList.count { it.status == FaultReportStatus.PENDING_ASSIGNMENT }
    val inProgressCount = displayReportsList.count { it.status == FaultReportStatus.IN_PROGRESS || it.status == FaultReportStatus.ASSIGNED || it.status == FaultReportStatus.PENDING_PARTS }
    val completedCount = displayReportsList.count { it.status == FaultReportStatus.COMPLETED }

    Scaffold(
        bottomBar = {
            ClmsBottomNavBar(
                currentRole = "Lab Attendant",
                currentTab = "Home",
                onTabSelected = { tab ->
                    when (tab) {
                        "Home" -> {}
                        "Equipment" -> onReportFault()
                        "Report" -> onReportFault()
                        "Notifications" -> onOpenNotifications()
                        "Profile" -> onLinkPhone()
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F7FB))
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // TOP APP BAR WITH MENU
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(imageVector = Icons.Filled.Menu, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("My Notes & Vault") },
                            leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenNotes()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Setup Recovery Phone") },
                            leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onLinkPhone()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Log Out", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onSignOut()
                            }
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CLMS",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Laboratory Attendant Dashboard",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Box {
                    IconButton(onClick = onOpenNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge {
                                        Text(
                                            text = "$unreadCount",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = Color(0xFF142B4A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // WELCOME HEADER CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142B4A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "CLMS Laboratory Attendant",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome, ${userProfile?.fullName?.ifBlank { "Attendant" } ?: "Lab Attendant"} 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Report equipment faults, track maintenance progress, and view technician updates.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE8F5E9)
                    )
                }
            }
        }

        // METRICS STATS CARDS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardStatCard(
                    title = "Total Reported",
                    value = "$totalCount",
                    icon = Icons.Filled.Report,
                    containerColor = Color(0xFFEFF6FF), // Soft Blue
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Pending Assign",
                    value = "$pendingCount",
                    icon = Icons.Filled.Schedule,
                    containerColor = Color(0xFFFEFCE8), // Soft Amber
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
                    value = "$inProgressCount",
                    icon = Icons.Filled.Build,
                    containerColor = Color(0xFFF5F3FF), // Soft Purple
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Completed",
                    value = "$completedCount",
                    icon = Icons.Filled.CheckCircle,
                    containerColor = Color(0xFFF4F7FB), // Soft Green
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // PRIMARY ACTION BUTTON
        item {
            Button(
                onClick = onReportFault,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB), // Forest Green
                    contentColor = Color(0xFFEFF6FF)    // Soft Lime Light
                )
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color(0xFFEFF6FF))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "REPORT FAULTY EQUIPMENT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFFEFF6FF)
                )
            }
        }

        // SEARCH & TABS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Equipment, Lab or Problem...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Pending", "In Progress", "Completed").forEach { tab ->
                        FilterChip(
                            selected = (selectedTab == tab),
                            onClick = { selectedTab = tab },
                            label = { Text(tab, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        // REPORTS FEED TITLE
        item {
            Text(
                text = "Reported Equipment & Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // LIST OF REPORTS
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (filteredReports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Fault Reports Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Try a different search query." else "Click 'Report Faulty Equipment' above to log a new fault.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(filteredReports.size) { index ->
                val report = filteredReports[index]
                FaultReportItemCard(
                    report = report,
                    isTechnicianView = false,
                    onViewDetails = { selectedReportForDetail = report }
                )
            }
        }
    }
  }

    // DETAIL DIALOG
    selectedReportForDetail?.let { report ->
        ReportDetailDialog(
            report = report,
            onDismiss = { selectedReportForDetail = null }
        )
    }
}


// --------------------------------------------------
// TECHNICIAN DASHBOARD
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicianDashboardScreen(
    onLinkPhone: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser

    var userProfile by remember { mutableStateOf<ClmsUserProfile?>(null) }
    var reports by remember { mutableStateOf<List<FaultReport>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("My Assigned") }
    var selectedReportForWork by remember { mutableStateOf<FaultReport?>(null) }
    var selectedReportForDetail by remember { mutableStateOf<FaultReport?>(null) }
    var statusMessage by remember { mutableStateOf("") }
    var isSuccessMessage by remember { mutableStateOf(true) }
    var menuExpanded by remember { mutableStateOf(false) }
    var unreadCount by remember { mutableStateOf(0) }

    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        var reg: com.google.firebase.firestore.ListenerRegistration? = null
        if (uid != null) {
            reg = db.collection("notifications")
                .whereEqualTo("recipientUid", uid)
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        unreadCount = snap.size()
                    }
                }
        }
        onDispose { reg?.remove() }
    }

    // Fetch Technician User Profile
    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid != null) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        userProfile = ClmsUserProfile(
                            uid = doc.id,
                            fullName = doc.getString("fullName") ?: "",
                            email = doc.getString("email") ?: currentUser.email ?: "",
                            phoneNumber = doc.getString("phoneNumber") ?: "",
                            role = doc.getString("role") ?: "Technician"
                        )
                    }
                }
        }
    }

    // Snapshot Listener for Fault Reports
    DisposableEffect(Unit) {
        val listener = db.collection("fault_reports")
            .addSnapshotListener { snapshot, error ->
                if (snapshot != null) {
                    val list = snapshot.documents.map { doc -> FaultReport.fromDocument(doc) }
                        .sortedByDescending { it.reportedDate }
                    reports = list
                }
                isLoading = false
            }
        onDispose { listener.remove() }
    }

    val techUid = currentUser?.uid ?: ""
    val techName = userProfile?.fullName ?: ""

    val myAssignedReports = reports.filter { report ->
        (techUid.isNotBlank() && report.assignedTechnicianUid == techUid) ||
                (techName.isNotBlank() && report.assignedTechnicianName.equals(techName, ignoreCase = true)) ||
                report.status == FaultReportStatus.ASSIGNED ||
                report.status == FaultReportStatus.IN_PROGRESS ||
                report.status == FaultReportStatus.PENDING_PARTS
    }

    val displayReports = if (selectedFilter == "All Tasks") reports else (if (myAssignedReports.isNotEmpty()) myAssignedReports else reports)

    val filteredReports = displayReports.filter { report ->
        val matchesSearch = report.computerLabel.contains(searchQuery, ignoreCase = true) ||
                report.lab.contains(searchQuery, ignoreCase = true) ||
                report.description.contains(searchQuery, ignoreCase = true) ||
                report.problemType.contains(searchQuery, ignoreCase = true) ||
                report.problemIdentified.contains(searchQuery, ignoreCase = true) ||
                report.partsFixed.contains(searchQuery, ignoreCase = true)

        val matchesTab = when (selectedFilter) {
            "In Progress" -> report.status == FaultReportStatus.IN_PROGRESS || report.status == FaultReportStatus.ASSIGNED
            "Pending Parts" -> report.status == FaultReportStatus.PENDING_PARTS
            "Completed" -> report.status == FaultReportStatus.COMPLETED
            else -> true
        }

        matchesSearch && matchesTab
    }

    val assignedCount = myAssignedReports.size
    val activeCount = myAssignedReports.count { it.status == FaultReportStatus.IN_PROGRESS || it.status == FaultReportStatus.ASSIGNED }
    val pendingPartsCount = myAssignedReports.count { it.status == FaultReportStatus.PENDING_PARTS }
    val completedCount = myAssignedReports.count { it.status == FaultReportStatus.COMPLETED }

    Scaffold(
        bottomBar = {
            ClmsBottomNavBar(
                currentRole = "Technician",
                currentTab = "Home",
                onTabSelected = { tab ->
                    when (tab) {
                        "Home" -> {}
                        "Tasks" -> {}
                        "Repairs" -> {}
                        "Notifications" -> onOpenNotifications()
                        "Profile" -> onLinkPhone()
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F7FB))
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        // TOP APP BAR WITH MENU
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(imageVector = Icons.Filled.Menu, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("My Notes & Vault") },
                            leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenNotes()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Setup Recovery Phone") },
                            leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onLinkPhone()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Log Out", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onSignOut()
                            }
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CLMS",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Technician Workspace",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Box {
                    IconButton(onClick = onOpenNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge {
                                        Text(
                                            text = "$unreadCount",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = Color(0xFF142B4A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // WELCOME HEADER CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142B4A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "CLMS Technician Workspace",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF38BDF8),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome, ${userProfile?.fullName?.ifBlank { "Technician" } ?: "Technician"} 🛠️",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "View assigned equipment repair tasks, log identified problems, parts fixed/replaced, descriptions, and mark completed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE8F5E9)
                    )
                }
            }
        }

        // METRICS STAT CARDS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardStatCard(
                    title = "Assigned Tasks",
                    value = "$assignedCount",
                    icon = Icons.Filled.Build,
                    containerColor = Color(0xFFEFF6FF), // Soft Blue
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "In Progress",
                    value = "$activeCount",
                    icon = Icons.Filled.Schedule,
                    containerColor = Color(0xFFF5F3FF), // Soft Purple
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
                    title = "Pending Parts",
                    value = "$pendingPartsCount",
                    icon = Icons.Filled.Category,
                    containerColor = Color(0xFFFEFCE8), // Soft Amber
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Completed",
                    value = "$completedCount",
                    icon = Icons.Filled.CheckCircle,
                    containerColor = Color(0xFFF4F7FB), // Soft Green
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (statusMessage.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSuccessMessage) Color(0xFFEFF6FF) else Color(0xFFFEE2E2),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSuccessMessage) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (isSuccessMessage) Color(0xFF15803D) else Color(0xFFB91C1C)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = statusMessage,
                            color = if (isSuccessMessage) Color(0xFF166534) else Color(0xFF991B1B),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // SEARCH & FILTER TABS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search Task, Computer Label or Problem...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("My Assigned", "In Progress", "Pending Parts", "Completed", "All Tasks").forEach { filter ->
                        FilterChip(
                            selected = (selectedFilter == filter),
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Assigned Maintenance Tasks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (filteredReports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Maintenance Tasks Assigned",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty()) "Try adjusting your search criteria." else "Tasks assigned to you by the administrator will appear here.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(filteredReports.size) { index ->
                val report = filteredReports[index]
                FaultReportItemCard(
                    report = report,
                    isTechnicianView = true,
                    onWorkOnReport = { selectedReportForWork = report },
                    onViewDetails = { selectedReportForDetail = report }
                )
            }
        }
    }
  }

    // TECHNICIAN WORK DIALOG
    selectedReportForWork?.let { report ->
        TechnicianWorkDialog(
            report = report,
            onDismiss = { selectedReportForWork = null },
            onSubmitUpdate = { problemIdentified, partsFixed, computerLabel, repairNotes, completionDate, selectedStatus, repairPhotoUrls ->
                val updateMap = hashMapOf<String, Any>(
                    "computerLabel" to computerLabel.trim(),
                    "problemIdentified" to problemIdentified.trim(),
                    "partsFixed" to partsFixed.trim(),
                    "repairNotes" to repairNotes.trim(),
                    "status" to selectedStatus,
                    "updatedDate" to FaultReportStatus.getCurrentFormattedDate(),
                    "repairPhotoUrls" to repairPhotoUrls
                )

                if (completionDate.isNotBlank()) {
                    updateMap["completionDate"] = completionDate.trim()
                } else if (selectedStatus == FaultReportStatus.COMPLETED) {
                    updateMap["completionDate"] = FaultReportStatus.getCurrentFormattedDate()
                }

                db.collection("fault_reports").document(report.id)
                    .update(updateMap)
                    .addOnSuccessListener {
                        selectedReportForWork = null
                        statusMessage = "Repair log for ${computerLabel.trim()} updated successfully!"
                        isSuccessMessage = true
                    }
                    .addOnFailureListener { err ->
                        statusMessage = "Failed to update repair log: ${err.localizedMessage}"
                        isSuccessMessage = false
                    }
            }
        )
    }

    // DETAIL DIALOG
    selectedReportForDetail?.let { report ->
        ReportDetailDialog(
            report = report,
            onDismiss = { selectedReportForDetail = null }
        )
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
    onViewReports: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenLabs: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSignOut: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    var faultReports by remember { mutableStateOf<List<FaultReport>>(emptyList()) }
    var technicians by remember { mutableStateOf<List<ClmsUserProfile>>(emptyList()) }
    var selectedReportForAssign by remember { mutableStateOf<FaultReport?>(null) }
    var selectedReportForDetail by remember { mutableStateOf<FaultReport?>(null) }
    var assignStatusMessage by remember { mutableStateOf("") }

    var menuExpanded by remember { mutableStateOf(false) }
    var notificationsExpanded by remember { mutableStateOf(false) }

    // Real-time listener for fault reports
    DisposableEffect(Unit) {
        val listener = db.collection("fault_reports")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    faultReports = snapshot.documents.map { doc -> FaultReport.fromDocument(doc) }
                        .sortedByDescending { it.reportedDate }
                }
            }
        onDispose { listener.remove() }
    }

    // Load registered technicians
    LaunchedEffect(Unit) {
        db.collection("users").get()
            .addOnSuccessListener { result ->
                technicians = result.documents.mapNotNull { doc ->
                    val role = doc.getString("role") ?: ""
                    if (role.equals("Technician", ignoreCase = true)) {
                        ClmsUserProfile(
                            uid = doc.id,
                            fullName = doc.getString("fullName") ?: "",
                            email = doc.getString("email") ?: "",
                            phoneNumber = doc.getString("phoneNumber") ?: "",
                            role = "Technician"
                        )
                    } else null
                }
            }
    }

    val auth = remember { FirebaseAuth.getInstance() }
    val currentUser = auth.currentUser
    var unreadCount by remember { mutableStateOf(0) }
    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        var reg: com.google.firebase.firestore.ListenerRegistration? = null
        if (uid != null) {
            reg = db.collection("notifications")
                .whereEqualTo("recipientUid", uid)
                .whereEqualTo("isRead", false)
                .addSnapshotListener { snap, _ ->
                    if (snap != null) {
                        unreadCount = snap.size()
                    }
                }
        }
        onDispose { reg?.remove() }
    }

    val pendingCount = faultReports.count { it.status == FaultReportStatus.PENDING_ASSIGNMENT }
    val inProgressCount = faultReports.count { it.status == FaultReportStatus.IN_PROGRESS || it.status == FaultReportStatus.ASSIGNED }
    val completedCount = faultReports.count { it.status == FaultReportStatus.COMPLETED }

    Scaffold(
        bottomBar = {
            ClmsBottomNavBar(
                currentRole = "Administrator",
                currentTab = "Home",
                onTabSelected = { tab ->
                    when (tab) {
                        "Home" -> {}
                        "Labs" -> onOpenLabs()
                        "Equipment" -> onAddEquipment()
                        "Users" -> onManageUsers()
                        "More" -> onOpenNotes()
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF4F7FB))
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
        // TOP HEADER
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(imageVector = Icons.Filled.Menu, contentDescription = "Menu")
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Dashboard Overview") },
                            leadingIcon = { Icon(Icons.Filled.Computer, contentDescription = null) },
                            onClick = { menuExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Add Equipment") },
                            leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onAddEquipment()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Report Faulty Equipment") },
                            leadingIcon = { Icon(Icons.Filled.Warning, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onReportFault()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("User Management") },
                            leadingIcon = { Icon(Icons.Filled.Group, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onManageUsers()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("My Notes & Vault") },
                            leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenNotes()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Setup Recovery Phone") },
                            leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onLinkPhone()
                            }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Log Out", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(Icons.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onSignOut()
                            }
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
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

                Box {
                    IconButton(onClick = onOpenNotifications) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge {
                                        Text(
                                            text = "$unreadCount",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = Color(0xFF142B4A),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        // 4 STAT CARDS (Labs, Equipment, Faulty, Under Repair)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DashboardStatCard(
                    title = "Labs",
                    value = "3",
                    icon = Icons.Filled.Place,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Equipment",
                    value = "120",
                    icon = Icons.Filled.Computer,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Faulty",
                    value = "$pendingCount",
                    icon = Icons.Filled.Warning,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Under Repair",
                    value = "$inProgressCount",
                    icon = Icons.Filled.Build,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // CHARTS SECTION (Equipment Status & Labs Performance)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Equipment Status Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text("Equipment Status", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF142B4A))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(120.dp)) {
                            EquipmentPieChart()
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("78%", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF142B4A))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF4CAF50)))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Working", fontSize = 10.sp, color = Color(0xFF64748B))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFE53935)))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Faulty", fontSize = 10.sp, color = Color(0xFF64748B))
                            }
                        }
                    }
                }

                // Labs Performance Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text("Labs Performance", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF142B4A))
                        Spacer(modifier = Modifier.height(8.dp))
                        LabsPerformanceBarChart()
                    }
                }
            }
        }

        // QUICK MANAGEMENT
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Management",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onViewReports) {
                    Text("View All >", color = Color(0xFF2563EB), fontSize = 13.sp)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Add Equipment",
                    icon = Icons.Filled.Computer,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f),
                    onClick = onAddEquipment
                )
                QuickActionCard(
                    title = "Manage Users",
                    icon = Icons.Filled.Group,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f),
                    onClick = onManageUsers
                )
                QuickActionCard(
                    title = "View Reports",
                    icon = Icons.Filled.Assessment,
                    containerColor = Color.White,
                    modifier = Modifier.weight(1f),
                    onClick = onViewReports
                )
            }
        }

        // RECENT ACTIVITIES
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Activities",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onViewReports) {
                    Text("View All >", color = Color(0xFF2563EB), fontSize = 13.sp)
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                    }
                    Column {
                        Text(text = "Repair completed for #CLMS-005", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF142B4A))
                        Text(text = "1 hour ago", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                }
            }
        }

        // RECENT FAULT REPORTS & ASSIGNMENT SECTION
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fault Reports & Technician Assignment",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onReportFault) {
                    Text("+ New Report")
                }
            }
        }

        if (faultReports.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "No fault reports logged in system yet.",
                        modifier = Modifier.padding(20.dp),
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(faultReports.take(6).size) { index ->
                val report = faultReports[index]
                FaultReportItemCard(
                    report = report,
                    isAdminView = true,
                    onAssignTechnician = { selectedReportForAssign = report },
                    onViewDetails = { selectedReportForDetail = report }
                )
            }
        }
    }

    // ASSIGN TECHNICIAN DIALOG
    selectedReportForAssign?.let { report ->
        AssignTechnicianDialog(
            report = report,
            technicians = technicians,
            onDismiss = { selectedReportForAssign = null },
            onAssign = { techUid, techName ->
                db.collection("fault_reports").document(report.id)
                    .update(
                        mapOf(
                            "assignedTechnicianUid" to techUid,
                            "assignedTechnicianName" to techName,
                            "assignedDate" to FaultReportStatus.getCurrentFormattedDate(),
                            "status" to FaultReportStatus.ASSIGNED,
                            "updatedDate" to FaultReportStatus.getCurrentFormattedDate()
                        )
                    )
                    .addOnSuccessListener {
                        selectedReportForAssign = null
                        assignStatusMessage = "Assigned ${report.computerLabel} to Technician $techName successfully!"
                    }
            }
        )
    }

    // DETAIL DIALOG
    selectedReportForDetail?.let { report ->
        ReportDetailDialog(
            report = report,
            onDismiss = { selectedReportForDetail = null }
        )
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
    containerColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFECFDF5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color(0xFF2563EB), // Forest Green
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF38BDF8)) // Lime Green
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF142B4A) // Dark Green
            )

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B), // Slate Grey
                fontWeight = FontWeight.Medium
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
fun LabsPerformanceBarChart() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Bottom
    ) {
        LabBarColumn(labName = "Lab1", heightFraction = 0.8f, color = Color(0xFF2563EB))
        LabBarColumn(labName = "Lab2", heightFraction = 0.95f, color = Color(0xFF2563EB))
        LabBarColumn(labName = "Lab3", heightFraction = 0.7f, color = Color(0xFF2563EB))
    }
}

@Composable
fun LabBarColumn(labName: String, heightFraction: Float, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height((85 * heightFraction).dp)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = labName, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color(0xFF64748B))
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
    containerColor: Color = Color.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFECFDF5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF2563EB), // Forest Green
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF142B4A) // Dark Green
            )
        }
    }
}
// --------------------------------------------------
// REPORT FAULT SCREEN (PHOTOGRAPHIC FAULT REPORTING)
// --------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportFaultScreen(
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser

    var userProfile by remember { mutableStateOf<ClmsUserProfile?>(null) }
    var lab by remember { mutableStateOf("Lab 1") }
    var computerNumber by remember { mutableStateOf("") }
    var problemType by remember { mutableStateOf("Hardware problem") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("Medium") }
    var reportedDate by remember { mutableStateOf(FaultReportStatus.getCurrentFormattedDate()) }
    
    // Photograph Attachments (URIs)
    val photoUris = remember { mutableStateListOf<android.net.Uri>() }

    var labExpanded by remember { mutableStateOf(false) }
    var problemExpanded by remember { mutableStateOf(false) }
    var priorityExpanded by remember { mutableStateOf(false) }

    var isSubmitting by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }
    var generatedRefNumber by remember { mutableStateOf("") }

    val labs = listOf("Lab 1", "Lab 2", "Lab 3", "Hardware Lab", "Network Lab")
    val problemTypes = listOf("Hardware problem", "Software problem", "Network problem", "Power problem", "Unknown/Not sure")
    val priorities = listOf("Low", "Medium", "High", "Critical")

    val commonSymptoms = listOf(
        "Computer cannot start",
        "Computer displays an error message",
        "Screen is blank",
        "Computer is very slow",
        "Keyboard is not responding",
        "Mouse is not working",
        "No internet connection",
        "Computer keeps restarting",
        "Unusual noise from computer",
        "Physical damage",
        "Other/Not sure"
    )

    // Gallery Picker Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        photoUris.addAll(uris)
    }

    // Camera Capture Launcher
    var cameraImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val cameraIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK && cameraImageUri != null) {
            photoUris.add(cameraImageUri!!)
        }
    }

    val context = LocalContext.current

    // Fetch Attendant Profile
    LaunchedEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        if (uid != null) {
            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc.exists()) {
                        userProfile = ClmsUserProfile(
                            uid = doc.id,
                            fullName = doc.getString("fullName") ?: "",
                            email = doc.getString("email") ?: currentUser.email ?: "",
                            phoneNumber = doc.getString("phoneNumber") ?: "",
                            role = doc.getString("role") ?: "Lab Attendant"
                        )
                    }
                }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF4F7FB))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Photographic Fault Reporting",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                color = Color(0xFF142B4A)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Report Faulty Computer / Equipment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF142B4A)
                )

                if (message.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSuccess) Color(0xFFEFF6FF) else Color(0xFFFEF2F2),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = message,
                                color = if (isSuccess) Color(0xFF1E40AF) else Color(0xFFDC2626),
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                            if (generatedRefNumber.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Reference Number: $generatedRefNumber",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF142B4A),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Computer Label / Name
                OutlinedTextField(
                    value = computerNumber,
                    onValueChange = {
                        computerNumber = it
                        message = ""
                    },
                    label = { Text("Computer Label / Asset Tag (e.g. PC-LAB1-05)") },
                    leadingIcon = { Icon(Icons.Filled.Computer, contentDescription = null, tint = Color(0xFF2563EB)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Lab Dropdown
                ExposedDropdownMenuBox(
                    expanded = labExpanded,
                    onExpandedChange = { labExpanded = !labExpanded }
                ) {
                    OutlinedTextField(
                        value = lab,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Laboratory Room") },
                        leadingIcon = { Icon(Icons.Filled.Place, contentDescription = null, tint = Color(0xFF2563EB)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = labExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = labExpanded,
                        onDismissRequest = { labExpanded = false }
                    ) {
                        labs.forEach { selectedLab ->
                            DropdownMenuItem(
                                text = { Text(selectedLab) },
                                onClick = {
                                    lab = selectedLab
                                    labExpanded = false
                                }
                            )
                        }
                    }
                }

                // Problem Category / Type
                ExposedDropdownMenuBox(
                    expanded = problemExpanded,
                    onExpandedChange = { problemExpanded = !problemExpanded }
                ) {
                    OutlinedTextField(
                        value = problemType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fault Category") },
                        leadingIcon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFF2563EB)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = problemExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = problemExpanded,
                        onDismissRequest = { problemExpanded = false }
                    ) {
                        problemTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    problemType = type
                                    problemExpanded = false
                                }
                            )
                        }
                    }
                }

                // Priority Dropdown
                ExposedDropdownMenuBox(
                    expanded = priorityExpanded,
                    onExpandedChange = { priorityExpanded = !priorityExpanded }
                ) {
                    OutlinedTextField(
                        value = priority,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fault Priority Level") },
                        leadingIcon = { Icon(Icons.Filled.Schedule, contentDescription = null, tint = Color(0xFF2563EB)) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = priorityExpanded,
                        onDismissRequest = { priorityExpanded = false }
                    ) {
                        priorities.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p) },
                                onClick = {
                                    priority = p
                                    priorityExpanded = false
                                }
                            )
                        }
                    }
                }

                // Date
                OutlinedTextField(
                    value = reportedDate,
                    onValueChange = { reportedDate = it },
                    label = { Text("Date & Time Reported") },
                    leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color(0xFF2563EB)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // PHOTOGRAPH ATTACHMENTS SECTION
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Photograph Attachments (${photoUris.size} attached)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF142B4A)
                    )
                    Text(
                        text = "Take a photo of the computer, error messages, or physical damage to help technicians diagnose the issue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val photoFile = java.io.File(context.cacheDir, "fault_${System.currentTimeMillis()}.jpg")
                                    val uri = androidx.core.content.FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.fileprovider",
                                        photoFile
                                    )
                                    cameraImageUri = uri
                                    val intent = android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).apply {
                                        putExtra(android.provider.MediaStore.EXTRA_OUTPUT, uri)
                                    }
                                    val resolveInfos = context.packageManager.queryIntentActivities(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
                                    for (resolveInfo in resolveInfos) {
                                        val packageName = resolveInfo.activityInfo.packageName
                                        context.grantUriPermission(packageName, uri, android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    intent.addFlags(android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    cameraIntentLauncher.launch(intent)
                                } catch (e: Exception) {
                                    message = "Could not launch camera: ${e.localizedMessage}"
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                        ) {
                            Icon(Icons.Filled.Computer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Take Photo", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                galleryLauncher.launch("image/*")
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF142B4A))
                        ) {
                            Icon(Icons.Filled.Category, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Gallery", fontSize = 12.sp)
                        }
                    }

                    if (photoUris.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            photoUris.forEachIndexed { index, uri ->
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFE2E8F0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Photo ${index + 1}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF142B4A))
                                    IconButton(
                                        onClick = { photoUris.removeAt(index) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(24.dp)
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // INTELLIGENT FAULT DESCRIPTION ASSISTANCE (SYMPTOM CHIPS & AI HELPER)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Help Describe the Fault (Select Common Symptoms):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF142B4A)
                    )

                    // Wrap layout chips for symptoms
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        commonSymptoms.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { symptom ->
                                    val isSelected = description.contains(symptom, ignoreCase = true)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            description = if (isSelected) {
                                                description.replace(symptom, "").trim()
                                            } else {
                                                if (description.isBlank()) symptom else "$description; $symptom"
                                            }
                                        },
                                        label = { Text(symptom, fontSize = 11.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // AI Assistant Helper Button
                    OutlinedButton(
                        onClick = {
                            val detectedSummary = buildString {
                                append("Detected Fault Category: $problemType. ")
                                if (photoUris.isNotEmpty()) {
                                    append("(${photoUris.size} photograph(s) attached for technician visual verification). ")
                                }
                                if (description.isNotBlank()) {
                                    append("Symptoms noted: $description.")
                                } else {
                                    append("Computer requires technician inspection.")
                                }
                            }
                            description = detectedSummary
                            message = "✓ AI Assistant generated preliminary summary. Technician will verify."
                            isSuccess = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Assessment, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("🤖 AI Assistant: Summarize Symptoms & Photos", fontSize = 12.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Bold)
                    }
                }

                // Description Field
                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        message = ""
                    },
                    label = { Text("Fault Description / Additional Details") },
                    placeholder = { Text("Describe what is wrong, error messages, or physical issues...") },
                    leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null, tint = Color(0xFF2563EB)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                )

                // Submit Button
                Button(
                    onClick = {
                        val activeUser = auth.currentUser
                        if (activeUser == null) {
                            message = "You are not currently signed in. Please sign in to submit a fault report."
                            isSuccess = false
                        } else if (computerNumber.isBlank()) {
                            message = "Please enter the Computer Label / Asset Tag (e.g. PC-LAB1-05)."
                            isSuccess = false
                        } else if (description.isBlank()) {
                            message = "Please enter a description or select symptoms of the problem."
                            isSuccess = false
                        } else {
                            isSubmitting = true
                            message = ""

                            val refNum = "CLMS-FR-${java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.getDefault()).format(java.util.Date())}-${(1000..9999).random()}"
                            generatedRefNumber = refNum

                            val photoStringList = photoUris.map { it.toString() }
                            saveReportToFirestore(
                                db = db,
                                auth = auth,
                                userProfile = userProfile,
                                computerNumber = computerNumber,
                                lab = lab,
                                problemType = problemType,
                                description = description,
                                priority = priority,
                                reportedDate = reportedDate,
                                refNumber = refNum,
                                photoUrls = photoStringList,
                                onComplete = { success, msg ->
                                    isSubmitting = false
                                    isSuccess = success
                                    message = msg
                                    if (success) {
                                        computerNumber = ""
                                        description = ""
                                        photoUris.clear()
                                    }
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Submitting Report...")
                    } else {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SUBMIT PHOTOGRAPHIC FAULT REPORT", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// Helper function to save report to Firestore
fun saveReportToFirestore(
    db: FirebaseFirestore,
    auth: FirebaseAuth,
    userProfile: ClmsUserProfile?,
    computerNumber: String,
    lab: String,
    problemType: String,
    description: String,
    priority: String,
    reportedDate: String,
    refNumber: String,
    photoUrls: List<String>,
    onComplete: (Boolean, String) -> Unit
) {
    val activeUser = auth.currentUser
    val reportData = hashMapOf(
        "referenceNumber" to refNumber,
        "computerLabel" to computerNumber.trim(),
        "lab" to lab.trim(),
        "problemType" to problemType.trim(),
        "description" to description.trim(),
        "priority" to priority.trim(),
        "reportedBy" to (userProfile?.fullName?.ifBlank { null } ?: activeUser?.email ?: "Lab Attendant"),
        "reportedByEmail" to (activeUser?.email ?: ""),
        "reportedByUid" to (activeUser?.uid ?: ""),
        "reportedDate" to reportedDate.ifBlank { FaultReportStatus.getCurrentFormattedDate() },
        "status" to FaultReportStatus.PENDING_ASSIGNMENT,
        "assignedTechnicianUid" to "",
        "assignedTechnicianName" to "",
        "assignedDate" to "",
        "problemIdentified" to "",
        "partsFixed" to "",
        "repairNotes" to "",
        "completionDate" to "",
        "updatedDate" to FaultReportStatus.getCurrentFormattedDate(),
        "photoUrls" to photoUrls
    )

    db.collection("fault_reports")
        .add(reportData)
        .addOnSuccessListener {
            onComplete(true, "✓ Photographic fault report submitted successfully! Reference #: $refNumber. Notified Administrator.")
        }
        .addOnFailureListener { err ->
            val errText = err.localizedMessage ?: err.message ?: ""
            val msg = if (errText.contains("permission", ignoreCase = true) || errText.contains("PERMISSION_DENIED", ignoreCase = true)) {
                "Permission Denied: Firebase Firestore Security Rules denied access. Please update Firestore Rules in Firebase Console."
            } else {
                "Could not submit fault report: $errText"
            }
            onComplete(false, msg)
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
            .background(Color(0xFFF4F7FB))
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

// --------------------------------------------------
// ADMINISTRATOR REPORTS
// Reads the existing fault_reports collection and exports CSV.
// --------------------------------------------------

private data class AdminReportRow(
    val id: String,
    val computerLabel: String,
    val lab: String,
    val problemType: String,
    val description: String,
    val reportedBy: String,
    val reportedDate: String,
    val status: String,
    val technician: String,
    val problemIdentified: String,
    val partsFixed: String,
    val repairNotes: String,
    val completionDate: String
)

private fun csvEscape(value: String): String =
    "\"" + value.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\""


 