package com.example.test

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import coil.compose.AsyncImage
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --------------------------------------------------
// DATA MODEL FOR FAULT REPORT
// --------------------------------------------------
data class FaultReport(
    val id: String = "",
    val referenceNumber: String = "",       // Unique reference number (e.g. CLMS-FR-20250302-001)
    val computerLabel: String = "",         // Computer label / name (e.g. PC-LAB1-05)
    val lab: String = "",                   // Lab name (e.g. Lab 1)
    val problemType: String = "",           // Hardware problem, Software problem, Network problem, Power problem, Unknown/Not sure
    val description: String = "",           // Fault description by attendant
    val priority: String = "Medium",        // Low, Medium, High, Critical
    val reportedBy: String = "",            // Attendant name
    val reportedByEmail: String = "",       // Attendant email
    val reportedByUid: String = "",         // Attendant UID
    val reportedDate: String = "",          // Reported date timestamp string
    val status: String = FaultReportStatus.PENDING_ASSIGNMENT, // Pending Assignment, Assigned, In Progress, Completed, Pending Parts, Unrepairable
    val assignedTechnicianUid: String = "",
    val assignedTechnicianName: String = "",
    val assignedDate: String = "",
    val problemIdentified: String = "",     // Problem identified by technician
    val partsFixed: String = "",            // Parts fixed or replaced
    val repairNotes: String = "",           // Technician repair description
    val completionDate: String = "",        // Completion or update date
    val updatedDate: String = "",           // Last updated timestamp
    val photoUrls: List<String> = emptyList(), // Attached photograph URLs
    val repairPhotoUrls: List<String> = emptyList() // Technician repair/working photo URLs
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): FaultReport {
            val rawPhotos = doc.get("photoUrls")
            val photosList = when (rawPhotos) {
                is List<*> -> rawPhotos.filterIsInstance<String>()
                else -> emptyList()
            }
            val rawRepairPhotos = doc.get("repairPhotoUrls")
            val repairPhotosList = when (rawRepairPhotos) {
                is List<*> -> rawRepairPhotos.filterIsInstance<String>()
                else -> emptyList()
            }
            return FaultReport(
                id = doc.id,
                referenceNumber = doc.getString("referenceNumber") ?: "CLMS-FR-${doc.id.take(6).uppercase()}",
                computerLabel = doc.getString("computerLabel")
                    ?: doc.getString("computerNumber") ?: "Unlabeled Computer",
                lab = doc.getString("lab") ?: "Unknown Lab",
                problemType = doc.getString("problemType") ?: "General Fault",
                description = doc.getString("description") ?: "",
                priority = doc.getString("priority") ?: "Medium",
                reportedBy = doc.getString("reportedBy") ?: "Lab Attendant",
                reportedByEmail = doc.getString("reportedByEmail") ?: "",
                reportedByUid = doc.getString("reportedByUid") ?: "",
                reportedDate = doc.getString("reportedDate") ?: "",
                status = doc.getString("status") ?: FaultReportStatus.PENDING_ASSIGNMENT,
                assignedTechnicianUid = doc.getString("assignedTechnicianUid") ?: "",
                assignedTechnicianName = doc.getString("assignedTechnicianName") ?: "",
                assignedDate = doc.getString("assignedDate") ?: "",
                problemIdentified = doc.getString("problemIdentified") ?: "",
                partsFixed = doc.getString("partsFixed") ?: "",
                repairNotes = doc.getString("repairNotes") ?: "",
                completionDate = doc.getString("completionDate") ?: "",
                updatedDate = doc.getString("updatedDate") ?: "",
                photoUrls = photosList,
                repairPhotoUrls = repairPhotosList
            )
        }
    }
}

// --------------------------------------------------
// STATUS & PRIORITY CONSTANTS AND HELPERS
// --------------------------------------------------
object FaultReportStatus {
    const val PENDING_ASSIGNMENT = "Pending Assignment"
    const val ASSIGNED = "Assigned"
    const val IN_PROGRESS = "In Progress"
    const val PENDING_PARTS = "Pending Parts"
    const val COMPLETED = "Completed"
    const val UNREPAIRABLE = "Unrepairable"

    fun getStatusColor(status: String): Color {
        return when (status) {
            COMPLETED -> Color(0xFF2563EB)         // Forest Green
            IN_PROGRESS, ASSIGNED -> Color(0xFF1E5631) // Deep Forest Green
            PENDING_ASSIGNMENT -> Color(0xFF65A30D) // Lime Green Accent
            PENDING_PARTS -> Color(0xFFD97706)      // Amber Gold
            UNREPAIRABLE -> Color(0xFFDC2626)       // Red
            else -> Color(0xFF64748B)              // Slate Grey
        }
    }

