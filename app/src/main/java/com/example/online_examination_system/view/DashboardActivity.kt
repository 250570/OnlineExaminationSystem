package com.example.online_examination_system.view

import android.app.Activity
import android.content.Intent
import android.os.Bundle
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.example.online_examination_system.model.ExamModel
import com.example.online_examination_system.model.ResultModel
import com.example.online_examination_system.model.SubjectModel
import com.example.online_examination_system.model.UserModel
import com.example.online_examination_system.repository.ExamRepoImpl
import com.example.online_examination_system.repository.ResultRepoImpl
import com.example.online_examination_system.repository.SubjectRepoImpl
import com.example.online_examination_system.repository.UserRepoImpl
import com.example.online_examination_system.ui.theme.BrandBlue
import com.example.online_examination_system.ui.theme.NavyDark
import com.example.online_examination_system.ui.theme.Online_Examination_SystemTheme
import com.example.online_examination_system.ui.theme.SlateLight
import com.example.online_examination_system.ui.theme.SurfaceWhite
import com.example.online_examination_system.ui.theme.TextPrimary
import com.example.online_examination_system.ui.theme.TextSecondary
import com.example.online_examination_system.utils.SessionManager
import com.example.online_examination_system.utils.ToastUtils
import com.example.online_examination_system.viewmodel.ExamViewModel
import com.example.online_examination_system.viewmodel.ResultViewModel
import com.example.online_examination_system.viewmodel.SubjectViewModel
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
    val examViewModel = remember { if (isPreview) null else ExamViewModel(ExamRepoImpl()) }
    val subjectViewModel = remember { if (isPreview) null else SubjectViewModel(SubjectRepoImpl()) }
    val resultViewModel = remember { if (isPreview) null else ResultViewModel(ResultRepoImpl()) }

    if (!isPreview) {
        LaunchedEffect(Unit) {
            val activeUid = userId.ifBlank { userViewModel?.loadCurrentUserId() ?: "" }
            val localToken = sessionManager?.getActiveSessionToken() ?: ""
            if (activeUid.isNotBlank() && localToken.isNotBlank()) {
                userViewModel?.observeActiveSession(activeUid) { remoteToken ->
                    if (!remoteToken.isNullOrBlank() && remoteToken != localToken) {
                        userViewModel.logout { _, _ ->
                            sessionManager?.clearSession()
                            ToastUtils.showLong(
                                context,
                                "Signed out: account logged in on another device"
                            )
                            context.startActivity(Intent(context, LoginActivity::class.java))
                            activity?.finish()
                        }
                    }
                }
            }
            examViewModel?.fetchAllExams()
            subjectViewModel?.fetchAllSubjects()
            if (userRole.equals("Admin", ignoreCase = true)) {
                userViewModel?.getAllUsers()
                resultViewModel?.fetchAllResults()
            } else if (userId.isNotBlank()) {
                resultViewModel?.fetchResultsByStudent(userId)
            } else {
                resultViewModel?.fetchAllResults()
            }
        }
    }

    val liveExams by (examViewModel?.exams?.observeAsState(emptyList())
        ?: remember { mutableStateOf(emptyList<ExamModel>()) })
    val liveSubjects by (subjectViewModel?.subjects?.observeAsState(emptyList())
        ?: remember { mutableStateOf(emptyList<SubjectModel>()) })
    val liveUsers by (userViewModel?.allUsers?.observeAsState(emptyList())
        ?: remember { mutableStateOf(emptyList<UserModel>()) })
    val liveResults by (resultViewModel?.results?.observeAsState(emptyList())
        ?: remember { mutableStateOf(emptyList<ResultModel>()) })

    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingDeleteLabel by remember { mutableStateOf<String?>(null) }
    var pendingDeleteAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val isAdmin = userRole.equals("Admin", ignoreCase = true)
    val isTeacher = userRole.equals("Teacher", ignoreCase = true)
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

    val displaySubjects = liveSubjects.ifEmpty {
        listOf(
            SubjectModel("1", "Web Development", "CS301", "React & Node.js"),
            SubjectModel("2", "Mobile Apps", "CS302", "Kotlin & Compose"),
            SubjectModel("3", "Databases", "CS303", "PostgreSQL & Firebase"),
            SubjectModel("4", "Data Structures", "CS304", "Algorithms & Trees")
        )
    }

    val displayExams = liveExams.ifEmpty {
        listOf(
            ExamModel("1", "Java Basics Midterm", "Web Development", "2026-12-28", 60, 30, "Scheduled"),
            ExamModel("2", "Compose UI Quiz", "Mobile Apps", "2026-12-30", 45, 25, "Scheduled")
        )
    }

    val quickStats = buildList {
        add(Triple("Subjects", displaySubjects.size.toString(), 0))
        add(Triple("Exams", displayExams.size.toString(), 1))
        if (isAdmin) add(Triple("Users", liveUsers.size.toString(), 2))
        add(Triple("Reports", "View", if (isAdmin) 3 else 2))
    }

    Scaffold(
        containerColor = SlateLight,
        topBar = {
            TopAppBar(
                title = { Text("ExamSphere ($userRole)") },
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
                                ToastUtils.showResult(context, success, message)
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
        floatingActionButton = {
            val showFab = (isAdmin && selectedTab in 0..2) || (isTeacher && selectedTab == 1)
            if (showFab) {
                FloatingActionButton(
                    onClick = {
                        val target = when {
                            isAdmin && selectedTab == 0 -> AddSubjectActivity::class.java
                            isAdmin && selectedTab == 2 -> AddUserActivity::class.java
                            else -> AddExamActivity::class.java
                        }
                        val intent = Intent(context, target).apply {
                            putExtra("userEmail", userEmail)
                            putExtra("userRole", userRole)
                        }
                        context.startActivity(intent)
                    },
                    containerColor = BrandBlue,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                }
            }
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Subjects",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            if (isAdmin) {
                                TextButton(
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, AddSubjectActivity::class.java)
                                        )
                                    }
                                ) {
                                    Text("+ Add Subject", color = BrandBlue)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(displaySubjects) { subject ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = subject.code,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandBlue
                                            )
                                            if (isAdmin && liveSubjects.isNotEmpty()) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Subject",
                                                    tint = Color.Red.copy(alpha = 0.7f),
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clickable {
                                                            pendingDeleteLabel = "subject \"${subject.name}\""
                                                            pendingDeleteAction = {
                                                                subjectViewModel?.deleteSubject(subject.id) { ok, msg ->
                                                                    ToastUtils.showResult(context, ok, msg)
                                                                }
                                                            }
                                                        }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = subject.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = subject.description.ifBlank { "No description" },
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Scheduled Exams",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            if (isAdmin || isTeacher) {
                                TextButton(
                                    onClick = {
                                        val intent = Intent(context, AddExamActivity::class.java).apply {
                                            putExtra("userEmail", userEmail)
                                        }
                                        context.startActivity(intent)
                                    }
                                ) {
                                    Text("+ Create Exam", color = BrandBlue)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(displayExams) { exam ->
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
                                                text = exam.title,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = exam.status,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = BrandBlue
                                            )
                                            if (isAdmin && liveExams.isNotEmpty()) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Exam",
                                                    tint = Color.Red.copy(alpha = 0.7f),
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clickable {
                                                            pendingDeleteLabel = "exam \"${exam.title}\""
                                                            pendingDeleteAction = {
                                                                examViewModel?.deleteExam(exam.id) { ok, msg ->
                                                                    ToastUtils.showResult(context, ok, msg)
                                                                }
                                                            }
                                                        }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${exam.subject} • ${exam.examDate}",
                                            fontSize = 13.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "${exam.durationMinutes} mins • ${exam.totalQuestions} Questions",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )

                                        if (isAdmin || isTeacher) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    val intent = Intent(
                                                        context,
                                                        AddQuestionActivity::class.java
                                                    ).apply {
                                                        putExtra("examId", exam.id)
                                                        putExtra("examTitle", exam.title)
                                                    }
                                                    context.startActivity(intent)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("+ Add Question", color = BrandBlue)
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            OutlinedButton(
                                                onClick = {
                                                    val intent = Intent(
                                                        context,
                                                        TakeExamActivity::class.java
                                                    ).apply {
                                                        putExtra("examId", exam.id)
                                                        putExtra("examTitle", exam.title)
                                                        putExtra("subject", exam.subject)
                                                        putExtra("durationMinutes", exam.durationMinutes)
                                                        putExtra("userId", userId)
                                                        putExtra("userEmail", userEmail)
                                                    }
                                                    context.startActivity(intent)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Take Exam", color = BrandBlue)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val isUsersTab = isAdmin && selectedTab == 2
                        if (isUsersTab) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Managed Users",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                TextButton(
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, AddUserActivity::class.java)
                                        )
                                    }
                                ) {
                                    Text("+ Add User", color = BrandBlue)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            if (liveUsers.isEmpty()) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = "No managed users yet",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Tap + Add User to create Student or Teacher accounts.",
                                            fontSize = 13.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(liveUsers) { user ->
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
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = user.fullName().ifBlank { user.email },
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = user.email,
                                                        fontSize = 12.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Text(
                                                    text = user.role,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = BrandBlue
                                                )
                                                if (!user.role.equals("Admin", ignoreCase = true)) {
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete User",
                                                        tint = Color.Red.copy(alpha = 0.7f),
                                                        modifier = Modifier
                                                            .size(18.dp)
                                                            .clickable {
                                                                pendingDeleteLabel = "user \"${user.email}\""
                                                                pendingDeleteAction = {
                                                                    userViewModel?.deleteUser(user.id) { ok, msg ->
                                                                        ToastUtils.showResult(context, ok, msg)
                                                                    }
                                                                }
                                                            }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Reports & Results",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(displaySubjects) { subject ->
                                    val examCount = displayExams.count {
                                        it.subject.equals(subject.name, ignoreCase = true)
                                    }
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
                                                    text = "${subject.code} • ${subject.name}",
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = subject.description.ifBlank { "Subject coverage" },
                                                    fontSize = 12.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            Text(
                                                text = "$examCount Exams",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = BrandBlue
                                            )
                                        }
                                    }
                                }

                                if (liveResults.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Submitted Exam Results",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                    items(liveResults) { res ->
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
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = res.examTitle,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextPrimary
                                                    )
                                                    Text(
                                                        text = res.studentEmail.ifBlank { res.subject },
                                                        fontSize = 12.sp,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Text(
                                                    text = "${res.score}/${res.totalMarks}",
                                                    fontSize = 14.sp,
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

    if (pendingDeleteLabel != null) {
        AlertDialog(
            onDismissRequest = {
                pendingDeleteLabel = null
                pendingDeleteAction = null
            },
            title = { Text("Confirm Delete", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete $pendingDeleteLabel?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDeleteAction?.invoke()
                        pendingDeleteLabel = null
                        pendingDeleteAction = null
                    }
                ) {
                    Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDeleteLabel = null
                        pendingDeleteAction = null
                    }
                ) {
                    Text("Cancel", color = TextPrimary)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    Online_Examination_SystemTheme {
        DashboardScreenBody(userEmail = "admin@exam.local", userRole = "Admin")
    }
}
