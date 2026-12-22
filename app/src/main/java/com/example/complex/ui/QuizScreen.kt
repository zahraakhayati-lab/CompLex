package com.example.complex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Colors ---
private val BgColor = Color(0xFFF3FAFF)
private val Blue = Color(0xFF0A96FF)
private val BlueBorder = Color(0xFFCFE6F7)
private val BlueSoft = Color(0xFFE8F4FE)
private val TitleColor = Color(0xFF3F6280)
private val TextColor = Color(0xFF2B4258)
private val Green = Color(0xFF1FA463)
private val GreenBg = Color(0xFFE6F7EE)
private val GreenText = Color(0xFF0F6B40)
private val Red = Color(0xFFE5484D)
private val RedBg = Color(0xFFFDECEC)
private val RedText = Color(0xFFA4231B)

// --- Data Models ---
data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val why: String,
    val isTrueFalse: Boolean = false
)

val quizQuestions = listOf(
    QuizQuestion("What does a developer do first?", listOf("Write the code", "Decide the input and output", "Test the program", "Fix the bugs"), 1, "Every program starts with a problem. The developer first decides what goes in (input) and what should come out (output)."),
    QuizQuestion("What is an algorithm?", listOf("A mistake in the code", "A place that stores a value", "A list of steps that solves a problem", "A tool that translates code"), 2, "An algorithm is the list of small steps a developer plans before writing any code."),
    QuizQuestion("Pseudocode is plain English that looks like code.", listOf("True", "False"), 0, "Many developers write their algorithm as pseudocode first, then turn it into real code.", true),
    QuizQuestion("Which part of a program repeats a task?", listOf("A variable", "A function", "A compiler", "A loop"), 3, "A loop repeats a task. A variable stores information, and a function groups a task so it can be reused."),
    QuizQuestion("A compiler finds and fixes bugs for you.", listOf("True", "False"), 1, "A compiler translates code into instructions the computer understands. Finding and fixing bugs is called debugging.", true),
    QuizQuestion("Why do developers test a program with many different inputs?", listOf("To catch bugs early", "To make the code shorter", "To skip the plan", "To avoid using a compiler"), 0, "Testing with many inputs helps find bugs early. The process repeats until everything works.")
)

