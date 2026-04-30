package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import java.io.File
import java.io.FileOutputStream

class SurveyViewModel : ViewModel() {

    // Questions list
    val questions = listOf(
        "Ваш улюблений жанр музики",
        "Ваш місяць народження",
        "Ваша улюблена фраза"
    )

    // State for answers (Frontend/UI will observe this)
    val answers = mutableStateListOf("", "", "")

    /**
     * Updates an answer at a specific index. 
     */
    fun updateAnswer(index: Int, newValue: String) {
        if (index in answers.indices) {
            answers[index] = newValue
        }
    }

    /**
     * Clears all answers. 
     */
    fun clearAllAnswers() {
        for (i in answers.indices) {
            answers[i] = ""
        }
    }

    /**
     * Checks if all fields are empty.
     */
    fun isAllEmpty(): Boolean {
        return answers.all { it.trim().isEmpty() }
    }

    /**
     * Saves answers to the public Downloads folder for easy user access.
     */
    fun saveToFile(context: Context): Boolean {
        val fileName = "survey_results.txt"
        val content = StringBuilder().apply {
            append("--- Нове опитування ---\n")
            questions.forEachIndexed { index, question ->
                append("$question: ${answers[index].trim()}\n")
            }
            append("\n")
        }.toString()

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Modern Android (10+): Use MediaStore
                val resolver = context.contentResolver
                val contentValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                uri?.let {
                    resolver.openOutputStream(it)?.use { os ->
                        os.write(content.toByteArray())
                    }
                    true
                } ?: false
            } else {
                // Older Android: Use direct file access
                val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                val file = File(directory, fileName)
                FileOutputStream(file, true).use { os ->
                    os.write(content.toByteArray())
                }
                true
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
