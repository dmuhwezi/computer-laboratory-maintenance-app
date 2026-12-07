package com.example.test

import android.content.Context
import android.widget.Toast
import java.io.FileOutputStream
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --------------------------------------------------
// DATA MODEL FOR EQUIPMENT INVENTORY
// --------------------------------------------------
data class EquipmentItem(
    val id: String = "",
    val equipmentName: String = "",
    val assetNumber: String = "",
    val equipmentType: String = "",
    val lab: String = "",
    val serialNumber: String = "",
    val condition: String = "Working", // Working, Faulty, Under Repair, Retired
    val dateAcquired: String = "",
    val description: String = ""
)

// --------------------------------------------------
// MAIN ADMIN REPORTS SCREEN
// --------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsScreen(
    onBack: () -> Unit
) {
    val db = remember { FirebaseFirestore.getInstance() }
    val context = LocalContext.current

    var selectedReportType by remember { mutableStateOf("Computer Status") }
    var selectedLabFilter by remember { mutableStateOf("All Labs") }
    var searchQuery by remember { mutableStateOf("") }

    var faultReports by remember { mutableStateOf<List<FaultReport>>(emptyList()) }
    var equipmentList by remember { mutableStateOf<List<EquipmentItem>>(emptyList()) }
    var usersList by remember { mutableStateOf<List<ClmsUserProfile>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var exportDialogContent by remember { mutableStateOf<String?>(null) }
    var exportDialogTitle by remember { mutableStateOf("") }

    val labOptions = listOf("All Labs", "Lab 1", "Lab 2", "Lab 3", "Hardware Lab", "Network Lab")
    val reportTypes = listOf(
        "Computer Status",
        "Lab Inventory",
        "Maintenance History",
        "Pending Maintenance",
        "Completed Maintenance",
        "User Activity"
    )

    // Load Data Realtime from Firestore
    DisposableEffect(Unit) {
        val listenerFaults = db.collection("fault_reports")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    faultReports = snapshot.documents.map { doc -> FaultReport.fromDocument(doc) }
                        .sortedByDescending { it.reportedDate }
                }
                isLoading = false
            }

        val listenerEquipment = db.collection("equipment")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    equipmentList = snapshot.documents.map { doc ->
                        EquipmentItem(
                            id = doc.id,
                            equipmentName = doc.getString("equipmentName") ?: "",
                            assetNumber = doc.getString("assetNumber") ?: doc.getString("assetTag") ?: doc.id,
                            equipmentType = doc.getString("equipmentType") ?: "Computer",
                            lab = doc.getString("lab") ?: "Unassigned",
                            serialNumber = doc.getString("serialNumber") ?: "",
                            condition = doc.getString("condition") ?: "Working",
                            dateAcquired = doc.getString("dateAcquired") ?: "",
                            description = doc.getString("description") ?: ""
                        )
                    }
                }
            }

        db.collection("users").get()
            .addOnSuccessListener { snapshot ->
                usersList = snapshot.documents.map { doc ->
                    ClmsUserProfile(
                        uid = doc.id,
                        fullName = doc.getString("fullName") ?: "",
                        email = doc.getString("email") ?: "",
                        phoneNumber = doc.getString("phoneNumber") ?: "",
                        role = doc.getString("role") ?: "Unassigned"
                    )
                }
            }

        onDispose {
            listenerFaults.remove()
            listenerEquipment.remove()
        }
    }

    // Filter Logic
    val filteredFaults = faultReports.filter { r ->
        val matchesLab = selectedLabFilter == "All Labs" || r.lab.equals(selectedLabFilter, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                r.computerLabel.contains(searchQuery, ignoreCase = true) ||
                r.description.contains(searchQuery, ignoreCase = true) ||
                r.assignedTechnicianName.contains(searchQuery, ignoreCase = true) ||
                r.problemIdentified.contains(searchQuery, ignoreCase = true) ||
                r.partsFixed.contains(searchQuery, ignoreCase = true)
        matchesLab && matchesSearch
    }

    val filteredEquipment = equipmentList.filter { e ->
        val matchesLab = selectedLabFilter == "All Labs" || e.lab.equals(selectedLabFilter, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                e.equipmentName.contains(searchQuery, ignoreCase = true) ||
                e.assetNumber.contains(searchQuery, ignoreCase = true) ||
                e.serialNumber.contains(searchQuery, ignoreCase = true)
        matchesLab && matchesSearch
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP APP BAR / BANNER
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142B4A)), // Dark Green
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "University Maintenance Reports",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF38BDF8), // Lime Green
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Analytics & Reports Center",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Generate itemized equipment status, laboratory inventory, maintenance logs, and user productivity summaries.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE8F5E9)
                    )
                }
            }
        }

        // REPORT TYPE SELECTOR CHIPS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select Report Type:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF142B4A)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    reportTypes.forEach { type ->
                        FilterChip(
                            selected = (selectedReportType == type),
                            onClick = { selectedReportType = type },
                            label = { Text(type, fontSize = 12.sp, fontWeight = if (selectedReportType == type) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }
            }
        }

        // FILTER CONTROLS & EXPORT BUTTON
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Report Filters & Export",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF142B4A)
                        )

                        Button(
                            onClick = {
                                val generatedText = generateFormattedReportText(
                                    reportType = selectedReportType,
                                    labFilter = selectedLabFilter,
                                    faults = filteredFaults,
                                    equipment = filteredEquipment,
                                    users = usersList
                                )
                                exportDialogTitle = "$selectedReportType Report"
                                exportDialogContent = generatedText
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2563EB),
                                contentColor = Color(0xFFEFF6FF)
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PRINT REPORT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search Equipment Label, Asset, Tech, or Keyword...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF64748B)) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Laboratory: ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                        ) {
                            labOptions.forEach { lab ->
                                FilterChip(
                                    selected = (selectedLabFilter == lab),
                                    onClick = { selectedLabFilter = lab },
                                    label = { Text(lab, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // REPORT CONTENT SECTION
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF2563EB))
                }
            }
        } else {
            when (selectedReportType) {
                "Computer Status" -> {
                    item {
                        EquipmentStatusReportView(
                            equipment = filteredEquipment,
                            faults = filteredFaults
                        )
                    }
                }
                "Lab Inventory" -> {
                    item {
                        LabInventoryReportView(
                            equipment = filteredEquipment
                        )
                    }
                }
                "Maintenance History" -> {
                    item {
                        MaintenanceHistoryReportView(
                            faults = filteredFaults
                        )
                    }
                }
                "Pending Maintenance" -> {
                    item {
                        PendingMaintenanceReportView(
                            faults = filteredFaults.filter {
                                it.status == FaultReportStatus.PENDING_ASSIGNMENT ||
                                        it.status == FaultReportStatus.ASSIGNED ||
                                        it.status == FaultReportStatus.IN_PROGRESS ||
                                        it.status == FaultReportStatus.PENDING_PARTS
                            }
                        )
                    }
                }
                "Completed Maintenance" -> {
                    item {
                        CompletedMaintenanceReportView(
                            faults = filteredFaults.filter { it.status == FaultReportStatus.COMPLETED }
                        )
                    }
                }
                "User Activity" -> {
                    item {
                        UserActivityReportView(
                            users = usersList,
                            faults = faultReports
                        )
                    }
                }
            }
        }
    }

    // PRINT DIALOG
    exportDialogContent?.let { content ->
        ReportExportDialog(
            title = exportDialogTitle,
            reportContent = content,
            onDismiss = { exportDialogContent = null },
            onPrint = { exportDialogContent = null }
        )
    }
}

