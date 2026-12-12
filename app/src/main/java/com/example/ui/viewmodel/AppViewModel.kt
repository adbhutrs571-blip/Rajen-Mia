package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.StringsProvider
import com.example.core.i18n.ThemePreference
import com.example.core.model.BookingListing
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.AiMessageDao
import com.example.data.local.AiMessageEntity
import com.example.data.local.BookingEntity
import com.example.data.local.RajDatabase
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.data.local.UserSessionPrefs
import com.example.data.repository.AuthError
import com.example.data.repository.AuthRepository
import com.example.data.repository.BookingError
import com.example.data.repository.BookingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val message: String) : AuthUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val authRepository: AuthRepository,
    private val aiMessageDao: AiMessageDao,
    private val aiRepository: AiRepository,
    private val bookingRepository: BookingRepository,
    private val sessionPreferences: SessionPreferences,
    splashDelayMs: Long = 450L
) : ViewModel() {

    private val _isSplashFinished = MutableStateFlow(false)
    val isSplashFinished: StateFlow<Boolean> = _isSplashFinished.asStateFlow()

    val sessionPrefs: StateFlow<UserSessionPrefs> = sessionPreferences.prefsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UserSessionPrefs()
        )

    val currentUser: StateFlow<UserEntity?> = sessionPrefs
        .flatMapLatest { prefs ->
            val uid = prefs.loggedInUserId
            if (uid.isNullOrBlank()) {
                flowOf(null)
            } else {
                authRepository.recoverDemoUserIfMissing(uid, prefs.language)
                authRepository.observeUser(uid)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )

    val aiMessages: StateFlow<List<AiMessageEntity>> = sessionPrefs
        .flatMapLatest { prefs ->
            val uid = prefs.loggedInUserId
            if (uid.isNullOrBlank()) flowOf(emptyList()) else aiMessageDao.observeMessagesForUser(uid)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val bookings: StateFlow<List<BookingEntity>> = sessionPrefs
        .flatMapLatest { prefs ->
            val uid = prefs.loggedInUserId
            if (uid.isNullOrBlank()) flowOf(emptyList()) else bookingRepository.observeUserBookings(uid)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _authUiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authUiState: StateFlow<AuthUiState> = _authUiState.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _bookingFeedback = MutableStateFlow<String?>(null)
    val bookingFeedback: StateFlow<String?> = _bookingFeedback.asStateFlow()

    init {
        viewModelScope.launch {
            if (splashDelayMs > 0L) {
                delay(splashDelayMs)
            }
            _isSplashFinished.value = true
        }
    }

    fun skipSplash() {
        _isSplashFinished.value = true
    }

    fun clearAuthError() {
        _authUiState.value = AuthUiState.Idle
    }

    fun clearBookingFeedback() {
        _bookingFeedback.value = null
    }

    fun login(identifier: String, password: String) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState.Loading
            val result = authRepository.login(identifier, password)
            result.fold(
                onSuccess = { _authUiState.value = AuthUiState.Idle },
                onFailure = { error ->
                    _authUiState.value = AuthUiState.Error(mapAuthError(error))
                }
            )
        }
    }

    fun register(
        fullName: String,
        identifier: String,
        country: String,
        language: AppLanguage,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            _authUiState.value = AuthUiState.Loading
            val result = authRepository.register(
                fullName = fullName,
                identifier = identifier,
                country = country,
                language = language,
                password = password,
                confirmPassword = confirmPassword
            )
            result.fold(
                onSuccess = { _authUiState.value = AuthUiState.Idle },
                onFailure = { error ->
                    _authUiState.value = AuthUiState.Error(mapAuthError(error))
                }
            )
        }
    }

    fun loginWithDemoAccount() {
        viewModelScope.launch {
            _authUiState.value = AuthUiState.Loading
            val lang = sessionPrefs.value.language
            val result = authRepository.loginOrCreateDemoUser(lang)
            result.fold(
                onSuccess = { _authUiState.value = AuthUiState.Idle },
                onFailure = { error ->
                    _authUiState.value = AuthUiState.Error(mapAuthError(error))
                }
            )
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _authUiState.value = AuthUiState.Idle
        }
    }

    fun updateProfile(fullName: String, country: String, language: AppLanguage) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            authRepository.updateProfile(uid, fullName, country, language)
        }
    }

    fun updateAvatar(avatarUri: String?) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            authRepository.updateAvatar(uid, avatarUri)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            sessionPreferences.setLanguage(language)
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            sessionPreferences.setThemePreference(theme)
        }
    }

    fun setDataSaver(enabled: Boolean) {
        viewModelScope.launch {
            sessionPreferences.setDataSaverEnabled(enabled)
        }
    }

    fun sendAiPrompt(prompt: String) {
        val cleanPrompt = prompt.trim()
        val uid = currentUser.value?.id ?: return
        if (cleanPrompt.isEmpty() || _isAiGenerating.value) return

        viewModelScope.launch {
            _aiError.value = null
            _isAiGenerating.value = true
            try {
                aiMessageDao.insertMessage(
                    AiMessageEntity(
                        userId = uid,
                        role = "user",
                        text = cleanPrompt,
                        isSamplePreview = false
                    )
                )
                val reply = aiRepository.generateReply(
                    prompt = cleanPrompt,
                    language = sessionPrefs.value.language
                )
                reply.fold(
                    onSuccess = { aiResult ->
                        aiMessageDao.insertMessage(
                            AiMessageEntity(
                                userId = uid,
                                role = "assistant",
                                text = aiResult.text,
                                isSamplePreview = aiResult.isSamplePreview
                            )
                        )
                    },
                    onFailure = { err ->
                        _aiError.value = err.localizedMessage ?: "Failed to generate response"
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiError.value = e.localizedMessage ?: "Unexpected AI error"
            } finally {
                _isAiGenerating.value = false
            }
        }
    }

    fun clearAiChat() {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            aiMessageDao.clearMessagesForUser(uid)
            _aiError.value = null
        }
    }

    fun submitBookingRequest(
        listing: BookingListing,
        scheduledDate: String,
        scheduledSlot: String,
        quantity: Int,
        customerName: String,
        customerContact: String,
        notes: String,
        paymentMode: String,
        onCreated: (BookingEntity) -> Unit = {}
    ) {
        val uid = currentUser.value?.id ?: return
        val strings = StringsProvider.get(sessionPrefs.value.language)
        val isBn = sessionPrefs.value.language == AppLanguage.BENGALI

        viewModelScope.launch {
            val result = bookingRepository.createBookingRequest(
                userId = uid,
                listing = listing,
                isBn = isBn,
                scheduledDate = scheduledDate,
                scheduledSlot = scheduledSlot,
                quantity = quantity,
                customerName = customerName,
                customerContact = customerContact,
                notes = notes,
                paymentMode = paymentMode
            )
            result.fold(
                onSuccess = { created ->
                    _bookingFeedback.value = strings.bookingCreatedPendingMsg
                    onCreated(created)
                },
                onFailure = { err ->
                    _bookingFeedback.value = if (err is BookingError.InvalidInput) {
                        strings.bookingErrorInvalidInput
                    } else {
                        err.localizedMessage ?: strings.bookingErrorInvalidInput
                    }
                }
            )
        }
    }

    fun verifySandboxBooking(
        bookingId: String,
        enteredCode: String,
        onVerified: () -> Unit = {}
    ) {
        val uid = currentUser.value?.id ?: return
        val strings = StringsProvider.get(sessionPrefs.value.language)
        viewModelScope.launch {
            val result = bookingRepository.verifySandboxBooking(uid, bookingId, enteredCode)
            result.fold(
                onSuccess = {
                    _bookingFeedback.value = strings.bookingVerifiedSuccessMsg
                    onVerified()
                },
                onFailure = { err ->
                    _bookingFeedback.value = if (err is BookingError.InvalidVerificationCode) {
                        strings.bookingErrorInvalidOtp
                    } else {
                        err.localizedMessage ?: strings.bookingErrorInvalidOtp
                    }
                }
            )
        }
    }

    fun cancelBooking(bookingId: String, onCancelled: () -> Unit = {}) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            val result = bookingRepository.cancelBooking(uid, bookingId)
            if (result.isSuccess) {
                onCancelled()
            }
        }
    }

    private fun mapAuthError(error: Throwable): String {
        val strings = StringsProvider.get(sessionPrefs.value.language)
        return when (error) {
            is AuthError.EmptyFields -> strings.authErrorEmptyFields
            is AuthError.PasswordTooShort -> strings.authErrorPasswordShort
            is AuthError.PasswordMismatch -> strings.authErrorPasswordMismatch
            is AuthError.AccountExists -> strings.authErrorAccountExists
            is AuthError.InvalidCredentials -> strings.authErrorInvalidCredentials
            else -> error.localizedMessage ?: strings.authErrorInvalidCredentials
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appContext = context.applicationContext
                val db = RajDatabase.getInstance(appContext)
                val prefs = SessionPreferences(appContext)
                AppViewModel(
                    authRepository = AuthRepository(db.userDao(), prefs),
                    aiMessageDao = db.aiMessageDao(),
                    aiRepository = PlaceholderAiRepository(),
                    bookingRepository = BookingRepository(db.bookingDao()),
                    sessionPreferences = prefs
                )
            }
        }
    }
}
