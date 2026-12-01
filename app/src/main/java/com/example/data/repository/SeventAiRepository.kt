package com.example.data.repository

import android.util.Log
import com.example.data.model.BusinessDto
import com.example.data.model.Formatters
import com.example.data.model.NlSearchPlanParser
import com.example.data.model.NlSearchQueryPlan
import com.example.data.model.OfferCategory
import com.example.data.model.PartnerOfferDto
import com.example.data.model.PricingType
import com.example.data.model.ServiceMode
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "SeventAiRepo"
const val AI_MODEL_NAME = "gemini-3.5-flash-lite"
private const val AI_TIMEOUT_MS = 60_000L

class SeventAiRepository {

  private val nlSearchSchema = Schema.obj(
    properties = mapOf(
      "keywords" to Schema.string(
        description = "1 atau 2 kata kunci inti untuk mencocokkan judul/deskripsi penawaran, kosongkan jika tidak spesifik.",
        nullable = true,
      ),
      "cityOrProvince" to Schema.string(
        description = "Nama kota, kabupaten, atau provinsi di Indonesia yang disebut pengguna, kosongkan jika tidak disebut.",
        nullable = true,
      ),
      "category" to Schema.enumeration(
        values = OfferCategory.entries.map { it.dbValue },
        description = "Kategori penawaran mitra yang paling sesuai.",
        nullable = true,
      ),
      "serviceMode" to Schema.enumeration(
        values = ServiceMode.entries.map { it.dbValue },
        description = "Mode layanan: offline, online, atau hybrid.",
        nullable = true,
      ),
      "pricingType" to Schema.enumeration(
        values = PricingType.entries.map { it.dbValue },
        description = "Skema biaya: free (gratis), fixed (harga tetap), atau negotiable (negosiasi).",
        nullable = true,
      ),
      "maxPrice" to Schema.integer(
        description = "Batas atas harga dalam Rupiah (angka bulat), misal 300000 untuk 300 ribu. Kosongkan jika tidak ada batas harga.",
        nullable = true,
      ),
      "onlyFavorites" to Schema.boolean(
        description = "True hanya jika pengguna secara eksplisit meminta penawaran yang tersimpan/favorit.",
      ),
      "sqlQueryPreview" to Schema.string(
        description = "Kueri PostgreSQL SELECT read-only yang setara pada tabel partner_offers (selalu sertakan is_active = true).",
      ),
      "explanation" to Schema.string(
        description = "Ringkasan 1 kalimat dalam Bahasa Indonesia mengenai filter pencarian yang diterapkan.",
      ),
    ),
    optionalProperties = listOf(
      "keywords",
      "cityOrProvince",
      "category",
      "serviceMode",
      "pricingType",
      "maxPrice",
    ),
  )

