package com.example.online_examination_system.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.online_examination_system.repository.UserRepoImpl
import com.example.online_examination_system.ui.theme.BrandBlue
import com.example.online_examination_system.ui.theme.NavyDark
import com.example.online_examination_system.ui.theme.Online_Examination_SystemTheme
import com.example.online_examination_system.ui.theme.SlateLight
import com.example.online_examination_system.ui.theme.SurfaceWhite
import com.example.online_examination_system.ui.theme.TextPrimary
import com.example.online_examination_system.ui.theme.TextSecondary
import com.example.online_examination_system.utils.SessionManager
import com.example.online_examination_system.viewmodel.UserViewModel

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val userId = intent.getStringExtra("userId") ?: ""
        val userEmail = intent.getStringExtra("userEmail") ?: ""
        val userRole = intent.getStringExtra("userRole") ?: "Student"

        setContent {
            Online_Examination_SystemTheme {
                DashboardScreenBody(
                    userId = userId,
                    userEmail = userEmail,
                    userRole = userRole
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreenBody(userId: String = "", userEmail: String, userRole: String) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activity = context as? Activity
    val sessionManager = remember { if (isPreview) null else SessionManager(context) }
    val userViewModel = remember { if (isPreview) null else UserViewModel(UserRepoImpl()) }

    var selectedTab by remember { mutableIntStateOf(0) }
    val isAdmin = userRole.equals("Admin", ignoreCase = true)
    val navItems = if (isAdmin) {
        listOf("Subjects", "Exams", "Users", "Reports")
    } else {
        listOf("Subjects", "Exams", "Reports")
    }
    val navIcons = if (isAdmin) {
        listOf(Icons.Default.Home, Icons.Default.Edit, Icons.Default.Person, Icons.Default.Info)
    } else {
        listOf(Icons.Default.Home, Icons.Default.Edit, Icons.Default.Info)
    }

    val sampleSubjects = listOf(
        Triple("CS301", "Web Development", "React & Node.js"),
        Triple("CS302", "Mobile Apps", "Kotlin & Compose"),
        Triple("CS303", "Databases", "PostgreSQL & Firebase"),
        Triple("CS304", "Data Structures", "Algorithms & Trees")
    )

    val sampleExams = listOf(
        Triple("Java Basics Midterm", "Web Development • 2026-12-28", "60 mins • 30 Questions"),
        Triple("Compose UI Quiz", "Mobile Apps • 2026-12-30", "45 mins • 25 Questions")
    )

    val quickStats = buildList {
        add(Triple("Subjects", sampleSubjects.size.toString(), 0))
        add(Triple("Exams", sampleExams.size.toString(), 1))
        if (isAdmin) add(Triple("Users", "1", 2))
        add(Triple("Reports", "View", if (isAdmin) 3 else 2))
    }

    Scaffold(
        containerColor = SlateLight,
        topBar = {
            TopAppBar(
                title = { Text("Online Exam ($userRole)") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    IconButton(
                        onClick = {
                            val intent = Intent(context, SettingsActivity::class.java).apply {
                                putExtra("userId", userId)
                                putExtra("userEmail", userEmail)
                                putExtra("userRole", userRole)
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings"
                        )
                    }
                    IconButton(
                        onClick = {
                            userViewModel?.logout { success, message ->
                                sessionManager?.clearSession()
                                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                if (success) {
                                    context.startActivity(
                                        Intent(context, LoginActivity::class.java)
                                    )
                                    activity?.finish()
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWhite,
                modifier = Modifier.navigationBarsPadding()
            ) {
                navItems.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(imageVector = navIcons[index], contentDescription = label)
                        },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(NavyDark)
                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 34.dp)
            ) {
                Text(
                    text = "Welcome, ${userEmail.ifBlank { "User" }}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$userRole Panel • ${navItems[selectedTab]}",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-20).dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(quickStats) { (title, value, targetTab) ->
                    Card(
                        modifier = Modifier
                            .width(116.dp)
                            .clickable { selectedTab = targetTab },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = value,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        Text(
                            text = "Subjects",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(sampleSubjects) { (code, name, desc) ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = code,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandBlue
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = desc,
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = "Scheduled Exams",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(sampleExams) { (title, sub, meta) ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = "Scheduled",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = BrandBlue
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(text = sub, fontSize = 13.sp, color = TextSecondary)
                                        Text(text = meta, fontSize = 12.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val isUsersTab = isAdmin && selectedTab == 2
                        if (isUsersTab) {
                            Text(
                                text = "Managed Users",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "System Administrator",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = userEmail.ifBlank { "admin@exam.local" },
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Text(
                                        text = "Admin",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BrandBlue
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Reports & Coverage",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(sampleSubjects) { (code, name, desc) ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "$code • $name",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = desc,
                                                    fontSize = 12.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            Text(
                                                text = "Active",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandBlue
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    Online_Examination_SystemTheme {
        DashboardScreenBody(userEmail = "admin@exam.local", userRole = "Admin")
    }
}
