package com.example.flashcards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Flashcard(
    val id: Int,
    var question: String,
    var answer: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                FlashcardApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardApp() {
    val flashcards = remember { mutableStateListOf(
        Flashcard(1, "What is Kotlin?", "A modern programming language for Android."),
        Flashcard(2, "What is Compose?", "Android’s UI toolkit for building native UI.")
    )}

    var currentIndex by remember { mutableStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<Flashcard?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Flashcard Quiz") },
                actions = {
                    TextButton(onClick = {
                        editingCard = null
                        showDialog = true
                    }) { Text("Add") }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (flashcards.isEmpty()) {
                Text("No flashcards yet. Tap Add to start.")
            } else {
                val card = flashcards[currentIndex]

                // Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clickable { showAnswer =!showAnswer },
                    elevation = CardDefaults.cardElevation(8.dp)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (showAnswer) card.answer else card.question,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                            TextButton(onClick = { showAnswer =!showAnswer }) {
                                Text(if (showAnswer) "Show Question" else "Show Answer")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
                Text("Card ${currentIndex + 1} / ${flashcards.size}")

                Spacer(Modifier.height(16.dp))
                // Nav buttons
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = {
                        if (currentIndex > 0) {
                            currentIndex--
                            showAnswer = false
                        }
                    }, enabled = currentIndex > 0) {
                        Text("Previous")
                    }
                    Button(onClick = {
                        if (currentIndex < flashcards.size - 1) {
                            currentIndex++
                            showAnswer = false
                        }
                    }, enabled = currentIndex < flashcards.size - 1) {
                        Text("Next")
                    }
                }

                Spacer(Modifier.height(16.dp))
                // Edit/Delete
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = {
                        editingCard = card.copy()
                        showDialog = true
                    }) { Text("Edit") }
                    Button(colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            flashcards.removeAt(currentIndex)
                            if (currentIndex >= flashcards.size && currentIndex > 0) currentIndex--
                            showAnswer = false
                        }) { Text("Delete") }
                }
            }
        }
    }

    // Add/Edit Dialog
    if (showDialog) {
        var q by remember { mutableStateOf(editingCard?.question?: "") }
        var a by remember { mutableStateOf(editingCard?.answer?: "") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editingCard == null) "Add Flashcard" else "Edit Flashcard") },
            text = {
                Column {
                    OutlinedTextField(value = q, onValueChange = { q = it }, label = { Text("Question") })
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = a, onValueChange = { a = it }, label = { Text("Answer") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (q.isNotBlank() && a.isNotBlank()) {
                        if (editingCard == null) {
                            flashcards.add(Flashcard(flashcards.size + 1, q, a))
                        } else {
                            val idx = flashcards.indexOfFirst { it.id == editingCard!!.id }
                            flashcards[idx] = editingCard!!.copy(question = q, answer = a)
                        }
                    }
                    showDialog = false
                    showAnswer = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Cancel") }
            }
        )
    }
}