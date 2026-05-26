package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.AppRepository
import com.example.data.repository.VideoProject
import com.example.service.GeminiService
import com.example.service.TtsManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StudioViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())
    private val geminiService = GeminiService()
    
    val ttsManager = TtsManager(application)

    // Exposed lists from Room
    val savedAvatars: StateFlow<List<AvatarConfig>> = repository.getAllAvatars()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videoProjects: StateFlow<List<VideoProject>> = repository.getAllVideoProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active state
    private val _currentAvatar = MutableStateFlow(AvatarConfig())
    val currentAvatar: StateFlow<AvatarConfig> = _currentAvatar

    private val _scriptText = MutableStateFlow("أهلاً بكم في عالم المستقبل، حيث يتحول النص إلى واقع مرئي بضغطة زر واحدة...")
    val scriptText: StateFlow<String> = _scriptText

    // Gemini assistant state
    private val _isGeminiLoading = MutableStateFlow(false)
    val isGeminiLoading: StateFlow<Boolean> = _isGeminiLoading

    private val _geminiError = MutableStateFlow<String?>(null)
    val geminiError: StateFlow<String?> = _geminiError

    // Render flow
    private val _isRenderingVideo = MutableStateFlow(false)
    val isRenderingVideo: StateFlow<Boolean> = _isRenderingVideo

    private val _renderingStep = MutableStateFlow("")
    val renderingStep: StateFlow<String> = _renderingStep

    private val _activePlayingProject = MutableStateFlow<VideoProject?>(null)
    val activePlayingProject: StateFlow<VideoProject?> = _activePlayingProject

    // Track active speaking from TTS
    val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking

    fun updateScriptText(text: String) {
        _scriptText.value = text
    }

    fun updateAvatar(updater: (AvatarConfig) -> AvatarConfig) {
        _currentAvatar.value = updater(_currentAvatar.value)
    }

    fun loadAvatarIntoStudio(avatar: AvatarConfig) {
        _currentAvatar.value = avatar
    }

    // Save avatar layout
    fun saveCurrentAvatar(customName: String) {
        viewModelScope.launch {
            val updated = _currentAvatar.value.copy(name = customName)
            val newId = repository.saveAvatar(updated)
            _currentAvatar.value = updated.copy(id = newId)
        }
    }

    fun deleteAvatar(avatar: AvatarConfig) {
        viewModelScope.launch {
            if (avatar.id != 0L) {
                repository.deleteAvatar(avatar.id)
            }
        }
    }

    // AI Arabic Script Writer (via Gemini)
    fun generateScriptWithAi(topic: String, style: String) {
        if (topic.isBlank()) return
        viewModelScope.launch {
            _isGeminiLoading.value = true
            _geminiError.value = null
            try {
                val script = geminiService.generateArabicScript(topic, style)
                _scriptText.value = script
            } catch (e: Exception) {
                if (e.message?.contains("API_KEY_MISSING") == true) {
                    _geminiError.value = "مفتاح Gemini API غير مفعّل. يرجى تهيئة المفتاح من إعدادات الذكاء الاصطناعي."
                } else {
                    _geminiError.value = e.localizedMessage ?: "حدث خطأ غير متوقع أثناء توليد النص."
                }
            } finally {
                _isGeminiLoading.value = false
            }
        }
    }

    // Speaks out active script text
    fun speakCurrentScript() {
        val avatar = _currentAvatar.value
        ttsManager.speak(
            text = _scriptText.value,
            speed = avatar.voiceSpeed,
            pitch = avatar.voicePitch
        )
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    // Simulates dynamic high-fidelity video file generation
    fun renderVideoProject(title: String, backgroundMusic: String) {
        viewModelScope.launch {
            _isRenderingVideo.value = true
            
            val steps = listOf(
                "تحليل بناء النص والمدلولات البصرية...",
                "تصفية الترددات الصوتية وتحديد نبرة الإلقاء...",
                "مزامنة لغة الجسد وحركات الشفاه مع نبضات النطق...",
                "دمج المسار الصوتي وخلفية ($backgroundMusic)...",
                "تصدير مشهد الفيديو النهائي فائق الدقة المدمج..."
            )

            for (step in steps) {
                _renderingStep.value = step
                kotlinx.coroutines.delay(1200)
            }

            // Save actual project metadata into database
            repository.saveVideoProject(
                title = title.ifBlank { "فيديو إبداعي بدون عنوان" },
                arabicText = _scriptText.value,
                durationSeconds = (_scriptText.value.length / 10).coerceAtLeast(4).coerceAtMost(30),
                avatarConfig = _currentAvatar.value,
                musicName = backgroundMusic
            )

            _isRenderingVideo.value = false
            _renderingStep.value = ""
        }
    }

    // Playback saved video project
    fun playVideoProject(project: VideoProject) {
        _activePlayingProject.value = project
        // Trigger speaking
        ttsManager.speak(
            text = project.arabicText,
            speed = project.avatarConfig.voiceSpeed,
            pitch = project.avatarConfig.voicePitch
        )
    }

    fun stopVideoPlayback() {
        ttsManager.stop()
        _activePlayingProject.value = null
    }

    fun deleteVideoProject(id: Long) {
        viewModelScope.launch {
            repository.deleteVideoProject(id)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
