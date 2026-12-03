package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PilgrimTranslatorCatalog
import com.example.model.TranslatorLanguage
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SanctuaryBorder
import com.example.ui.theme.SanctuaryCard
import com.example.ui.theme.SanctuaryDeep
import com.example.ui.theme.SanctuaryElevated
import com.example.ui.theme.SanctuaryEmerald
import com.example.ui.theme.SanctuaryError
import com.example.ui.theme.SanctuaryGold
import com.example.ui.theme.SanctuaryGoldBright
import com.example.ui.theme.SanctuaryIvory
import com.example.ui.theme.SanctuarySage
import com.example.util.PilgrimTranslationResult
import com.example.util.PilgrimTranslationService
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun PilgrimTranslatorScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceLang by remember { mutableStateOf(TranslatorLanguage.AR) }
    var targetLang by remember { mutableStateOf(TranslatorLanguage.EN) }
    var inputText by remember { mutableStateOf("") }
    var translatedText by remember { mutableStateOf("") }
    var isOfflineResult by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isTranslating by remember { mutableStateOf(false) }
    var showLargeCardDialog by remember { mutableStateOf(false) }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        instance
    }

    DisposableEffect(tts) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }

    fun speakText(text: String, language: TranslatorLanguage) {
        if (text.isBlank()) return
        if (!ttsReady) {
            Toast.makeText(context, "محرك النطق الصوتي غير متاح حالياً على هذا الجهاز", Toast.LENGTH_SHORT).show()
            return
        }
        val locale = Locale.forLanguageTag(language.speechLocaleTag)
        val availability = tts.setLanguage(locale)
        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(context, "حزمة نطق ${language.arabicName} غير مثبتة، سيجرب القارئ الافتراضي", Toast.LENGTH_SHORT).show()
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pilgrim_tts_${System.currentTimeMillis()}")
    }

    fun performTranslate(textToTranslate: String) {
        val cleaned = textToTranslate.trim()
        if (cleaned.isBlank()) {
            errorMessage = "اكتب كلاماً أو اضغط الميكروفون للتحدث للترجمة."
            return
        }
        isTranslating = true
        errorMessage = null
        scope.launch {
            val result = PilgrimTranslationService.translate(cleaned, sourceLang, targetLang)
            isTranslating = false
            when (result) {
                is PilgrimTranslationResult.Success -> {
                    translatedText = result.translatedText
                    isOfflineResult = result.isOfflineDictionary
                    errorMessage = null
                }
                is PilgrimTranslationResult.Error -> {
                    errorMessage = result.message
                }
            }
        }
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val matches = activityResult.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull()?.trim().orEmpty()
            if (spoken.isNotBlank()) {
                inputText = spoken
                performTranslate(spoken)
            }
        }
    }

    fun launchVoiceInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, sourceLang.speechLocaleTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "تحدث الآن (${sourceLang.nativeName})")
        }
        runCatching {
            speechRecognizerLauncher.launch(intent)
        }.onFailure {
            Toast.makeText(
                context,
                "خدمة التعرف على الصوت غير مثبتة على هذا الجهاز؛ يمكنك الكتابة أو اختيار العبارات بالأسفل.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryEmerald,
                border = BorderStroke(1.dp, SanctuaryGold.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = "مترجم الحجيج",
                            tint = SanctuaryGoldBright,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "مترجم الحجيج الفوري والصوتي",
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = SanctuaryGoldBright
                            )
                            Text(
                                text = "ترجمة كلام الحجاج والمعتمرين بالصوت والكتابة لـ ١٠ لغات مع قاموس الحرمين بدون إنترنت.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SanctuaryIvory
                            )
                        }
                    }
                }
            }
        }

        // Source & Target Language Selectors + Swap
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "من لغة المتحدث:",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TranslatorLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = sourceLang == lang,
                                onClick = { sourceLang = lang },
                                label = { Text("${lang.nativeName} (${lang.arabicName})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryGold,
                                    selectedLabelColor = SanctuaryDeep,
                                    containerColor = SanctuaryElevated,
                                    labelColor = SanctuaryIvory
                                ),
                                modifier = Modifier.testTag("translator_src_${lang.code}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إلى لغة المستمع:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryGoldBright
                        )
                        OutlinedButton(
                            onClick = {
                                val prevSrc = sourceLang
                                sourceLang = targetLang
                                targetLang = prevSrc
                                if (translatedText.isNotBlank()) {
                                    inputText = translatedText
                                    performTranslate(translatedText)
                                }
                            },
                            border = BorderStroke(1.dp, SanctuaryGold),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SanctuaryGoldBright),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("translator_swap_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "تبديل اللغتين",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("عكس اللغتين", fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TranslatorLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = targetLang == lang,
                                onClick = { targetLang = lang },
                                label = { Text("${lang.nativeName} (${lang.arabicName})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SanctuaryEmerald,
                                    selectedLabelColor = SanctuaryGoldBright,
                                    containerColor = SanctuaryElevated,
                                    labelColor = SanctuaryIvory
                                ),
                                modifier = Modifier.testTag("translator_dst_${lang.code}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("اكتب أو اضغط الميكروفون للتحدث (${sourceLang.arabicName})") },
                        placeholder = { Text("مثال: أين موقع هذا الفندق؟ أو تحدث بصوتك...") },
                        minLines = 2,
                        maxLines = 4,
                        trailingIcon = {
                            if (inputText.isNotEmpty()) {
                                IconButton(onClick = {
                                    inputText = ""
                                    translatedText = ""
                                    errorMessage = null
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "مسح النص",
                                        tint = SanctuarySage
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SanctuaryGold,
                            unfocusedBorderColor = SanctuaryBorder,
                            focusedTextColor = SanctuaryIvory,
                            unfocusedTextColor = SanctuaryIvory,
                            focusedContainerColor = SanctuaryElevated,
                            unfocusedContainerColor = SanctuaryElevated,
                            focusedLabelColor = SanctuaryGoldBright,
                            unfocusedLabelColor = SanctuarySage
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("translator_source_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { launchVoiceInput() },
                            border = BorderStroke(1.dp, SanctuaryGold),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SanctuaryEmerald.copy(alpha = 0.6f),
                                contentColor = SanctuaryGoldBright
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("translator_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = "إدخال صوتي بالميكروفون",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("تحدث", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { performTranslate(inputText) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryGold,
                                contentColor = SanctuaryDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("translator_submit_button")
                        ) {
                            if (isTranslating) {
                                CircularProgressIndicator(
                                    color = SanctuaryDeep,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Translate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("ترجمة فورية", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    errorMessage?.let { err ->
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = SanctuaryError
                        )
                    }
                }
            }
        }

        // Translation Output Card
        if (translatedText.isNotBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SanctuaryEmerald,
                    border = BorderStroke(1.5.dp, SanctuaryGoldBright),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("translator_result_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SanctuaryGold.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (isOfflineResult) {
                                        "قاموس الحجيج (بدون نت) • ${targetLang.nativeName}"
                                    } else {
                                        "ترجمة فورية • ${targetLang.nativeName}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = SanctuaryGoldBright,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = translatedText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = SanctuaryIvory
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { speakText(translatedText, targetLang) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SanctuaryGold,
                                    contentColor = SanctuaryDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("translator_speak_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("نطق الترجمة", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { showLargeCardDialog = true },
                                border = BorderStroke(1.dp, SanctuaryGoldBright),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SanctuaryGoldBright),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("translator_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "عرض بخط كبير للآخرين",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("تكبير")
                            }

                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Translated Phrase", translatedText))
                                    Toast.makeText(context, "تم نسخ الترجمة ✓", Toast.LENGTH_SHORT).show()
                                },
                                border = BorderStroke(1.dp, SanctuaryBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = SanctuaryIvory),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("translator_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "نسخ الترجمة",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Offline Quick Pilgrim Phrases Header
        item {
            Text(
                text = "عبارات الحجيج والمعتمرين الجاهزة (تعمل بدون إنترنت):",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SanctuaryGoldBright
            )
        }

        items(PilgrimTranslatorCatalog.phrases, key = { it.id }) { phrase ->
            val srcPhrase = phrase.textFor(sourceLang)
            val dstPhrase = phrase.textFor(targetLang)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SanctuaryCard,
                border = BorderStroke(1.dp, SanctuaryBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        inputText = srcPhrase
                        translatedText = dstPhrase
                        isOfflineResult = true
                        errorMessage = null
                    }
                    .testTag("quick_phrase_${phrase.id}")
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SanctuaryGold.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = phrase.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = SanctuaryGoldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                inputText = srcPhrase
                                translatedText = dstPhrase
                                isOfflineResult = true
                                speakText(dstPhrase, targetLang)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "نطق العبارة",
                                tint = SanctuaryGoldBright
                            )
                        }
                    }

                    Text(
                        text = srcPhrase,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryIvory
                    )
                    HorizontalDivider(color = SanctuaryBorder)
                    Text(
                        text = dstPhrase,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryGoldBright
                    )
                }
            }
        }
    }

    if (showLargeCardDialog) {
        Dialog(onDismissRequest = { showLargeCardDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SanctuaryDeep,
                border = BorderStroke(2.dp, SanctuaryGoldBright),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "${targetLang.nativeName} • ${targetLang.arabicName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = SanctuaryGoldBright
                    )
                    Text(
                        text = translatedText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 30.sp,
                        lineHeight = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = SanctuaryIvory,
                        textAlign = TextAlign.Center
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { speakText(translatedText, targetLang) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SanctuaryGold,
                                contentColor = SanctuaryDeep
                            ),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("نطق", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showLargeCardDialog = false },
                            border = BorderStroke(1.dp, SanctuaryBorder),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("إغلاق", color = SanctuaryIvory)
                        }
                    }
                }
            }
        }
    }
}