    fun getStatusIcon(status: String): ImageVector {
        return when (status) {
            COMPLETED -> Icons.Filled.CheckCircle
            IN_PROGRESS, ASSIGNED -> Icons.Filled.Build
            PENDING_ASSIGNMENT -> Icons.Filled.Schedule
            PENDING_PARTS -> Icons.Filled.Category
            UNREPAIRABLE -> Icons.Filled.Warning
            else -> Icons.Filled.Info
        }
    }

    fun getPriorityColor(priority: String): Color {
        return when (priority.trim().lowercase()) {
            "critical", "high" -> Color(0xFFEF4444)
            "medium" -> Color(0xFFF59E0B)
            "low" -> Color(0xFF10B981)
            else -> Color(0xFF6B7280)
        }
    }

    fun getCurrentFormattedDate(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }
}

// --------------------------------------------------
// STATUS CHIP COMPONENT
// --------------------------------------------------
@Composable
fun ReportStatusChip(
    status: String,
    modifier: Modifier = Modifier
) {
    val color = FaultReportStatus.getStatusColor(status)
    val icon = FaultReportStatus.getStatusIcon(status)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = color.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = status,
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// --------------------------------------------------
// PRIORITY CHIP COMPONENT
// --------------------------------------------------
@Composable
fun PriorityChip(
    priority: String,
    modifier: Modifier = Modifier
) {
    val color = FaultReportStatus.getPriorityColor(priority)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = "$priority Priority",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

// --------------------------------------------------
// FAULT REPORT CARD (USED IN DASHBOARDS)
// --------------------------------------------------
@Composable
fun FaultReportItemCard(
    report: FaultReport,
    isTechnicianView: Boolean = false,
    isAdminView: Boolean = false,
    onWorkOnReport: (() -> Unit)? = null,
    onAssignTechnician: (() -> Unit)? = null,
    onViewDetails: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewDetails?.invoke() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Computer Label + Priority + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Computer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = report.computerLabel.ifBlank { "Unlabeled Computer" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Place,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = report.lab,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    ReportStatusChip(status = report.status)
                    Spacer(modifier = Modifier.height(4.dp))
                    PriorityChip(priority = report.priority)
                }
            }

            HorizontalDivider(color = Color(0xFFF1F5F9))

            // Problem Type & Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Type: ${report.problemType}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF334155)
                    )
                }
                if (report.reportedDate.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.DateRange,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = report.reportedDate,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Description reported by Attendant
            Text(
                text = "Attendant Notes: ${report.description}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B), // Slate Grey
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // PHOTOGRAPH THUMBNAILS (FEATURE 4 & 5)
            if (report.photoUrls.isNotEmpty()) {
                var selectedZoomPhoto by remember { mutableStateOf<String?>(null) }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Photographs (${report.photoUrls.size}):",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF142B4A)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        report.photoUrls.forEach { url ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .clickable { selectedZoomPhoto = url },
                                contentAlignment = Alignment.Center
                            ) {
                                coil.compose.AsyncImage(
                                    model = url,
                                    contentDescription = "Fault Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                // Full-Screen Zoom Dialog
                selectedZoomPhoto?.let { zoomUrl ->
                    AlertDialog(
                        onDismissRequest = { selectedZoomPhoto = null },
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Photograph Inspector", fontWeight = FontWeight.Bold)
                                IconButton(onClick = { selectedZoomPhoto = null }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close")
                                }
                            }
                        },
                        text = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                coil.compose.AsyncImage(
                                    model = zoomUrl,
                                    contentDescription = "Zoomed Fault Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = { selectedZoomPhoto = null },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                            ) {
                                Text("Close Viewer")
                            }
                        }
                    )
                }
            }

            // TECHNICIAN REPAIR & WORKING PHOTOGRAPH THUMBNAILS
            if (report.repairPhotoUrls.isNotEmpty()) {
                var selectedRepairZoomPhoto by remember { mutableStateOf<String?>(null) }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "🛠️ Technician Repair Evidence Photos (${report.repairPhotoUrls.size}):",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        report.repairPhotoUrls.forEach { url ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .clickable { selectedRepairZoomPhoto = url },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Repair Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                        }
                    }
                }

                selectedRepairZoomPhoto?.let { zoomUrl ->
                    AlertDialog(
                        onDismissRequest = { selectedRepairZoomPhoto = null },
                        title = { Text("Repair Evidence Inspector", fontWeight = FontWeight.Bold) },
                        text = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = zoomUrl,
                                    contentDescription = "Zoomed Repair Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                            }
                        },
                        confirmButton = {
                            Button(onClick = { selectedRepairZoomPhoto = null }) {
                                Text("Close")
                            }
                        }
                    )
                }
            }

            // Assigned Technician Info (if assigned)
            if (report.assignedTechnicianName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEFF6FF), // Soft Lime
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = Color(0xFF65A30D), // Lime Accent
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Assigned Tech: ${report.assignedTechnicianName}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF3F6212)
                        )
                    }
                }
            }

            // Technician Repair Details (Problem Identified, Parts Fixed, Dates, Work Description)
            if (report.problemIdentified.isNotBlank() || report.partsFixed.isNotBlank() || report.repairNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFECFDF5), // Soft Forest Mint
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFA7F3D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "🔧 Technician Repair Update",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF142B4A) // Dark Green
                        )

                        if (report.problemIdentified.isNotBlank()) {
                            Text(
                                text = "• Problem Identified: ${report.problemIdentified}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF142B4A)
                            )
                        }

                        if (report.partsFixed.isNotBlank()) {
                            Text(
                                text = "• Parts Fixed/Replaced: ${report.partsFixed}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1E5631)
                            )
                        }

                        if (report.repairNotes.isNotBlank()) {
                            Text(
                                text = "• Work Description: ${report.repairNotes}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B) // Slate Grey
                            )
                        }

                        if (report.completionDate.isNotBlank()) {
                            Text(
                                text = "• Date Completed/Updated: ${report.completionDate}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF2563EB) // Forest Green
                            )
                        }
                    }
                }
            }

            // Action Buttons based on Role & Context
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isTechnicianView && onWorkOnReport != null) {
                    Button(
                        onClick = onWorkOnReport,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (report.status == FaultReportStatus.COMPLETED) Color(0xFF2563EB) else Color(0xFF1E5631),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Build,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFEFF6FF)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (report.status == FaultReportStatus.COMPLETED) "Update Repair Log" else "Work on Equipment",
                            color = Color(0xFFEFF6FF)
                        )
                    }
                }

                if (isAdminView && onAssignTechnician != null && report.status == FaultReportStatus.PENDING_ASSIGNMENT) {
                    Button(
                        onClick = onAssignTechnician,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF38BDF8), // Lime Green
                            contentColor = Color(0xFF142B4A)  // Dark Green
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFF142B4A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Assign Technician", fontWeight = FontWeight.Bold, color = Color(0xFF142B4A))
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = { onViewDetails?.invoke() },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Details", color = Color(0xFF64748B)) // Slate Grey
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(
                    onClick = { onViewDetails?.invoke() },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Details")
                }
            }
        }
    }
}

