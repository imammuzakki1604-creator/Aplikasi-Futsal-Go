package com.example.data

import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.NumberFormat
import java.util.Locale

enum class UserRole {
    MEMBER,
    COACH_PENDING,
    COACH,
    OWNER;

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: MEMBER
    }
}

enum class BookingStatus {
    PENDING_PAYMENT,
    AWAITING_VERIFICATION,
    CONFIRMED,
    COMPLETED,
    CANCELLED;

    companion object {
        fun fromRaw(raw: String?): BookingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING_PAYMENT
    }
}

enum class NotificationCategory {
    PAYMENT,
    EVALUATION,
    BOOKING,
    TRAINING;

    companion object {
        fun fromRaw(raw: String?): NotificationCategory =
            entries.firstOrNull { it.name == raw } ?: BOOKING
    }
}

enum class EvaluationStatus {
    PENDING,
    EVALUATED;

    companion object {
        fun fromRaw(raw: String?): EvaluationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class CoachApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED;

    companion object {
        fun fromRaw(raw: String?): CoachApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = UserRole.MEMBER.name,
    val preferredPosition: String = "Pivot",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingCode: String = "",
    val courtId: String = "lap_a",
    val courtName: String = "",
    val dateLabel: String = "",
    val timeSlots: List<String> = emptyList(),
    val totalPrice: Long = 0L,
    val status: String = BookingStatus.PENDING_PAYMENT.name,
    val paymentProofName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TrainingLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val skillCategory: String = "Shooting",
    val score: Long = 0L,
    val durationMinutes: Long = 30L,
    val notes: String = "",
    val dateLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AiProgram(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val goal: String = "",
    val level: String = "",
    val frequency: String = "",
    val durationLabel: String = "",
    val focusSummary: String = "",
    val drills: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NotificationCategory.BOOKING.name,
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoachEvaluation(
    @DocumentId val id: String = "",
    val memberUid: String = "",
    val memberName: String = "",
    val skillCategory: String = "Shooting",
    val memberScore: Long = 0L,
    val memberDurationMinutes: Long = 45L,
    val dateLabel: String = "",
    val status: String = EvaluationStatus.PENDING.name,
    val coachName: String? = null,
    val coachScore: Long? = null,
    val coachNotes: String? = null,
    val coachSuggestion: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CoachApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val applicantName: String = "",
    val specialty: String = "",
    val status: String = CoachApplicationStatus.PENDING.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

// Static venue catalog (FutsalGo Arena Purwokerto — single venue, 2 courts)
data class CourtInfo(
    val id: String,
    val name: String,
    val shortName: String,
    val description: String,
    val floorSpec: String,
    val shortFacilities: String,
    val pricePerHour: Long,
    val openSlotsLabel: String,
    val isLowAvailability: Boolean,
    val imageRes: Int,
    val specs: List<String>,
    val dimension: String = "25m × 15m",
    val lighting: String = "Lampu LED 400 Lux",
    val operatingHours: String = "07:00 – 23:00",
    val amenities: String = "Parkir, Loker & Kantin",
)

data class TimeSlotOption(
    val time: String,
    val status: SlotAvailability,
)

enum class SlotAvailability {
    AVAILABLE,
    BOOKED,
    BLOCKED,
}

data class DateOption(
    val dayShort: String,
    val dayNumber: String,
    val fullLabel: String,
)

data class BasicDrillItem(
    val title: String,
    val durationMinutes: Int,
    val reps: String,
    val instruction: String,
)

data class BasicTrainingCategory(
    val id: String,
    val title: String,
    val summary: String,
    val isAccent: Boolean,
    val skillKey: String,
    val drills: List<BasicDrillItem>,
)

object FutsalCatalog {
    val courts = listOf(
        CourtInfo(
            id = "lap_a",
            name = "Lapangan A — Vinyl Pro",
            shortName = "Lapangan A",
            description = "Lapangan utama berlantai vinyl 8mm standar kompetisi dengan pencahayaan LED anti-silau dan papan skor digital.",
            floorSpec = "Lantai: Vinyl 8mm",
            shortFacilities = "Lantai vinyl internasional • Lampu LED • Tribun & loker",
            pricePerHour = 150_000L,
            openSlotsLabel = "6 Slot Kosong",
            isLowAvailability = false,
            imageRes = R.drawable.img_court_vinyl_1798002314085,
            specs = listOf("Vinyl 8mm", "25m × 15m", "Rompi & Bola", "Parkir Luas"),
        ),
        CourtInfo(
            id = "lap_b",
            name = "Lapangan B — Rumput Sintetis",
            shortName = "Lapangan B",
            description = "Lapangan rumput sintetis FIFA grade dengan jaring pengaman penuh, cocok untuk latihan stamina dan fun match.",
            floorSpec = "Lantai: Rumput Sintetis",
            shortFacilities = "Rumput sintetis FIFA grade • Jaring pengaman • Mushola",
            pricePerHour = 130_000L,
            openSlotsLabel = "3 Slot Kosong",
            isLowAvailability = true,
            imageRes = R.drawable.img_court_turf_1798002314763,
            specs = listOf("FIFA Grade", "25m × 15m", "Jaring Penuh", "Mushola"),
        ),
    )

    val dates = listOf(
        DateOption("Rab", "23", "Rab, 23 Des 2026"),
        DateOption("Kam", "24", "Kam, 24 Des 2026"),
        DateOption("Jum", "25", "Jum, 25 Des 2026"),
        DateOption("Sab", "26", "Sab, 26 Des 2026"),
    )

    fun slotsForCourt(courtId: String): List<TimeSlotOption> =
        if (courtId == "lap_a") {
            listOf(
                TimeSlotOption("16:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("17:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("18:00", SlotAvailability.BOOKED),
                TimeSlotOption("19:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("20:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("21:00", SlotAvailability.BLOCKED),
            )
        } else {
            listOf(
                TimeSlotOption("16:00", SlotAvailability.BOOKED),
                TimeSlotOption("17:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("18:00", SlotAvailability.BOOKED),
                TimeSlotOption("19:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("20:00", SlotAvailability.AVAILABLE),
                TimeSlotOption("21:00", SlotAvailability.BOOKED),
            )
        }

    val basicTrainingCategories = listOf(
        BasicTrainingCategory(
            id = "dribbling",
            title = "Dribbling & Kontrol Bola",
            summary = "5 latihan • 30 menit • Pemula",
            isAccent = false,
            skillKey = "Dribbling",
            drills = listOf(
                BasicDrillItem("Sole Roll Dasar", 6, "3 set × 30 dtk", "Gulirkan bola ke samping dengan telapak kaki kiri dan kanan bergantian."),
                BasicDrillItem("Zig-Zag Cone Slalom", 6, "4 repetisi", "Lewati 5 cone berjarak 1 meter menggunakan sentuhan cepat kaki bagian dalam."),
                BasicDrillItem("Stop & Turn Cepat", 6, "3 set × 8 kali", "Hentikan bola dengan telapak, putar badan 180 derajat, akselerasi 5 meter."),
                BasicDrillItem("Inside-Outside Touch", 6, "3 set × 40 dtk", "Gunakan sisi dalam dan luar kaki dominan tanpa kehilangan jarak kontrol."),
                BasicDrillItem("Kontrol Bola Pantul", 6, "20 repetisi", "Tendang pelan ke dinding lalu redam bola di dekat kaki menggunakan sol."),
            ),
        ),
        BasicTrainingCategory(
            id = "passing",
            title = "Passing Akurat & Satu-Dua",
            summary = "4 latihan • 25 menit • Dasar",
            isAccent = false,
            skillKey = "Passing",
            drills = listOf(
                BasicDrillItem("One-Touch Wall Pass", 6, "3 set × 25 umpan", "Umpan datar ke dinding dengan kaki bagian dalam, ritme cepat dan presisi."),
                BasicDrillItem("Give & Go Diagonal", 7, "4 set × 6 siklus", "Lakukan umpan pendek lalu segera lari membuka ruang segitiga."),
                BasicDrillItem("Passing Kaki Lemah", 6, "3 set × 20 umpan", "Latih akurasi tumpuan dan ayunan kaki non-dominan pada jarak 5 meter."),
                BasicDrillItem("First-Time Switch Pass", 6, "3 set × 10 kali", "Ubah arah bola dalam satu sentuhan ke target sisi berlawanan."),
            ),
        ),
        BasicTrainingCategory(
            id = "shooting",
            title = "Shooting & Finishing",
            summary = "5 latihan • 35 menit • Menengah",
            isAccent = true,
            skillKey = "Shooting",
            drills = listOf(
                BasicDrillItem("Toe Poke Terarah", 7, "20 tendangan", "Latih tembakan ujung sepatu cepat ke sudut bawah tiang dekat."),
                BasicDrillItem("Instep Drive Akurat", 7, "20 tendangan", "Fokus pada posisi badan sedikit condong ke depan agar bola tetap rendah."),
                BasicDrillItem("Control & Shoot Pivot", 7, "15 repetisi", "Terima bola membelakangi gawang, putar cepat, langsung selesaikan."),
                BasicDrillItem("Finishing Kaki Kiri", 7, "15 tendangan", "Bangun kepercayaan diri dan keseimbangan kaki lemah di area penalti."),
                BasicDrillItem("Volley Pantul Dinding", 7, "12 repetisi", "Tembakan langsung setelah pantulan pendek dari jarak 6–8 meter."),
            ),
        ),
        BasicTrainingCategory(
            id = "stamina",
            title = "Stamina & Daya Tahan",
            summary = "4 latihan • 30 menit • Semua Level",
            isAccent = false,
            skillKey = "Stamina",
            drills = listOf(
                BasicDrillItem("Interval Sprint 15m", 8, "8 putaran", "Sprint maksimal 15m lalu joging ringan kembali sebagai pemulihan."),
                BasicDrillItem("Shuttle Run 4 Garis", 8, "5 set", "Sentuh garis 5m, 10m, 15m, dan 20m secara berurutan dengan tempo konstan."),
                BasicDrillItem("High-Knee & Burpee", 7, "4 set × 45 dtk", "Tingkatkan kapasitas aerobik dan kekuatan inti untuk duel intens."),
                BasicDrillItem("Recovery Footwork", 7, "3 set × 2 mnt", "Latihan langkah kecil menjaga napas teratur setelah sprint."),
            ),
        ),
        BasicTrainingCategory(
            id = "agility",
            title = "Kecepatan & Kelincahan",
            summary = "5 latihan • 25 menit • Menengah",
            isAccent = true,
            skillKey = "Kecepatan",
            drills = listOf(
                BasicDrillItem("Ladder Quick Feet", 5, "4 repetisi", "Langkah cepat masuk-keluar kotak tanpa melihat ke bawah terlalu lama."),
                BasicDrillItem("T-Drill Arah Cepat", 5, "4 set", "Sprint depan, geser samping kiri-kanan, lalu mundur cepat ke titik awal."),
                BasicDrillItem("Split-Step Reaksi", 5, "3 set × 30 dtk", "Latihan respons cepat terhadap sinyal arah untuk duel satu lawan satu."),
                BasicDrillItem("Lateral Shuffle Cone", 5, "4 set", "Gerakan bertahan menyamping rendah dengan pusat gravitasi stabil."),
                BasicDrillItem("Akselerasi 10m Start", 5, "6 repetisi", "Ledakan langkah awal dari posisi diam untuk mendahului lawan."),
            ),
        ),
    )

    val skillCategories = listOf("Shooting", "Dribbling", "Passing", "Stamina", "Kecepatan")
    val aiGoals = listOf(
        "Tingkatkan Akurasi Shooting",
        "Kelincahan & Dribbling Pivot",
        "Stamina Pertandingan 2×20 Menit",
        "Passing Cepat & Wall-Pass",
    )
    val aiLevels = listOf("Pemula", "Menengah", "Lanjutan")
    val aiFrequencies = listOf("2×/pekan", "3×/pekan", "5×/pekan")
    val aiDurations = listOf("30 mnt", "45 mnt", "60 mnt")
}

fun formatRupiah(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("id", "ID"))
    return "Rp ${formatter.format(amount)}"
}
