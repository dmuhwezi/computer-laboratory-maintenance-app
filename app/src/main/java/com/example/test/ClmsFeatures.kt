package com.example.test

import android.content.Context
import android.widget.Toast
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.*

// --------------------------------------------------
// DATA MODEL: USER PROFILE
// --------------------------------------------------
data class ClmsUserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: String = "Lab Attendant"
)

// --------------------------------------------------
// DATA MODEL: USER NOTE (WITHOUT TAGS)
// --------------------------------------------------
data class UserNote(
    val id: String = "",
    val ownerUid: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "General Notes",
    val isPinned: Boolean = false,
    val createdDate: String = "",
    val modifiedDate: String = ""
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): UserNote {
            return UserNote(
                id = doc.id,
                ownerUid = doc.getString("ownerUid") ?: "",
                title = doc.getString("title") ?: "",
                content = doc.getString("content") ?: "",
                category = doc.getString("category") ?: "General Notes",
                isPinned = doc.getBoolean("isPinned") ?: false,
                createdDate = doc.getString("createdDate") ?: "",
                modifiedDate = doc.getString("modifiedDate") ?: ""
            )
        }
    }
}

// --------------------------------------------------
// DATA MODEL: NOTIFICATION
// --------------------------------------------------
data class ClmsNotification(
    val id: String = "",
    val recipientUid: String = "",
    val title: String = "",
    val description: String = "",
    val reportId: String = "",
    val referenceNumber: String = "",
    val isRead: Boolean = false,
    val timestamp: String = ""
) {
    companion object {
        fun fromDocument(doc: DocumentSnapshot): ClmsNotification {
            return ClmsNotification(
                id = doc.id,
                recipientUid = doc.getString("recipientUid") ?: "",
                title = doc.getString("title") ?: "",
                description = doc.getString("description") ?: "",
                reportId = doc.getString("reportId") ?: "",
                referenceNumber = doc.getString("referenceNumber") ?: "",
                isRead = doc.getBoolean("isRead") ?: false,
                timestamp = doc.getString("timestamp") ?: ""
            )
        }
    }
}

