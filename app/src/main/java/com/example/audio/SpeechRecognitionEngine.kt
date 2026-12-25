package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SpeechRecognitionEngine(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    val isAvailable: Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialText = MutableStateFlow("")
    val partialText: StateFlow<String> = _partialText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun startListening(localeTag: String, onFinalText: (String) -> Unit) {
        _errorMessage.value = null
        _partialText.value = ""

        if (!isAvailable) {
            _errorMessage.value = "ميزة التعرّف على الكلام غير متاحة على هذا الجهاز أو المتصفح. يمكنك الاعتماد على التسجيل والمقارنة الصوتية المباشرة."
            return
        }

        stopListening()

        try {
            val sr = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _isListening.value = false
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    _errorMessage.value = mapErrorMessage(error)
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty().trim()
                    if (best.isNotEmpty()) {
                        onFinalText(best)
                    } else {
                        _errorMessage.value = "لم يتم التقاط كلام واضح. حاول الاقتراب من الميكروفون وإعادة المحاولة."
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) _partialText.value = text
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, localeTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }

            recognizer = sr
            _isListening.value = true
            sr.startListening(intent)
        } catch (e: SecurityException) {
            _isListening.value = false
            _errorMessage.value = "يرجى منح صلاحية الميكروفون أولاً لتشغيل تحليل النطق."
        } catch (e: Exception) {
            _isListening.value = false
            _errorMessage.value = "تعذّر تشغيل خدمة التعرّف على الكلام. تأكد من تفعيل تطبيق Google أو خدمات الصوت."
        }
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
        }
        recognizer = null
        _isListening.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun release() {
        stopListening()
    }

    private fun mapErrorMessage(error: Int): String = when (error) {
        SpeechRecognizer.ERROR_AUDIO -> "حدث خطأ في التقاط الصوت من الميكروفون."
        SpeechRecognizer.ERROR_CLIENT -> "تم إيقاف جلسة التعرّف على الكلام."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "صلاحية الميكروفون مطلوبة لتحليل النطق."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
            "تحليل الكلام يحتاج اتصالاً بالإنترنت على هذا الجهاز، أو تنزيل حزمة اللغة الإنجليزية."
        SpeechRecognizer.ERROR_NO_MATCH -> "لم أتمكن من مطابقة الكلام. تحدث بوضوح ثم جرّب مرة أخرى."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "خدمة التعرّف مشغولة حالياً، انتظر لحظة ثم أعد المحاولة."
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "لم يُسمع أي صوت خلال المهلة. اضغط وحاول التحدث مباشرة."
        else -> "تعذّر تحليل الكلام الآن. يمكنك متابعة التسجيل والمقارنة الصوتية مباشرة."
    }
}
