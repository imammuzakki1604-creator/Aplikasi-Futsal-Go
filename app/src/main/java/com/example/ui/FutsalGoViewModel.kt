package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiProgram
import com.example.data.AppNotification
import com.example.data.Booking
import com.example.data.BookingStatus
import com.example.data.CachedTicketEntity
import com.example.data.CachedTrainingLogEntity
import com.example.data.CoachApplication
import com.example.data.CoachApplicationStatus
import com.example.data.CoachEvaluation
import com.example.data.CourtInfo
import com.example.data.FutsalAiService
import com.example.data.FutsalCatalog
import com.example.data.FutsalGoRepository
import com.example.data.GeneratedAiProgram
import com.example.data.TrainingLog
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.data.UserRole
import kotlinx.coroutines.ExperimentalCoroutinesApi

private const val TAG = "FutsalGoVM"

sealed interface AiUiState<out T> {
    data object Idle : AiUiState<Nothing>
    data object Loading : AiUiState<Nothing>
    data class Success<T>(val data: T) : AiUiState<T>
    data class Error(val message: String) : AiUiState<Nothing>
}

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

enum class AppMode {
    MEMBER,
    COACH,
    OWNER,
}

enum class AppRoute {
    HOME,
    COURT_INFO,
    BOOKING,
    PAYMENT,
    QR_TICKET,
    HISTORY_NOTIF,
    TRAINING,
    TRAINING_LOG,
    PROGRESS,
    PROFILE,
    COACH_DASHBOARD,
    OWNER_DASHBOARD,
}