// --------------------------------------------------
// TECHNICIAN WORK / REPAIR UPDATE DIALOG
// --------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicianWorkDialog(
    report: FaultReport,
    onDismiss: () -> Unit,
    onSubmitUpdate: (
        problemIdentified: String,
        partsFixed: String,
        computerLabel: String,
        repairNotes: String,
        completionDate: String,
        selectedStatus: String,
        repairPhotoUrls: List<String>
    ) -> Unit
) {
    var computerLabel by remember { mutableStateOf(report.computerLabel) }
    var problemIdentified by remember { mutableStateOf(report.problemIdentified) }
    var partsFixed by remember { mutableStateOf(report.partsFixed) }
    var repairNotes by remember { mutableStateOf(report.repairNotes) }
    var completionDate by remember {
        mutableStateOf(
            report.completionDate.ifBlank { FaultReportStatus.getCurrentFormattedDate() }
        )
    }
    var selectedStatus by remember { mutableStateOf(report.status.ifBlank { FaultReportStatus.IN_PROGRESS }) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val repairPhotoUris = remember { mutableStateListOf<android.net.Uri>() }
    LaunchedEffect(Unit) {
        report.repairPhotoUrls.forEach { url ->
            try {
                repairPhotoUris.add(android.net.Uri.parse(url))
            } catch (_: Exception) {}
        }
    }

    val context = LocalContext.current
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        repairPhotoUris.addAll(uris)
    }

    var cameraImageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val cameraIntentLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK && cameraImageUri != null) {
            repairPhotoUris.add(cameraImageUri!!)
        }
    }

    val statusOptions = listOf(
        FaultReportStatus.COMPLETED,
        FaultReportStatus.IN_PROGRESS,
        FaultReportStatus.PENDING_PARTS,
        FaultReportStatus.UNREPAIRABLE
    )

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = null,
                    tint = Color(0xFF2563EB)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Technician Repair Log & Evidence", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Update maintenance details, parts fixed, and attach evidence photographs.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                // Computer Label / Name
                OutlinedTextField(
                    value = computerLabel,
                    onValueChange = { computerLabel = it },
                    label = { Text("Computer Label / Name") },
                    leadingIcon = { Icon(Icons.Filled.Computer, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Dates
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = report.reportedDate.ifBlank { "N/A" },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Reported Date") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = completionDate,
                        onValueChange = { completionDate = it },
                        label = { Text("Work/Completion Date") },
                        leadingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                }

                // Problem Identified
                OutlinedTextField(
                    value = problemIdentified,
                    onValueChange = {
                        problemIdentified = it
                        errorMessage = ""
                    },
                    label = { Text("Problem Identified *") },
                    placeholder = { Text("e.g. Blown capacitor in PSU, corrupted OS boot partition") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Parts Fixed / Replaced
                OutlinedTextField(
                    value = partsFixed,
                    onValueChange = { partsFixed = it },
                    label = { Text("Parts Fixed / Replaced") },
                    placeholder = { Text("e.g. Replaced 500W PSU, 1x 8GB DDR4 RAM stick") },
                    leadingIcon = { Icon(Icons.Filled.Category, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                // Repair Notes / Description
                OutlinedTextField(
                    value = repairNotes,
                    onValueChange = {
                        repairNotes = it
                        errorMessage = ""
                    },
                    label = { Text("Work Description / Notes *") },
                    placeholder = { Text("Describe actions taken, tests performed, and final result...") },
                    leadingIcon = { Icon(Icons.Filled.Description, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                )

                // REPAIR EVIDENCE PHOTOGRAPHS SECTION
                HorizontalDivider(color = Color(0xFFE2E8F0))
                Text(
                    text = "📸 Repair Evidence Photographs:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF142B4A)
                )
                Text(
                    text = if (report.problemType.contains("hardware", ignoreCase = true))
                        "Hardware Repair: Please attach photos of the part removed, part replaced, and fully working computer."
                    else
                        "Software Repair: Please attach a photograph showing the working computer desktop/OS screen.",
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
                                val photoFile = java.io.File(context.cacheDir, "repair_${System.currentTimeMillis()}.jpg")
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
                                for (i in 0 until resolveInfos.size) {
                                    val resolveInfo = resolveInfos[i]
                                    context.grantUriPermission(resolveInfo.activityInfo.packageName, uri, android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                intent.addFlags(android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                cameraIntentLauncher.launch(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Could not launch camera: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Filled.Computer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Take Photo", fontSize = 11.sp)
                    }

                    Button(
                        onClick = {
                            galleryLauncher.launch("image/*")
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF142B4A))
                    ) {
                        Icon(Icons.Filled.Category, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Gallery", fontSize = 11.sp)
                    }
                }

                if (repairPhotoUris.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repairPhotoUris.forEachIndexed { index, uri ->
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0)),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Repair Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { repairPhotoUris.removeAt(index) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(22.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Remove", tint = Color.Red, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }

                // Status Selection
                Text(
                    text = "Repair Status:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    statusOptions.forEach { statusOption ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStatus = statusOption },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selectedStatus == statusOption)
                                FaultReportStatus.getStatusColor(statusOption).copy(alpha = 0.15f)
                            else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (selectedStatus == statusOption)
                                    FaultReportStatus.getStatusColor(statusOption)
                                else Color.Transparent
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (selectedStatus == statusOption),
                                    onClick = { selectedStatus = statusOption }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = statusOption,
                                    fontWeight = if (selectedStatus == statusOption) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selectedStatus == statusOption)
                                        FaultReportStatus.getStatusColor(statusOption)
                                    else Color(0xFF334155)
                                )
                            }
                        }
                    }
                }

                if (errorMessage.isNotBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (problemIdentified.isBlank() && repairNotes.isBlank()) {
                        errorMessage = "Please enter the problem identified or a description of work done."
                    } else {
                        isSaving = true
                        onSubmitUpdate(
                            problemIdentified,
                            partsFixed,
                            computerLabel,
                            repairNotes,
                            completionDate,
                            selectedStatus,
                            repairPhotoUris.map { it.toString() }
                        )
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedStatus == FaultReportStatus.COMPLETED) Color(0xFF10B981) else Color(0xFF2563EB)
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Saving...")
                } else {
                    Text(if (selectedStatus == FaultReportStatus.COMPLETED) "MARK REPAIR COMPLETE" else "SAVE REPAIR UPDATE")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    )
}

// --------------------------------------------------
// REPORT DETAIL DIALOG (FULL READABLE BREAKDOWN)
// --------------------------------------------------
@Composable
fun ReportDetailDialog(
    report: FaultReport,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Computer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = report.computerLabel.ifBlank { "Equipment Fault Details" },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ReportStatusChip(status = report.status)
                    PriorityChip(priority = report.priority)
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                Text(
                    text = "📍 Laboratory: ${report.lab}",
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "⚠️ Problem Type: ${report.problemType}",
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "👤 Reported By: ${report.reportedBy} (${report.reportedByEmail.ifBlank { "Attendant" }})",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )

                Text(
                    text = "📅 Reported Date: ${report.reportedDate.ifBlank { "N/A" }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Attendant Fault Description:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFF8FAFC),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = report.description.ifBlank { "No description provided." },
                        modifier = Modifier.padding(10.dp),
                        fontSize = 13.sp
                    )
                }

                HorizontalDivider(color = Color(0xFFE2E8F0))

                Text(
                    text = "🛠️ Technician Maintenance Record",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF1E3A8A)
                )

                Text(
                    text = "Assigned Technician: ${report.assignedTechnicianName.ifBlank { "Unassigned" }}",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (report.assignedDate.isNotBlank()) {
                    Text(
                        text = "Assigned Date: ${report.assignedDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }

                Text(
                    text = "Problem Identified:",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = report.problemIdentified.ifBlank { "Pending diagnosis by technician." },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (report.problemIdentified.isBlank()) Color.Gray else Color.Black
                )

                Text(
                    text = "Parts Fixed / Replaced:",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = report.partsFixed.ifBlank { "None recorded." },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (report.partsFixed.isBlank()) Color.Gray else Color.Black
                )

                Text(
                    text = "Technician Work Description:",
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = report.repairNotes.ifBlank { "No repair notes recorded." },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (report.repairNotes.isBlank()) Color.Gray else Color.Black
                )

                if (report.completionDate.isNotBlank()) {
                    Text(
                        text = "Completion / Update Date: ${report.completionDate}",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857),
                        fontSize = 13.sp
                    )
                }

                if (report.repairPhotoUrls.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📸 Technician Repair / Working Evidence Photos (${report.repairPhotoUrls.size}):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF142B4A)
                    )
                    var selectedZoomPhoto by remember { mutableStateOf<String?>(null) }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        report.repairPhotoUrls.forEach { url ->
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .clickable { selectedZoomPhoto = url },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = url,
                                    contentDescription = "Repair Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            }
                        }
                    }

                    selectedZoomPhoto?.let { zoomUrl ->
                        AlertDialog(
                            onDismissRequest = { selectedZoomPhoto = null },
                            title = { Text("Repair Photograph Inspector", fontWeight = FontWeight.Bold) },
                            text = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(350.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = zoomUrl,
                                        contentDescription = "Zoomed Repair Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                    )
                                }
                            },
                            confirmButton = {
                                Button(onClick = { selectedZoomPhoto = null }) {
                                    Text("Close")
                                }
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// --------------------------------------------------
// ASSIGN TECHNICIAN DIALOG (FOR ADMINISTRATOR)
// --------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignTechnicianDialog(
    report: FaultReport,
    technicians: List<ClmsUserProfile>,
    onDismiss: () -> Unit,
    onAssign: (techUid: String, techName: String) -> Unit
) {
    var selectedTech by remember { mutableStateOf<ClmsUserProfile?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text("Assign Technician", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Equipment: ${report.computerLabel} (${report.lab})")
                Text("Fault: ${report.problemType} - ${report.description}", maxLines = 2)

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedTech?.fullName ?: "Select a Technician",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Technician") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        if (technicians.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No technicians available. Add technicians in User Management.") },
                                onClick = {}
                            )
                        } else {
                            technicians.forEach { tech ->
                                DropdownMenuItem(
                                    text = { Text("${tech.fullName} (${tech.email})") },
                                    onClick = {
                                        selectedTech = tech
                                        dropdownExpanded = false
                                        errorMsg = ""
                                    }
                                )
                            }
                        }
                    }
                }

                if (errorMsg.isNotBlank()) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tech = selectedTech
                    if (tech == null) {
                        errorMsg = "Please select a technician to assign."
                    } else {
                        isSubmitting = true
                        onAssign(tech.uid, tech.fullName)
                    }
                },
                enabled = !isSubmitting
            ) {
                Text("ASSIGN")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting
            ) {
                Text("Cancel")
            }
        }
    )
}
