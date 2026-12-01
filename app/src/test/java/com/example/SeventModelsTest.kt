package com.example

import com.example.data.model.AccountType
import com.example.data.model.Formatters
import com.example.data.model.IndustryPreset
import com.example.data.model.NlSearchPlanParser
import com.example.data.model.OfferCategory
import com.example.data.model.OfferSearchCriteria
import com.example.data.model.OfferWithProvider
import com.example.data.model.PartnerOfferDto
import com.example.data.model.PartnershipRequestDto
import com.example.data.model.PartnershipRequestStatusFilter
import com.example.data.model.PostgrestSearchSanitizer
import com.example.data.model.PricingType
import com.example.data.model.ProfileDto
import com.example.data.model.RequestStatus
import com.example.data.model.RequestWithDetails
import com.example.data.model.ServiceMode
import com.example.ui.viewmodel.ActivitySegment
import com.example.ui.viewmodel.ActivityUiState
import com.example.ui.viewmodel.ExploreUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SeventModelsTest {
  @Test
  fun enumMappingsMatchDatabaseContract() {
    assertEquals(OfferCategory.PROMOTION, OfferCategory.fromDb("promotion"))
    assertEquals(OfferCategory.BUSINESS_DEVELOPMENT, OfferCategory.fromDb("business_development"))
    assertEquals(ServiceMode.HYBRID, ServiceMode.fromDb("hybrid"))
    assertEquals(PricingType.FIXED, PricingType.fromDb("fixed"))
    assertEquals(RequestStatus.ACCEPTED, RequestStatus.fromDb("accepted"))
    assertEquals(AccountType.BOTH, AccountType.fromDb("both"))
  }

  @Test
  fun offerPriceFormattingHandlesAllPricingTypes() {
    val freeOffer = PartnerOfferDto(
      id = "1",
      ownerId = "u1",
      title = "Konsultasi",
      category = "business_development",
      description = "Gratis untuk UMKM",
      pricingType = "free",
    )
    val negotiableOffer = freeOffer.copy(pricingType = "negotiable")
    val fixedOffer = freeOffer.copy(pricingType = "fixed", price = 150000.0, priceUnit = "per hari")

    assertEquals("Gratis", Formatters.formatOfferPrice(freeOffer))
    assertEquals("Negosiasi", Formatters.formatOfferPrice(negotiableOffer))
    assertEquals("Rp 150.000 / per hari", Formatters.formatOfferPrice(fixedOffer))
  }

  @Test
  fun exploreFilteringFiltersByQueryCategoryAndCity() {
    val standOffer = OfferWithProvider(
      offer = PartnerOfferDto(
        id = "1",
        ownerId = "u1",
        title = "Stand Promosi Area Kampus",
        category = "promotion",
        description = "Stand strategis dekat fakultas",
        city = "Semarang",
        province = "Jawa Tengah",
        serviceMode = "offline",
        pricingType = "fixed",
        price = 100000.0,
      ),
      provider = ProfileDto(id = "u1", fullName = "Penyedia Stand Kota"),
    )
    val packagingOffer = OfferWithProvider(
      offer = PartnerOfferDto(
        id = "2",
        ownerId = "u2",
        title = "Kemasan Kardus Custom",
        category = "packaging",
        description = "Cetak kemasan makanan",
        city = "Bandung",
        province = "Jawa Barat",
        serviceMode = "online",
        pricingType = "negotiable",
      ),
      provider = ProfileDto(id = "u2", fullName = "Mitra Kemas"),
    )

    val state = ExploreUiState(
      offers = listOf(standOffer, packagingOffer),
      searchQuery = "kampus",
      cityFilter = "Semarang",
      selectedCategory = OfferCategory.PROMOTION,
    )

    assertEquals(1, state.filteredOffers.size)
    assertEquals("1", state.filteredOffers.first().offer.id)
    assertEquals(listOf("Semarang", "Bandung"), state.quickCityChips)
  }

  @Test
  fun exploreUiStateFiltersByIndustryPresetAndCustomIndustry() {
    val foodPackaging = OfferWithProvider(
      offer = PartnerOfferDto(
        id = "10",
        ownerId = "u1",
        title = "Kemasan Ramah Lingkungan",
        category = "packaging",
        description = "Cocok untuk usaha kuliner dan bakery",
        city = "Yogyakarta",
      ),
    )
    val textileSupply = OfferWithProvider(
      offer = PartnerOfferDto(
        id = "11",
        ownerId = "u2",
        title = "Suplai Kain Katun",
        category = "raw_material",
        description = "Bahan baku konveksi dan fashion muslim",
        city = "Solo",
      ),
    )

    val presetState = ExploreUiState(
      offers = listOf(foodPackaging, textileSupply),
      selectedIndustryId = IndustryPreset.FASHION.id,
    )
    assertTrue(presetState.hasActiveFilters)
    assertEquals(listOf("11"), presetState.filteredOffers.map { it.offer.id })

    val customIndustryState = ExploreUiState(
      offers = listOf(foodPackaging, textileSupply),
      industryQuery = "bakery",
      selectedCategory = OfferCategory.PACKAGING,
    )
    assertEquals(listOf("10"), customIndustryState.filteredOffers.map { it.offer.id })
  }

  @Test
  fun postgrestSanitizerAndSearchCriteriaCombinePresetAndCustomTerms() {
    val sanitized = PostgrestSearchSanitizer.sanitizeTerm("kopi, %arabika_ (semarang);")
    assertEquals("kopi arabika semarang", sanitized)

    val criteria = OfferSearchCriteria(
      category = OfferCategory.RAW_MATERIAL,
      selectedIndustryId = IndustryPreset.COFFEE.id,
      industryQuery = "roastery",
    )
    val terms = criteria.effectiveIndustryTerms()
    assertTrue(criteria.hasServerFilters)
    assertTrue(terms.contains("kopi"))
    assertTrue(terms.contains("roastery"))

    val emptyCriteria = OfferSearchCriteria()
    assertFalse(emptyCriteria.hasServerFilters)
    assertTrue(emptyCriteria.effectiveIndustryTerms().isEmpty())
  }

  @Test
  fun nlSearchPlanParserParsesStructuredJsonAndBuildsSqlPreview() {
    val rawJson = """
      {
        "keywords": "kopi",
        "cityOrProvince": "Semarang",
        "category": "promotion",
        "serviceMode": "offline",
        "pricingType": null,
        "maxPrice": 300000,
        "onlyFavorites": false,
        "explanation": "Menampilkan penawaran promosi offline di Semarang hingga Rp 300.000."
      }
    """.trimIndent()

    val plan = NlSearchPlanParser.parse("Promosi kopi offline di Semarang max 300rb", rawJson)
    assertEquals("kopi", plan.keywords)
    assertEquals("Semarang", plan.cityOrProvince)
    assertEquals(OfferCategory.PROMOTION, plan.category)
    assertEquals(ServiceMode.OFFLINE, plan.serviceMode)
    assertNull(plan.pricingType)
    assertEquals(300000.0, plan.maxPrice ?: 0.0, 0.01)
    assertTrue(plan.sqlQueryPreview.contains("SELECT * FROM partner_offers"))
    assertTrue(plan.sqlQueryPreview.contains("category = 'promotion'"))
  }

  @Test
  fun nlSearchPlanParserIgnoresUnknownEnumValuesSafely() {
    val rawJson = """
      {
        "category": "invalid_cat",
        "serviceMode": "telepathy",
        "pricingType": "unknown",
        "maxPrice": 0,
        "onlyFavorites": true,
        "explanation": "Menampilkan penawaran favorit."
      }
    """.trimIndent()

    val plan = NlSearchPlanParser.parse("Favorit saya", rawJson)
    assertNull(plan.category)
    assertNull(plan.serviceMode)
    assertNull(plan.pricingType)
    assertNull(plan.maxPrice)
    assertTrue(plan.onlyFavorites)
  }

  @Test
  fun activityUiStateCountsAndFiltersPendingApprovedRejected() {
    assertEquals(RequestStatus.ACCEPTED, RequestStatus.fromDb("approved"))
    assertEquals(RequestStatus.ACCEPTED, RequestStatus.fromDb("ACCEPTED"))

    fun req(id: String, status: String) = RequestWithDetails(
      request = PartnershipRequestDto(
        id = id,
        businessId = "b1",
        offerId = "o1",
        requesterId = "u1",
        message = "Pengajuan kemitraan",
        status = status,
      ),
    )

    val sentList = listOf(
      req("r1", "pending"),
      req("r2", "accepted"),
      req("r3", "approved"),
      req("r4", "rejected"),
    )
    val state = ActivityUiState(
      selectedSegment = ActivitySegment.SENT,
      selectedStatusFilter = PartnershipRequestStatusFilter.ALL,
      sentRequests = sentList,
    )

    assertEquals(1, state.pendingCount)
    assertEquals(2, state.approvedCount)
    assertEquals(1, state.rejectedCount)
    assertEquals(4, state.displayedRequests.size)

    val approvedOnly = state.copy(selectedStatusFilter = PartnershipRequestStatusFilter.APPROVED)
    assertEquals(listOf("r2", "r3"), approvedOnly.displayedRequests.map { it.request.id })

    val rejectedOnly = state.copy(selectedStatusFilter = PartnershipRequestStatusFilter.REJECTED)
    assertEquals(listOf("r4"), rejectedOnly.displayedRequests.map { it.request.id })
  }

  @Test
  fun mentionHelperExtractsAppliesFiltersAndFindsRanges() {
    assertEquals("", com.example.data.model.MentionHelper.extractActiveMentionQuery("@"))
    assertEquals("budi", com.example.data.model.MentionHelper.extractActiveMentionQuery("Halo @budi"))
    assertNull(com.example.data.model.MentionHelper.extractActiveMentionQuery("email@domain.com"))

    val applied = com.example.data.model.MentionHelper.applyMention("Halo @bu", "Budi Santoso")
    assertEquals("Halo @Budi Santoso ", applied)

    val ids = com.example.data.model.MentionHelper.filterValidMentionIds(
      text = "Halo @Budi Santoso tolong cek dokumen",
      trackedMentions = mapOf("Budi Santoso" to "u-1", "Sari" to "u-2"),
    )
    assertEquals(listOf("u-1"), ids)

    val ranges = com.example.data.model.MentionHelper.findMentionRanges(
      text = "Halo @Budi Santoso dan @Rina!",
      knownNames = listOf("Budi Santoso"),
    )
    assertEquals(listOf(5..17), ranges)
  }

  @Test
  fun formatFileSizeFormatsBytesKilobytesAndMegabytes() {
    assertEquals("", Formatters.formatFileSize(null))
    assertEquals("", Formatters.formatFileSize(0L))
    assertEquals("512 B", Formatters.formatFileSize(512L))
    assertEquals("2 KB", Formatters.formatFileSize(2048L))
    assertTrue(Formatters.formatFileSize(1_572_864L).endsWith("MB"))
  }
}
