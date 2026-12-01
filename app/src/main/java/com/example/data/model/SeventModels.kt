package com.example.data.model

import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class AccountType(val dbValue: String, val label: String) {
  UMKM_OWNER("umkm_owner", "Pemilik UMKM"),
  PARTNER("partner", "Penyedia Mitra"),
  BOTH("both", "Keduanya");

  companion object {
    fun fromDb(value: String?): AccountType =
      entries.firstOrNull { it.dbValue == value } ?: UMKM_OWNER
  }
}

enum class OfferCategory(val dbValue: String, val label: String) {
  PROMOTION("promotion", "Promosi"),
  RAW_MATERIAL("raw_material", "Bahan baku"),
  DISTRIBUTION("distribution", "Distribusi"),
  BUSINESS_DEVELOPMENT("business_development", "Pengembangan usaha"),
  PACKAGING("packaging", "Kemasan"),
  PRODUCTION("production", "Produksi"),
  EQUIPMENT("equipment", "Peralatan"),
  OTHER("other", "Lainnya");

  companion object {
    fun fromDb(value: String?): OfferCategory =
      entries.firstOrNull { it.dbValue == value } ?: OTHER
  }
}

enum class ServiceMode(val dbValue: String, val label: String) {
  OFFLINE("offline", "Offline"),
  ONLINE("online", "Online"),
  HYBRID("hybrid", "Hybrid");

  companion object {
    fun fromDb(value: String?): ServiceMode =
      entries.firstOrNull { it.dbValue == value } ?: OFFLINE
  }
}

enum class PricingType(val dbValue: String, val label: String) {
  FREE("free", "Gratis"),
  FIXED("fixed", "Harga tetap"),
  NEGOTIABLE("negotiable", "Negosiasi");

  companion object {
    fun fromDb(value: String?): PricingType =
      entries.firstOrNull { it.dbValue == value } ?: NEGOTIABLE
  }
}

enum class RequestStatus(val dbValue: String, val label: String) {
  PENDING("pending", "Pending"),
  ACCEPTED("accepted", "Approved"),
  REJECTED("rejected", "Rejected"),
  CANCELLED("cancelled", "Dibatalkan"),
  COMPLETED("completed", "Selesai");

  companion object {
    fun fromDb(value: String?): RequestStatus {
      val normalized = value?.trim()?.lowercase()
      if (normalized == "approved") return ACCEPTED
      return entries.firstOrNull { it.dbValue == normalized } ?: PENDING
    }
  }
}

enum class PartnershipRequestStatusFilter(val label: String, val testKey: String) {
  ALL("Semua", "all"),
  PENDING("Pending", "pending"),
  APPROVED("Approved", "approved"),
  REJECTED("Rejected", "rejected");

  fun matches(status: RequestStatus): Boolean =
    when (this) {
      ALL -> true
      PENDING -> status == RequestStatus.PENDING
      APPROVED -> status == RequestStatus.ACCEPTED
      REJECTED -> status == RequestStatus.REJECTED
    }
}

