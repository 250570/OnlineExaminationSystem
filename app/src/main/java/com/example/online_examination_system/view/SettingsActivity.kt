package com.example.online_examination_system.view

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.online_examination_system.model.UserModel
import com.example.online_examination_system.repository.ImageRepoImpl
import com.example.online_examination_system.repository.UserRepoImpl
import com.example.online_examination_system.ui.theme.BrandBlue
import com.example.online_examination_system.ui.theme.NavyDark
import com.example.online_examination_system.ui.theme.Online_Examination_SystemTheme
import com.example.online_examination_system.ui.theme.SlateBorder
import com.example.online_examination_system.ui.theme.SlateLight
import com.example.online_examination_system.ui.theme.SurfaceWhite
import com.example.online_examination_system.ui.theme.TextPrimary
import com.example.online_examination_system.ui.theme.TextSecondary
import com.example.online_examination_system.utils.HistoryManager
import com.example.online_examination_system.utils.HistoryTimeRange
import com.example.online_examination_system.utils.ImageUtils
import com.example.online_examination_system.utils.SessionManager
import com.example.online_examination_system.utils.ToastUtils
import com.example.online_examination_system.utils.ValidationUtils
import com.example.online_examination_system.viewmodel.ImageViewModel
import com.example.online_examination_system.viewmodel.UserViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SettingsActivity : ComponentActivity() {
    private lateinit var imageUtils: ImageUtils
    private var selectedImageUriState = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        imageUtils = ImageUtils(this, this)
        imageUtils.registerLaunchers { uri ->
            selectedImageUriState.value = uri
        }

        val userId = intent.getStringExtra("userId") ?: ""
        val userEmail = intent.getStringExtra("userEmail") ?: ""
        val userRole = intent.getStringExtra("userRole") ?: "Student"

        setContent {
            Online_Examination_SystemTheme {
                SettingsScreenBody(
                    initialUserId = userId,
                    initialEmail = userEmail,
                    initialRole = userRole,
                    selectedImageUri = selectedImageUriState.value,
                    onPickImage = { imageUtils.launchImagePicker() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreenBody(
    initialUserId: String,
    initialEmail: String,
    initialRole: String,
    selectedImageUri: Uri? = null,
    onPickImage: () -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activity = context as? Activity
    val userViewModel = remember { if (isPreview) null else UserViewModel(UserRepoImpl()) }
    val imageViewModel = remember { if (isPreview) null else ImageViewModel(ImageRepoImpl()) }
    val sessionManager = remember { if (isPreview) null else SessionManager(context) }
    val historyManager = remember { if (isPreview) null else HistoryManager(context) }

    val resolvedUid = remember(initialUserId) {
        if (initialUserId.isNotBlank()) initialUserId else userViewModel?.loadCurrentUserId() ?: ""
    }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(initialEmail) }
    var status by remember { mutableStateOf("Active") }
    var profileImageUrl by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(initialRole) }

    var activeSection by remember { mutableStateOf("menu") } // "menu", "profile", "password", "history"
    var statusMenuExpanded by remember { mutableStateOf(false) }

    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var selectedTimeRange by remember { mutableStateOf(HistoryTimeRange.LAST_24_HOURS) }
    var clearSavedSession by remember { mutableStateOf(false) }
    var historyEntries by remember { mutableStateOf(historyManager?.getEntries() ?: emptyList()) }

    if (!isPreview && userViewModel != null && resolvedUid.isNotBlank()) {
        LaunchedEffect(resolvedUid) {
            userViewModel.getUserById(resolvedUid) { ok, _, fetched ->
                if (ok && fetched != null) {
                    firstName = fetched.firstName
                    lastName = fetched.lastName
                    if (fetched.email.isNotBlank()) email = fetched.email
                    if (fetched.status.isNotBlank()) status = fetched.status
                    if (fetched.role.isNotBlank()) role = fetched.role
                    profileImageUrl = fetched.profileImageUrl
                }
            }
        }
    }

    val isLoading by (userViewModel?.loading?.observeAsState(false)
        ?: remember { mutableStateOf(false) })
    val isUploading by (imageViewModel?.uploading?.observeAsState(false)
        ?: remember { mutableStateOf(false) })
    val busy = isLoading || isUploading

    val fieldShape = RoundedCornerShape(14.dp)
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = BrandBlue,
        unfocusedBorderColor = SlateBorder,
        focusedContainerColor = SlateLight,
        unfocusedContainerColor = SlateLight,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = BrandBlue
    )

    Scaffold(
        containerColor = SlateLight,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when (activeSection) {
                            "profile" -> "Edit Profile"
                            "password" -> "Change Password"
                            "history" -> "Privacy & History"
                            else -> "Settings"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeSection == "menu") {
                                activity?.finish()
                            } else {
                                activeSection = "menu"
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(NavyDark)
                        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 42.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(2.dp, Color.White, CircleShape)
                            .clickable { onPickImage() },
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            selectedImageUri != null -> {
                                AsyncImage(
                                    model = selectedImageUri,
                                    contentDescription = "Profile Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            profileImageUrl.isNotBlank() -> {
                                AsyncImage(
                                    model = profileImageUrl,
                                    contentDescription = "Profile Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            else -> {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    modifier = Modifier.size(40.dp),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap photo to change (Cloudinary)",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.75f),
                        modifier = Modifier.clickable { onPickImage() }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "$firstName $lastName".trim().ifBlank { email },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$role • $status",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .offset(y = (-24).dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    when (activeSection) {
                        "menu" -> {
                            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                SettingsMenuRow(
                                    icon = Icons.Default.Edit,
                                    title = "Edit Profile",
                                    subtitle = "Name, email, status & profile photo",
                                    onClick = { activeSection = "profile" }
                                )
                                HorizontalDivider(color = SlateLight)
                                SettingsMenuRow(
                                    icon = Icons.Default.Lock,
                                    title = "Change Password",
                                    subtitle = "Update your login password",
                                    onClick = { activeSection = "password" }
                                )
                                HorizontalDivider(color = SlateLight)
                                SettingsMenuRow(
                                    icon = Icons.Default.Delete,
                                    title = "Privacy & History",
                                    subtitle = "${historyEntries.size} recorded event(s) • Clear by time range",
                                    onClick = { activeSection = "history" }
                                )
                                HorizontalDivider(color = SlateLight)
                                SettingsMenuRow(
                                    icon = Icons.Default.Info,
                                    title = "Terms & Conditions",
                                    subtitle = "Platform rules and privacy policy",
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, TermsActivity::class.java)
                                        )
                                    }
                                )
                            }
                        }

                        "profile" -> {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Edit Profile",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tap the photo above to upload a new picture. Role ($role) cannot be changed.",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )

                                Row(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = firstName,
                                        onValueChange = { firstName = it },
                                        label = { Text("First Name") },
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    OutlinedTextField(
                                        value = lastName,
                                        onValueChange = { lastName = it },
                                        label = { Text("Last Name") },
                                        singleLine = true,
                                        shape = fieldShape,
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email / Gmail") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedButton(
                                        onClick = { statusMenuExpanded = true },
                                        shape = fieldShape,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Status: $status", color = TextPrimary)
                                            Icon(
                                                imageVector = Icons.Default.ArrowDropDown,
                                                contentDescription = "Select Status"
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = statusMenuExpanded,
                                        onDismissRequest = { statusMenuExpanded = false }
                                    ) {
                                        listOf("Active", "Inactive").forEach { itemStatus ->
                                            DropdownMenuItem(
                                                text = { Text(itemStatus) },
                                                onClick = {
                                                    status = itemStatus
                                                    statusMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = role,
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = false,
                                    label = { Text("Role (Read-Only)") },
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        val error = ValidationUtils.validateProfileUpdate(
                                            firstName = firstName,
                                            lastName = lastName,
                                            email = email
                                        )
                                        if (error != null) {
                                            ToastUtils.showShort(context, error)
                                            return@Button
                                        }

                                        val saveProfile: (String) -> Unit = { finalUrl ->
                                            val updatedUser = UserModel(
                                                id = resolvedUid,
                                                firstName = firstName.trim(),
                                                lastName = lastName.trim(),
                                                email = email.trim(),
                                                role = role,
                                                status = status,
                                                profileImageUrl = finalUrl,
                                                acceptedTerms = true
                                            )
                                            userViewModel?.editProfile(resolvedUid, updatedUser) { ok, msg ->
                                                if (ok) {
                                                    historyManager?.recordEvent("Updated profile", "Settings")
                                                    historyEntries = historyManager?.getEntries() ?: emptyList()
                                                    if (sessionManager?.isRememberMeEnabled() == true) {
                                                        sessionManager.saveRememberMe(true, email, role)
                                                    }
                                                }
                                                ToastUtils.showResult(context, ok, msg)
                                            }
                                        }

                                        if (selectedImageUri != null && imageViewModel != null) {
                                            imageViewModel.uploadImage(context, selectedImageUri) { ok, msg, url ->
                                                if (ok && url != null) {
                                                    profileImageUrl = url
                                                    saveProfile(url)
                                                } else {
                                                    ToastUtils.showResult(context, false, msg)
                                                }
                                            }
                                        } else {
                                            saveProfile(profileImageUrl)
                                        }
                                    },
                                    enabled = !busy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrandBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = fieldShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    if (busy) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("Save Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        "password" -> {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Change Password",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )

                                OutlinedTextField(
                                    value = currentPassword,
                                    onValueChange = { currentPassword = it },
                                    label = { Text("Current Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = newPassword,
                                    onValueChange = { newPassword = it },
                                    label = { Text("New Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it },
                                    label = { Text("Confirm New Password") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    shape = fieldShape,
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        val error = ValidationUtils.validateChangePassword(
                                            currentPassword = currentPassword,
                                            newPassword = newPassword,
                                            confirmPassword = confirmPassword
                                        )
                                        if (error != null) {
                                            ToastUtils.showShort(context, error)
                                            return@Button
                                        }

                                        userViewModel?.changePassword(currentPassword, newPassword) { ok, msg ->
                                            ToastUtils.showResult(context, ok, msg)
                                            if (ok) {
                                                historyManager?.recordEvent("Changed password", "Settings")
                                                historyEntries = historyManager?.getEntries() ?: emptyList()
                                                currentPassword = ""
                                                newPassword = ""
                                                confirmPassword = ""
                                            }
                                        }
                                    },
                                    enabled = !busy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BrandBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = fieldShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                ) {
                                    if (busy) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            modifier = Modifier.size(22.dp),
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("Update Password", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        else -> {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Privacy & History",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Clear activity logs and saved session data by time range (${historyEntries.size} recorded events).",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                                if (historyEntries.isEmpty()) {
                                    Text(
                                        text = "No activity history recorded yet.",
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                } else {
                                    val formatter = remember {
                                        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                                    }
                                    historyEntries.take(8).forEach { entry ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = "${entry.category} • ${formatter.format(Date(entry.timestamp))}",
                                                    fontSize = 11.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = { showClearHistoryDialog = true },
                                    shape = fieldShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = null,
                                        tint = Color.Red,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Clear History by Time Range",
                                        color = Color.Red,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("Clear History", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Choose a time range to clear:",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    HistoryTimeRange.entries.forEach { range ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedTimeRange = range },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedTimeRange == range,
                                onClick = { selectedTimeRange = range },
                                colors = RadioButtonDefaults.colors(selectedColor = BrandBlue)
                            )
                            Text(text = range.label, fontSize = 14.sp, color = TextPrimary)
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { clearSavedSession = !clearSavedSession },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = clearSavedSession,
                            onCheckedChange = { clearSavedSession = it },
                            colors = CheckboxDefaults.colors(checkedColor = BrandBlue)
                        )
                        Text(
                            text = "Also clear Remember Me email",
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val removed = historyManager?.clearByTimeRange(
                            range = selectedTimeRange,
                            clearSavedSession = clearSavedSession,
                            sessionManager = sessionManager
                        ) ?: 0
                        historyEntries = historyManager?.getEntries() ?: emptyList()
                        showClearHistoryDialog = false
                        ToastUtils.showShort(
                            context,
                            "Cleared $removed item(s) (${selectedTimeRange.label})"
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red,
                        contentColor = Color.White
                    )
                ) {
                    Text("Clear Data")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun SettingsMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BrandBlue.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = BrandBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    Online_Examination_SystemTheme {
        SettingsScreenBody(
            initialUserId = "1",
            initialEmail = "admin@exam.local",
            initialRole = "Admin"
        )
    }
}
