package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class FutsalGoRepository(
    private val db: FirebaseFirestore,
    private val localDb: FutsalGoDatabase,
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
        localDb = FutsalGoDatabase.getInstance(context.applicationContext),
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Pengguna harus login dengan Google terlebih dahulu.")
        }
        return uid
    }

    private fun currentDateLabel(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        return sdf.format(Date())
    }

    private fun handleListenerError(
        error: Throwable,
        uid: String,
        operationType: OperationType,
        path: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    // --- OFFLINE ROOM OBSERVERS ---
    fun observeCachedTickets(uid: String): Flow<List<CachedTicketEntity>> =
        localDb.ticketDao().observeTicketsForUser(uid)

    fun observeCachedTrainingLogs(uid: String): Flow<List<CachedTrainingLogEntity>> =
        localDb.trainingLogDao().observeLogsForUser(uid)

    // --- USER PROFILE ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error -> handleListenerError(error, uid, OperationType.GET, path) },
        )
    }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        requestedCoach: Boolean = false,
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = displayName.trim().ifBlank { "Member FutsalGo" }.take(80)
            val safeEmail = email.trim().ifBlank { "member@futsalgo.id" }.take(160)
            if (!existing.exists()) {
                val role = if (requestedCoach) UserRole.COACH_PENDING.name else UserRole.MEMBER.name
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "role" to role,
                    "preferredPosition" to "Pivot",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(displayName: String, preferredPosition: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Nama tidak boleh kosong" }
            val cleanPos = preferredPosition.trim().take(40)
            docPath = "users/$uid"
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "displayName" to cleanName,
                        "preferredPosition" to cleanPos,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- BOOKINGS & OFFLINE QR TICKETS ---
    fun observeBookings(uid: String): Flow<List<Booking>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/bookings"
        emitAll(
            db.collection("users").document(uid).collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    val list = snapshot.toObjects(
                        Booking::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    // Sync confirmed & active bookings into local Room SQLite for offline QR access
                    val cached = list.map { b ->
                        CachedTicketEntity(
                            bookingCode = b.bookingCode.ifBlank { b.id },
                            userId = uid,
                            courtName = b.courtName,
                            dateLabel = b.dateLabel,
                            timeSlotsCsv = b.timeSlots.joinToString(", "),
                            totalPrice = b.totalPrice,
                            status = b.status,
                            updatedAtMillis = b.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                        )
                    }
                    if (cached.isNotEmpty()) {
                        localDb.ticketDao().upsertTickets(cached)
                    }
                    list
                }
                .catch { error -> handleListenerError(error, uid, OperationType.LIST, path) },
        )
    }

    suspend fun createBooking(
        court: CourtInfo,
        dateLabel: String,
        timeSlots: List<String>,
    ): Result<Booking> {
        var docPath = "users/unknown/bookings"
        return try {
            val uid = requireUserId()
            require(timeSlots.isNotEmpty()) { "Pilih minimal 1 slot jam." }
            val safeSlots = timeSlots.take(8)
            val totalPrice = court.pricePerHour * safeSlots.size
            val codeSuffix = Random.nextInt(100, 999)
            val bookingCode = "FG-2026-$codeSuffix"
            val docRef = db.collection("users").document(uid).collection("bookings").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "bookingCode" to bookingCode,
                "courtId" to court.id,
                "courtName" to court.name,
                "dateLabel" to dateLabel.take(60),
                "timeSlots" to safeSlots,
                "totalPrice" to totalPrice,
                "status" to BookingStatus.PENDING_PAYMENT.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()

            localDb.ticketDao().upsertTicket(
                CachedTicketEntity(
                    bookingCode = bookingCode,
                    userId = uid,
                    courtName = court.name,
                    dateLabel = dateLabel,
                    timeSlotsCsv = safeSlots.joinToString(", "),
                    totalPrice = totalPrice,
                    status = BookingStatus.PENDING_PAYMENT.name,
                ),
            )

            addNotification(
                title = "Slot #$bookingCode Dikunci",
                body = "${court.name} ($dateLabel • ${safeSlots.joinToString(", ")}) menunggu pembayaran.",
                category = NotificationCategory.BOOKING,
            )

            Result.success(
                Booking(
                    id = docRef.id,
                    userId = uid,
                    bookingCode = bookingCode,
                    courtId = court.id,
                    courtName = court.name,
                    dateLabel = dateLabel,
                    timeSlots = safeSlots,
                    totalPrice = totalPrice,
                    status = BookingStatus.PENDING_PAYMENT.name,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitPaymentProof(bookingId: String, proofName: String): Result<Unit> {
        var docPath = "users/unknown/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank())
            val safeProof = proofName.trim().ifBlank { "bukti_transfer.jpg" }.take(200)
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to BookingStatus.AWAITING_VERIFICATION.name,
                    "paymentProofName" to safeProof,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            addNotification(
                title = "Bukti Pembayaran Dikirim",
                body = "File $safeProof sedang menunggu validasi Owner.",
                category = NotificationCategory.PAYMENT,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(
        bookingId: String,
        bookingCode: String,
        newStatus: BookingStatus,
    ): Result<Unit> {
        var docPath = "users/unknown/bookings/$bookingId"
        return try {
            val uid = requireUserId()
            require(bookingId.isNotBlank())
            val docRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            val notifTitle = when (newStatus) {
                BookingStatus.CONFIRMED -> "Pembayaran #$bookingCode Divalidasi"
                BookingStatus.CANCELLED -> "Pemesanan #$bookingCode Dibatalkan"
                else -> "Status #$bookingCode Diperbarui"
            }
            val notifBody = when (newStatus) {
                BookingStatus.CONFIRMED -> "Tiket QR sudah tersimpan di perangkat untuk akses offline."
                BookingStatus.CANCELLED -> "Slot jadwal telah dibuka kembali untuk member lain."
                else -> "Status pemesanan menjadi ${newStatus.name}."
            }
            addNotification(
                title = notifTitle,
                body = notifBody,
                category = NotificationCategory.PAYMENT,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- TRAINING LOGS ---
    fun observeTrainingLogs(uid: String): Flow<List<TrainingLog>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/trainingLogs"
        emitAll(
            db.collection("users").document(uid).collection("trainingLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    val logs = snapshot.toObjects(
                        TrainingLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    if (logs.isNotEmpty()) {
                        localDb.trainingLogDao().upsertLogs(
                            logs.map { log ->
                                CachedTrainingLogEntity(
                                    id = log.id,
                                    userId = uid,
                                    skillCategory = log.skillCategory,
                                    score = log.score.toInt(),
                                    durationMinutes = log.durationMinutes.toInt(),
                                    notes = log.notes,
                                    dateLabel = log.dateLabel,
                                    updatedAtMillis = log.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                                )
                            },
                        )
                    }
                    logs
                }
                .catch { error -> handleListenerError(error, uid, OperationType.LIST, path) },
        )
    }

    suspend fun addTrainingLog(
        skillCategory: String,
        score: Int,
        durationMinutes: Int,
        notes: String,
    ): Result<Unit> {
        var docPath = "users/unknown/trainingLogs"
        return try {
            val uid = requireUserId()
            val normalizedSkill = FutsalCatalog.skillCategories.firstOrNull {
                it.equals(skillCategory, ignoreCase = true) ||
                    skillCategory.contains(it, ignoreCase = true)
            } ?: "Shooting"
            val safeScore = score.coerceIn(0, 100)
            val safeDuration = durationMinutes.coerceIn(1, 300)
            val safeNotes = notes.trim().take(500)
            val dateLabel = currentDateLabel()
            val docRef = db.collection("users").document(uid).collection("trainingLogs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "skillCategory" to normalizedSkill,
                "score" to safeScore.toLong(),
                "durationMinutes" to safeDuration.toLong(),
                "notes" to safeNotes,
                "dateLabel" to dateLabel,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            localDb.trainingLogDao().upsertLog(
                CachedTrainingLogEntity(
                    id = docRef.id,
                    userId = uid,
                    skillCategory = normalizedSkill,
                    score = safeScore,
                    durationMinutes = safeDuration,
                    notes = safeNotes,
                    dateLabel = dateLabel,
                ),
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- AI PROGRAMS ---
    fun observeAiPrograms(uid: String): Flow<List<AiProgram>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/aiPrograms"
        emitAll(
            db.collection("users").document(uid).collection("aiPrograms")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AiProgram::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error -> handleListenerError(error, uid, OperationType.LIST, path) },
        )
    }

    suspend fun saveAiProgram(program: GeneratedAiProgram): Result<Unit> {
        var docPath = "users/unknown/aiPrograms"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("aiPrograms").document()
            docPath = docRef.path
            val safeDrills = program.drills.take(10).map { it.take(200) }.ifEmpty {
                listOf("10 mnt — Pemanasan & Footwork")
            }
            val payload = mapOf(
                "userId" to uid,
                "title" to program.title.take(120),
                "goal" to program.goal.take(120),
                "level" to program.level.take(40),
                "frequency" to program.frequency.take(40),
                "durationLabel" to program.durationLabel.take(40),
                "focusSummary" to program.focusSummary.take(500),
                "drills" to safeDrills,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            addNotification(
                title = "Program FutsalAI Tersimpan",
                body = "${program.title} (${program.durationLabel}) siap dijalankan.",
                category = NotificationCategory.TRAINING,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- NOTIFICATIONS ---
    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/notifications"
        emitAll(
            db.collection("users").document(uid).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error -> handleListenerError(error, uid, OperationType.LIST, path) },
        )
    }

    suspend fun addNotification(
        title: String,
        body: String,
        category: NotificationCategory,
    ): Result<Unit> {
        var docPath = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to title.take(120),
                "body" to body.take(400),
                "category" to category.name,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        var docPath = "users/unknown/notifications/$notifId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("notifications").document(notifId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "read" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun isVerifiedOwner(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals("gitinggamer345@gmail.com", ignoreCase = true)
    }

    // --- COACH EVALUATIONS ---
    fun observeEvaluations(uid: String, canReviewAll: Boolean = false): Flow<List<CoachEvaluation>> = flow {
        require(uid.isNotBlank())
        val path = "evaluations"
        val query = if (isVerifiedOwner() || canReviewAll) {
            db.collection("evaluations")
        } else {
            db.collection("evaluations").whereEqualTo("memberUid", uid)
        }
        emitAll(
            query
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CoachEvaluation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error -> handleListenerError(error, uid, OperationType.LIST, path) },
        )
    }

    suspend fun requestCoachEvaluation(
        memberName: String,
        skillCategory: String,
        memberScore: Int,
        durationMinutes: Int,
    ): Result<Unit> {
        var docPath = "evaluations"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("evaluations").document()
            docPath = docRef.path
            val payload = mapOf(
                "memberUid" to uid,
                "memberName" to memberName.trim().ifBlank { "Member FutsalGo" }.take(80),
                "skillCategory" to skillCategory.take(60),
                "memberScore" to memberScore.coerceIn(0, 100).toLong(),
                "memberDurationMinutes" to durationMinutes.coerceIn(1, 300).toLong(),
                "dateLabel" to currentDateLabel(),
                "status" to EvaluationStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            addNotification(
                title = "Permintaan Evaluasi Terkirim",
                body = "Evaluasi $skillCategory (skor $memberScore/100) menunggu ulasan Coach.",
                category = NotificationCategory.EVALUATION,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitCoachEvaluation(
        evalId: String,
        coachName: String,
        coachScore: Int,
        coachNotes: String,
        coachSuggestion: String,
    ): Result<Unit> {
        var docPath = "evaluations/$evalId"
        return try {
            requireUserId()
            require(evalId.isNotBlank())
            val docRef = db.collection("evaluations").document(evalId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to EvaluationStatus.EVALUATED.name,
                    "coachName" to coachName.trim().ifBlank { "Coach Dimas Prasetyo" }.take(80),
                    "coachScore" to coachScore.coerceIn(0, 100).toLong(),
                    "coachNotes" to coachNotes.trim().take(600),
                    "coachSuggestion" to coachSuggestion.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            addNotification(
                title = "Evaluasi $coachName Tersedia",
                body = "Nilai $coachScore/100 — ${coachSuggestion.take(100)}",
                category = NotificationCategory.EVALUATION,
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- COACH APPLICATIONS ---
    fun observeCoachApplications(uid: String): Flow<List<CoachApplication>> = flow {
        require(uid.isNotBlank())
        val path = "coachApplications"
        val query = if (isVerifiedOwner()) {
            db.collection("coachApplications")
        } else {
            db.collection("coachApplications").whereEqualTo("userId", uid)
        }
        emitAll(
            query
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CoachApplication::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
                }
                .catch { error -> handleListenerError(error, uid, OperationType.LIST, path) },
        )
    }

    suspend fun submitCoachApplication(applicantName: String, specialty: String): Result<Unit> {
        var docPath = "coachApplications"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("coachApplications").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "applicantName" to applicantName.trim().ifBlank { "Calon Coach" }.take(80),
                "specialty" to specialty.trim().ifBlank { "Lisensi Level 1 • Pivot & Finishing" }.take(160),
                "status" to CoachApplicationStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCoachApplicationStatus(
        appId: String,
        applicantUserId: String,
        status: CoachApplicationStatus,
    ): Result<Unit> {
        var docPath = "coachApplications/$appId"
        return try {
            requireUserId()
            require(appId.isNotBlank())
            val batch = db.batch()
            val appRef = db.collection("coachApplications").document(appId)
            docPath = appRef.path
            batch.update(
                appRef,
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (status == CoachApplicationStatus.APPROVED && applicantUserId.isNotBlank()) {
                val userRef = db.collection("users").document(applicantUserId)
                batch.update(
                    userRef,
                    mapOf(
                        "role" to UserRole.COACH.name,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
