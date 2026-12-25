package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class AudioRecorderPlayer(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var meterJob: Job? = null
    private var currentOutputFile: File? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _isPlayingRecording = MutableStateFlow(false)
    val isPlayingRecording: StateFlow<Boolean> = _isPlayingRecording.asStateFlow()

    private val _amplitudeLevel = MutableStateFlow(0f)
    val amplitudeLevel: StateFlow<Float> = _amplitudeLevel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun startRecording(sentenceId: String): Boolean {
        stopPlayback()
        stopRecording()
        _errorMessage.value = null

        return try {
            val dir = File(context.filesDir, "recordings").apply { mkdirs() }
            val file = File(dir, "rec_${sentenceId.replace(Regex("[^a-zA-Z0-9_]"), "_")}.m4a")
            currentOutputFile = file

            val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            newRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(22050)
                setAudioEncodingBitRate(64000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }

            recorder = newRecorder
            _isRecording.value = true
            startMetering()
            true
        } catch (e: SecurityException) {
            _errorMessage.value = "لا توجد صلاحية للوصول إلى الميكروفون. فعّل إذن الميكروفون من إعدادات التطبيق."
            _isRecording.value = false
            false
        } catch (e: Exception) {
            _errorMessage.value = "تعذّر بدء التسجيل الصوتي. تأكد من عدم استخدام الميكروفون في تطبيق آخر."
            _isRecording.value = false
            releaseRecorder()
            false
        }
    }

    private fun startMetering() {
        meterJob?.cancel()
        meterJob = scope.launch(Dispatchers.Main) {
            while (_isRecording.value) {
                val maxAmp = try {
                    recorder?.maxAmplitude ?: 0
                } catch (_: Exception) {
                    0
                }
                _amplitudeLevel.value = (maxAmp / 16000f).coerceIn(0.05f, 1f)
                delay(90)
            }
            _amplitudeLevel.value = 0f
        }
    }

    fun stopRecording(): String? {
        meterJob?.cancel()
        meterJob = null
        val rec = recorder ?: return null
        val outputPath = currentOutputFile?.absolutePath
        return try {
            rec.stop()
            _isRecording.value = false
            _amplitudeLevel.value = 0f
            outputPath?.takeIf { File(it).exists() && File(it).length() > 128L }
        } catch (_: Exception) {
            _isRecording.value = false
            _amplitudeLevel.value = 0f
            _errorMessage.value = "التسجيل قصير جداً، حاول التحدث لمدة أطول قليلاً."
            null
        } finally {
            releaseRecorder()
        }
    }

    private fun releaseRecorder() {
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
    }

    fun playRecording(path: String?, onFinished: (() -> Unit)? = null) {
        stopRecording()
        stopPlayback()
        _errorMessage.value = null

        if (path.isNullOrBlank() || !File(path).exists()) {
            _errorMessage.value = "لا يوجد تسجيل محفوظ لهذه الجملة بعد. سجّل صوتك أولاً."
            return
        }

        try {
            val mp = MediaPlayer().apply {
                setDataSource(path)
                setOnPreparedListener {
                    _isPlayingRecording.value = true
                    start()
                }
                setOnCompletionListener {
                    stopPlayback()
                    onFinished?.invoke()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlayback()
                    _errorMessage.value = "تعذّر تشغيل التسجيل الصوتي."
                    onFinished?.invoke()
                    true
                }
                prepareAsync()
            }
            player = mp
        } catch (_: Exception) {
            stopPlayback()
            _errorMessage.value = "تعذّر قراءة ملف التسجيل الصوتي."
            onFinished?.invoke()
        }
    }

    fun stopPlayback() {
        try {
            player?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {
        }
        player = null
        _isPlayingRecording.value = false
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