  private val nlSearchModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AI_MODEL_NAME,
      generationConfig = generationConfig {
        responseMimeType = "application/json"
        responseSchema = nlSearchSchema
        temperature = 0.1f
        maxOutputTokens = 512
      },
    )
  }

  private val textModel by lazy {
    Firebase.ai.generativeModel(
      modelName = AI_MODEL_NAME,
      generationConfig = generationConfig {
        temperature = 0.5f
        maxOutputTokens = 600
      },
    )
  }

  suspend fun parseNaturalLanguageSearch(naturalQuery: String): Result<NlSearchQueryPlan> {
    val cleanQuery = naturalQuery.trim()
    if (cleanQuery.isEmpty()) {
      return Result.failure(IllegalArgumentException("Masukkan kalimat pencarian terlebih dahulu."))
    }

    val prompt = """
      Kamu adalah penerjemah Natural Language ke kueri PostgreSQL/Supabase untuk marketplace kemitraan UMKM bernama Mitraku.
      Skema tabel:
      partner_offers(
        id uuid,
        title text,
        category text -- nilai valid: promotion, raw_material, distribution, business_development, packaging, production, equipment, other
        description text,
        service_area text,
        city text,
        province text,
        service_mode text, -- nilai valid: offline, online, hybrid
        pricing_type text, -- nilai valid: free, fixed, negotiable
        price numeric, -- dalam Rupiah
        is_active boolean
      )

      Aturan ketat:
      - Terjemahkan permintaan pengguna menjadi JSON sesuai skema.
      - Hanya gunakan kategori/mode/pricing dari enum yang tersedia. Jika tidak pasti atau terlalu umum, biarkan null.
      - Jika pengguna menyebut "gratis", isi pricingType = "free". Jika "bisa nego"/"negosiasi", isi pricingType = "negotiable".
      - Jika pengguna menyebut batas nominal (misal "di bawah 500rb" atau "maksimal 1 juta"), isi maxPrice sebagai angka Rupiah (500000 atau 1000000) dan jangan paksa pricingType kecuali diminta.
      - Untuk sqlQueryPreview, buat hanya pernyataan SELECT read-only pada partner_offers dengan WHERE is_active = true.
      - Explanation wajib memakai Bahasa Indonesia yang ringkas dan jelas.

      Permintaan pengguna: "$cleanQuery"
    """.trimIndent()

    return try {
      val response = withTimeout(AI_TIMEOUT_MS) {
        nlSearchModel.generateContent(prompt)
      }
      val jsonText = response.text?.takeIf { it.isNotBlank() }
        ?: return Result.failure(IllegalStateException("AI tidak mengembalikan hasil pencarian."))
      Result.success(NlSearchPlanParser.parse(cleanQuery, jsonText))
    } catch (e: TimeoutCancellationException) {
      Log.e(TAG, "NL2SQL search timed out", e)
      Result.failure(IllegalStateException("Pencarian AI melebihi batas waktu 60 detik. Coba lagi."))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.e(TAG, "NL2SQL search failed", e)
      Result.failure(e)
    }
  }

  fun streamPartnershipRequestDraft(
    business: BusinessDto,
    offer: PartnerOfferDto,
    providerName: String?,
    extraNotes: String = "",
  ): Flow<String> = flow {
    val prompt = """
      Tulis draf pesan pengajuan kerja sama UMKM dalam Bahasa Indonesia yang sopan, ringkas, profesional, dan langsung pada pokok kebutuhan (maksimal 900 karakter, 2-3 paragraf pendek tanpa emoji atau simbol markdown seperti ** atau #).

      Data Pengaju (UMKM):
      - Nama usaha: ${business.name}
      - Bidang: ${business.category}
      - Lokasi: ${Formatters.formatLocation(business.city, business.province)}
      - Deskripsi usaha: ${business.description ?: "Tidak dicantumkan"}

      Penawaran Mitra Tujuan:
      - Judul: ${offer.title}
      - Kategori: ${OfferCategory.fromDb(offer.category).label}
      - Penyedia: ${providerName ?: "Penyedia Mitra"}
      - Skema biaya: ${Formatters.formatOfferPrice(offer)}
      - Ringkasan penawaran: ${offer.description}
      ${if (extraNotes.isNotBlank()) "- Catatan tambahan pengaju: ${extraNotes.trim()}" else ""}

      Buat pesan pembuka yang siap dikirim, menyebutkan kecocokan usaha dengan penawaran tersebut dan ajakan diskusi langkah berikutnya.
    """.trimIndent()

    val buffer = StringBuilder()
    withTimeout(AI_TIMEOUT_MS) {
      textModel.generateContentStream(prompt).collect { chunk ->
        val piece = chunk.text.orEmpty()
        if (piece.isNotEmpty()) {
          buffer.append(piece)
          emit(buffer.toString())
        }
      }
    }
    if (buffer.isBlank()) {
      throw IllegalStateException("AI tidak menghasilkan draf pesan.")
    }
  }

  fun streamRefinedOfferDescription(
    title: String,
    category: OfferCategory,
    serviceMode: ServiceMode,
    pricingType: PricingType,
    city: String,
    roughNotes: String,
  ): Flow<String> = flow {
    val prompt = """
      Rapikan dan lengkapi deskripsi penawaran kemitraan UMKM berikut dalam Bahasa Indonesia yang jelas, terstruktur, dan faktual (maksimal 900 karakter, tanpa emoji dan tanpa markdown ** atau #).

      Detail penawaran:
      - Judul: ${title.ifBlank { "Penawaran Kemitraan" }}
      - Kategori: ${category.label}
      - Mode layanan: ${serviceMode.label}
      - Skema harga: ${pricingType.label}
      - Kota: ${city.ifBlank { "Fleksibel" }}
      - Catatan / draf awal penyedia: ${roughNotes.trim()}

      Susun menjadi teks deskripsi siap tayang yang mencakup: (1) ringkasan layanan/fasilitas, (2) manfaat bagi pelaku UMKM, dan (3) ketentuan atau ajakan kerja sama singkat.
    """.trimIndent()

    val buffer = StringBuilder()
    withTimeout(AI_TIMEOUT_MS) {
      textModel.generateContentStream(prompt).collect { chunk ->
        val piece = chunk.text.orEmpty()
        if (piece.isNotEmpty()) {
          buffer.append(piece)
          emit(buffer.toString())
        }
      }
    }
    if (buffer.isBlank()) {
      throw IllegalStateException("AI tidak menghasilkan teks deskripsi.")
    }
  }
}
