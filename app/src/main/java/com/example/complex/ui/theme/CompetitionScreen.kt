package com.example.complex.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.complex.data.remote.CompetitionQuestionDto
import kotlinx.coroutines.delay

private val BgColor = Color(0xFFF3FAFF)
private val Blue = Color(0xFF0A96FF)
private val BlueTile = Color(0xFFE1F0FD)
private val BlueBorder = Color(0xFFCFE6F7)
private val TitleColor = Color(0xFF3F6280)
private val Purple = Color(0xFF8B5CF6)
private val PurpleTile = Color(0xFFEFE9FE)
private val Green = Color(0xFF1FA463)
private val GreenBg = Color(0xFFE6F7EE)
private val Red = Color(0xFFE5484D)
private val RedBg = Color(0xFFFDECEC)
private val GrayTile = Color(0xFFF0F4F8)
private val Gold = Color(0xFFFFA000)

@Composable
fun CompetitionScreen(
    mainViewModel: MainViewModel,
    onBackToHome: () -> Unit
) {
    var phase by remember { mutableStateOf("intro") }
    var timeLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }
    var currentQuestion by remember { mutableStateOf<CompetitionQuestionDto?>(null) }
    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    var isLocked by remember { mutableStateOf(false) }

    val currentUser = mainViewModel.currentUser
    val latestScore by rememberUpdatedState(score)
    val latestAnswered by rememberUpdatedState(answered)
    var resultSubmitted by remember { mutableStateOf(false) }
    val hearts = currentUser?.lives ?: 5
    val xp = currentUser?.xp ?: 0

    LaunchedEffect(Unit) {
        mainViewModel.fetchCompetitionQuestions()
    }

    LaunchedEffect(phase) {
        if (phase == "play") {
            timeLeft = 60
            score = 0
            answered = 0
            resultSubmitted = false
            isLocked = false
            selectedIdx = null
            currentQuestion = mainViewModel.competitionQuestions.randomOrNull()

            while (timeLeft > 0 && phase == "play") {
                delay(1000)
                timeLeft--
            }
            if (timeLeft <= 0 && !resultSubmitted) {
                resultSubmitted = true
                val finalScore = latestScore
                mainViewModel.submitCompetitionResult(finalScore, finalScore * 8)
                phase = "done"
            }
        }
    }

    LaunchedEffect(isLocked, phase) {
        if (isLocked && phase == "play") {
            delay(600)
            if (phase == "play") {
                selectedIdx = null
                isLocked = false
                currentQuestion = mainViewModel.competitionQuestions.randomOrNull()
            }
        }
    }

    when (phase) {
        "intro" -> CompetitionIntro(
            hearts = hearts,
            xp = xp,
            isLoading = mainViewModel.isCompetitionLoading,
            hasQuestions = mainViewModel.competitionQuestions.isNotEmpty(),
            bestScore = currentUser?.bestCompetitionScore ?: 0,
            onStart = { if (mainViewModel.competitionQuestions.isNotEmpty()) phase = "play" },
            onBackToHome = onBackToHome
        )
        "play" -> CompetitionPlay(
            timeLeft = timeLeft,
            score = score,
            answered = answered,
            question = currentQuestion,
            selectedIdx = selectedIdx,
            isLocked = isLocked,
            onAnswer = { idx ->
                if (isLocked) return@CompetitionPlay
                selectedIdx = idx
                isLocked = true
                answered++
                if (currentQuestion?.options?.getOrNull(idx) == currentQuestion?.correctAnswer) score++
            },
            onQuit = { phase = "intro" }
        )
        "done" -> CompetitionResult(
            score = score,
            answered = answered,
            onPlayAgain = { phase = "play" },
            onBack = onBackToHome
        )
    }
}

