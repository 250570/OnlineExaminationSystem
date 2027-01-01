package com.example.online_examination_system.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.online_examination_system.R
import com.example.online_examination_system.repository.UserRepoImpl
import com.example.online_examination_system.ui.theme.BrandBlue
import com.example.online_examination_system.ui.theme.NavyDark
import com.example.online_examination_system.ui.theme.Online_Examination_SystemTheme
import com.example.online_examination_system.ui.theme.SlateBorder
import com.example.online_examination_system.ui.theme.SlateLight
import com.example.online_examination_system.ui.theme.SurfaceWhite
import com.example.online_examination_system.ui.theme.TextPrimary
import com.example.online_examination_system.ui.theme.TextSecondary
import com.example.online_examination_system.utils.AdminSeeder
import com.example.online_examination_system.utils.HistoryManager
import com.example.online_examination_system.utils.SessionManager
import com.example.online_examination_system.utils.ToastUtils
import com.example.online_examination_system.utils.ValidationUtils
import com.example.online_examination_system.viewmodel.UserViewModel
import java.util.UUID

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Online_Examination_SystemTheme {
                LoginScreenBody()
            }
        }
    }
}

@Composable
fun LoginScreenBody() {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val focusManager = LocalFocusManager.current
    val activity = context as? Activity
    val sessionManager = remember { if (isPreview) null else SessionManager(context) }
    val userViewModel = remember { if (isPreview) null else UserViewModel(UserRepoImpl()) }

    var email by remember { mutableStateOf(sessionManager?.getSavedEmail() ?: "") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(sessionManager?.isRememberMeEnabled() ?: false) }
    var acceptedTerms by remember { mutableStateOf(true) }
    var showContactAdminDialog by remember { mutableStateOf(false) }

    if (!isPreview && sessionManager != null && userViewModel != null) {
        LaunchedEffect(Unit) {
            AdminSeeder.seedOnce(context)
            val currentUserId = userViewModel.loadCurrentUserId()
            if (sessionManager.isRememberMeEnabled() && currentUserId != null) {
                val intent = Intent(context, DashboardActivity::class.java).apply {
                    putExtra("userId", currentUserId)
                    putExtra("userEmail", sessionManager.getSavedEmail())
                    putExtra("userRole", sessionManager.getSavedRole())
                }
                context.startActivity(intent)
                activity?.finish()
            }
        }
    }

    val isLoading by (userViewModel?.loading?.observeAsState(false)
        ?: remember { mutableStateOf(false) })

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateLight)
            .navigationBarsPadding()
            .imePadding()
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(NavyDark)
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 46.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.examsphere_logo),
                            contentDescription = "ExamSphere Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ExamSphere",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Manage Exams • Track Performance • Build Better Future",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-26).dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "Sign In",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Welcome back! Please login to your account.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email") },
                        placeholder = { Text("Enter your email") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = TextSecondary
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        placeholder = { Text("Enter your password") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Password",
                                tint = TextSecondary
                            )
                        },
                        trailingIcon = {
                            Text(
                                text = if (passwordVisible) "Hide" else "Show",
                                color = BrandBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clickable { passwordVisible = !passwordVisible }
                            )
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { rememberMe = !rememberMe }
                        ) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(checkedColor = BrandBlue)
                            )
                            Text(text = "Remember Me", fontSize = 13.sp, color = TextPrimary)
                        }

                        TextButton(
                            onClick = {
                                context.startActivity(
                                    Intent(context, ForgotPasswordActivity::class.java)
                                )
                            },
                            modifier = Modifier.testTag("forgotPassword")
                        ) {
                            Text("Forgot Password?", fontSize = 13.sp, color = BrandBlue)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = acceptedTerms,
                            onCheckedChange = { acceptedTerms = it },
                            colors = CheckboxDefaults.colors(checkedColor = BrandBlue)
                        )
                        Text(
                            text = "I agree to the ",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.clickable { acceptedTerms = !acceptedTerms }
                        )
                        Text(
                            text = "Terms & Conditions",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandBlue,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .testTag("terms")
                                .clickable {
                                    context.startActivity(Intent(context, TermsActivity::class.java))
                                }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            val validationError = ValidationUtils.validateLogin(email, password)
                            if (validationError != null) {
                                ToastUtils.showShort(context, validationError)
                                return@Button
                            }
                            if (!acceptedTerms) {
                                ToastUtils.showShort(
                                    context,
                                    "Please accept the Terms & Conditions to continue"
                                )
                                return@Button
                            }

                            userViewModel?.login(email, password) { success, message ->
                                if (success) {
                                    val uid = userViewModel.loadCurrentUserId() ?: ""
                                    userViewModel.getUserById(uid) { fetched, _, user ->
                                        val role = if (fetched && user != null && user.role.isNotBlank()) {
                                            user.role
                                        } else {
                                            "Student"
                                        }
                                        val sessionToken = UUID.randomUUID().toString()
                                        sessionManager?.saveRememberMe(rememberMe, email, role)
                                        sessionManager?.saveActiveSessionToken(sessionToken)
                                        userViewModel.registerActiveSession(uid, sessionToken) {
                                            HistoryManager(context).recordEvent(
                                                "Signed in (${email.trim()})",
                                                "Auth"
                                            )
                                            ToastUtils.showResult(context, true, message)
                                            val intent = Intent(context, DashboardActivity::class.java).apply {
                                                putExtra("userId", uid)
                                                putExtra("userEmail", email.trim())
                                                putExtra("userRole", role)
                                            }
                                            context.startActivity(intent)
                                            activity?.finish()
                                        }
                                    }
                                } else {
                                    ToastUtils.showResult(context, false, message)
                                }
                            }
                        },
                        enabled = !isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login"),
                        shape = fieldShape
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Text(
                    text = "Contact system administrator.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BrandBlue,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { showContactAdminDialog = true }
                )
            }
        }
    }

    if (showContactAdminDialog) {
        AlertDialog(
            onDismissRequest = { showContactAdminDialog = false },
            title = { Text("System Administrator Access", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Public registration is disabled for ExamSphere. " +
                        "All Teacher and Student accounts are created and managed exclusively " +
                        "by an authorized Administrator."
                )
            },
            confirmButton = {
                TextButton(onClick = { showContactAdminDialog = false }) {
                    Text("Understood", color = BrandBlue)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    Online_Examination_SystemTheme {
        LoginScreenBody()
    }
}
