package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AvatarConfig
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.CommunityPost
import com.example.data.LookingFor
import com.example.data.PostTopic
import com.example.data.PrismaRepository
import com.example.data.PrivateUserSettings
import com.example.data.UiState
import com.example.data.UserConnection
import com.example.data.UserProfile
import com.example.data.extractRootFirestoreError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PrismaViewModel(
    private val repository: PrismaRepository,
    val currentUserId: String
) : ViewModel() {

    val myProfileState: StateFlow<UiState<UserProfile?>> = repository.observeMyProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val root = extractRootFirestoreError(error)
            Log.w(TAG, "Error observing my profile", root)
            emit(UiState.Error(root.message ?: "No pudimos cargar tu perfil."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val settingsState: StateFlow<PrivateUserSettings?> = repository.observePrivateSettings(currentUserId)
        .catch { error ->
            val root = extractRootFirestoreError(error)
            Log.w(TAG, "Error observing settings", root)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null
        )

    val discoverState: StateFlow<UiState<List<UserProfile>>> = repository.observeDiscoverProfiles(currentUserId)
        .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
        .catch { error ->
            val root = extractRootFirestoreError(error)
            Log.w(TAG, "Error observing discover profiles", root)
            emit(UiState.Error(root.message ?: "No pudimos cargar la comunidad."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val connectionsState: StateFlow<List<UserConnection>> = repository.observeConnections(currentUserId)
        .catch { error ->
            val root = extractRootFirestoreError(error)
            Log.w(TAG, "Error observing connections", root)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyList()
        )

    val postsState: StateFlow<UiState<List<CommunityPost>>> = repository.observePosts(currentUserId)
        .map<List<CommunityPost>, UiState<List<CommunityPost>>> { list ->
            refreshHeartedPosts(list.map { it.id })
            UiState.Success(list)
        }
        .catch { error ->
            val root = extractRootFirestoreError(error)
            Log.w(TAG, "Error observing posts", root)
            emit(UiState.Error(root.message ?: "No pudimos cargar el muro."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val chatsState: StateFlow<UiState<List<ChatThread>>> = repository.observeChats(currentUserId)
        .map<List<ChatThread>, UiState<List<ChatThread>>> { UiState.Success(it) }
        .catch { error ->
            val root = extractRootFirestoreError(error)
            Log.w(TAG, "Error observing chats", root)
            emit(UiState.Error(root.message ?: "No pudimos cargar tus chats."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    private val _heartedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val heartedPostIds: StateFlow<Set<String>> = _heartedPostIds.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<UiState<List<ChatMessage>>>(UiState.Loading)
    val activeChatMessages: StateFlow<UiState<List<ChatMessage>>> = _activeChatMessages.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private var messageJob: kotlinx.coroutines.Job? = null

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    private fun refreshHeartedPosts(postIds: List<String>) {
        if (postIds.isEmpty()) return
        viewModelScope.launch {
            _heartedPostIds.value = repository.fetchMyHeartedPostIds(postIds)
        }
    }

    fun saveProfile(
        displayName: String,
        pronouns: String,
        identityTags: List<String>,
        bio: String,
        city: String,
        lookingFor: LookingFor,
        discoverable: Boolean,
        avatar: AvatarConfig,
        onComplete: () -> Unit = {}
    ) {
        if (displayName.trim().length < 2) {
            _feedbackMessage.value = "Elige un nombre de al menos 2 letras."
            return
        }
        _isSaving.value = true
        viewModelScope.launch {
            val result = repository.saveProfile(
                displayName = displayName,
                pronouns = pronouns,
                identityTags = identityTags,
                bio = bio,
                city = city,
                lookingFor = lookingFor,
                discoverable = discoverable,
                avatar = avatar
            )
            _isSaving.value = false
            result.fold(
                onSuccess = {
                    _feedbackMessage.value = "Tu avatar y perfil se guardaron."
                    onComplete()
                },
                onFailure = {
                    _feedbackMessage.value = "No se pudo guardar tu perfil. Intenta de nuevo."
                }
            )
        }
    }

    fun acceptGuidelines() {
        viewModelScope.launch {
            repository.acceptGuidelines()
        }
    }

    fun toggleConnection(target: UserProfile, currentlySaved: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleConnection(target.userId, target.displayName, currentlySaved)
            res.fold(
                onSuccess = { added ->
                    _feedbackMessage.value = if (added) {
                        "Enviaste un destello a ${target.displayName}"
                    } else {
                        "Quitaste el destello a ${target.displayName}"
                    }
                },
                onFailure = {
                    _feedbackMessage.value = "No pudimos actualizar tu destello."
                }
            )
        }
    }

    fun createPost(
        myProfile: UserProfile?,
        body: String,
        topic: PostTopic,
        onSuccess: () -> Unit
    ) {
        if (body.trim().isEmpty()) {
            _feedbackMessage.value = "Escribe algo antes de publicar."
            return
        }
        _isSaving.value = true
        viewModelScope.launch {
            val res = repository.createPost(
                authorName = myProfile?.displayName ?: "Prisma",
                authorPronouns = myProfile?.pronouns ?: "",
                authorAvatar = myProfile?.avatar ?: AvatarConfig(),
                body = body,
                topic = topic
            )
            _isSaving.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "Publicado en el Muro Libre."
                    onSuccess()
                },
                onFailure = {
                    _feedbackMessage.value = "No se pudo publicar tu mensaje."
                }
            )
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repository.deletePost(postId)
            res.fold(
                onSuccess = { _feedbackMessage.value = "Publicación eliminada." },
                onFailure = { _feedbackMessage.value = "No se pudo eliminar la publicación." }
            )
        }
    }

    fun togglePostHeart(postId: String) {
        viewModelScope.launch {
            val res = repository.togglePostHeart(postId)
            res.onSuccess { added ->
                _heartedPostIds.value = if (added) {
                    _heartedPostIds.value + postId
                } else {
                    _heartedPostIds.value - postId
                }
            }.onFailure {
                _feedbackMessage.value = "No pudimos guardar tu reacción."
            }
        }
    }

    fun openOrCreateChat(
        myName: String,
        otherUserId: String,
        otherName: String,
        onReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.ensureChatThread(myName, otherUserId, otherName)
            res.fold(
                onSuccess = { chatId -> onReady(chatId) },
                onFailure = {
                    _feedbackMessage.value = "No se pudo abrir la conversación."
                }
            )
        }
    }

    fun observeChatMessages(chatId: String) {
        messageJob?.cancel()
        _activeChatMessages.value = UiState.Loading
        messageJob = viewModelScope.launch {
            repository.observeMessages(chatId, currentUserId)
                .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                .catch { error ->
                    val root = extractRootFirestoreError(error)
                    Log.w(TAG, "Error observing chat messages", root)
                    emit(UiState.Error(root.message ?: "No pudimos cargar los mensajes."))
                }
                .collect { _activeChatMessages.value = it }
        }
    }

    fun stopObservingMessages() {
        messageJob?.cancel()
        messageJob = null
    }

    fun sendMessage(chatId: String, memberUids: List<String>, text: String, onSent: () -> Unit) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val res = repository.sendMessage(chatId, memberUids, text)
            res.fold(
                onSuccess = { onSent() },
                onFailure = {
                    _feedbackMessage.value = "No se pudo enviar el mensaje."
                }
            )
        }
    }

    fun blockUser(targetUserId: String, targetName: String) {
        viewModelScope.launch {
            val res = repository.blockUser(targetUserId)
            res.fold(
                onSuccess = { _feedbackMessage.value = "Bloqueaste a $targetName." },
                onFailure = { _feedbackMessage.value = "No pudimos bloquear este perfil." }
            )
        }
    }

    fun unblockUser(targetUserId: String) {
        viewModelScope.launch {
            val res = repository.unblockUser(targetUserId)
            res.onSuccess { _feedbackMessage.value = "Usuario desbloqueado." }
        }
    }

    fun submitReport(targetId: String, targetType: String, reason: String, details: String) {
        viewModelScope.launch {
            val res = repository.submitReport(targetId, targetType, reason, details)
            res.fold(
                onSuccess = { _feedbackMessage.value = "Gracias, recibimos tu reporte." },
                onFailure = { _feedbackMessage.value = "No pudimos enviar el reporte." }
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopObservingMessages()
    }

    private companion object {
        const val TAG = "PrismaVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