// --------------------------------------------------
// MY NOTES SCREEN (WITHOUT TAGS SECTION)
// --------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesDashboardScreen(
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser
    val context = LocalContext.current

    var notesList by remember { mutableStateOf<List<UserNote>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("All Categories") }
    var searchQuery by remember { mutableStateOf("") }

    var showAddNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<UserNote?>(null) }

    val categories = listOf("All Categories", "General Notes", "Computer Info", "Maintenance Notes", "Network Info", "Important Reminders")

    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        var noteListener: com.google.firebase.firestore.ListenerRegistration? = null

        if (uid != null) {
            noteListener = db.collection("user_notes")
                .whereEqualTo("ownerUid", uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        notesList = snapshot.documents.map { UserNote.fromDocument(it) }
                            .sortedByDescending { it.isPinned }
                    }
                    isLoading = false
                }
        } else {
            isLoading = false
        }

        onDispose {
            noteListener?.remove()
        }
    }

    val filteredNotes = notesList.filter { note ->
        val matchesCategory = selectedCategory == "All Categories" || note.category.equals(selectedCategory, ignoreCase = true)
        val matchesSearch = searchQuery.isBlank() ||
                note.title.contains(searchQuery, ignoreCase = true) ||
                note.content.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142B4A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CLMS Workspace",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF38BDF8),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "My Maintenance Notes",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Organise maintenance notes, computer info, and reminders in one place.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE8F5E9)
                    )
                }
            }
        }

        // SEARCH & NEW NOTE BUTTON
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
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search notes...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Color(0xFF64748B)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = {
                                editingNote = null
                                showAddNoteDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("New Note", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = (selectedCategory == cat),
                                onClick = { selectedCategory = cat },
                                label = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // CONTENT DISPLAY
        if (filteredNotes.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                    Text(
                        text = "No notes found. Click 'New Note' to create your first note.",
                        modifier = Modifier.padding(24.dp),
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            items(filteredNotes.size) { index ->
                val note = filteredNotes[index]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (note.isPinned) {
                                    Icon(Icons.Filled.PushPin, contentDescription = "Pinned", tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    text = note.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFF142B4A)
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        val newPinned = !note.isPinned
                                        db.collection("user_notes").document(note.id)
                                            .update("isPinned", newPinned, "modifiedDate", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date()))
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Filled.Star, contentDescription = "Pin", tint = if (note.isPinned) Color(0xFFF59E0B) else Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = {
                                        editingNote = note
                                        showAddNoteDialog = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = {
                                        db.collection("user_notes").document(note.id).delete()
                                            .addOnSuccessListener {
                                                Toast.makeText(context, "Note deleted", Toast.LENGTH_SHORT).show()
                                            }
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(
                            text = note.content,
                            fontSize = 13.sp,
                            color = Color(0xFF334155)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
                                Text(note.category, fontSize = 10.sp, color = Color(0xFF2563EB), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                            }
                            Text("Modified: ${note.modifiedDate.ifBlank { note.createdDate }}", fontSize = 10.sp, color = Color(0xFF94A3B8))
                        }
                    }
                }
            }
        }
    }

    // ADD / EDIT NOTE DIALOG (WITHOUT TAGS)
    if (showAddNoteDialog) {
        var noteTitle by remember { mutableStateOf(editingNote?.title ?: "") }
        var noteContent by remember { mutableStateOf(editingNote?.content ?: "") }
        var noteCategory by remember { mutableStateOf(editingNote?.category ?: "General Notes") }
        var catExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            title = { Text(if (editingNote == null) "Create New Maintenance Note" else "Edit Note", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Note Title *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = catExpanded,
                        onExpandedChange = { catExpanded = !catExpanded }
                    ) {
                        OutlinedTextField(
                            value = noteCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = catExpanded,
                            onDismissRequest = { catExpanded = false }
                        ) {
                            categories.filter { it != "All Categories" }.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        noteCategory = cat
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("Note Content *") },
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteTitle.isNotBlank() && noteContent.isNotBlank() && currentUser != null) {
                            val timeStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                            if (editingNote == null) {
                                val newNote = hashMapOf(
                                    "ownerUid" to currentUser.uid,
                                    "title" to noteTitle.trim(),
                                    "content" to noteContent.trim(),
                                    "category" to noteCategory,
                                    "isPinned" to false,
                                    "createdDate" to timeStr,
                                    "modifiedDate" to timeStr
                                )
                                db.collection("user_notes").add(newNote)
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Note created successfully!", Toast.LENGTH_SHORT).show()
                                        showAddNoteDialog = false
                                        editingNote = null
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(context, "Failed to save note: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                    }
                            } else {
                                db.collection("user_notes").document(editingNote!!.id).update(
                                    mapOf(
                                        "title" to noteTitle.trim(),
                                        "content" to noteContent.trim(),
                                        "category" to noteCategory,
                                        "modifiedDate" to timeStr
                                    )
                                )
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Note updated successfully!", Toast.LENGTH_SHORT).show()
                                        showAddNoteDialog = false
                                        editingNote = null
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(context, "Failed to update note: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                                    }
                            }
                        } else {
                            Toast.makeText(context, "Please enter title and content.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text("Save Note", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false; editingNote = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --------------------------------------------------
// LABORATORIES MANAGEMENT SCREEN
// --------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabsManagementScreen(
    onBack: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()
    var equipmentList by remember { mutableStateOf<List<EquipmentItem>>(emptyList()) }
    var labsList by remember { mutableStateOf<List<String>>(listOf("Lab 1", "Lab 2", "Lab 3", "Hardware Lab", "Network Lab")) }
    var showAddLabDialog by remember { mutableStateOf(false) }
    var newLabName by remember { mutableStateOf("") }
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val listener = db.collection("equipment")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    equipmentList = snapshot.documents.map { doc ->
                        EquipmentItem(
                            id = doc.id,
                            equipmentName = doc.getString("equipmentName") ?: "",
                            assetNumber = doc.getString("assetNumber") ?: doc.id,
                            equipmentType = doc.getString("equipmentType") ?: "Computer",
                            lab = doc.getString("lab") ?: "Lab 1",
                            condition = doc.getString("condition") ?: "Working"
                        )
                    }
                    val foundLabs = equipmentList.map { it.lab }.filter { it.isNotBlank() }.distinct()
                    if (foundLabs.isNotEmpty()) {
                        labsList = (labsList + foundLabs).distinct()
                    }
                }
            }
        onDispose { listener.remove() }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF142B4A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Laboratory Management",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF38BDF8),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Labs & Computer Inventory",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "View each laboratory, computer counts, working vs faulty status, and add or manage laboratories.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE8F5E9)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = { showAddLabDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add New Laboratory", fontWeight = FontWeight.Bold)
                }
            }
        }

        items(labsList.size) { index ->
            val labName = labsList[index]
            val labEquipment = equipmentList.filter { it.lab.equals(labName, ignoreCase = true) }
            val totalCount = labEquipment.size
            val workingCount = labEquipment.count { it.condition.equals("Working", ignoreCase = true) }
            val faultyCount = totalCount - workingCount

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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEFF6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Computer, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text(
                                    text = labName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color(0xFF142B4A)
                                )
                                Text("Registered Equipment & Computers", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        }

                        IconButton(
                            onClick = {
                                labsList = labsList.filter { it != labName }
                                Toast.makeText(context, "Laboratory '$labName' removed from view.", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Lab", tint = Color(0xFFDC2626))
                        }
                    }

                    HorizontalDivider(color = Color(0xFFF1F5F9))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFEFF6FF), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$totalCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2563EB))
                                Text("Total", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFF0FDF4), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$workingCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF16A34A))
                                Text("Working", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                        }
                        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFEF2F2), modifier = Modifier.weight(1f)) {
                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$faultyCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFDC2626))
                                Text("Faulty", fontSize = 11.sp, color = Color(0xFF64748B))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddLabDialog) {
        AlertDialog(
            onDismissRequest = { showAddLabDialog = false },
            title = { Text("Add New Laboratory Room", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = newLabName,
                        onValueChange = { newLabName = it },
                        label = { Text("Laboratory Name (e.g. Lab 4, AI Lab)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newLabName.isNotBlank()) {
                            val formatted = newLabName.trim()
                            if (!labsList.contains(formatted)) {
                                labsList = labsList + formatted
                            }
                            showAddLabDialog = false
                            newLabName = ""
                            Toast.makeText(context, "Laboratory added successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter a lab name.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text("Add Lab", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLabDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// --------------------------------------------------
// NOTIFICATION HELPER & SCREEN
// --------------------------------------------------
fun sendClmsNotification(
    recipientUid: String,
    title: String,
    description: String,
    reportId: String,
    referenceNumber: String
) {
    if (recipientUid.isBlank()) return
    val db = FirebaseFirestore.getInstance()
    val notif = hashMapOf(
        "recipientUid" to recipientUid,
        "title" to title,
        "description" to description,
        "reportId" to reportId,
        "referenceNumber" to referenceNumber,
        "isRead" to false,
        "timestamp" to SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    )
    db.collection("notifications").add(notif)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val currentUser = auth.currentUser

    var notifications by remember { mutableStateOf<List<ClmsNotification>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(currentUser?.uid) {
        val uid = currentUser?.uid
        var registration: com.google.firebase.firestore.ListenerRegistration? = null
        if (uid != null) {
            registration = db.collection("notifications")
                .whereEqualTo("recipientUid", uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null) {
                        notifications = snapshot.documents.map { ClmsNotification.fromDocument(it) }
                            .sortedByDescending { it.timestamp }
                    }
                    isLoading = false
                }
        } else {
            isLoading = false
        }
        onDispose {
            registration?.remove()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF142B4A))
                }
                Text(
                    text = "System Notifications",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF142B4A),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (notifications.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Text(
                        text = "No notifications yet.",
                        modifier = Modifier.padding(24.dp),
                        color = Color(0xFF64748B)
                    )
                }
            }
        } else {
            items(notifications.size) { index ->
                val notif = notifications[index]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = if (notif.isRead) Color.White else Color(0xFFEFF6FF)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = notif.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color(0xFF142B4A)
                            )
                            if (!notif.isRead) {
                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF2563EB)) {
                                    Text("NEW", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }

                        Text(
                            text = notif.description,
                            fontSize = 13.sp,
                            color = Color(0xFF334155)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            if (notif.referenceNumber.isNotBlank()) {
                                Text("Ref: ${notif.referenceNumber}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF2563EB))
                            }
                            Text(notif.timestamp, fontSize = 11.sp, color = Color(0xFF94A3B8))
                        }
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// CLMS BOTTOM NAVIGATION BAR (INTERACTIVE & RESPONSIVE)
// --------------------------------------------------
@Composable
fun ClmsBottomNavBar(
    currentRole: String,
    currentTab: String,
    onTabSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (currentRole.lowercase()) {
                "administrator" -> {
                    BottomNavIcon(icon = Icons.Filled.Home, label = "Home", isSelected = currentTab == "Home") { onTabSelected("Home") }
                    BottomNavIcon(icon = Icons.Filled.Place, label = "Labs", isSelected = currentTab == "Labs") { onTabSelected("Labs") }
                    BottomNavIcon(icon = Icons.Filled.Computer, label = "Equipment", isSelected = currentTab == "Equipment") { onTabSelected("Equipment") }
                    BottomNavIcon(icon = Icons.Filled.Group, label = "Users", isSelected = currentTab == "Users") { onTabSelected("Users") }
                    BottomNavIcon(icon = Icons.Filled.MoreHoriz, label = "More", isSelected = currentTab == "More") { onTabSelected("More") }
                }
                "technician" -> {
                    BottomNavIcon(icon = Icons.Filled.Home, label = "Home", isSelected = currentTab == "Home") { onTabSelected("Home") }
                    BottomNavIcon(icon = Icons.Filled.Assignment, label = "Tasks", isSelected = currentTab == "Tasks") { onTabSelected("Tasks") }
                    BottomNavIcon(icon = Icons.Filled.Build, label = "Repairs", isSelected = currentTab == "Repairs") { onTabSelected("Repairs") }
                    BottomNavIcon(icon = Icons.Filled.Notifications, label = "Notifications", isSelected = currentTab == "Notifications") { onTabSelected("Notifications") }
                    BottomNavIcon(icon = Icons.Filled.Person, label = "Profile", isSelected = currentTab == "Profile") { onTabSelected("Profile") }
                }
                else -> { // Lab Attendant
                    BottomNavIcon(icon = Icons.Filled.Home, label = "Home", isSelected = currentTab == "Home") { onTabSelected("Home") }
                    BottomNavIcon(icon = Icons.Filled.Computer, label = "Equipment", isSelected = currentTab == "Equipment") { onTabSelected("Equipment") }
                    BottomNavIcon(icon = Icons.Filled.Warning, label = "Report", isSelected = currentTab == "Report") { onTabSelected("Report") }
                    BottomNavIcon(icon = Icons.Filled.Notifications, label = "Notifications", isSelected = currentTab == "Notifications") { onTabSelected("Notifications") }
                    BottomNavIcon(icon = Icons.Filled.Person, label = "Profile", isSelected = currentTab == "Profile") { onTabSelected("Profile") }
                }
            }
        }
    }
}

@Composable
fun BottomNavIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (isSelected) Color(0xFF2563EB) else Color(0xFF64748B)
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 11.sp, color = tint, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}
