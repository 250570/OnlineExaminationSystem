package com.example.online_examination_system.view

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.online_examination_system.model.QuestionModel
import com.example.online_examination_system.model.ResultModel
import com.example.online_examination_system.repository.QuestionRepoImpl
import com.example.online_examination_system.repository.ResultRepoImpl
import com.example.online_examination_system.ui.theme.BrandBlue
import com.example.online_examination_system.ui.theme.NavyDark
import com.example.online_examination_system.ui.theme.Online_Examination_SystemTheme
import com.example.online_examination_system.ui.theme.SlateLight
import com.example.online_examination_system.ui.theme.SurfaceWhite
import com.example.online_examination_system.ui.theme.TextPrimary
import com.example.online_examination_system.ui.theme.TextSecondary
import com.example.online_examination_system.utils.AiProctorMonitor
import com.example.online_examination_system.utils.HistoryManager
import com.example.online_examination_system.utils.ToastUtils
import com.example.online_examination_system.viewmodel.QuestionViewModel
import com.example.online_examination_system.viewmodel.ResultViewModel
import kotlinx.coroutines.delay

class TakeExamActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val examId = intent.getStringExtra("examId") ?: ""
        val examTitle = intent.getStringExtra("examTitle") ?: "Exam"
        val subject = intent.getStringExtra("subject") ?: ""
        val durationMinutes = intent.getIntExtra("durationMinutes", 30)
        val studentId = intent.getStringExtra("userId") ?: ""
        val studentEmail = intent.getStringExtra("userEmail") ?: ""

        setContent {
            Online_Examination_SystemTheme {
                DisableSelection {
                    TakeExamScreenBody(
                        examId = examId,
                        examTitle = examTitle,
                        subject = subject,
                        durationMinutes = durationMinutes,
                        studentId = studentId,
                        studentEmail = studentEmail
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakeExamScreenBody(
    examId: String,
    examTitle: String,
    subject: String,
    durationMinutes: Int,
    studentId: String,
    studentEmail: String
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activity = context as? Activity
    val questionViewModel = remember {
        if (isPreview) null else QuestionViewModel(QuestionRepoImpl())
    }
    val resultViewModel = remember {
        if (isPreview) null else ResultViewModel(ResultRepoImpl())
    }

    if (!isPreview && questionViewModel != null && examId.isNotBlank()) {
        LaunchedEffect(examId) {
            questionViewModel.fetchQuestionsByExam(examId)
        }
    }

    val questions by (questionViewModel?.questions?.observeAsState(emptyList())
        ?: remember { mutableStateOf(emptyList<QuestionModel>()) })
    val isLoadingQuestions by (questionViewModel?.loading?.observeAsState(false)
        ?: remember { mutableStateOf(false) })
    val isSubmitting by (resultViewModel?.loading?.observeAsState(false)
        ?: remember { mutableStateOf(false) })

    val selectedAnswers = remember { mutableStateMapOf<String, String>() }
    var remainingSeconds by remember(durationMinutes) {
        mutableIntStateOf((durationMinutes.coerceAtLeast(1)) * 60)
    }
    var submittedResult by remember { mutableStateOf<ResultModel?>(null) }
    var tabSwitchCount by remember { mutableIntStateOf(0) }
    var showTabWarningDialog by remember { mutableStateOf(false) }
    val maxTabSwitches = 3

    fun submitExamNow() {
        if (submittedResult != null || questions.isEmpty()) return
        var score = 0
        var totalMarks = 0
        var correctCount = 0
        questions.forEach { q ->
            totalMarks += q.marks
            val picked = selectedAnswers[q.id]
            if (picked != null && picked.equals(q.correctOption, ignoreCase = true)) {
                score += q.marks
                correctCount++
            }
        }
        val result = ResultModel(
            examId = examId,
            examTitle = examTitle,
            subject = subject,
            studentId = studentId,
            studentEmail = studentEmail,
            score = score,
            totalMarks = totalMarks,
            correctCount = correctCount,
            totalQuestions = questions.size,
            submittedAt = System.currentTimeMillis()
        )
        resultViewModel?.submitResult(result) { ok, msg ->
            ToastUtils.showResult(context, ok, msg)
            if (ok) {
                HistoryManager(context).recordEvent(
                    "Submitted $examTitle ($score/$totalMarks)",
                    "Exam"
                )
                submittedResult = result
            }
        }
    }

    if (!isPreview) {
        val lifecycleOwner = LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner, questions.size, submittedResult) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP &&
                    questions.isNotEmpty() &&
                    submittedResult == null
                ) {
                    tabSwitchCount += 1
                    HistoryManager(context).recordEvent(
                        "Tab switch warning #$tabSwitchCount on $examTitle",
                        "AntiCheat"
                    )
                    if (tabSwitchCount >= maxTabSwitches) {
                        ToastUtils.showLong(
                            context,
                            "Exam auto-submitted due to repeated tab switching"
                        )
                        submitExamNow()
                    } else {
                        showTabWarningDialog = true
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
            }
        }

        LaunchedEffect(questions.size, submittedResult) {
            if (questions.isNotEmpty() && submittedResult == null) {
                while (remainingSeconds > 0 && submittedResult == null) {
                    delay(1000L)
                    remainingSeconds -= 1
                }
                if (remainingSeconds <= 0 && submittedResult == null) {
                    submitExamNow()
                }
            }
        }
    }

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedTime = String.format("%02d:%02d", mins, secs)

    Scaffold(
        containerColor = SlateLight,
        topBar = {
            TopAppBar(
                title = { Text(examTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = { activity?.finish() }) {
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
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(NavyDark)
                        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 36.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subject.ifBlank { "Online Assessment" },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "${questions.size} Questions • ${selectedAnswers.size} Answered",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = BrandBlue)
                        ) {
                            Text(
                                text = formattedTime,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    if (!isPreview && submittedResult == null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AiProctorMonitor(
                            onProctorWarning = { reason ->
                                HistoryManager(context).recordEvent(
                                    "$reason on $examTitle",
                                    "AntiCheat"
                                )
                                ToastUtils.showShort(context, reason)
                            }
                        )
                    }
                }
            }

            if (isLoadingQuestions) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = BrandBlue)
                    }
                }
            } else if (questions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .offset(y = (-18).dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(22.dp)) {
                            Text(
                                text = "No questions added yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ask your Teacher or Admin to add MCQ questions to this exam.",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(questions) { index, q ->
                    val options = listOf(
                        "A" to q.optionA,
                        "B" to q.optionB,
                        "C" to q.optionC,
                        "D" to q.optionD
                    )
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Q${index + 1}. ${q.questionText}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${q.marks} mark(s)",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            options.forEach { (key, text) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedAnswers[q.id] = key }
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedAnswers[q.id] == key,
                                        onClick = { selectedAnswers[q.id] = key },
                                        colors = RadioButtonDefaults.colors(selectedColor = BrandBlue)
                                    )
                                    Text(
                                        text = "$key. $text",
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = { submitExamNow() },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                            .height(52.dp)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Submit Exam", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    submittedResult?.let { res ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Exam Submitted", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You scored ${res.score} / ${res.totalMarks} marks " +
                        "(${res.correctCount} of ${res.totalQuestions} correct)."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        submittedResult = null
                        activity?.finish()
                    }
                ) {
                    Text("Back to Dashboard", color = BrandBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showTabWarningDialog && submittedResult == null) {
        AlertDialog(
            onDismissRequest = { showTabWarningDialog = false },
            title = { Text("Tab Switch Detected", fontWeight = FontWeight.Bold, color = Color.Red) },
            text = {
                Text(
                    "Leaving the exam screen is not allowed ($tabSwitchCount/$maxTabSwitches warnings). " +
                        "Your exam will auto-submit at $maxTabSwitches switches."
                )
            },
            confirmButton = {
                TextButton(onClick = { showTabWarningDialog = false }) {
                    Text("Return to Exam", color = BrandBlue, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TakeExamScreenPreview() {
    Online_Examination_SystemTheme {
        TakeExamScreenBody(
            examId = "1",
            examTitle = "Java Basics Midterm",
            subject = "Web Development",
            durationMinutes = 45,
            studentId = "s1",
            studentEmail = "student@example.com"
        )
    }
}
