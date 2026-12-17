package com.nangalsanjh.app.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nangalsanjh.app.viewmodel.AppLanguage

/** Mic button: opens the system speech recogniser in the app language and returns the spoken text. */
@Composable
fun VoiceMicButton(onText: (String) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val currentOnText by rememberUpdatedState(onText)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) currentOnText(spoken)
        }
    }

    IconButton(
        modifier = modifier,
        onClick = {
            val tag = when (language) {
                AppLanguage.ENGLISH -> "en-IN"
                AppLanguage.HINDI -> "hi-IN"
                AppLanguage.PUNJABI -> "pa-IN"
            }
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, tag)
                putExtra(RecognizerIntent.EXTRA_PROMPT, when (language) {
                    AppLanguage.ENGLISH -> "Speak now"
                    AppLanguage.HINDI -> "अब बोलिए"
                    AppLanguage.PUNJABI -> "ਹੁਣ ਬੋਲੋ"
                })
            }
            try {
                launcher.launch(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(context, "Voice input is not available on this phone", Toast.LENGTH_SHORT).show()
            }
        }
    ) {
        Icon(
            Icons.Default.Mic,
            contentDescription = "Voice input",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
    }
}
