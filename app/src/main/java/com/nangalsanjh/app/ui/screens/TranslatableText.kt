package com.nangalsanjh.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nangalsanjh.app.data.OpenRouterService
import com.nangalsanjh.app.viewmodel.AppLanguage
import kotlinx.coroutines.launch

/**
 * Text with a small "Translate" link under it. Translates into the app's current language
 * (Hindi / Punjabi / English) and lets the user switch back to the original.
 */
@Composable
fun TranslatableText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 13.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    maxLines: Int = Int.MAX_VALUE
) {
    val language = LocalAppLanguage.current
    var translated by remember(text, language) { mutableStateOf<String?>(null) }
    var showTranslated by remember(text, language) { mutableStateOf(false) }
    var loading by remember(text, language) { mutableStateOf(false) }
    var failed by remember(text, language) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val targetName = when (language) {
        AppLanguage.ENGLISH -> "English"
        AppLanguage.HINDI -> "Hindi (Devanagari script)"
        AppLanguage.PUNJABI -> "Punjabi (Gurmukhi script)"
    }

    Column(modifier = modifier) {
        Text(
            if (showTranslated && translated != null) translated!! else text,
            fontSize = fontSize,
            color = color,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        if (text.trim().length >= 3) {
            Spacer(Modifier.height(2.dp))
            val label = when {
                loading -> trl("Translating…", "अनुवाद हो रहा है…", "ਅਨੁਵਾਦ ਹੋ ਰਿਹਾ ਹੈ…")
                failed -> trl("Couldn't translate. Tap to retry", "अनुवाद नहीं हो सका। दोबारा दबाएं", "ਅਨੁਵਾਦ ਨਹੀਂ ਹੋ ਸਕਿਆ। ਦੁਬਾਰਾ ਦਬਾਓ")
                showTranslated -> trl("Show original", "मूल दिखाएं", "ਮੂਲ ਵੇਖੋ")
                else -> trl("🌐 Translate", "🌐 अनुवाद करें", "🌐 ਅਨੁਵਾਦ ਕਰੋ")
            }
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (failed) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clickable(enabled = !loading) {
                        when {
                            showTranslated -> showTranslated = false
                            translated != null -> showTranslated = true
                            else -> {
                                loading = true
                                failed = false
                                scope.launch {
                                    val result = OpenRouterService.translate(text, targetName)
                                    loading = false
                                    if (result == null) failed = true
                                    else {
                                        translated = result
                                        showTranslated = true
                                    }
                                }
                            }
                        }
                    }
                    .padding(vertical = 4.dp)
            )
        }
    }
}
