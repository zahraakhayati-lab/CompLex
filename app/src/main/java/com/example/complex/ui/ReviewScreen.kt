package com.example.complex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgColor = Color(0xFFF3FAFF)
private val Blue = Color(0xFF0A96FF)
private val BlueBorder = Color(0xFFCFE6F7)
private val BlueSoft = Color(0xFFE8F4FE)
private val TitleColor = Color(0xFF3F6280)
private val TextColor = Color(0xFF2B4258)
private val Green = Color(0xFF1FA463)
private val GreenBg = Color(0xFFE6F7EE)
private val Red = Color(0xFFE5484D)
private val RedBg = Color(0xFFFDECEC)
private val Muted = Color(0xFF5F7285)

data class ReviewWord(val id: String, val term: String, val meaning: String)

val reviewWords = listOf(
    ReviewWord("loop", "loop", "Repeats a task"),
    ReviewWord("bug", "bug", "A mistake in the code"),
    ReviewWord("variable", "variable", "Stores a value"),
    ReviewWord("function", "function", "A reusable block of code"),
    ReviewWord("compiler", "compiler", "Translates code for the computer"),
    ReviewWord("input", "input", "Data going into a program")
)

val rightOrder = listOf("function", "input", "loop", "compiler", "variable", "bug")

@Composable
fun ReviewScreen(
    onClose: () -> Unit,
    onFinish: () -> Unit,
    onHeartLost: () -> Unit
) {
    var selectedLeftId by remember { mutableStateOf<String?>(null) }
    var links by remember { mutableStateOf(mapOf<String, String>()) }
    var checked by remember { mutableStateOf(false) }
    var isSolved by remember { mutableStateOf(false) }
    var hearts by remember { mutableIntStateOf(5) }

    val totalItems = reviewWords.size
    val linkedCount = links.size

    Scaffold(
        containerColor = BgColor,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(24.dp, 16.dp, 22.dp, 8.dp),
                verticalAlignment = Alignment.CenterVertically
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
                    Text("←", fontSize = 28.sp, color = Muted)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(modifier = Modifier.weight(1f).height(12.dp).clip(CircleShape).background(Color(0xFFDCE8F2))) {
                    val progress = if (checked) (if (isSolved) 1f else 0.5f) else linkedCount.toFloat() / totalItems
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
            if (!checked) {
                Box(modifier = Modifier.fillMaxWidth().background(BgColor).padding(22.dp, 16.dp, 22.dp, 32.dp)) {
                    Button(
                        onClick = {
                            checked = true
                            isSolved = reviewWords.all { links[it.id] == it.id }
                            if (!isSolved) {
                                hearts = (hearts - 1).coerceAtLeast(0)
                                onHeartLost()
                            }
                        },
                        enabled = linkedCount == totalItems,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Blue, disabledContainerColor = Color(0xFFE3EAF1))
                    ) {
                        Text("Check", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = if (linkedCount == totalItems) Color.White else Color(0xFF5A6B7B))
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().background(if (isSolved) BlueSoft else RedBg).padding(22.dp, 24.dp, 22.dp, 32.dp)) {
                    Column {
                        Text(
                            if (isSolved) "All $totalItems correct!" else "${reviewWords.count { links[it.id] == it.id }} of $totalItems correct",
                            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (isSolved) Blue else Red
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            if (isSolved) "Every word matched." else if (hearts == 0) "Out of hearts!" else "Fix the red ones to continue.",
                            fontSize = 14.sp, color = TextColor
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (isSolved) onFinish()
                                else {
                                    if (hearts > 0) {
                                        checked = false
                                        links = links.filter { (k, v) -> k == v }
                                    }
                                }
                            },
                            enabled = hearts > 0 || isSolved,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Blue)
                        ) {
                            Text(
                                if (isSolved) "Finish" else if (hearts > 0) "Try again" else "Out of hearts",
                                fontSize = 18.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 22.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Review", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Text("$linkedCount / $totalItems linked", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Muted)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(if (selectedLeftId != null) "Now tap the meaning that fits." else "Tap a word, then tap its meaning.", fontSize = 14.sp, color = TextColor)

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    reviewWords.forEach { word ->
                        val isSelected = selectedLeftId == word.id
                        val isLinked = links.containsKey(word.id)
                        val isCorrect = checked && links[word.id] == word.id
                        val isWrong = checked && isLinked && links[word.id] != word.id

                        val bgColor = when {
                            isCorrect -> GreenBg
                            isWrong -> RedBg
                            isSelected -> BlueSoft
                            isLinked -> BlueSoft
                            else -> Color.White
                        }
                        val borderColor = when {
                            isCorrect -> Green
                            isWrong -> Red
                            isSelected || isLinked -> Blue
                            else -> BlueBorder
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().height(76.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(bgColor)
                                .border(2.dp, borderColor, RoundedCornerShape(20.dp))
                                .clickable(enabled = !checked) {
                                    if (selectedLeftId == word.id) selectedLeftId = null
                                    else {
                                        selectedLeftId = word.id
                                        links = links - word.id
                                    }
                                }
                                .padding(12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE1F0FD)), contentAlignment = Alignment.Center) {
                                    Text(word.term.first().uppercase(), color = Blue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(word.term, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TitleColor)
                            }

                            if (isCorrect || isWrong) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset((-7).dp, (-7).dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isCorrect) Green else Red)
                                        .border(2.dp, BgColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(if (isCorrect) "✓" else "✕", color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rightOrder.forEach { rightId ->
                        val leftId = links.entries.find { it.value == rightId }?.key
                        val isLinked = leftId != null
                        val isCorrect = checked && isLinked && leftId == rightId
                        val isWrong = checked && isLinked && leftId != rightId

                        val bgColor = when {
                            isCorrect -> GreenBg
                            isWrong -> RedBg
                            isLinked -> BlueSoft
                            else -> Color.White
                        }
                        val borderColor = when {
                            isCorrect -> Green
                            isWrong -> Red
                            isLinked -> Blue
                            else -> BlueBorder
                        }

                        Box(
                            modifier = Modifier.fillMaxWidth().height(76.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(bgColor)
                                .border(2.dp, borderColor, RoundedCornerShape(20.dp))
                                .clickable(enabled = !checked) {
                                    if (selectedLeftId != null) {
                                        links = links + (selectedLeftId!! to rightId)
                                        selectedLeftId = null
                                    }
                                }
                                .padding(12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(reviewWords.find { it.id == rightId }?.meaning ?: "", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TitleColor)
                        }
                    }
                }
            }
        }
    }
}