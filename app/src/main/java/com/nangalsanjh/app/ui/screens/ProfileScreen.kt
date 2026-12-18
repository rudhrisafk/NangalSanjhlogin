package com.nangalsanjh.app.ui.screens

import com.nangalsanjh.app.ui.bouncy.Button
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.nangalsanjh.app.viewmodel.ComplaintViewModel
import com.nangalsanjh.app.viewmodel.Post
import com.nangalsanjh.app.viewmodel.PointsViewModel
import com.nangalsanjh.app.viewmodel.PostViewModel
import com.nangalsanjh.app.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    userName: String,
    userRole: String,
    onLogout: () -> Unit = {},
    onRoleSwitch: ((String) -> Unit)? = null,
) {
    val profileViewModel: ProfileViewModel = viewModel()
    val pointsViewModel: PointsViewModel = viewModel()
    val profile by profileViewModel.profile.collectAsState()
    val isLoading by profileViewModel.isLoading.collectAsState()
    val updateSuccess by profileViewModel.updateSuccess.collectAsState()
    val userPoints by pointsViewModel.userPoints.collectAsState()

    var showEditDialog by remember { mutableStateOf(value = false) }
    var showCategoryDialog by remember { mutableStateOf(value = false) }
    var showBloodGroupDialog by remember { mutableStateOf(value = false) }
    var showMyWork by remember { mutableStateOf(value = false) }
    var showMyJobRequests by remember { mutableStateOf(value = false) }
    var showMyComplaints by remember { mutableStateOf(value = false) }
    var showAbout by remember { mutableStateOf(value = false) }
    var showSwitchProfile by remember { mutableStateOf(value = false) }
    var showMyJobs by remember { mutableStateOf(value = false) }
    var showMyEarnings by remember { mutableStateOf(value = false) }
    var showMessages by remember { mutableStateOf(value = false) }
    var showDeleteAccount by remember { mutableStateOf(value = false) }

    LaunchedEffect(updateSuccess) {
        if (updateSuccess) {
            showEditDialog = false
            showCategoryDialog = false
            showBloodGroupDialog = false
            profileViewModel.resetUpdateSuccess()
        }
    }

    val currentRole = userRole

    val roleEmoji = when (currentRole) {
        "worker" -> "👷"
        "admin" -> "🏛️"
        else -> "👤"
    }

    if (showMyWork) {
        MyWorkScreen { showMyWork = false }
        return
    }

    if (showMyJobs) {
        MyJobsWorkerScreen { showMyJobs = false }
        return
    }

    if (showMyJobRequests) {
        MyJobRequestsScreen { showMyJobRequests = false }
        return
    }

    if (showMyComplaints) {
        MyComplaintsScreen { showMyComplaints = false }
        return
    }

    if (showAbout) {
        AboutScreen { showAbout = false }
        return
    }

    if (showMyEarnings) {
        MyEarningsScreen { showMyEarnings = false }
        return
    }

    if (showMessages) {
        ChatInboxScreen { showMessages = false }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        listOf(com.nangalsanjh.app.theme.InkOnLight, Color(0xFF173B6B))
                    )
                )
                .padding(vertical = 24.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
        Surface(
            shape = RoundedCornerShape(50.dp),
            color = Color.White,
            modifier = Modifier
                .size(96.dp)
                .border(2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    (profile.name.ifEmpty { userName }).trim().take(1).uppercase().ifEmpty { "N" },
                    style = MaterialTheme.typography.displayMedium,
                    color = com.nangalsanjh.app.theme.InkOnLight
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading && profile.name.isEmpty()) {
            CircularProgressIndicator(color = Color.White)
        } else {
            Text(
                profile.name.ifEmpty { userName },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                profile.phone,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.glass(RoundedCornerShape(20.dp), 0.16f, 0.30f)) {
                    Text(
                        currentRole.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (profile.bloodGroup.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFFFFE3E5)
                    ) {
                        Text(
                            "🩸 ${profile.bloodGroup}",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = Color(0xFFB3101B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (profile.address.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Home, null,
                        tint = Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        profile.address,
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (currentRole == "seeker") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = com.nangalsanjh.app.theme.InkOnLight
                )
            ) {
                Box(modifier = Modifier.aurora(listOf(Color(0xFF3A7BFF).copy(alpha = 0.30f), Color(0xFF8E5BFF).copy(alpha = 0.20f)), 11000)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                userPoints.level,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                trl("${userPoints.points} Seva Points", "${userPoints.points} सेवा पॉइंट्स", "${userPoints.points} ਸੇਵਾ ਪੁਆਇੰਟ"),
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                        Box(modifier = Modifier.glass(RoundedCornerShape(14.dp), 0.18f, 0.34f)) {
                            Text(
                                animatedInt(userPoints.points).toString(),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    val progress = (userPoints.points.toFloat() /
                            userPoints.nextLevelPoints.toFloat()).coerceIn(0f, 1f)

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF6FA2FF),
                        trackColor = Color.White.copy(alpha = 0.15f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        trl("${userPoints.points}/${userPoints.nextLevelPoints} pts to next level", "अगले स्तर तक ${userPoints.points}/${userPoints.nextLevelPoints} पॉइंट्स", "ਅਗਲੇ ਪੱਧਰ ਤੱਕ ${userPoints.points}/${userPoints.nextLevelPoints} ਪੁਆਇੰਟ"),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(modifier = Modifier.glass(RoundedCornerShape(12.dp), 0.10f, 0.22f)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                tr("🏆 Seva Points Levels"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            listOf(
                                "🌱 Nagarik" to "0 - 99",
                                "🥉 Seva Sevak" to "100 - 199",
                                "🥈 Seva Mitra" to "200 - 299",
                                "⭐ Seva Ratna" to "300 - 499",
                                "🏆 Seva Samrat" to "500+"
                            ).forEach { (level, range) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        level,
                                        fontSize = 12.sp,
                                        color = if (userPoints.level == level)
                                            Color(0xFF8FB8FF)
                                        else
                                            Color.White.copy(alpha = 0.7f),
                                        fontWeight = if (userPoints.level == level)
                                            FontWeight.Bold else FontWeight.Normal
                                    )
                                    Text(
                                        range,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.45f)
                                    )
                                }
                            }
                        }
                    }
                }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(count = profile.postsCount.toString(), label = tr("Posts"), emoji = "📝")
                HorizontalDivider(
                    modifier = Modifier.height(50.dp).width(1.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
                StatCard(
                    count = profile.complaintsCount.toString(),
                    label = tr("Complaints"),
                    emoji = "📋"
                )
                if (currentRole == "worker") {
                    HorizontalDivider(
                        modifier = Modifier.height(50.dp).width(1.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    )
                    StatCard(count = profile.jobsDone.toString(), label = tr("Jobs"), emoji = "✅")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ProfileMenuItem(
            icon = Icons.Default.Edit,
            title = tr("Edit Profile"),
            subtitle = tr("Change name or address"),
            onClick = { showEditDialog = true }
        )

        if (currentRole == "worker") {
            Spacer(modifier = Modifier.height(8.dp))
            ProfileMenuItem(
                icon = Icons.Default.Build,
                title = tr("Change Work Category"),
                subtitle = profile.category.ifEmpty { "Set your category" },
                onClick = { showCategoryDialog = true }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        ProfileMenuItem(
            icon = Icons.Default.Favorite,
            title = tr("Blood Group"),
            subtitle = if (profile.bloodGroup.isEmpty()) "Set your blood group"
            else "Current: ${profile.bloodGroup}",
            onClick = { showBloodGroupDialog = true }
        )

        if (currentRole == "worker") {
            Spacer(modifier = Modifier.height(8.dp))
            ProfileMenuItem(
                icon = Icons.AutoMirrored.Filled.Article,
                title = tr("My Work"),
                subtitle = trl("${profile.postsCount}/${PostViewModel.MAX_WORKER_POSTS} active posts", "${profile.postsCount}/${PostViewModel.MAX_WORKER_POSTS} चालू पोस्ट", "${profile.postsCount}/${PostViewModel.MAX_WORKER_POSTS} ਚਾਲੂ ਪੋਸਟਾਂ"),
                onClick = { showMyWork = true }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProfileMenuItem(
                icon = Icons.Default.Work,
                title = tr("My Jobs"),
                subtitle = tr("Jobs you've accepted"),
                onClick = { showMyJobs = true }
            )
        }

        if (currentRole == "worker") {
            Spacer(modifier = Modifier.height(8.dp))
            ProfileMenuItem(
                icon = Icons.Default.AccountBalanceWallet,
                title = tr("My Earnings"),
                subtitle = tr("Track your income & history"),
                onClick = { showMyEarnings = true }
            )
        }

        if (currentRole == "seeker") {
            Spacer(modifier = Modifier.height(8.dp))
            ProfileMenuItem(
                icon = Icons.Default.Report,
                title = tr("My Complaints"),
                subtitle = trl("${profile.complaintsCount} complaints", "${profile.complaintsCount} शिकायतें", "${profile.complaintsCount} ਸ਼ਿਕਾਇਤਾਂ"),
                onClick = { showMyComplaints = true }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ProfileMenuItem(
                icon = Icons.Default.Assignment,
                title = tr("My Job Requests"),
                subtitle = tr("Auto-deletes after 48 hrs"),
                onClick = { showMyJobRequests = true }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        ProfileMenuItem(
            icon = Icons.Default.Chat,
            title = tr("Messages"),
            subtitle = tr("Chat with workers and customers"),
            onClick = { showMessages = true }
        )

        Spacer(modifier = Modifier.height(10.dp))
        ProfileMenuItem(
            icon = Icons.Default.Info,
            title = tr("About Nangal Seva"),
            subtitle = "Version 1.0 • Nangal, Punjab",
            onClick = { showAbout = true }
        )

        Spacer(modifier = Modifier.height(10.dp))
        ProfileMenuItem(
            icon = Icons.Default.SwitchAccount,
            title = tr("Switch Profile"),
            subtitle = "Currently: ${currentRole.replaceFirstChar { it.uppercase() }}",
            onClick = { showSwitchProfile = true }
        )

        Spacer(modifier = Modifier.height(10.dp))
        ProfileMenuItem(
            icon = Icons.AutoMirrored.Filled.Logout,
            title = tr("Logout"),
            subtitle = tr("Sign out from app"),
            onClick = onLogout,
            isDestructive = true
        )

        Spacer(modifier = Modifier.height(10.dp))
        ProfileMenuItem(
            icon = Icons.Default.DeleteForever,
            title = tr("Delete Account"),
            subtitle = tr("Permanently remove your account and data"),
            onClick = { showDeleteAccount = true },
            isDestructive = true
        )

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showEditDialog) {
        EditProfileDialog(
            currentName = profile.name,
            currentAddress = profile.address,
            isLoading = isLoading,
            onDismiss = { showEditDialog = false },
        ) { name, address -> profileViewModel.updateProfile(name, address) }
    }

    if (showCategoryDialog) {
        ChangeCategoryDialog(
            currentCategory = profile.category,
            isLoading = isLoading,
            onDismiss = { showCategoryDialog = false },
            onSave = { newCategory -> profileViewModel.updateCategory(newCategory) }
        )
    }

    if (showBloodGroupDialog) {
        ChangeBloodGroupDialog(
            currentBloodGroup = profile.bloodGroup,
            currentIsDonor = profile.isDonor,
            isLoading = isLoading,
            onDismiss = { showBloodGroupDialog = false },
            onSave = { bloodGroup, isDonor ->
                profileViewModel.updateBloodGroup(bloodGroup, isDonor)
            }
        )
    }

    if (showDeleteAccount) {
        val deleteContext = androidx.compose.ui.platform.LocalContext.current
        AlertDialog(
            onDismissRequest = { showDeleteAccount = false },
            title = { Text(tr("Delete Account"), fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    trl(
                        "This permanently deletes your profile and your posts. This cannot be undone.",
                        "इससे आपकी प्रोफ़ाइल और पोस्ट हमेशा के लिए हट जाएंगी। इसे वापस नहीं किया जा सकता।",
                        "ਇਹ ਤੁਹਾਡੀ ਪ੍ਰੋਫਾਈਲ ਅਤੇ ਪੋਸਟਾਂ ਨੂੰ ਹਮੇਸ਼ਾ ਲਈ ਹਟਾ ਦੇਵੇਗਾ। ਇਸਨੂੰ ਵਾਪਸ ਨਹੀਂ ਕੀਤਾ ਜਾ ਸਕਦਾ।"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteAccount = false
                        val user = FirebaseAuth.getInstance().currentUser
                        val db = FirebaseFirestore.getInstance()
                        if (user != null) {
                            val uid = user.uid
                            db.collection("posts").whereEqualTo("uid", uid).get()
                                .addOnSuccessListener { snap -> snap.documents.forEach { it.reference.delete() } }
                            db.collection("users").document(uid).delete()
                                .addOnSuccessListener {
                                    user.delete()
                                        .addOnSuccessListener { onLogout() }
                                        .addOnFailureListener {
                                            // Firebase needs a recent login to delete the sign-in itself
                                            android.widget.Toast.makeText(
                                                deleteContext,
                                                "Profile deleted. Please log in again and delete once more to remove your sign-in.",
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                            onLogout()
                                        }
                                }
                                .addOnFailureListener {
                                    android.widget.Toast.makeText(
                                        deleteContext, "Couldn't delete. Check your internet and try again.",
                                        android.widget.Toast.LENGTH_LONG
                                    ).show()
                                }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(tr("Delete")) }
            },
            dismissButton = { TextButton(onClick = { showDeleteAccount = false }) { Text(tr("Cancel")) } }
        )
    }

    if (showSwitchProfile) {
        SwitchProfileDialog(
            currentRole = currentRole,
            onDismiss = { showSwitchProfile = false },
            onSwitch = { newRole ->
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                    ?: return@SwitchProfileDialog
                FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .update("role", newRole)
                    .addOnSuccessListener {
                        showSwitchProfile = false
                        onRoleSwitch?.invoke(newRole)
                    }
            }
        )
    }
}

// ── Switch Profile Dialog ────────────────────────────────────
@Composable
fun SwitchProfileDialog(
    currentRole: String,
    onDismiss: () -> Unit,
    onSwitch: (String) -> Unit
) {
    var selectedRole by remember { mutableStateOf(currentRole) }
    var showAdminPasscode by remember { mutableStateOf(value = false) }
    var passcode by remember { mutableStateOf("") }
    var passcodeError by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }

    if (showAdminPasscode) {
        AlertDialog(
            onDismissRequest = {
                showAdminPasscode = false
                passcode = ""
                passcodeError = null
            },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Lock, null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(tr("Admin Passcode"), fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Text(
                        tr("Enter department passcode to switch to Admin role"),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = passcode,
                        onValueChange = {
                            passcode = it
                            passcodeError = null
                        },
                        label = { Text(tr("Passcode")) },
                        singleLine = true,
                        visualTransformation = if (showPassword)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Default.VisibilityOff
                                    else Icons.Default.Visibility,
                                    null,
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isError = passcodeError != null
                    )
                    if (passcodeError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            passcodeError!!,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passcode == ADMIN_PASSCODE) {
                            onSwitch("admin")
                            showAdminPasscode = false
                            passcode = ""
                        } else {
                            passcodeError = "⚠️ Invalid passcode"
                            passcode = ""
                        }
                    },
                    enabled = passcode.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) { Text(tr("Verify & Switch")) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAdminPasscode = false
                        passcode = ""
                        passcodeError = null
                    }
                ) { Text(tr("Cancel")) }
            }
        )
        return
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.SwitchAccount, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(tr("Switch Profile"), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column {
                Text(
                    tr("Select your role. Admin requires a passcode."),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(16.dp))

                listOf(
                    Triple("seeker", "👤", "Find workers & report issues"),
                    Triple("worker", "👷", "Offer your services"),
                    Triple("admin", "🏛️", "Municipal Official (passcode required)")
                ).forEach { (role, emoji, desc) ->
                    val isSelected = selectedRole == role
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.secondaryContainer
                            else
                                MaterialTheme.colorScheme.surface
                        ),
                        border = if (isSelected)
                            BorderStroke(
                                2.dp, MaterialTheme.colorScheme.primary
                            )
                        else null,
                        onClick = { selectedRole = role }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(emoji, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    role.replaceFirstChar { it.uppercase() },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isSelected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    desc,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            if (role == "admin") {
                                Icon(
                                    Icons.Default.Lock, null,
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.CheckCircle, null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedRole == currentRole) {
                        onDismiss()
                        return@Button
                    }
                    if (selectedRole == "admin") {
                        showAdminPasscode = true
                    } else {
                        onSwitch(selectedRole)
                    }
                },
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    if (selectedRole == "admin") "Continue →"
                    else "Switch to ${selectedRole.replaceFirstChar { it.uppercase() }}"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
        }
    )
}

// ── My Work Screen (worker) — edit / delete / 5-post limit ───
@Composable
fun MyWorkScreen(onBack: () -> Unit) {
    val postViewModel: PostViewModel = viewModel()
    val allPosts by postViewModel.posts.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()
    val postSuccess by postViewModel.postSuccess.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val myPosts = allPosts.filter { it.uid == currentUid && it.userRole == "worker" }

    var editingPost by remember { mutableStateOf<Post?>(null) }
    var deletingPostId by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(postSuccess) {
        if (postSuccess) {
            showAddDialog = false
            postViewModel.resetPostSuccess()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                }
                Column {
                    Text(tr("My Work"), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        trl("${myPosts.size}/${PostViewModel.MAX_WORKER_POSTS} active posts", "${myPosts.size}/${PostViewModel.MAX_WORKER_POSTS} चालू पोस्ट", "${myPosts.size}/${PostViewModel.MAX_WORKER_POSTS} ਚਾਲੂ ਪੋਸਟਾਂ"),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onSurface)
                }
            } else if (myPosts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📭", fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(tr("No work posted yet"), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(tr("Tap + to post your services"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    }
                }
            } else {
                if (myPosts.size >= PostViewModel.MAX_WORKER_POSTS) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                    ) {
                        Text(
                            "⚠️ Limit reached (${PostViewModel.MAX_WORKER_POSTS} max). Edit an existing post instead of adding a new one.",
                            modifier = Modifier.padding(10.dp),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(myPosts) { post ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(post.category, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Row {
                                        IconButton(onClick = { editingPost = post }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                        IconButton(onClick = { deletingPostId = post.id }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(post.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                if (post.price.isNotEmpty() || post.availability.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        if (post.price.isNotEmpty()) {
                                            Text("💰 ${post.price}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                        if (post.availability.isNotEmpty()) {
                                            Text("🕐 ${post.availability}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val hoursLeft = ((PostViewModel.WORKER_POST_EXPIRY_MS - (System.currentTimeMillis() - post.timeStamp)) / (60 * 60 * 1000)).toInt().coerceAtLeast(0)
                                Text(
                                    trl("Expires in ${hoursLeft}h — repost after expiry", "${hoursLeft} घंटे में समाप्त — बाद में दोबारा डालें", "${hoursLeft} ਘੰਟੇ ਵਿੱਚ ਖਤਮ — ਬਾਅਦ ਵਿੱਚ ਦੁਬਾਰਾ ਪਾਓ"),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Default.Add, contentDescription = "Post New Work", tint = MaterialTheme.colorScheme.onPrimary)
        }
    }

    if (showAddDialog) {
        WorkerPostDialog(
            onDismiss = { showAddDialog = false },
            onPost = { cat, desc, price, avail ->
                postViewModel.createWorkerPost("You", cat, desc, price, avail)
            },
            isLoading = isLoading
        )
    }

    editingPost?.let { post ->
        EditWorkerPostDialog(
            post = post,
            onDismiss = { editingPost = null },
            onSave = { cat, desc, price, avail ->
                postViewModel.editWorkerPost(post.id, cat, desc, price, avail)
                editingPost = null
            }
        )
    }

    deletingPostId?.let { postId ->
        AlertDialog(
            onDismissRequest = { deletingPostId = null },
            title = { Text(tr("Delete this post?"), fontWeight = FontWeight.Bold) },
            text = { Text(tr("This can't be undone."), fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = { postViewModel.deletePost(postId); deletingPostId = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(tr("Delete")) }
            },
            dismissButton = { TextButton(onClick = { deletingPostId = null }) { Text(tr("Cancel")) } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditWorkerPostDialog(
    post: Post,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var description by remember { mutableStateOf(post.description) }
    var price by remember { mutableStateOf(post.price) }
    var availability by remember { mutableStateOf(post.availability) }
    var selectedCategory by remember { mutableStateOf(post.category) }
    var showAvailabilityMenu by remember { mutableStateOf(false) }

    val categories = listOf("🔧 Plumber", "⚡ Electrician", "🎨 Painter", "🪚 Carpenter", "🧹 Cleaner", "👷 Labour", "🚗 Automobile", "🩺 Medical Tests", "🚕 Taxi Service", "🐾 Veterinary", "❓ Other")
    val availabilityOptions = listOf("9 AM - 7 PM", "Morning only", "Evening only", "Weekdays only", "Weekends only", "Anytime")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Edit Work Post"), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(tr("Category"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(tr("Description")) }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text(tr("Rate")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                ExposedDropdownMenuBox(expanded = showAvailabilityMenu, onExpandedChange = { showAvailabilityMenu = it }) {
                    OutlinedTextField(
                        value = availability,
                        onValueChange = { availability = it },
                        label = { Text(tr("Availability")) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showAvailabilityMenu) }
                    )
                    ExposedDropdownMenu(expanded = showAvailabilityMenu, onDismissRequest = { showAvailabilityMenu = false }) {
                        availabilityOptions.forEach { option ->
                            DropdownMenuItem(text = { Text(option) }, onClick = { availability = option; showAvailabilityMenu = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedCategory, description, price, availability) },
                enabled = description.isNotBlank()
            ) { Text(tr("Save Changes")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

// ── My Job Requests Screen (seeker) — auto-expires after 48hrs ──
@Composable
fun MyJobRequestsScreen(onBack: () -> Unit) {
    val postViewModel: PostViewModel = viewModel()
    val allPosts by postViewModel.posts.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(currentUid) {
        postViewModel.cleanupExpiredJobRequests(currentUid)
    }

    val now = System.currentTimeMillis()
    val myRequests = allPosts.filter {
        it.uid == currentUid && it.userRole == "seeker" &&
                (now - it.timeStamp) < PostViewModel.JOB_REQUEST_EXPIRY_MS
    }

    var deletingId by remember { mutableStateOf<String?>(null) }
    var feedbackPost by remember { mutableStateOf<Post?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(tr("My Job Requests"), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onSurface)
            }
        } else if (myRequests.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📭", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(tr("No active job requests"), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text(tr("Requests auto-delete after 48 hours"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myRequests) { post ->
                    val hoursLeft = ((PostViewModel.JOB_REQUEST_EXPIRY_MS - (now - post.timeStamp)) / (60 * 60 * 1000)).toInt()
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(post.category, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                IconButton(onClick = { deletingId = post.id }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(post.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                            if (post.address.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("📍 ${post.address}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = when {
                                    post.status == "assigned" -> MaterialTheme.colorScheme.secondaryContainer
                                    post.status == "completed" -> Color(0xFF138A4B).copy(alpha = 0.15f)
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                }
                            ) {
                                Text(
                                    when (post.status) {
                                        "assigned" -> "👷 ${post.assignedWorkerName} accepted"
                                        "completed" -> "✅ Completed"
                                        else -> "⏳ Waiting for a worker"
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    color = when (post.status) {
                                        "assigned" -> MaterialTheme.colorScheme.primary
                                        "completed" -> Color(0xFF138A4B)
                                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                trl("Auto-deletes in ${hoursLeft}h", "${hoursLeft} घंटे में अपने आप हट जाएगा", "${hoursLeft} ਘੰਟੇ ਵਿੱਚ ਆਪਣੇ ਆਪ ਹਟ ਜਾਵੇਗਾ"),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                            if (post.status == "completed" && !post.rated) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { feedbackPost = post },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(tr("Send Feedback"))
                                }
                            } else if (post.rated) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, null, tint = Color(0xFFF59F00), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("You rated ${post.feedbackRating}/5", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deletingId?.let { postId ->
        AlertDialog(
            onDismissRequest = { deletingId = null },
            title = { Text(tr("Delete this request?"), fontWeight = FontWeight.Bold) },
            confirmButton = {
                Button(
                    onClick = { postViewModel.deletePost(postId); deletingId = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(tr("Delete")) }
            },
            dismissButton = { TextButton(onClick = { deletingId = null }) { Text(tr("Cancel")) } }
        )
    }

    feedbackPost?.let { post ->
        FeedbackDialog(
            workerName = post.assignedWorkerName,
            onDismiss = { feedbackPost = null },
            onSubmit = { rating, comment ->
                postViewModel.submitFeedback(post.id, post.assignedWorkerUid, rating, comment)
                feedbackPost = null
            }
        )
    }
}

// ── My Complaints Screen ─────────────────────────────────────
@Composable
fun MyComplaintsScreen(onBack: () -> Unit) {
    val complaintViewModel: ComplaintViewModel = viewModel()
    val allComplaints by complaintViewModel.complaints.collectAsState()
    val isLoading by complaintViewModel.isLoading.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val myComplaints = allComplaints.filter { it.uid == currentUid }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                tr("My Complaints"), fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onSurface)
            }
        } else if (myComplaints.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(tr("No complaints yet"), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text(tr("Report a civic issue to get started"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(myComplaints) { complaint ->
                    RealComplaintCard(
                        complaint = complaint,
                        userRole = "seeker",
                        onStatusUpdate = { _, _, _ -> },
                        onDelete = {},
                        onAddPoints = { _, _, _ -> }
                    )
                }
            }
        }
    }
}

// ── About Screen ─────────────────────────────────────────────
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(
                tr("About Nangal Seva"), fontWeight = FontWeight.Bold, fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🏙️", fontSize = 64.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Nangal Seva", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(tr("ਨੰਗਲ ਸੇਵਾ"), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Apna Shehar, Apni Zimmedari", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(32.dp))
            AboutCard("🎯", "Our Mission", "Nangal Seva is a hyperlocal community platform built for the town of Nangal, Punjab. Our goal is to connect citizens, local workers, and municipal departments in one powerful mobile application.")
            Spacer(modifier = Modifier.height(16.dp))
            AboutCard("👥", "Who We Serve", "• Citizens (Seekers) — Report civic issues, find local workers, earn Seva Points\n• Workers — Showcase services, connect with people in need\n• Admin (Municipal Officials) — Manage complaints, update statuses, reward active citizens")
            Spacer(modifier = Modifier.height(16.dp))
            AboutCard("✨", "Key Features", "• Community Feed — Local service posts\n• Complaint Portal — Civic issue reporting with GPS\n• Services Directory — Verified local workers\n• Blood Donors — Emergency blood contact\n• Live Map — Complaint tracking on Nangal map\n• AI Assistant — Powered by Gemini\n• Emergency SOS — One tap emergency contacts\n• Seva Points — Reward system for active citizens")
            Spacer(modifier = Modifier.height(16.dp))
            AboutCard("📍", "Location", "Nangal, District Rupnagar, Punjab, India\nNear Bhakra Nangal Dam")
            Spacer(modifier = Modifier.height(16.dp))
            AboutCard("ℹ️", "App Info", "Version: 1.0\nPlatform: Android\nBuilt with: Kotlin + Jetpack Compose\nBackend: Firebase Firestore\nAI: Google Gemini")
            Spacer(modifier = Modifier.height(24.dp))
            Text("Made with ❤️ for Nangal", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun AboutCard(emoji: String, title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), lineHeight = 20.sp)
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    PressableCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        onClickLabel = title
    ) {
        Row(
            modifier = Modifier.heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        androidx.compose.ui.graphics.Brush.linearGradient(
                            listOf(tint.copy(alpha = 0.22f), tint.copy(alpha = 0.06f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isDestructive) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier.size(28.dp).clip(androidx.compose.foundation.shape.CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun EditProfileDialog(currentName: String, currentAddress: String, isLoading: Boolean, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf(currentName) }
    var address by remember { mutableStateOf(currentAddress) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Edit Profile"), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(tr("Full Name")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text(tr("Area / Mohalla")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name.trim(), address.trim()) }, enabled = name.isNotBlank() && address.isNotBlank() && !isLoading, shape = RoundedCornerShape(8.dp)) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary) else Text(tr("Save"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
fun ChangeCategoryDialog(currentCategory: String, isLoading: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    val categories = listOf("🔧 Plumber", "⚡ Electrician", "🎨 Painter", "🪚 Carpenter", "🧱 Mason", "🧹 Cleaner", "👷 Labour", "❓ Other")
    var selectedCategory by remember { mutableStateOf(currentCategory) }
    var customCategory by remember { mutableStateOf("") }
    val isOther = selectedCategory == "❓ Other"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Change Work Category"), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                categories.forEach { category ->
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selectedCategory == category, onClick = { selectedCategory = category }, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
                        Text(category, fontSize = 14.sp)
                    }
                }
                if (isOther) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = customCategory, onValueChange = { customCategory = it }, label = { Text(tr("Enter your work type")) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = { val final = if (isOther && customCategory.isNotBlank()) customCategory.trim() else selectedCategory; onSave(final) }, enabled = selectedCategory.isNotEmpty() && (!isOther || customCategory.isNotBlank()) && !isLoading, shape = RoundedCornerShape(8.dp)) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = MaterialTheme.colorScheme.onPrimary) else Text(tr("Save"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

@Composable
fun ChangeBloodGroupDialog(
    currentBloodGroup: String,
    currentIsDonor: Boolean,
    isLoading: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Boolean) -> Unit
) {
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    var selectedBloodGroup by remember { mutableStateOf(currentBloodGroup) }
    var isDonor by remember { mutableStateOf(currentIsDonor) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("🩸 Blood Group"), fontWeight = FontWeight.Bold) },
        text = {
            Column {
                bloodGroups.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { group ->
                            FilterChip(selected = selectedBloodGroup == group, onClick = { selectedBloodGroup = if (selectedBloodGroup == group) "" else group }, label = { Text(group, fontSize = 12.sp, fontWeight = FontWeight.Bold) }, modifier = Modifier.weight(1f), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFB3101B), selectedLabelColor = Color.White))
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (selectedBloodGroup.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isDonor, onCheckedChange = { isDonor = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFFB3101B)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(tr("I am willing to donate blood if needed"), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(selectedBloodGroup, isDonor) }, enabled = !isLoading, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3101B)), shape = RoundedCornerShape(8.dp)) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White) else Text(tr("Save"))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } }
    )
}

// ── My Jobs Screen (worker) — jobs accepted/completed ────────
@Composable
fun MyJobsWorkerScreen(onBack: () -> Unit) {
    val postViewModel: PostViewModel = viewModel()
    val allPosts by postViewModel.posts.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val myJobs = allPosts.filter { it.assignedWorkerUid == currentUid }
        .sortedWith(compareBy { if (it.status == "assigned") 0 else 1 })

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
            }
            Text(tr("My Jobs"), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onSurface)
            }
        } else if (myJobs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🧰", fontSize = 56.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(tr("No jobs accepted yet"), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(myJobs) { post ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(post.category, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (post.status == "completed") Color(0xFF138A4B).copy(alpha = 0.15f) else MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        if (post.status == "completed") "✅ Completed" else "🔧 In Progress",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        fontSize = 11.sp,
                                        color = if (post.status == "completed") Color(0xFF138A4B) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("👤 ${post.userName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(post.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                            if (post.address.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("📍 ${post.address}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                            if (post.status == "assigned") {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { postViewModel.completeJob(post.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp)
                                ) { Text(tr("Mark Complete")) }
                            } else if (post.rated) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, null, tint = Color(0xFFF59F00), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Rated ${post.feedbackRating}/5 by seeker", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Feedback Dialog (seeker rates worker) ─────────────────────
@Composable
fun FeedbackDialog(workerName: String, onDismiss: () -> Unit, onSubmit: (Float, String) -> Unit) {
    var rating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { /* not dismissable by tapping outside — must rate or skip */ },
        title = { Text("How was $workerName's service?", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(tr("Rate your experience"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))
                Row {
                    (1..5).forEach { star ->
                        IconButton(onClick = { rating = star }) {
                            Icon(
                                if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                tint = Color(0xFFF59F00),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text(tr("Tell us more (optional)")) },
                    placeholder = { Text("Eg. Arrived at 5 PM, fixed the leak quickly, very polite") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    trailingIcon = { VoiceMicButton(onText = { comment = (comment + " " + it).trim() }) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating.toFloat(), comment.trim()) },
                enabled = rating > 0,
                shape = RoundedCornerShape(8.dp)
            ) { Text(tr("Submit Feedback")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Skip")) } }
    )
}