@Composable
fun QuizScreen(
    onClose: () -> Unit,
    onFinish: (Int) -> Unit,
    onHeartLost: () -> Unit // ✅ برای کم کردن قلب در بک‌اند
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var isChecked by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var hearts by remember { mutableIntStateOf(5) }
    var score by remember { mutableIntStateOf(0) }
    var results by remember { mutableStateOf(listOf<Boolean>()) }
    var showOutOfHeartsDialog by remember { mutableStateOf(false) }

    val total = quizQuestions.size
    val question = quizQuestions[currentIndex]

    if (isFinished) {
        ResultScreen(
            score = score,
            total = total,
            results = results,
            onFinish = { onFinish(score * 10) }
        )
        return
    }

    if (showOutOfHeartsDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Out of Hearts!") },
            text = { Text("You ran out of hearts. You cannot continue this quiz.") },
            confirmButton = {
                Button(onClick = {
                    showOutOfHeartsDialog = false
                    onClose() // ✅ خروج از صفحه کوییز
                }) {
                    Text("OK")
                }
            }
        )
    }

    Scaffold(
        containerColor = BgColor,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp, 16.dp, 22.dp, 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, "Close", tint = Color(0xFF6F8498), modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.weight(1f).height(12.dp).clip(CircleShape).background(Color(0xFFDCE8F2))) {
                    val progress = (currentIndex + if (isChecked) 1 else 0).toFloat() / total
                    Box(modifier = Modifier.fillMaxWidth(progress.coerceAtLeast(0.04f)).fillMaxHeight().clip(CircleShape).background(Blue))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Row(
                    modifier = Modifier.clip(CircleShape).background(Color.White).border(1.dp, Color(0xFFD6E8F6), CircleShape).padding(12.dp, 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Favorite, null, tint = Color(0xFFF23B3B), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("$hearts", fontWeight = FontWeight.Bold)
                }
            }
        },
        bottomBar = {
            if (!isChecked) {
                Box(modifier = Modifier.fillMaxWidth().background(BgColor).padding(22.dp, 16.dp, 22.dp, 32.dp)) {
                    Button(
                        onClick = {
                            isChecked = true
                            val isCorrect = selectedOption == question.correctIndex
                            results = results + isCorrect

                            if (isCorrect) {
                                score++
                            } else {
                                onHeartLost() // ✅ کم کردن در بک‌اند
                                hearts = (hearts - 1).coerceAtLeast(0)
                                if (hearts == 0) {
                                    showOutOfHeartsDialog = true // ✅ نمایش پیام
                                }
                            }
                        },
                        enabled = selectedOption != null,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue, disabledContainerColor = Color(0xFFE3EAF1))
                    ) {
                        Text("Check", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (selectedOption != null) Color.White else Color(0xFF5A6B7B))
                    }
                }
            } else {
                val isCorrect = selectedOption == question.correctIndex
                Box(modifier = Modifier.fillMaxWidth().background(if (isCorrect) GreenBg else RedBg).padding(22.dp, 18.dp, 22.dp, 32.dp)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(if (isCorrect) Green else Red), contentAlignment = Alignment.Center) {
                                Text(if (isCorrect) "✓" else "✕", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(if (isCorrect) "Correct!" else "Not quite", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (isCorrect) GreenText else RedText)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Answer · ${question.options[question.correctIndex]}", fontSize = 14.sp, color = TextColor)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Why · ${question.why}", fontSize = 14.sp, color = TextColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (currentIndex == total - 1 || hearts == 0) {
                                    isFinished = true
                                } else {
                                    currentIndex++
                                    selectedOption = null
                                    isChecked = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue)
                        ) {
                            Text(if (currentIndex == total - 1 || hearts == 0) "See Results" else "Continue", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("READING QUIZ", color = Color(0xFF0670C8), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("${currentIndex + 1} / $total", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF566879))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(if (question.isTrueFalse) "True or false?" else "Choose the best answer", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                modifier = Modifier.fillMaxWidth().heightIn(min = 96.dp),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)
            ) {
                Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.CenterStart) {
                    Text(question.prompt, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TitleColor)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            question.options.forEachIndexed { index, option ->
                val isSelected = selectedOption == index
                val isCorrect = isChecked && index == question.correctIndex
                val isWrong = isChecked && isSelected && !isCorrect

                val bgColor = when { isCorrect -> GreenBg; isWrong -> RedBg; isSelected -> BlueSoft; else -> Color.White }
                val borderColor = when { isCorrect -> Green; isWrong -> Red; isSelected -> Blue; else -> BlueBorder }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).heightIn(min = 58.dp)
                        .clip(RoundedCornerShape(18.dp)).background(bgColor).border(2.dp, borderColor, RoundedCornerShape(18.dp))
                        .clickable(enabled = !isChecked) { selectedOption = index }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFFE1F0FD)), contentAlignment = Alignment.Center) {
                        Text(if (question.isTrueFalse) (if (index == 0) "T" else "F") else ('A' + index).toString(), fontWeight = FontWeight.Bold, color = Color(0xFF05609F))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(option, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TitleColor, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ResultScreen(score: Int, total: Int, results: List<Boolean>, onFinish: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(BgColor).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(modifier = Modifier.size(120.dp).clip(RoundedCornerShape(38.dp)).background(Blue), contentAlignment = Alignment.Center) { Text("🏆", fontSize = 56.sp) }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Quiz complete", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(10.dp))
        Text("You got $score of $total questions right.", fontSize = 16.sp, color = TextColor, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            results.forEach { isOk -> Box(modifier = Modifier.size(14.dp).clip(RoundedCornerShape(5.dp)).background(if (isOk) Green else Red)) }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Surface(shape = CircleShape, color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD6E8F6))) {
            Text("+${score * 10} XP  ⚡", modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp), color = Color(0xFF5B34C7), fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(38.dp))
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
            Text("Finish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}