// --------------------------------------------------
// 1. COMPUTER EQUIPMENT STATUS REPORT VIEW
// --------------------------------------------------
@Composable
fun EquipmentStatusReportView(
    equipment: List<EquipmentItem>,
    faults: List<FaultReport>
) {
    val totalEquip = equipment.size.coerceAtLeast(faults.map { it.computerLabel }.distinct().size)
    val faultyCount = faults.count { it.status == FaultReportStatus.PENDING_ASSIGNMENT }
    val underRepairCount = faults.count { it.status == FaultReportStatus.IN_PROGRESS || it.status == FaultReportStatus.ASSIGNED || it.status == FaultReportStatus.PENDING_PARTS }
    val completedCount = faults.count { it.status == FaultReportStatus.COMPLETED }
    val workingCount = (totalEquip - faultyCount - underRepairCount).coerceAtLeast(0)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "💻 Computer Equipment Condition & Status Summary",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF142B4A)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth > 600.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        title = "Working Systems",
                        value = "$workingCount",
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Faulty / Pending",
                        value = "$faultyCount",
                        icon = Icons.Filled.Warning,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Under Maintenance",
                        value = "$underRepairCount",
                        icon = Icons.Filled.Build,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Repaired / Verified",
                        value = "$completedCount",
                        icon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardStatCard(
                            title = "Working Systems",
                            value = "$workingCount",
                            icon = Icons.Filled.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardStatCard(
                            title = "Faulty / Pending",
                            value = "$faultyCount",
                            icon = Icons.Filled.Warning,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DashboardStatCard(
                            title = "Under Maintenance",
                            value = "$underRepairCount",
                            icon = Icons.Filled.Build,
                            modifier = Modifier.weight(1f)
                        )
                        DashboardStatCard(
                            title = "Repaired / Verified",
                            value = "$completedCount",
                            icon = Icons.Filled.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Breakdown Table Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Laboratory Equipment Status Breakdown",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF142B4A)
                )

                HorizontalDivider(color = Color(0xFFECFDF5))

                listOf("Lab 1", "Lab 2", "Lab 3", "Hardware Lab", "Network Lab").forEach { labName ->
                    val labFaults = faults.filter { it.lab.equals(labName, ignoreCase = true) }
                    val pendingLab = labFaults.count { it.status == FaultReportStatus.PENDING_ASSIGNMENT }
                    val repairLab = labFaults.count { it.status == FaultReportStatus.IN_PROGRESS || it.status == FaultReportStatus.ASSIGNED }
                    val doneLab = labFaults.count { it.status == FaultReportStatus.COMPLETED }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(labName, fontWeight = FontWeight.SemiBold, color = Color(0xFF142B4A))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
                                Text("Pending: $pendingLab", fontSize = 11.sp, color = Color(0xFF65A30D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5)) {
                                Text("Repair: $repairLab", fontSize = 11.sp, color = Color(0xFF2563EB), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF4F7FB)) {
                                Text("Repaired: $doneLab", fontSize = 11.sp, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF8FAFC))
                }
            }
        }
    }
}

