package com.example.complex.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.remember
private val TextDark = Color(0xFF1E293B)
private val BrandBlue = Color(0xFF0099FF)

@Composable
fun ReadingScreen(
    onClose: () -> Unit,
    onDone: () -> Unit,
    onSpeak: (String) -> Unit
) {
    val dottedWords = listOf(
        "program", "code", "developer", "input", "output",
        "algorithm", "pseudocode", "variable", "loop", "function",
        "programming language", "syntax", "compiler", "run", "executes",
        "bug", "debugging"
    )

    Scaffold(
        containerColor = Color.White,
        topBar = {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // --- دکمه بستن با ناحیه کلیک بزرگ‌تر ---
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(24.dp)
                    )
                }
                // ----------------------------------------
            }
        },
        bottomBar = {
            Button(
                onClick = onDone,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
            ) {
                Text("Done", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            // تگ Reading
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MenuBook, null, tint = BrandBlue, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reading", color = BrandBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("The Programming Process", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Hold a dotted word to hear it.", fontSize = 12.sp, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(20.dp))

            // متن اصلی با کلمات کلیک‌پذیر
            ClickableText(
                text = buildAnnotatedString {
                    val text = "Every program starts with a problem, not with code. Before writing anything, a developer decides what the input is, meaning the data that goes in, and what the output should be, meaning the result that comes out. Answering these two questions clearly is the first step of the whole process.\n\nNext comes the plan. The developer breaks the problem into small steps, and that list of steps is called an algorithm. Many developers first write it as pseudocode, which is plain English that looks like code. A good algorithm may store information in a variable, repeat a task with a loop, and group a task into a function that can be reused.\n\nThen the plan is turned into code, written in a programming language that follows strict rules called syntax. A compiler translates this code into instructions the computer understands, and then the computer can run it, which means it executes every line in order.\n\nSometimes the program does not work as expected. A mistake in the code is called a bug, and finding and fixing it is called debugging. Developers test their programs with many different inputs to catch bugs early, and this repeats until everything works."

                    append(text)

                    // پیدا کردن کلمات و اعمال استایل نقطه‌چین و رنگ آبی
                    dottedWords.forEach { word ->
                        var index = text.indexOf(word)
                        while (index >= 0) {
                            addStyle(
                                style = SpanStyle(
                                    color = BrandBlue,
                                    fontWeight = FontWeight.Bold,
                                    textDecoration = TextDecoration.Underline
                                ),
                                start = index,
                                end = index + word.length
                            )
                            index = text.indexOf(word, index + 1)
                        }
                    }
                },
                style = androidx.compose.ui.text.TextStyle(
                    fontSize = 18.sp,
                    lineHeight = 28.sp,
                    color = Color(0xFF334155)
                ),
                onClick = { offset ->
                    val string = "Every program starts with a problem, not with code. Before writing anything, a developer decides what the input is, meaning the data that goes in, and what the output should be, meaning the result that comes out. Answering these two questions clearly is the first step of the whole process.\n\nNext comes the plan. The developer breaks the problem into small steps, and that list of steps is called an algorithm. Many developers first write it as pseudocode, which is plain English that looks like code. A good algorithm may store information in a variable, repeat a task with a loop, and group a task into a function that can be reused.\n\nThen the plan is turned into code, written in a programming language that follows strict rules called syntax. A compiler translates this code into instructions the computer understands, and then the computer can run it, which means it executes every line in order.\n\nSometimes the program does not work as expected. A mistake in the code is called a bug, and finding and fixing it is called debugging. Developers test their programs with many different inputs to catch bugs early, and this repeats until everything works."

                    // بررسی اینکه آیا کاربر روی یکی از کلمات کلیک کرده است
                    dottedWords.forEach { word ->
                        val start = string.indexOf(word)
                        if (start >= 0 && offset in start until (start + word.length)) {
                            onSpeak(word) // ارسال کلمه به تابع تلفظ
                        }
                    }
                }
            )
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}