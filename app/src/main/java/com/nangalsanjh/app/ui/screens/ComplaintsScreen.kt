// ComplaintsScreen.kt — FULL FILE (24hr cooldown per user + fixed empty-state Report Issue button)

package com.nangalsanjh.app.ui.screens

import com.nangalsanjh.app.ui.bouncy.Button
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import com.nangalsanjh.app.theme.*
import com.nangalsanjh.app.viewmodel.ComplaintModel
import com.nangalsanjh.app.viewmodel.ComplaintViewModel
import com.nangalsanjh.app.viewmodel.PointsViewModel

const val COMPLAINT_COOLDOWN_MS = 24L * 60 * 60 * 1000

@Composable
fun ComplaintsScreen(userRole: String, userName: String = "") {
    val complaintViewModel: ComplaintViewModel = viewModel()
    val pointsViewModel: PointsViewModel = viewModel()
    val complaints by complaintViewModel.complaints.collectAsState()
    val isLoading by complaintViewModel.isLoading.collectAsState()
    val submitSuccess by complaintViewModel.submitSuccess.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var showComplaintDialog by remember { mutableStateOf(false) }
    var showCooldownDialog by remember { mutableStateOf(false) }

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            showComplaintDialog = false
            complaintViewModel.resetSubmitSuccess()
            pointsViewModel.addPoints("complaint")
        }
    }

    val lastOwnComplaintTime = remember(complaints, currentUid) {
        complaints.filter { it.uid == currentUid }.maxOfOrNull { it.timeStamp } ?: 0L
    }
    val cooldownRemainingMs = remember(lastOwnComplaintTime) {
        (COMPLAINT_COOLDOWN_MS - (System.currentTimeMillis() - lastOwnComplaintTime)).coerceAtLeast(0)
    }
    val isOnCooldown = cooldownRemainingMs > 0 && lastOwnComplaintTime > 0

    fun handleReportClick() {
        if (isOnCooldown) showCooldownDialog = true
        else showComplaintDialog = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isLoading && complaints.isEmpty()) {
            SkeletonList()
        } else if (complaints.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                NSEmptyState(
                    icon = Icons.Default.Assignment,
                    title = tr("No complaints yet"),
                    subtitle = tr("Be the first to report a civic issue"),
                    actionText = "",
                    onAction = null
                )
                if (userRole == "seeker") {
                    Spacer(Modifier.height(Spacing.lg))
                    NSButton(
                        text = tr("Report Issue"),
                        onClick = { handleReportClick() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                ScreenHeader(
                    eyebrow = tr("COMPLAINTS  ·  ਸ਼ਿਕਾਇਤਾਂ"),
                    title = if (userRole == "admin") "Citizen complaints" else "Civic issues in Nangal",
                    subtitle = tr("Track reports from pending to resolved.")
                )
                if (userRole == "seeker" && isOnCooldown) {
                    val hoursLeft = (cooldownRemainingMs / (60 * 60 * 1000)) + 1
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                        shape = Radius.sm,
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.08f)
                    ) {
                        Text(
                            trl("You can file your next complaint in ${hoursLeft}h", "अगली शिकायत ${hoursLeft} घंटे बाद दर्ज कर सकते हैं", "ਅਗਲੀ ਸ਼ਿਕਾਇਤ ${hoursLeft} ਘੰਟੇ ਬਾਅਦ ਦਰਜ ਕਰ ਸਕਦੇ ਹੋ"),
                            modifier = Modifier.padding(Spacing.md),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    items(complaints) { complaint ->
                        RealComplaintCard(
                            complaint = complaint,
                            userRole = userRole,
                            onStatusUpdate = { id, status, update ->
                                complaintViewModel.updateComplaintStatus(id, status, update)
                            },
                            onDelete = { id -> complaintViewModel.deleteComplaint(id) },
                            onAddPoints = { uid, pts, reason ->
                                pointsViewModel.addPointsToUser(uid, pts, reason)
                            }
                        )
                    }
                }
            }
        }

        if (userRole == "seeker" || userRole.isEmpty()) {
            FloatingActionButton(
                onClick = { handleReportClick() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(Spacing.lg),
                shape = Radius.md,
                containerColor = if (isOnCooldown) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(
                    Icons.Default.Add, null,
                    tint = if (isOnCooldown) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }

    if (showComplaintDialog) {
        NewComplaintDialog(
            onDismiss = { showComplaintDialog = false },
            onSubmit = { category, description, location, lat, lng ->
                complaintViewModel.submitComplaint(userName, category, description, location, lat, lng)
            },
            isLoading = isLoading
        )
    }

    if (showCooldownDialog) {
        val hoursLeft = (cooldownRemainingMs / (60 * 60 * 1000)) + 1
        AlertDialog(
            onDismissRequest = { showCooldownDialog = false },
            shape = Radius.xl,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(tr("⏳ Please wait"), style = MaterialTheme.typography.titleMedium) },
            text = {
                Text(
                    trl("You already filed a complaint recently. You can file your next one in about ${hoursLeft} hour(s), to prevent spam.", "आपने हाल ही में शिकायत दर्ज की है। स्पैम रोकने के लिए अगली शिकायत लगभग ${hoursLeft} घंटे बाद दर्ज करें।", "ਤੁਸੀਂ ਹਾਲ ਹੀ ਵਿੱਚ ਸ਼ਿਕਾਇਤ ਦਰਜ ਕੀਤੀ ਹੈ। ਸਪੈਮ ਰੋਕਣ ਲਈ ਅਗਲੀ ਸ਼ਿਕਾਇਤ ਲਗਭਗ ${hoursLeft} ਘੰਟੇ ਬਾਅਦ ਦਰਜ ਕਰੋ।"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                NSButton(text = tr("Okay"), onClick = { showCooldownDialog = false }, modifier = Modifier.fillMaxWidth())
            }
        )
    }
}

@Composable
fun RealComplaintCard(
    complaint: ComplaintModel,
    userRole: String,
    onStatusUpdate: (String, String, String) -> Unit,
    onDelete: (String) -> Unit,
    onAddPoints: (String, Int, String) -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPointsDialog by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf("In Review") }
    var updateText by remember { mutableStateOf("") }
    var pointsToAdd by remember { mutableStateOf("") }
    var pointsReason by remember { mutableStateOf("") }
    val timeAgo: String = remember(complaint.timeStamp) { getTimeAgo(complaint.timeStamp) }

    val statusColor = when (complaint.status) {
        "Resolved" -> NangalColors.Green
        "In Review" -> NangalColors.Yellow
        else -> NangalColors.Red
    }

    val statusIcon = when (complaint.status) {
        "Resolved" -> Icons.Default.CheckCircle
        "In Review" -> Icons.Default.Sync
        else -> Icons.Default.ErrorOutline
    }

    NSCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.accentGlow(statusColor, pulse = complaint.status == "Pending").padding(Spacing.lg)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    NSAvatar(
                        icon = statusIcon,
                        size = 44.dp,
                        color = statusColor
                    )
                    Spacer(modifier = Modifier.width(Spacing.md))
                    Column {
                        Text(
                            complaint.category,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            timeAgo,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    NSStatusBadge(text = complaint.status, color = statusColor)

                    if (userRole == "admin") {
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.MoreVert,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                DropdownMenuItem(
                                    text = { Text(tr("Mark In Review"), style = MaterialTheme.typography.bodyMedium) },
                                    leadingIcon = { Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { selectedStatus = "In Review"; showMenu = false; showUpdateDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text(tr("Mark Resolved"), style = MaterialTheme.typography.bodyMedium) },
                                    leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                    onClick = { selectedStatus = "Resolved"; showMenu = false; showUpdateDialog = true }
                                )
                                DropdownMenuItem(
                                    text = { Text(tr("Add Points"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface) },
                                    leadingIcon = { Text("🏅", fontSize = 14.sp) },
                                    onClick = { showMenu = false; showPointsDialog = true }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                DropdownMenuItem(
                                    text = { Text(tr("Delete"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp)) },
                                    onClick = { showMenu = false; showDeleteDialog = true }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.md))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(complaint.reporter, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(Spacing.sm))

            Text(
                complaint.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(Spacing.sm))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(complaint.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(Spacing.md))
            ComplaintTimeline(complaint.status, statusColor)

            if (complaint.departmentUpdate.isNotEmpty()) {
                Spacer(modifier = Modifier.height(Spacing.md))
                NSDivider()
                Spacer(modifier = Modifier.height(Spacing.md))
                Surface(
                    shape = Radius.sm,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(Spacing.md),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.AccountBalance, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp).padding(top = 2.dp))
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(
                            complaint.departmentUpdate,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            shape = Radius.xl,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(tr("Update Status"), style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    NSStatusBadge(
                        text = "→ $selectedStatus",
                        color = if (selectedStatus == "Resolved") NangalColors.Green else NangalColors.Yellow
                    )
                    NSTextField(value = updateText, onValueChange = { updateText = it }, label = tr("Department Note"), placeholder = tr("Add update for citizen..."), singleLine = false, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                NSButton(
                    text = tr("Update"),
                    onClick = { onStatusUpdate(complaint.id, selectedStatus, updateText); showUpdateDialog = false },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            dismissButton = { NSOutlinedButton(text = tr("Cancel"), onClick = { showUpdateDialog = false }, modifier = Modifier.fillMaxWidth()) }
        )
    }

    if (showPointsDialog) {
        AlertDialog(
            onDismissRequest = { showPointsDialog = false },
            shape = Radius.xl,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏅", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(Spacing.sm))
                    Text(tr("Add Seva Points"), style = MaterialTheme.typography.titleMedium)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Text(trl("Reporter: ${complaint.reporter}", "शिकायतकर्ता: ${complaint.reporter}", "ਸ਼ਿਕਾਇਤਕਰਤਾ: ${complaint.reporter}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        listOf("10", "25", "50", "100").forEach { pts ->
                            FilterChip(
                                selected = pointsToAdd == pts,
                                onClick = { pointsToAdd = pts },
                                label = { Text("+$pts", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                    selectedLabelColor = MaterialTheme.colorScheme.background
                                )
                            )
                        }
                    }

                    NSTextField(value = pointsToAdd, onValueChange = { pointsToAdd = it }, label = tr("Custom Points"), placeholder = "1–500", modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    NSTextField(value = pointsReason, onValueChange = { pointsReason = it }, label = tr("Reason"), placeholder = tr("Why giving points?"), modifier = Modifier.fillMaxWidth())

                    NSCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(Spacing.md)) {
                            Text(tr("Points Levels"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(Spacing.sm))
                            listOf("🌱 Nagarik" to "0-99", "🥉 Seva Sevak" to "100-199", "🥈 Seva Mitra" to "200-299", "⭐ Seva Ratna" to "300-499", "🏆 Seva Samrat" to "500+").forEach { (level, range) ->
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(level, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(range, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                NSButton(
                    text = "Add ${pointsToAdd.ifBlank { "0" }} Points",
                    onClick = {
                        val pts = pointsToAdd.toIntOrNull() ?: 0
                        if (pts > 0) onAddPoints(complaint.uid, pts.coerceAtMost(500), pointsReason.ifBlank { "Admin reward" })
                        showPointsDialog = false
                        pointsToAdd = ""
                        pointsReason = ""
                    },
                    enabled = pointsToAdd.toIntOrNull()?.let { it > 0 } == true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            dismissButton = { NSOutlinedButton(text = tr("Cancel"), onClick = { showPointsDialog = false; pointsToAdd = ""; pointsReason = "" }, modifier = Modifier.fillMaxWidth()) }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = Radius.xl,
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text(tr("Delete Complaint"), style = MaterialTheme.typography.titleMedium) },
            text = { Text(tr("This action cannot be undone."), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { onDelete(complaint.id); showDeleteDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = Radius.md,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(tr("Delete"), style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = { NSOutlinedButton(text = tr("Cancel"), onClick = { showDeleteDialog = false }, modifier = Modifier.fillMaxWidth()) }
        )
    }
}

@Composable
fun NewComplaintDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Double, Double) -> Unit,
    isLoading: Boolean = false
) {
    val context = LocalContext.current
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("🕳️ Pothole") }
    var customCategory by remember { mutableStateOf("") }
    var latitude by remember { mutableDoubleStateOf(0.0) }
    var longitude by remember { mutableDoubleStateOf(0.0) }
    var locationFetched by remember { mutableStateOf(false) }
    val isOther = selectedCategory == "❓ Other"

    val categories = listOf("🕳️ Pothole", "💡 Street Light", "🗑️ Garbage", "💧 Water Leakage", "🚧 Road", "⚡ Electricity", "🏫 School", "🏥 Hospital", "🌳 Parks", "❓ Other")

    val locationPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc ->
                loc?.let { latitude = it.latitude; longitude = it.longitude; locationFetched = true }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = Radius.xl,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(tr("Report Issue"), style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                Text(tr("Category"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.onBackground,
                                selectedLabelColor = MaterialTheme.colorScheme.background
                            )
                        )
                    }
                }

                if (isOther) {
                    NSTextField(value = customCategory, onValueChange = { customCategory = it }, label = tr("Specify Issue"), modifier = Modifier.fillMaxWidth())
                }

                NSTextField(value = description, onValueChange = { description = it }, label = tr("Describe the Issue"), trailingContent = { VoiceMicButton(onText = { description = (description + " " + it).trim() }) }, singleLine = false, minLines = 3, modifier = Modifier.fillMaxWidth())
                NSTextField(value = location, onValueChange = { location = it }, label = tr("Location / Area"), leadingIcon = Icons.Default.LocationOn, modifier = Modifier.fillMaxWidth())

                Surface(
                    shape = Radius.md,
                    color = if (locationFetched) NangalColors.Green.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                LocationServices.getFusedLocationProviderClient(context).lastLocation.addOnSuccessListener { loc ->
                                    loc?.let { latitude = it.latitude; longitude = it.longitude; locationFetched = true }
                                }
                            } else {
                                locationPermLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.MyLocation, null, tint = if (locationFetched) NangalColors.Green else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(
                            if (locationFetched) "📍 Location Captured" else "Use GPS Location",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (locationFetched) NangalColors.Green else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            NSButton(
                text = tr("Submit"),
                onClick = {
                    val cat = if (isOther && customCategory.isNotBlank()) "❓ $customCategory" else selectedCategory
                    onSubmit(cat, description, location, latitude, longitude)
                },
                enabled = description.isNotBlank() && location.isNotBlank() && (!isOther || customCategory.isNotBlank()),
                isLoading = isLoading,
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = { NSOutlinedButton(text = tr("Cancel"), onClick = onDismiss, modifier = Modifier.fillMaxWidth()) }
    )
}

/** Reported → In Review → Resolved progress line. */
@Composable
private fun ComplaintTimeline(status: String, color: Color) {
    val reached = when (status) { "Resolved" -> 3; "In Review" -> 2; else -> 1 }
    val steps = listOf("Reported", "In Review", "Resolved")
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            steps.forEachIndexed { i, _ ->
                val on = i < reached
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(if (on) color else MaterialTheme.colorScheme.outlineVariant)
                )
                if (i < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (i + 1 < reached) color else MaterialTheme.colorScheme.outlineVariant)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            steps.forEach {
                Text(tr(it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}