// --------------------------------------------------
// 2. LABORATORY EQUIPMENT INVENTORY REPORT VIEW
// --------------------------------------------------
@Composable
fun LabInventoryReportView(
    equipment: List<EquipmentItem>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "🔬 Itemized Laboratory Equipment Inventory (${equipment.size} items)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF142B4A)
        )

        if (equipment.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "No equipment documents loaded. Use 'Add Equipment' to register computers and assets.",
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF64748B)
                )
            }
        } else {
            equipment.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.equipmentName.ifBlank { "Asset Tag: ${item.assetNumber}" },
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF142B4A)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (item.condition == "Working") Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                            ) {
                                Text(
                                    text = item.condition,
                                    color = if (item.condition == "Working") Color(0xFF2563EB) else Color(0xFFDC2626),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text("📍 Lab: ${item.lab} | Asset #: ${item.assetNumber} | Type: ${item.equipmentType}", fontSize = 12.sp, color = Color(0xFF64748B))
                        if (item.serialNumber.isNotBlank()) Text("Serial #: ${item.serialNumber}", fontSize = 12.sp, color = Color(0xFF64748B))
                        if (item.dateAcquired.isNotBlank()) Text("Acquired: ${item.dateAcquired}", fontSize = 12.sp, color = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// 3. MAINTENANCE HISTORY REPORT VIEW
// --------------------------------------------------
@Composable
fun MaintenanceHistoryReportView(
    faults: List<FaultReport>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "📜 Maintenance & Fault History Log (${faults.size} records)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF142B4A)
        )

        if (faults.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "No fault reports logged in the system yet.",
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF64748B)
                )
            }
        } else {
            faults.forEach { report ->
                FaultReportItemCard(
                    report = report,
                    isAdminView = true
                )
            }
        }
    }
}

// --------------------------------------------------
// 4. PENDING MAINTENANCE REPORT VIEW
// --------------------------------------------------
@Composable
fun PendingMaintenanceReportView(
    faults: List<FaultReport>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "⏳ Pending Maintenance & Unresolved Equipment (${faults.size} pending)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF142B4A)
        )

        if (faults.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "🎉 Great news! There are no pending maintenance reports.",
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF2563EB),
                    fontWeight = FontWeight.Medium
                )
            }
        } else {
            faults.forEach { report ->
                FaultReportItemCard(
                    report = report,
                    isAdminView = true
                )
            }
        }
    }
}

