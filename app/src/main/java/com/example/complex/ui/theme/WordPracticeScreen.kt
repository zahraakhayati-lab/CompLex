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
import androidx.compose.material.icons.filled.VolumeUp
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

private val AppBg = Color(0xFFF3FAFF)
private val Blue = Color(0xFF0A96FF)
private val BlueDark = Color(0xFF0773C2)
private val BlueBorder = Color(0xFFCFE6F7)
private val TitleColor = Color(0xFF3F6280)
private val Green = Color(0xFF1FA463)
private val GreenBg = Color(0xFFE6F7EE)
private val GreenText = Color(0xFF0F6B40)
private val Red = Color(0xFFE5484D)
private val RedBg = Color(0xFFFDECEC)
private val RedText = Color(0xFFA4231B)

data class WordInfo(
    val ipa: String,
    val meaning: String,
    val example: String
)

data class Question(
    val word: String,
    val kind: Kind,
    val options: List<String>,
    val before: String = "",
    val after: String = ""
)

enum class Kind { DEFINITION, SENTENCE }

private val words = mapOf(
    "algorithm" to WordInfo(
        "/ˈæl.ɡə.rɪ.ðəm/",
        "A list of clear steps that solves a problem.",
        "The algorithm tells the program what to do first, next, and last."
    ),
    "variable" to WordInfo(
        "/ˈvɛr.i.ə.bəl/",
        "A named place that stores a value.",
        "The variable called score stores the player’s points."
    ),
    "loop" to WordInfo(
        "/luːp/",
        "A set of instructions that repeats.",
        "A loop prints the word hello five times."
    ),
    "bug" to WordInfo(
        "/bʌɡ/",
        "A mistake in a program.",
        "A bug made the app close by itself."
    ),
    "compiler" to WordInfo(
        "/kəmˈpaɪ.lər/",
        "A tool that translates code into instructions a computer can run.",
        "The compiler turns your code into a program."
    ),
    "input" to WordInfo(
        "/ˈɪn.pʊt/",
        "The data that goes into a program.",
        "The user types a number as input, and the program uses it."
    ),
    "function" to WordInfo(
        "/ˈfʌŋk.ʃən/",
        "A reusable block of code that does one task.",
        "We call the function every time we need to add two numbers."
    ),
    "debugging" to WordInfo(
        "/diːˈbʌɡ.ɪŋ/",
        "Finding and fixing mistakes in a program.",
        "Debugging took longer than writing the code."
    )
)

private val questions = listOf(
    Question("algorithm", Kind.DEFINITION, listOf("loop", "algorithm", "syntax", "output")),
    Question("variable", Kind.SENTENCE, listOf("variable", "compiler", "bug", "input"),
        "A ", " called score stores the player’s points."),
    Question("loop", Kind.DEFINITION, listOf("function", "input", "loop", "bug")),
    Question("bug", Kind.SENTENCE, listOf("output", "syntax", "bug", "algorithm"),
        "The app closed by itself because of a ", " in the code."),
    Question("compiler", Kind.DEFINITION, listOf("compiler", "variable", "debugging", "loop")),
    Question("input", Kind.SENTENCE, listOf("loop", "input", "function", "compiler"),
        "The user types a number as ", ", and the program uses it."),
    Question("function", Kind.DEFINITION, listOf("bug", "function", "variable", "algorithm")),
    Question("debugging", Kind.SENTENCE, listOf("debugging", "compiler", "loop", "input"),
        "Finding and fixing mistakes, called ", ", took longer than writing the code.")
)

private val praise = listOf("Correct!", "Nice work!", "Exactly!", "Great job!")