class FutsalGoViewModel(
    private val uid: String,
    private val displayNameFallback: String,
    private val emailFallback: String,
    private val repository: FutsalGoRepository,
    private val aiService: FutsalAiService = FutsalAiService(),
) : ViewModel() {

    private fun <T> unwrapFirestoreError(
        error: Throwable,
        fallbackMessage: String,
    ): DataUiState<T> {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.e(TAG, fallbackMessage, root)
        return DataUiState.Error(root.message ?: fallbackMessage)
    }

    val userProfile: StateFlow<DataUiState<UserProfile?>> =
        repository.observeUserProfile(uid)
            .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat profil pengguna")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val bookingsState: StateFlow<DataUiState<List<Booking>>> =
        repository.observeBookings(uid)
            .map<List<Booking>, DataUiState<List<Booking>>> { DataUiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat pemesanan")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val cachedTickets: StateFlow<List<CachedTicketEntity>> =
        repository.observeCachedTickets(uid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList(),
            )

    val trainingLogsState: StateFlow<DataUiState<List<TrainingLog>>> =
        repository.observeTrainingLogs(uid)
            .map<List<TrainingLog>, DataUiState<List<TrainingLog>>> { DataUiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat catatan latihan")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val cachedTrainingLogs: StateFlow<List<CachedTrainingLogEntity>> =
        repository.observeCachedTrainingLogs(uid)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList(),
            )

    val aiProgramsState: StateFlow<DataUiState<List<AiProgram>>> =
        repository.observeAiPrograms(uid)
            .map<List<AiProgram>, DataUiState<List<AiProgram>>> { DataUiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat program AI")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val notificationsState: StateFlow<DataUiState<List<AppNotification>>> =
        repository.observeNotifications(uid)
            .map<List<AppNotification>, DataUiState<List<AppNotification>>> { DataUiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat notifikasi")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val isOwnerAccount: Boolean = emailFallback.equals("gitinggamer345@gmail.com", ignoreCase = true)

    val effectiveRole: StateFlow<UserRole> =
        userProfile
            .map { state ->
                when {
                    isOwnerAccount -> UserRole.OWNER
                    state is DataUiState.Success -> {
                        val raw = UserRole.fromRaw(state.data?.role)
                        if (raw == UserRole.COACH) UserRole.COACH else raw
                    }
                    else -> UserRole.MEMBER
                }
            }
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = if (isOwnerAccount) UserRole.OWNER else UserRole.MEMBER,
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val evaluationsState: StateFlow<DataUiState<List<CoachEvaluation>>> =
        effectiveRole
            .map { it == UserRole.OWNER || it == UserRole.COACH }
            .distinctUntilChanged()
            .flatMapLatest { canReviewAll ->
                repository.observeEvaluations(uid, canReviewAll = canReviewAll)
                    .map<List<CoachEvaluation>, DataUiState<List<CoachEvaluation>>> { DataUiState.Success(it) }
                    .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat evaluasi coach")) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val coachApplicationsState: StateFlow<DataUiState<List<CoachApplication>>> =
        repository.observeCoachApplications(uid)
            .map<List<CoachApplication>, DataUiState<List<CoachApplication>>> { DataUiState.Success(it) }
            .catch { error -> emit(unwrapFirestoreError(error, "Gagal memuat pengajuan coach")) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    private val _selectedCourtId = MutableStateFlow(FutsalCatalog.courts.first().id)
    val selectedCourtId: StateFlow<String> = _selectedCourtId.asStateFlow()

    private val _activeBooking = MutableStateFlow<Booking?>(null)
    val activeBooking: StateFlow<Booking?> = _activeBooking.asStateFlow()

    private val _selectedMode = MutableStateFlow(
        if (isOwnerAccount) AppMode.OWNER else AppMode.MEMBER,
    )
    val selectedMode: StateFlow<AppMode> = _selectedMode.asStateFlow()

    private val _aiProgramResult = MutableStateFlow<AiUiState<GeneratedAiProgram>>(AiUiState.Idle)
    val aiProgramResult: StateFlow<AiUiState<GeneratedAiProgram>> = _aiProgramResult.asStateFlow()

    private val _aiAdviceResult = MutableStateFlow<AiUiState<String>>(AiUiState.Idle)
    val aiAdviceResult: StateFlow<AiUiState<String>> = _aiAdviceResult.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = displayNameFallback,
                email = emailFallback,
            )
        }
    }

    fun selectCourt(courtId: String) {
        _selectedCourtId.value = courtId
    }

    fun selectActiveBooking(booking: Booking?) {
        _activeBooking.value = booking
    }

    fun switchMode(mode: AppMode) {
        if (isOwnerAccount) {
            _selectedMode.value = mode
        } else {
            val allowed = if (effectiveRole.value == UserRole.COACH) AppMode.COACH else AppMode.MEMBER
            _selectedMode.value = allowed
        }
    }

    fun syncModeForRole(role: UserRole) {
        when (role) {
            UserRole.OWNER -> Unit // Owner has full access and controls mode freely
            UserRole.COACH -> _selectedMode.value = AppMode.COACH
            else -> _selectedMode.value = AppMode.MEMBER
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun currentDisplayName(): String {
        val fromProfile = (userProfile.value as? DataUiState.Success)?.data?.displayName
        return fromProfile?.takeIf { it.isNotBlank() } ?: displayNameFallback.ifBlank { "Member FutsalGo" }
    }

    fun currentEmail(): String {
        val fromProfile = (userProfile.value as? DataUiState.Success)?.data?.email
        return fromProfile?.takeIf { it.isNotBlank() } ?: emailFallback.ifBlank { "member@futsalgo.id" }
    }

    fun updateProfile(displayName: String, preferredPosition: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateUserProfile(displayName, preferredPosition)
            _isBusy.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Profil berhasil diperbarui."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui profil."
            }
        }
    }

    fun createBooking(
        court: CourtInfo,
        dateLabel: String,
        timeSlots: List<String>,
        onSuccess: (Booking) -> Unit,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createBooking(court, dateLabel, timeSlots)
            _isBusy.value = false
            result.onSuccess { booking ->
                _activeBooking.value = booking
                _feedbackMessage.value = "Slot #${booking.bookingCode} dikunci 30 menit."
                onSuccess(booking)
            }.onFailure { err ->
                _feedbackMessage.value = err.localizedMessage ?: "Gagal mengunci slot."
            }
        }
    }

    fun submitPaymentProof(bookingId: String, proofName: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitPaymentProof(bookingId, proofName)
            _isBusy.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = "Bukti transfer dikirim. Menunggu validasi Owner."
                onDone()
            } else {
                _feedbackMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim bukti."
            }
        }
    }

    fun updateBookingStatus(booking: Booking, status: BookingStatus) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateBookingStatus(
                bookingId = booking.id,
                bookingCode = booking.bookingCode,
                newStatus = status,
            )
            _isBusy.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                when (status) {
                    BookingStatus.CONFIRMED -> "Pembayaran #${booking.bookingCode} divalidasi! Tiket QR siap."
                    BookingStatus.CANCELLED -> "Pemesanan #${booking.bookingCode} ditolak."
                    else -> "Status #${booking.bookingCode} diperbarui."
                }
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Gagal memperbarui status booking."
            }
        }
    }

    fun saveTrainingLog(
        skillCategory: String,
        score: Int,
        durationMinutes: Int,
        notes: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.addTrainingLog(
                skillCategory = skillCategory,
                score = score,
                durationMinutes = durationMinutes,
                notes = notes,
            )
            _isBusy.value = false
            if (result.isSuccess) {
                _feedbackMessage.value = "Catatan latihan $skillCategory ($score/100) tersimpan."
                onSuccess()
            } else {
                _feedbackMessage.value = result.exceptionOrNull()?.localizedMessage ?: "Gagal menyimpan catatan."
            }
        }
    }

    fun generatePersonalProgram(
        goal: String,
        level: String,
        frequency: String,
        durationLabel: String,
    ) {
        viewModelScope.launch {
            _aiProgramResult.value = AiUiState.Loading
            try {
                val program = aiService.generatePersonalProgram(
                    goal = goal,
                    level = level,
                    frequency = frequency,
                    durationLabel = durationLabel,
                )
                _aiProgramResult.value = AiUiState.Success(program)
                val saveRes = repository.saveAiProgram(program)
                if (saveRes.isFailure) {
                    _feedbackMessage.value = "Program dibuat, namun gagal disimpan ke riwayat."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "FutsalAI program generation timed out", e)
                _aiProgramResult.value = AiUiState.Error("Permintaan FutsalAI melebihi batas waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "FutsalAI program generation failed", e)
                _aiProgramResult.value = AiUiState.Error(
                    e.localizedMessage ?: "Gagal menyusun program FutsalAI. Pastikan koneksi & App Check aktif.",
                )
            }
        }
    }

    fun generateProgressRecommendation(skillCategory: String, recentScores: List<Int>) {
        viewModelScope.launch {
            _aiAdviceResult.value = AiUiState.Loading
            try {
                val advice = aiService.generateProgressRecommendation(skillCategory, recentScores)
                _aiAdviceResult.value = AiUiState.Success(advice)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "FutsalAI recommendation timed out", e)
                _aiAdviceResult.value = AiUiState.Error("Rekomendasi FutsalAI timeout. Silakan coba kembali.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "FutsalAI recommendation failed", e)
                _aiAdviceResult.value = AiUiState.Error(
                    e.localizedMessage ?: "Gagal memuat rekomendasi FutsalAI.",
                )
            }
        }
    }

    fun requestEvaluation(skillCategory: String, memberScore: Int, durationMinutes: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.requestCoachEvaluation(
                memberName = currentDisplayName(),
                skillCategory = skillCategory,
                memberScore = memberScore,
                durationMinutes = durationMinutes,
            )
            _isBusy.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Permintaan evaluasi $skillCategory dikirim ke Coach."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim permintaan evaluasi."
            }
        }
    }

    fun submitCoachReview(
        evalId: String,
        coachName: String,
        coachScore: Int,
        coachNotes: String,
        coachSuggestion: String,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitCoachEvaluation(
                evalId = evalId,
                coachName = coachName,
                coachScore = coachScore,
                coachNotes = coachNotes,
                coachSuggestion = coachSuggestion,
            )
            _isBusy.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Evaluasi Coach ($coachScore/100) berhasil dikirim ke Member."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim evaluasi Coach."
            }
        }
    }

    fun submitCoachApplication(applicantName: String, specialty: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitCoachApplication(applicantName, specialty)
            _isBusy.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                "Pengajuan Coach dikirim untuk verifikasi Owner."
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Gagal mengirim pengajuan Coach."
            }
        }
    }

    fun updateCoachApplicationStatus(
        appId: String,
        applicantUserId: String,
        status: CoachApplicationStatus,
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.updateCoachApplicationStatus(appId, applicantUserId, status)
            _isBusy.value = false
            _feedbackMessage.value = if (result.isSuccess) {
                if (status == CoachApplicationStatus.APPROVED) {
                    "Coach disetujui! Akun kini memiliki akses Coach."
                } else {
                    "Pengajuan Coach ditolak."
                }
            } else {
                result.exceptionOrNull()?.localizedMessage ?: "Gagal memproses pengajuan Coach."
            }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }
}
