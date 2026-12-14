package com.example.complex.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.complex.data.remote.LearningWordDto

@Composable
fun DictionaryScreen(
    words: List<LearningWordDto>,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredWords = words.filter {
        (it.englishWord ?: "").contains(query, ignoreCase = true) ||
            (it.definition ?: "").contains(query, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dictionary", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        containerColor = Color(0xFFF4FAFF)
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search words") },
                shape = RoundedCornerShape(14.dp)
            )
            Spacer(Modifier.height(12.dp))
            if (filteredWords.isEmpty()) {
                Text(
                    if (words.isEmpty()) "No dictionary words are available yet." else "No matching words.",
                    color = Color(0xFF536B80),
                    modifier = Modifier.padding(12.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredWords) { word ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(word.englishWord.orEmpty(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF087CC5))
                                Spacer(Modifier.height(5.dp))
                                Text(word.definition.orEmpty(), color = Color(0xFF263B4D))
                                if (!word.example.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("Example: ${word.example}", fontSize = 13.sp, color = Color(0xFF65798A))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