@Composable
private fun CompetitionIntro(
    hearts: Int,
    xp: Int,
    isLoading: Boolean,
    hasQuestions: Boolean,
    bestScore: Int,
    onStart: () -> Unit,
    onBackToHome: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BgColor).statusBarsPadding().padding(22.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackToHome) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray, modifier = Modifier.size(28.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(hearts.toString(), Icons.Default.Favorite, Color.Red)
                Pill(xp.toString(), Icons.Default.Bolt, Gold)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Competition", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(Modifier.height(16.dp))

        Surface(shape = RoundedCornerShape(22.dp), color = Blue, shadowElevation = 8.dp) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Timer, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("60", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 48.sp)
                            Text("seconds", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White, modifier = Modifier.padding(start = 6.dp, bottom = 6.dp))
                        }
                        Text("Beat the clock", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.9f))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Answer as many questions as you can before time runs out.", fontSize = 14.sp, color = Color.White, lineHeight = 20.sp)
            }
        }

        Spacer(Modifier.height(24.dp))

        RuleRow(Icons.Default.Check, "Each correct answer adds 1 to your score", Blue, BlueTile)
        Spacer(modifier = Modifier.height(12.dp))
        RuleRow(Icons.Default.Bolt, "Every point is worth 8 XP, up to 80 XP per round", Gold, PurpleTile)

        Spacer(modifier = Modifier.height(12.dp))

        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, BlueBorder), modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(GrayTile), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.EmojiEvents, null, tint = Blue, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text("Your best score", fontSize = 14.sp, color = TitleColor, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Text(bestScore.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Blue)
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onStart,
            enabled = !isLoading && hasQuestions,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
                Text(if (hasQuestions) "Start" else "No questions available", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun Pill(text: String, icon: ImageVector, tint: Color) {
    Surface(shape = CircleShape, color = Color.White, border = BorderStroke(1.dp, BlueBorder)) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}

@Composable
private fun RuleRow(icon: ImageVector, text: String, tint: Color, tileColor: Color) {
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, border = BorderStroke(1.dp, BlueBorder)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tileColor), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                color = TitleColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun CompetitionPlay(
    timeLeft: Int,
    score: Int,
    answered: Int,
    question: CompetitionQuestionDto?,
    selectedIdx: Int?,
    isLocked: Boolean,
    onAnswer: (Int) -> Unit,
    onQuit: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(BgColor).statusBarsPadding().padding(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onQuit) { Icon(Icons.Default.Close, "Close", tint = Color.Gray) }
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f).height(12.dp).clip(CircleShape).background(Color.LightGray.copy(alpha = 0.5f))) {
                Box(modifier = Modifier.fillMaxWidth(timeLeft / 60f).fillMaxHeight().clip(CircleShape).background(if (timeLeft <= 10) Red else Blue))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Surface(shape = CircleShape, color = if (timeLeft <= 10) RedBg else Color.White, border = BorderStroke(1.dp, if (timeLeft <= 10) Red else BlueBorder)) {
                Text("0:${timeLeft.toString().padStart(2, '0')}", modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), color = if (timeLeft <= 10) Red else Blue, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Score", score.toString(), Icons.Default.Check, BlueTile, Modifier.weight(1f))
            StatCard("XP", "${score * 8} / 80", Icons.Default.Bolt, PurpleTile, Modifier.weight(1f))
        }

        Spacer(Modifier.height(24.dp))
        question?.let { q ->
            Text("Question ${answered + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Blue)
            Spacer(Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(20.dp), color = Color.White, border = BorderStroke(1.dp, BlueBorder)) {
                Text(q.question, modifier = Modifier.padding(20.dp), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = TitleColor)
            }
            Spacer(Modifier.height(20.dp))
            q.options.forEachIndexed { idx, option ->
                val isCorrect = isLocked && option == q.correctAnswer
                val isWrong = isLocked && idx == selectedIdx && option != q.correctAnswer
                val bgColor = when {
                    isCorrect -> GreenBg
                    isWrong -> RedBg
                    else -> Color.White
                }
                val borderColor = when {
                    isCorrect -> Green
                    isWrong -> Red
                    else -> BlueBorder
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    border = BorderStroke(2.dp, borderColor),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp).clickable(enabled = !isLocked) { onAnswer(idx) }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(BlueTile), contentAlignment = Alignment.Center) {
                            Text(('A' + idx).toString(), fontWeight = FontWeight.Bold, color = Blue)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(option, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TitleColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    tileColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(shape = RoundedCornerShape(16.dp), color = Color.White, border = BorderStroke(1.dp, BlueBorder), modifier = modifier) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(tileColor), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (label == "XP") Gold else Blue, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TitleColor)
                Text(label, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun CompetitionResult(score: Int, answered: Int, onPlayAgain: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(BgColor).statusBarsPadding().padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(0.2f))
        Box(modifier = Modifier.size(100.dp).clip(RoundedCornerShape(30.dp)).background(Blue), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(50.dp))
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Time's up!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))
        Text("$score correct", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Blue)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Accuracy: ${if (answered > 0) (score * 100 / answered) else 0}%", fontSize = 16.sp, color = Color.Gray)

        Spacer(Modifier.weight(0.3f))
        Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Blue)) {
            Text("Play again", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Home", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Blue)
        }
    }
}