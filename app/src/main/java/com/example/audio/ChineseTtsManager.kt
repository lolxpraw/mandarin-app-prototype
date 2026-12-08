package com.example.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

data class TtsUiState(
    val isReady: Boolean = false,
    val isChineseSupported: Boolean = true,
    val activeKey: String? = null,
    val isPlayingSequence: Boolean = false,
    val statusMessage: String? = null
)

class ChineseTtsManager(context: Context) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val _state = MutableStateFlow(TtsUiState())
    val state: StateFlow<TtsUiState> = _state.asStateFlow()

    private var tts: TextToSpeech? = null
    private var speechRate: Float = 0.9f
    private var sequenceItems: List<Pair<String, String>> = emptyList()
    private var sequenceIndex: Int = -1

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts
                if (engine != null) {
                    val simplifiedResult = engine.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    val supported = simplifiedResult != TextToSpeech.LANG_MISSING_DATA &&
                        simplifiedResult != TextToSpeech.LANG_NOT_SUPPORTED
                    val fallbackSupported = if (!supported) {
                        val zhResult = engine.setLanguage(Locale.CHINESE)
                        zhResult != TextToSpeech.LANG_MISSING_DATA &&
                            zhResult != TextToSpeech.LANG_NOT_SUPPORTED
                    } else {
                        true
                    }
                    engine.setSpeechRate(speechRate)
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit

                        override fun onDone(utteranceId: String?) {
                            mainHandler.post { handleUtteranceComplete(utteranceId) }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post { stop() }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post { stop() }
                        }
                    })
                    _state.value = _state.value.copy(
                        isReady = true,
                        isChineseSupported = fallbackSupported,
                        statusMessage = if (fallbackSupported) null else "Thiết bị chưa cài gói giọng đọc tiếng Trung (zh-CN). Hãy bật trong Cài đặt > Văn bản sang giọng nói."
                    )
                }
            } else {
                _state.value = _state.value.copy(
                    isReady = false,
                    isChineseSupported = false,
                    statusMessage = "Không thể khởi tạo bộ đọc phát âm trên thiết bị này."
                )
            }
        }
    }

    fun setRate(rate: Float) {
        speechRate = rate.coerceIn(0.5f, 1.5f)
        tts?.setSpeechRate(speechRate)
    }

    fun speak(text: String, key: String = "single", rateOverride: Float? = null) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val engine = tts ?: return
        if (!_state.value.isReady) return

        sequenceItems = emptyList()
        sequenceIndex = -1
        engine.setSpeechRate((rateOverride ?: speechRate).coerceIn(0.5f, 1.5f))
        val utteranceId = "single_${UUID.randomUUID()}"
        _state.value = _state.value.copy(activeKey = key, isPlayingSequence = false)
        engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun playSequence(items: List<Pair<String, String>>, rateOverride: Float? = null) {
        val valid = items.filter { it.second.isNotBlank() }
        if (valid.isEmpty()) return
        val engine = tts ?: return
        if (!_state.value.isReady) return

        engine.setSpeechRate((rateOverride ?: speechRate).coerceIn(0.5f, 1.5f))
        sequenceItems = valid
        sequenceIndex = 0
        speakCurrentSequenceItem()
    }

    private fun speakCurrentSequenceItem() {
        val engine = tts ?: return
        if (sequenceIndex !in sequenceItems.indices) {
            stop()
            return
        }
        val (key, text) = sequenceItems[sequenceIndex]
        val utteranceId = "seq_$sequenceIndex"
        _state.value = _state.value.copy(activeKey = key, isPlayingSequence = true)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    private fun handleUtteranceComplete(utteranceId: String?) {
        if (utteranceId != null && utteranceId.startsWith("seq_") && sequenceItems.isNotEmpty()) {
            sequenceIndex += 1
            if (sequenceIndex in sequenceItems.indices) {
                mainHandler.postDelayed({ speakCurrentSequenceItem() }, 380L)
            } else {
                sequenceItems = emptyList()
                sequenceIndex = -1
                _state.value = _state.value.copy(activeKey = null, isPlayingSequence = false)
            }
        } else {
            _state.value = _state.value.copy(activeKey = null, isPlayingSequence = false)
        }
    }

    fun stop() {
        mainHandler.removeCallbacksAndMessages(null)
        sequenceItems = emptyList()
        sequenceIndex = -1
        tts?.stop()
        _state.value = _state.value.copy(activeKey = null, isPlayingSequence = false)
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
