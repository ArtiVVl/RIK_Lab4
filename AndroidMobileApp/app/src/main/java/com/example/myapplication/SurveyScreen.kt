package com.example.myapplication

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SurveyScreen(viewModel: SurveyViewModel) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    
    // Dialog states
    var showClearDialog by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Форма опитування",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Fields Section (Frontend interaction logic)
        viewModel.questions.forEachIndexed { index, question ->
            SurveyField(
                label = question,
                value = viewModel.answers[index],
                onValueChange = { viewModel.updateAnswer(index, it) },
                onClear = { 
                    viewModel.updateAnswer(index, "") 
                },
                onNext = {
                    if (index < viewModel.questions.size - 1) {
                        focusManager.moveFocus(FocusDirection.Down)
                    } else {
                        focusManager.clearFocus()
                    }
                },
                isLast = index == viewModel.questions.size - 1
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Buttons Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = { showClearDialog = true },
                enabled = !viewModel.isAllEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Очистити")
            }

            Button(
                onClick = {
                    if (viewModel.isAllEmpty()) {
                        Toast.makeText(context, "Попередження: всі поля пусті!", Toast.LENGTH_SHORT).show()
                    } else {
                        showSaveDialog = true
                    }
                }
            ) {
                Icon(Icons.Default.Send, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Зберегти")
            }
        }
    }

    // Confirmation Dialogs
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Уточнення") },
            text = { Text("Ви впевнені, що хочете очистити усю введену інформацію?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllAnswers()
                    showClearDialog = false
                }) { Text("Так") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Ні") }
            }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Підтвердження") },
            text = { Text("Ви дійсно готові до відправки відповідей?") },
            confirmButton = {
                TextButton(onClick = {
                    val success = viewModel.saveToFile(context)
                    showSaveDialog = false
                    if (success) {
                        Toast.makeText(context, "Відповіді успішно збережені!", Toast.LENGTH_LONG).show()
                    }
                }) { Text("Відправити") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Скасувати") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurveyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    onNext: () -> Unit,
    isLast: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.weight(1f),
            keyboardOptions = KeyboardOptions(
                imeAction = if (isLast) ImeAction.Done else ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { onNext() },
                onDone = { onNext() }
            ),
            singleLine = true
        )
        
        IconButton(
            onClick = onClear,
            enabled = value.isNotBlank()
        ) {
            Icon(
                Icons.Default.Clear,
                contentDescription = "Clear field",
                tint = if (value.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
            )
        }
    }
}
