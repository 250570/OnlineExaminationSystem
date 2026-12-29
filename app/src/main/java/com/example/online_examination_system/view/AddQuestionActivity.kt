package com.example.online_examination_system.view

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.online_examination_system.model.QuestionModel
import com.example.online_examination_system.repository.QuestionRepoImpl
import com.example.online_examination_system.ui.theme.BrandBlue
import com.example.online_examination_system.ui.theme.NavyDark
import com.example.online_examination_system.ui.theme.Online_Examination_SystemTheme
import com.example.online_examination_system.ui.theme.SlateBorder
import com.example.online_examination_system.ui.theme.SlateLight
import com.example.online_examination_system.ui.theme.SurfaceWhite
import com.example.online_examination_system.ui.theme.TextPrimary
import com.example.online_examination_system.ui.theme.TextSecondary
import com.example.online_examination_system.utils.HistoryManager
import com.example.online_examination_system.utils.ToastUtils
import com.example.online_examination_system.utils.ValidationUtils
import com.example.online_examination_system.viewmodel.QuestionViewModel

class AddQuestionActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val examId = intent.getStringExtra("examId") ?: "default_exam"
        val examTitle = intent.getStringExtra("examTitle") ?: "Exam"

        setContent {
            Online_Examination_SystemTheme {
                AddQuestionScreenBody(examId = examId, examTitle = examTitle)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuestionScreenBody(examId: String, examTitle: String) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val activity = context as? Activity
    val questionViewModel = remember {
        if (isPreview) null else QuestionViewModel(QuestionRepoImpl())
    }

    if (!isPreview && questionViewModel != null) {
        LaunchedEffect(examId) {
            questionViewModel.fetchQuestionsByExam(examId)
        }
    }

    val existingQuestions by (questionViewModel?.questions?.observeAsState(emptyList())
        ?: remember { mutableStateOf(emptyList()) })
    val loadError by (questionViewModel?.error?.observeAsState(null)
        ?: remember { mutableStateOf<String?>(null) })

    var questionText by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctOption by remember { mutableStateOf("A") }
    var optionMenuExpanded by remember { mutableStateOf(false) }
    var marksText by remember { mutableStateOf("1") }

    val options = listOf("A", "B", "C", "D")
    val isLoading by (questionViewModel?.loading?.observeAsState(false)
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

    Scaffold(
        containerColor = SlateLight,
        topBar = {
            TopAppBar(
                title = { Text("Add Question") },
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
                .imePadding()
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(NavyDark)
                        .padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 42.dp)
                ) {
                    Text(
                        text = examTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${existingQuestions.size} Questions added • Add MCQ and mark correct answer.",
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
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!loadError.isNullOrBlank()) {
                            Text(
                                text = "Error loading questions: $loadError",
                                fontSize = 12.sp,
                                color = Color.Red
                            )
                        }

                        OutlinedTextField(
                            value = questionText,
                            onValueChange = { questionText = it },
                            label = { Text("Question") },
                            placeholder = { Text("Enter the question prompt") },
                            minLines = 2,
                            maxLines = 4,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = optionA,
                            onValueChange = { optionA = it },
                            label = { Text("Option A") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = optionB,
                            onValueChange = { optionB = it },
                            label = { Text("Option B") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = optionC,
                            onValueChange = { optionC = it },
                            label = { Text("Option C") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = optionD,
                            onValueChange = { optionD = it },
                            label = { Text("Option D") },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(
                                    onClick = { optionMenuExpanded = true },
                                    shape = fieldShape,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Correct: $correctOption", color = TextPrimary)
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Select Correct Option"
                                        )
                                    }
                                }

                                DropdownMenu(
                                    expanded = optionMenuExpanded,
                                    onDismissRequest = { optionMenuExpanded = false }
                                ) {
                                    options.forEach { opt ->
                                        DropdownMenuItem(
                                            text = { Text("Option $opt") },
                                            onClick = {
                                                correctOption = opt
                                                optionMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            OutlinedTextField(
                                value = marksText,
                                onValueChange = { marksText = it },
                                label = { Text("Marks") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = fieldShape,
                                colors = fieldColors,
                                modifier = Modifier.weight(0.7f)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                val error = ValidationUtils.validateQuestion(
                                    questionText = questionText,
                                    optionA = optionA,
                                    optionB = optionB,
                                    optionC = optionC,
                                    optionD = optionD,
                                    marksText = marksText
                                )
                                if (error != null) {
                                    ToastUtils.showShort(context, error)
                                    return@Button
                                }

                                val question = QuestionModel(
                                    examId = examId,
                                    questionText = questionText.trim(),
                                    optionA = optionA.trim(),
                                    optionB = optionB.trim(),
                                    optionC = optionC.trim(),
                                    optionD = optionD.trim(),
                                    correctOption = correctOption,
                                    marks = marksText.toIntOrNull() ?: 1
                                )
                                questionViewModel?.addQuestion(question) { success, message ->
                                    if (success) {
                                        HistoryManager(context).recordEvent("Added question to $examTitle", "Question")
                                    }
                                    ToastUtils.showResult(context, success, message)
                                    if (success) {
                                        questionText = ""
                                        optionA = ""
                                        optionB = ""
                                        optionC = ""
                                        optionD = ""
                                    }
                                }
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrandBlue,
                                contentColor = Color.White
                            ),
                            shape = fieldShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Save Question", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (existingQuestions.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Questions (${existingQuestions.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                    )
                }

                items(existingQuestions) { q ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 5.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = q.questionText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Answer: ${q.correctOption} • ${q.marks} mark(s)",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            IconButton(
                                onClick = {
                                    questionViewModel?.deleteQuestion(examId, q.id) { ok, msg ->
                                        ToastUtils.showResult(context, ok, msg)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Question",
                                    tint = Color.Red.copy(alpha = 0.75f)
                                )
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
fun AddQuestionScreenPreview() {
    Online_Examination_SystemTheme {
        AddQuestionScreenBody(examId = "1", examTitle = "Java Basics Midterm")
    }
}