// --------------------------------------------------
// 5. COMPLETED MAINTENANCE REPORT VIEW
// --------------------------------------------------
@Composable
fun CompletedMaintenanceReportView(
    faults: List<FaultReport>
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "✅ Completed Repairs & Serviced Equipment (${faults.size} completed)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF142B4A)
        )

        if (faults.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Text(
                    text = "No completed maintenance logs found yet.",
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF64748B)
                )
            }
        } else {
            faults.forEach { report ->
                FaultReportItemCard(
                    report = report,
                    isAdminView = true
                )
            }
        }
    }
}

// --------------------------------------------------
// 6. USER ACTIVITY & PRODUCTIVITY REPORT VIEW
// --------------------------------------------------
@Composable
fun UserActivityReportView(
    users: List<ClmsUserProfile>,
    faults: List<FaultReport>
) {
    val admins = users.filter { it.role.equals("Administrator", ignoreCase = true) }
    val attendants = users.filter { it.role.equals("Lab Attendant", ignoreCase = true) }
    val technicians = users.filter { it.role.equals("Technician", ignoreCase = true) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "👥 System Users & Productivity Summary",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF142B4A)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth > 600.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        title = "Administrators",
                        value = "${admins.size}",
                        icon = Icons.Filled.Group,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Lab Attendants",
                        value = "${attendants.size}",
                        icon = Icons.Filled.Person,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Technicians",
                        value = "${technicians.size}",
                        icon = Icons.Filled.Build,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        title = "Lab Attendants",
                        value = "${attendants.size}",
                        icon = Icons.Filled.Person,
                        modifier = Modifier.weight(1f)
                    )
                    DashboardStatCard(
                        title = "Technicians",
                        value = "${technicians.size}",
                        icon = Icons.Filled.Build,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Technician Activity Breakdown Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Technician Maintenance Performance",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF142B4A)
                )

                HorizontalDivider(color = Color(0xFFECFDF5))

                if (technicians.isEmpty()) {
                    Text("No registered technicians found.", color = Color(0xFF64748B), fontSize = 12.sp)
                } else {
                    technicians.forEach { tech ->
                        val assignedTasks = faults.filter {
                            it.assignedTechnicianUid == tech.uid || it.assignedTechnicianName.equals(tech.fullName, ignoreCase = true)
                        }
                        val completedTasks = assignedTasks.count { it.status == FaultReportStatus.COMPLETED }
                        val activeTasks = assignedTasks.size - completedTasks

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(tech.fullName.ifBlank { tech.email }, fontWeight = FontWeight.SemiBold, color = Color(0xFF142B4A))
                                Text("Email: ${tech.email}", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5)) {
                                    Text("Active: $activeTasks", fontSize = 11.sp, color = Color(0xFF2563EB), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
                                    Text("Done: $completedTasks", fontSize = 11.sp, color = Color(0xFF65A30D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF8FAFC))
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// REPORT EXPORT & TEXT FORMATTING HELPER
// --------------------------------------------------
fun generateFormattedReportText(
    reportType: String,
    labFilter: String,
    faults: List<FaultReport>,
    equipment: List<EquipmentItem>,
    users: List<ClmsUserProfile>
): String {
    val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    val sb = StringBuilder()

    sb.appendLine("==================================================")
    sb.appendLine("UNIVERSITY COMPUTER LABORATORY MAINTENANCE SYSTEM")
    sb.appendLine("REPORT TYPE: ${reportType.uppercase()}")
    sb.appendLine("LABORATORY FILTER: $labFilter")
    sb.appendLine("DATE GENERATED: $dateStr")
    sb.appendLine("==================================================")
    sb.appendLine()

    when (reportType) {
        "Computer Status" -> {
            val total = faults.size
            val pending = faults.count { it.status == FaultReportStatus.PENDING_ASSIGNMENT }
            val repair = faults.count { it.status == FaultReportStatus.IN_PROGRESS || it.status == FaultReportStatus.ASSIGNED }
            val done = faults.count { it.status == FaultReportStatus.COMPLETED }

            sb.appendLine("SUMMARY METRICS:")
            sb.appendLine("• Total Reported Equipment: $total")
            sb.appendLine("• Pending Technician Assignment: $pending")
            sb.appendLine("• Under Active Maintenance: $repair")
            sb.appendLine("• Completed & Verified Repairs: $done")
            sb.appendLine()
            sb.appendLine("ITEMIZED DETAILS:")
            faults.forEachIndexed { i, f ->
                sb.appendLine("${i + 1}. [${f.computerLabel}] - ${f.lab} | Status: ${f.status} | Priority: ${f.priority}")
                sb.appendLine("   Attendant Fault: ${f.description}")
                if (f.assignedTechnicianName.isNotBlank()) sb.appendLine("   Technician: ${f.assignedTechnicianName}")
                if (f.problemIdentified.isNotBlank()) sb.appendLine("   Problem Found: ${f.problemIdentified}")
                if (f.partsFixed.isNotBlank()) sb.appendLine("   Parts Fixed: ${f.partsFixed}")
                sb.appendLine()
            }
        }
        "Lab Inventory" -> {
            sb.appendLine("EQUIPMENT INVENTORY (${equipment.size} items):")
            equipment.forEachIndexed { i, e ->
                sb.appendLine("${i + 1}. ${e.equipmentName} [Asset #: ${e.assetNumber}]")
                sb.appendLine("   Lab: ${e.lab} | Type: ${e.equipmentType} | Condition: ${e.condition}")
                if (e.serialNumber.isNotBlank()) sb.appendLine("   Serial #: ${e.serialNumber}")
                sb.appendLine()
            }
        }
        else -> {
            sb.appendLine("FAULT & MAINTENANCE RECORDS (${faults.size} items):")
            faults.forEachIndexed { i, f ->
                sb.appendLine("${i + 1}. Computer: ${f.computerLabel} (${f.lab})")
                sb.appendLine("   Reported By: ${f.reportedBy} on ${f.reportedDate}")
                sb.appendLine("   Fault Description: ${f.description}")
                sb.appendLine("   Status: ${f.status} | Priority: ${f.priority}")
                if (f.assignedTechnicianName.isNotBlank()) sb.appendLine("   Technician: ${f.assignedTechnicianName}")
                if (f.problemIdentified.isNotBlank()) sb.appendLine("   Problem Identified: ${f.problemIdentified}")
                if (f.partsFixed.isNotBlank()) sb.appendLine("   Parts Fixed: ${f.partsFixed}")
                if (f.repairNotes.isNotBlank()) sb.appendLine("   Repair Notes: ${f.repairNotes}")
                if (f.completionDate.isNotBlank()) sb.appendLine("   Date Completed: ${f.completionDate}")
                sb.appendLine()
            }
        }
    }

    sb.appendLine("==================================================")
    sb.appendLine("END OF REPORT - CLMS UNIVERSITY MAINTENANCE SYSTEM")
    sb.appendLine("==================================================")

    return sb.toString()
}

// --------------------------------------------------
// PRINT DIALOG
// --------------------------------------------------
@Composable
fun ReportExportDialog(
    title: String,
    reportContent: String,
    onDismiss: () -> Unit,
    onPrint: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Print, contentDescription = null, tint = Color(0xFF2563EB))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF142B4A),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = reportContent,
                        color = Color(0xFF38BDF8),
                        fontSize = 11.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    try {
                        val printManager = context.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
                        val jobName = "$title Document"
                        printManager.print(jobName, object : android.print.PrintDocumentAdapter() {
                            override fun onWrite(pages: Array<android.print.PageRange>, destination: android.os.ParcelFileDescriptor, cancellationSignal: android.os.CancellationSignal, callback: android.print.PrintDocumentAdapter.WriteResultCallback) {
                                try {
                                    val output = FileOutputStream(destination.fileDescriptor)
                                    output.write(reportContent.toByteArray())
                                    output.close()
                                    callback.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                                } catch (e: Exception) {
                                    callback.onWriteFailed(e.localizedMessage)
                                }
                            }
                            override fun onLayout(oldAttributes: android.print.PrintAttributes, newAttributes: android.print.PrintAttributes, cancellationSignal: android.os.CancellationSignal, callback: android.print.PrintDocumentAdapter.LayoutResultCallback, extras: android.os.Bundle?) {
                                callback.onLayoutFinished(android.print.PrintDocumentInfo.Builder(jobName).setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(), true)
                            }
                        }, null)
                        Toast.makeText(context, "Dispatching print job...", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Printing error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                    onPrint()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB), contentColor = Color(0xFFEFF6FF))
            ) {
                Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("PRINT REPORT", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