@Composable
fun WordPracticeScreen(
    onSpeak: (String) -> Unit,
    onClose: () -> Unit,
    onFinishSuccess: (Int) -> Unit,
    onHeartLost: () -> Unit
) {
    var questionIndex by remember { mutableIntStateOf(0) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var hearts by remember { mutableIntStateOf(5) }
    var score by remember { mutableIntStateOf(0) }
    var showOutOfHeartsDialog by remember { mutableStateOf(false) }

    val total = questions.size
    val question = questions[questionIndex]
    val info = words.getValue(question.word)
    val correctIndex = question.options.indexOf(question.word)
    val isCorrect = checked && selectedIndex == correctIndex
    val isWrong = checked && !isCorrect
    val scrollState = rememberScrollState()

    fun restart() {
        questionIndex = 0
        selectedIndex = -1
        checked = false
        finished = false
        hearts = 5
        score = 0
    }

    if (showOutOfHeartsDialog) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Out of Hearts!") },
            text = { Text("You ran out of hearts. Please try again later.") },
            confirmButton = {
                Button(onClick = {
                    showOutOfHeartsDialog = false
                    onFinishSuccess(0)
                }) {
                    Text("OK")
                }
            }
        )
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFDCE8F2)) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 412.dp)
                    .fillMaxWidth()
                    .background(AppBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 22.dp, top = 22.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF6F8498),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    val progress = if (finished) 1f else
                        (questionIndex + if (checked) 1 else 0).toFloat() / total
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDCE8F2))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.coerceAtLeast(0.04f))
                                .clip(CircleShape)
                                .background(Blue)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Color(0xFFD6E8F6), CircleShape)
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFFF23B3B), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("$hearts", fontWeight = FontWeight.Bold, color = TitleColor)
                    }
                }

                if (finished) {
                    ResultScreen(
                        score = score,
                        total = total,
                        onRestart = ::restart,
                        onFinish = { onFinishSuccess(score * 5) }
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(scrollState)
                            .padding(start = 22.dp, end = 22.dp, top = 20.dp, bottom = if (checked) 300.dp else 24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("✎  WORD PRACTICE", color = Color(0xFF0670C8), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Text("${questionIndex + 1} / $total", color = Color(0xFF566879), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (question.kind == Kind.DEFINITION) "Which word means…" else "Complete the sentence",
                            fontSize = 22.sp,
                            lineHeight = 29.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF172B3D)
                        )
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)
                        ) {
                            if (question.kind == Kind.DEFINITION) {
                                Text(
                                    info.meaning,
                                    modifier = Modifier.padding(20.dp),
                                    fontSize = 18.sp,
                                    lineHeight = 28.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TitleColor
                                )
                            } else {
                                val chosen = if (selectedIndex >= 0) question.options[selectedIndex] else "________"
                                val slotColor = when {
                                    isCorrect -> GreenText
                                    isWrong -> RedText
                                    selectedIndex >= 0 -> BlueDark
                                    else -> TitleColor
                                }
                                Text(
                                    buildString {
                                        append(question.before)
                                        append(chosen)
                                        append(question.after)
                                    },
                                    modifier = Modifier.padding(20.dp),
                                    fontSize = 18.sp,
                                    lineHeight = 31.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = slotColor
                                )
                            }
                        }
                        Spacer(Modifier.height(20.dp))

                        question.options.forEachIndexed { index, option ->
                            val optionCorrect = checked && index == correctIndex
                            val optionWrong = checked && selectedIndex == index && !optionCorrect
                            val background = when {
                                optionCorrect -> GreenBg
                                optionWrong -> RedBg
                                !checked && selectedIndex == index -> Color(0xFFE8F4FE)
                                else -> Color.White
                            }
                            val borderColor = when {
                                optionCorrect -> Green
                                optionWrong -> Red
                                !checked && selectedIndex == index -> Blue
                                else -> BlueBorder
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(background)
                                    .border(2.dp, borderColor, RoundedCornerShape(18.dp))
                                    .clickable(enabled = !checked) { selectedIndex = index }
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (optionCorrect) Color(0xFFCFEFDD) else if (optionWrong) Color(0xFFF9D3D5) else Color(0xFFE1F0FD)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${index + 1}", fontWeight = FontWeight.Bold, color = when {
                                        optionCorrect -> GreenText
                                        optionWrong -> RedText
                                        else -> Color(0xFF05609F)
                                    })
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    option,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TitleColor
                                )
                                if (optionCorrect) Text("✓", color = Green, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                if (optionWrong) Text("×", color = Red, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                if (checked && !optionCorrect && !optionWrong) Spacer(Modifier.width(8.dp))
                            }
                        }
                    }

                    if (!checked) {
                        BottomAction {
                            Button(
                                onClick = {
                                    if (selectedIndex >= 0) {
                                        checked = true
                                        if (selectedIndex == correctIndex) {
                                            score++
                                        } else {
                                            hearts = (hearts - 1).coerceAtLeast(0)
                                            onHeartLost()
                                            if (hearts == 0) {
                                                showOutOfHeartsDialog = true
                                            }
                                        }
                                        onSpeak(question.word)
                                    }
                                },
                                enabled = selectedIndex >= 0,
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Blue,
                                    disabledContainerColor = Color(0xFFE3EAF1),
                                    contentColor = Color.White,
                                    disabledContentColor = Color(0xFF5A6B7B)
                                )
                            ) {
                                Text("Check", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        FeedbackPanel(
                            correct = isCorrect,
                            word = question.word,
                            ipa = info.ipa,
                            meaning = info.meaning,
                            example = info.example,
                            status = if (isCorrect) praise[questionIndex % praise.size] else "Not quite. The answer is:",
                            onReplay = { onSpeak(question.word) },
                            onContinue = {
                                if (questionIndex == total - 1 || hearts == 0) {
                                    finished = true
                                } else {
                                    questionIndex++
                                    selectedIndex = -1
                                    checked = false
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomAction(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppBg)
            .padding(start = 22.dp, end = 22.dp, top = 14.dp, bottom = 28.dp),
        content = content
    )
}

@Composable
private fun FeedbackPanel(
    correct: Boolean,
    word: String,
    ipa: String,
    meaning: String,
    example: String,
    status: String,
    onReplay: () -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(if (correct) GreenBg else RedBg)
            .padding(start = 22.dp, end = 22.dp, top = 18.dp, bottom = 26.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (correct) Green else Red),
                contentAlignment = Alignment.Center
            ) {
                Text(if (correct) "✓" else "×", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(12.dp))
            Text(status, color = if (correct) GreenText else RedText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onReplay,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(Blue)
            ) {
                Icon(Icons.Default.VolumeUp, contentDescription = "Play pronunciation", tint = Color.White)
            }
            Spacer(Modifier.width(12.dp))
            Text(word, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF172B3D))
            Spacer(Modifier.width(8.dp))
            Text(ipa, fontSize = 13.sp, color = Color(0xFF2B5F8C))
        }
        Spacer(Modifier.height(10.dp))
        Text("Meaning · $meaning", fontSize = 13.sp, lineHeight = 20.sp, color = Color(0xFF2B4258))
        Spacer(Modifier.height(6.dp))
        Text("Example · $example", fontSize = 13.sp, lineHeight = 20.sp, color = Color(0xFF2B4258))
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue)
        ) {
            Text(if (correct) "Continue" else "Continue", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ResultScreen(
    score: Int,
    total: Int,
    onRestart: () -> Unit,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(120.dp).clip(RoundedCornerShape(38.dp)).background(Blue),
            contentAlignment = Alignment.Center
        ) {
            Text("🏆", fontSize = 56.sp)
        }
        Spacer(Modifier.height(34.dp))
        Text("Practice complete", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF172B3D), textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        Text("You got $score of $total words right.", fontSize = 16.sp, color = Color(0xFF2B4258), textAlign = TextAlign.Center)
        Spacer(Modifier.height(18.dp))
        Surface(shape = CircleShape, color = Color.White, border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)) {
            Text("+${score * 5} XP  ⚡", modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp), color = Color(0xFF5B34C7), fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(38.dp))
        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue)
        ) {
            Text("Finish", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}