@Serializable
data class ProfileDto(
  val id: String,
  @SerialName("full_name") val fullName: String = "Pengguna",
  @SerialName("account_type") val accountType: String = AccountType.UMKM_OWNER.dbValue,
  val bio: String? = null,
  val city: String? = null,
  val province: String? = null,
  @SerialName("avatar_url") val avatarUrl: String? = null,
  @SerialName("created_at") val createdAt: String? = null,
  @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class ProfileUpdateDto(
  @SerialName("full_name") val fullName: String,
  @SerialName("account_type") val accountType: String,
  val bio: String?,
  val city: String?,
  val province: String?,
  @SerialName("avatar_url") val avatarUrl: String? = null,
)

@Serializable
data class BusinessDto(
  val id: String,
  @SerialName("owner_id") val ownerId: String,
  val name: String,
  val category: String,
  val description: String? = null,
  val address: String? = null,
  val city: String,
  val province: String,
  @SerialName("logo_url") val logoUrl: String? = null,
  @SerialName("is_active") val isActive: Boolean = true,
  @SerialName("created_at") val createdAt: String? = null,
  @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class BusinessInsertDto(
  @SerialName("owner_id") val ownerId: String,
  val name: String,
  val category: String,
  val description: String? = null,
  val address: String? = null,
  val city: String,
  val province: String,
  @SerialName("logo_url") val logoUrl: String? = null,
  @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class BusinessUpdateDto(
  val name: String,
  val category: String,
  val description: String? = null,
  val address: String? = null,
  val city: String,
  val province: String,
  @SerialName("logo_url") val logoUrl: String? = null,
  @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class PartnerOfferDto(
  val id: String,
  @SerialName("owner_id") val ownerId: String,
  val title: String,
  val category: String,
  val description: String,
  @SerialName("service_area") val serviceArea: String? = null,
  val city: String? = null,
  val province: String? = null,
  @SerialName("service_mode") val serviceMode: String = ServiceMode.OFFLINE.dbValue,
  @SerialName("pricing_type") val pricingType: String = PricingType.NEGOTIABLE.dbValue,
  val price: Double? = null,
  @SerialName("price_unit") val priceUnit: String? = null,
  @SerialName("image_url") val imageUrl: String? = null,
  @SerialName("is_active") val isActive: Boolean = true,
  @SerialName("created_at") val createdAt: String? = null,
  @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class PartnerOfferInsertDto(
  @SerialName("owner_id") val ownerId: String,
  val title: String,
  val category: String,
  val description: String,
  @SerialName("service_area") val serviceArea: String? = null,
  val city: String? = null,
  val province: String? = null,
  @SerialName("service_mode") val serviceMode: String,
  @SerialName("pricing_type") val pricingType: String,
  val price: Double? = null,
  @SerialName("price_unit") val priceUnit: String? = null,
  @SerialName("image_url") val imageUrl: String? = null,
  @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class PartnerOfferUpdateDto(
  val title: String,
  val category: String,
  val description: String,
  @SerialName("service_area") val serviceArea: String? = null,
  val city: String? = null,
  val province: String? = null,
  @SerialName("service_mode") val serviceMode: String,
  @SerialName("pricing_type") val pricingType: String,
  val price: Double? = null,
  @SerialName("price_unit") val priceUnit: String? = null,
  @SerialName("image_url") val imageUrl: String? = null,
  @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class PartnershipRequestDto(
  val id: String,
  @SerialName("business_id") val businessId: String,
  @SerialName("offer_id") val offerId: String,
  @SerialName("requester_id") val requesterId: String,
  val message: String,
  val status: String = RequestStatus.PENDING.dbValue,
  @SerialName("created_at") val createdAt: String? = null,
  @SerialName("updated_at") val updatedAt: String? = null,
)

@Serializable
data class PartnershipRequestInsertDto(
  @SerialName("business_id") val businessId: String,
  @SerialName("offer_id") val offerId: String,
  @SerialName("requester_id") val requesterId: String,
  val message: String,
)

@Serializable
data class PartnershipRequestStatusUpdateDto(
  val status: String,
)

@Serializable
data class PartnershipMessageDto(
  val id: String,
  @SerialName("request_id") val requestId: String,
  @SerialName("sender_id") val senderId: String,
  val content: String,
  @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class PartnershipMessageInsertDto(
  @SerialName("request_id") val requestId: String,
  @SerialName("sender_id") val senderId: String,
  val content: String,
)

@Serializable
data class FavoriteDto(
  val id: String,
  @SerialName("user_id") val userId: String,
  @SerialName("offer_id") val offerId: String,
  @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class FavoriteInsertDto(
  @SerialName("user_id") val userId: String,
  @SerialName("offer_id") val offerId: String,
)

data class OfferWithProvider(
  val offer: PartnerOfferDto,
  val provider: ProfileDto? = null,
  val isFavorite: Boolean = false,
)

data class RequestWithDetails(
  val request: PartnershipRequestDto,
  val offer: PartnerOfferDto? = null,
  val business: BusinessDto? = null,
  val requesterProfile: ProfileDto? = null,
  val providerProfile: ProfileDto? = null,
)

object Formatters {
  private val indonesiaLocale = Locale("id", "ID")
  private val dateFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", indonesiaLocale).withZone(ZoneId.systemDefault())
  private val dateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM, HH:mm", indonesiaLocale).withZone(ZoneId.systemDefault())

  fun formatRupiah(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(indonesiaLocale).apply {
      maximumFractionDigits = 0
      minimumFractionDigits = 0
    }
    return "Rp ${nf.format(amount)}"
  }

  fun formatOfferPrice(offer: PartnerOfferDto): String {
    return when (PricingType.fromDb(offer.pricingType)) {
      PricingType.FREE -> "Gratis"
      PricingType.NEGOTIABLE -> "Negosiasi"
      PricingType.FIXED -> {
        val base = offer.price?.let { formatRupiah(it) } ?: "Harga tetap"
        val unit = offer.priceUnit?.takeIf { it.isNotBlank() }
        if (unit != null) "$base / $unit" else base
      }
    }
  }

  fun formatLocation(city: String?, province: String?): String {
    val parts = listOfNotNull(city?.takeIf { it.isNotBlank() }, province?.takeIf { it.isNotBlank() })
    return if (parts.isEmpty()) "Lokasi fleksibel" else parts.joinToString(", ")
  }

  fun formatShortDate(isoTimestamp: String?): String {
    if (isoTimestamp.isNullOrBlank()) return ""
    return runCatching { dateFormatter.format(Instant.parse(isoTimestamp)) }.getOrDefault("")
  }

  fun formatDateTime(isoTimestamp: String?): String {
    if (isoTimestamp.isNullOrBlank()) return ""
    return runCatching { dateTimeFormatter.format(Instant.parse(isoTimestamp)) }.getOrDefault("")
  }

  fun formatFileSize(sizeBytes: Long?): String {
    val bytes = sizeBytes ?: return ""
    if (bytes <= 0L) return ""
    return when {
      bytes < 1024L -> "$bytes B"
      bytes < 1024L * 1024L -> "${(bytes / 1024.0).toInt().coerceAtLeast(1)} KB"
      else -> String.format(indonesiaLocale, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
  }
}

data class NlSearchQueryPlan(
  val originalPrompt: String,
  val keywords: String = "",
  val cityOrProvince: String = "",
  val category: OfferCategory? = null,
  val serviceMode: ServiceMode? = null,
  val pricingType: PricingType? = null,
  val maxPrice: Double? = null,
  val onlyFavorites: Boolean = false,
  val sqlQueryPreview: String = "",
  val explanation: String = "",
)

@Serializable
data class RawNlSearchResponse(
  val keywords: String? = null,
  val cityOrProvince: String? = null,
  val category: String? = null,
  val serviceMode: String? = null,
  val pricingType: String? = null,
  val maxPrice: Double? = null,
  val onlyFavorites: Boolean = false,
  val sqlQueryPreview: String? = null,
  val explanation: String? = null,
)

object NlSearchPlanParser {
  private val json = kotlinx.serialization.json.Json {
    ignoreUnknownKeys = true
    isLenient = true
    coerceInputValues = true
  }

  fun parse(originalPrompt: String, rawJson: String): NlSearchQueryPlan {
    val parsed = json.decodeFromString<RawNlSearchResponse>(rawJson)
    val category = parsed.category
      ?.trim()
      ?.takeIf { it.isNotEmpty() }
      ?.let { db -> OfferCategory.entries.firstOrNull { it.dbValue == db } }
    val mode = parsed.serviceMode
      ?.trim()
      ?.takeIf { it.isNotEmpty() }
      ?.let { db -> ServiceMode.entries.firstOrNull { it.dbValue == db } }
    val pricing = parsed.pricingType
      ?.trim()
      ?.takeIf { it.isNotEmpty() }
      ?.let { db -> PricingType.entries.firstOrNull { it.dbValue == db } }
    val maxPrice = parsed.maxPrice?.takeIf { it > 0.0 }
    val keywords = parsed.keywords.orEmpty().trim()
    val cityOrProvince = parsed.cityOrProvince.orEmpty().trim()

    val sqlPreview = parsed.sqlQueryPreview?.trim()?.takeIf { it.isNotEmpty() }
      ?: buildSqlPreview(keywords, cityOrProvince, category, mode, pricing, maxPrice)

    return NlSearchQueryPlan(
      originalPrompt = originalPrompt.trim(),
      keywords = keywords,
      cityOrProvince = cityOrProvince,
      category = category,
      serviceMode = mode,
      pricingType = pricing,
      maxPrice = maxPrice,
      onlyFavorites = parsed.onlyFavorites,
      sqlQueryPreview = sqlPreview,
      explanation = parsed.explanation.orEmpty().trim()
        .ifEmpty { "Filter diterapkan berdasarkan permintaan Anda." },
    )
  }

  fun buildSqlPreview(
    keywords: String,
    cityOrProvince: String,
    category: OfferCategory?,
    serviceMode: ServiceMode?,
    pricingType: PricingType?,
    maxPrice: Double?,
  ): String {
    val clauses = mutableListOf("is_active = true")
    if (category != null) clauses.add("category = '${category.dbValue}'")
    if (serviceMode != null) clauses.add("service_mode = '${serviceMode.dbValue}'")
    if (pricingType != null) clauses.add("pricing_type = '${pricingType.dbValue}'")
    if (cityOrProvince.isNotBlank()) {
      val safeLoc = cityOrProvince.replace("'", "")
      clauses.add("(city ILIKE '%$safeLoc%' OR province ILIKE '%$safeLoc%' OR service_area ILIKE '%$safeLoc%')")
    }
    if (keywords.isNotBlank()) {
      val safeKw = keywords.replace("'", "")
      clauses.add("(title ILIKE '%$safeKw%' OR description ILIKE '%$safeKw%')")
    }
    if (maxPrice != null && maxPrice > 0.0) {
      clauses.add("(price IS NULL OR price <= ${maxPrice.toLong()})")
    }
    return "SELECT * FROM partner_offers WHERE ${clauses.joinToString(" AND ")} ORDER BY created_at DESC;"
  }
}

enum class IndustryPreset(
  val id: String,
  val label: String,
  val searchTerms: List<String>,
) {
  CULINARY(
    id = "kuliner",
    label = "Kuliner & F&B",
    searchTerms = listOf("kuliner", "makanan", "minuman", "bakery", "kafe", "restoran", "f&b"),
  ),
  COFFEE(
    id = "kopi",
    label = "Kopi & Minuman",
    searchTerms = listOf("kopi", "coffee", "minuman", "teh", "boba", "kedai"),
  ),
  FASHION(
    id = "fashion",
    label = "Fashion & Tekstil",
    searchTerms = listOf("fashion", "pakaian", "baju", "hijab", "batik", "tekstil", "konveksi"),
  ),
  CRAFT(
    id = "kerajinan",
    label = "Kerajinan & Kreatif",
    searchTerms = listOf("kerajinan", "craft", "kriya", "souvenir", "handmade", "kayu"),
  ),
  BEAUTY(
    id = "kecantikan",
    label = "Kecantikan & Perawatan",
    searchTerms = listOf("kecantikan", "skincare", "kosmetik", "salon", "parfum"),
  ),
  RETAIL(
    id = "ritel",
    label = "Ritel & Grosir",
    searchTerms = listOf("ritel", "toko", "grosir", "warung", "minimarket", "reseller"),
  ),
  AGRIBUSINESS(
    id = "agribisnis",
    label = "Pertanian & Pangan",
    searchTerms = listOf("pertanian", "agro", "panen", "rempah", "beras", "organik"),
  ),
  SERVICES(
    id = "jasa",
    label = "Jasa & Event",
    searchTerms = listOf("jasa", "event", "bazar", "pameran", "pelatihan", "konsultasi"),
  );

  companion object {
    fun fromId(id: String?): IndustryPreset? = entries.firstOrNull { it.id == id }
  }
}

data class OfferSearchCriteria(
  val category: OfferCategory? = null,
  val selectedIndustryId: String? = null,
  val industryQuery: String = "",
  val keywordQuery: String = "",
  val cityOrProvince: String = "",
  val serviceMode: ServiceMode? = null,
  val pricingType: PricingType? = null,
  val onlyFavorites: Boolean = false,
) {
  val hasServerFilters: Boolean
    get() =
      category != null ||
        selectedIndustryId != null ||
        industryQuery.isNotBlank() ||
        keywordQuery.isNotBlank() ||
        cityOrProvince.isNotBlank() ||
        serviceMode != null ||
        pricingType != null

  fun effectiveIndustryTerms(): List<String> {
    val preset = IndustryPreset.fromId(selectedIndustryId)
    val customTerm = PostgrestSearchSanitizer.sanitizeTerm(industryQuery)
    return buildList {
      if (preset != null) {
        addAll(preset.searchTerms)
      }
      if (customTerm.isNotEmpty() && none { it.equals(customTerm, ignoreCase = true) }) {
        add(customTerm)
      }
    }
  }
}

object PostgrestSearchSanitizer {
  private val unsafeCharsRegex = Regex("[%_,()\"';\\\\]")

  fun sanitizeTerm(raw: String): String =
    raw.replace(unsafeCharsRegex, " ").trim().replace(Regex("\\s+"), " ")
}

@Serializable
data class GlobalChatMessageDto(
  val id: String,
  @SerialName("sender_id") val senderId: String,
  val content: String = "",
  @SerialName("mentioned_user_ids") val mentionedUserIds: List<String> = emptyList(),
  @SerialName("file_url") val fileUrl: String? = null,
  @SerialName("file_name") val fileName: String? = null,
  @SerialName("file_mime_type") val fileMimeType: String? = null,
  @SerialName("file_size_bytes") val fileSizeBytes: Long? = null,
  @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class GlobalChatMessageInsertDto(
  @SerialName("sender_id") val senderId: String,
  val content: String,
  @SerialName("mentioned_user_ids") val mentionedUserIds: List<String> = emptyList(),
  @SerialName("file_url") val fileUrl: String? = null,
  @SerialName("file_name") val fileName: String? = null,
  @SerialName("file_mime_type") val fileMimeType: String? = null,
  @SerialName("file_size_bytes") val fileSizeBytes: Long? = null,
)

data class GlobalChatMessageWithSender(
  val message: GlobalChatMessageDto,
  val sender: ProfileDto? = null,
)

data class UploadedChatFile(
  val url: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
)

object MentionHelper {
  private val activeMentionRegex = Regex("(?:^|\\s)@([^\\n@]{0,24})$")
  private val fallbackMentionTokenRegex = Regex("@[\\p{L}\\p{N}._-]+(?:\\s+[\\p{L}\\p{N}._-]+)?")

  fun extractActiveMentionQuery(text: String): String? {
    val match = activeMentionRegex.find(text) ?: return null
    return match.groupValues.getOrNull(1)
  }

  fun applyMention(text: String, fullName: String): String {
    val cleanName = fullName.trim().ifEmpty { "Pengguna" }
    val match = activeMentionRegex.find(text)
    if (match == null) {
      val prefix = if (text.isBlank() || text.endsWith(" ") || text.endsWith("\n")) "" else " "
      return "$text$prefix@$cleanName "
    }
    val atOffset = match.value.indexOf('@')
    val startOfAt = match.range.first + atOffset
    return text.substring(0, startOfAt) + "@$cleanName "
  }

  fun filterValidMentionIds(text: String, trackedMentions: Map<String, String>): List<String> {
    if (text.isBlank() || trackedMentions.isEmpty()) return emptyList()
    val lower = text.lowercase()
    return trackedMentions.entries
      .filter { (name, _) ->
        val token = "@${name.trim().lowercase()}"
        token.length > 1 && lower.contains(token)
      }
      .map { it.value }
      .distinct()
  }

  fun findMentionRanges(text: String, knownNames: List<String>): List<IntRange> {
    if (text.isBlank()) return emptyList()
    val ranges = mutableListOf<IntRange>()
    val sortedNames = knownNames.map { it.trim() }.filter { it.isNotEmpty() }.distinct().sortedByDescending { it.length }
    val lowerText = text.lowercase()

    for (name in sortedNames) {
      val needle = "@${name.lowercase()}"
      var index = lowerText.indexOf(needle)
      while (index >= 0) {
        val prevOk = index == 0 || text[index - 1].isWhitespace()
        val endIndex = index + needle.length
        val nextOk = endIndex == text.length || !text[endIndex].isLetterOrDigit()
        if (prevOk && nextOk) {
          val candidate = index until endIndex
          if (ranges.none { existing -> existing.first <= candidate.last && candidate.first <= existing.last }) {
            ranges.add(candidate)
          }
        }
        index = lowerText.indexOf(needle, startIndex = index + 1)
      }
    }

    if (ranges.isEmpty()) {
      fallbackMentionTokenRegex.findAll(text).forEach { match ->
        val start = match.range.first
        if (start == 0 || text[start - 1].isWhitespace()) {
          ranges.add(match.range)
        }
      }
    }
    return ranges.sortedBy { it.first }
  }
}

