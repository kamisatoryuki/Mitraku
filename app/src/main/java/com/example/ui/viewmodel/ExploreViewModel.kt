package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.IndustryPreset
import com.example.data.model.NlSearchQueryPlan
import com.example.data.model.OfferCategory
import com.example.data.model.OfferSearchCriteria
import com.example.data.model.OfferWithProvider
import com.example.data.model.PricingType
import com.example.data.model.ServiceMode
import com.example.data.repository.AuthRepository
import com.example.data.repository.OfferRepository
import com.example.data.repository.SeventAiRepository
import com.example.data.repository.SupabaseErrorMapper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExploreUiState(
  val offers: List<OfferWithProvider> = emptyList(),
  val searchQuery: String = "",
  val industryQuery: String = "",
  val selectedIndustryId: String? = null,
  val cityFilter: String = "",
  val selectedCategory: OfferCategory? = null,
  val selectedServiceMode: ServiceMode? = null,
  val selectedPricingType: PricingType? = null,
  val onlyFavorites: Boolean = false,
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val actionError: String? = null,
  // PostgREST category & industry search
  val isPostgrestSearching: Boolean = false,
  val postgrestSearchError: String? = null,
  val postgrestSearchResults: List<OfferWithProvider>? = null,
  // AI NL2SQL Search
  val nlQueryInput: String = "",
  val isAiSearching: Boolean = false,
  val aiSearchError: String? = null,
  val activeAiPlan: NlSearchQueryPlan? = null,
  val aiOffersResult: List<OfferWithProvider>? = null,
) {
  val quickCityChips: List<String>
    get() =
      offers
        .mapNotNull { it.offer.city?.trim()?.takeIf { c -> c.isNotEmpty() } }
        .groupingBy { it }
        .eachCount()
        .entries
        .sortedByDescending { it.value }
        .map { it.key }
        .take(6)

  val hasActiveFilters: Boolean
    get() =
      activeAiPlan != null ||
        searchQuery.isNotBlank() ||
        industryQuery.isNotBlank() ||
        selectedIndustryId != null ||
        cityFilter.isNotBlank() ||
        selectedCategory != null ||
        selectedServiceMode != null ||
        selectedPricingType != null ||
        onlyFavorites

  fun toSearchCriteria(): OfferSearchCriteria =
    OfferSearchCriteria(
      category = selectedCategory,
      selectedIndustryId = selectedIndustryId,
      industryQuery = industryQuery,
      keywordQuery = searchQuery,
      cityOrProvince = cityFilter,
      serviceMode = selectedServiceMode,
      pricingType = selectedPricingType,
      onlyFavorites = onlyFavorites,
    )

  val filteredOffers: List<OfferWithProvider>
    get() {
      if (activeAiPlan != null && aiOffersResult != null) {
        return aiOffersResult.filter { item -> !onlyFavorites || item.isFavorite }
      }
      if (postgrestSearchResults != null) {
        return postgrestSearchResults.filter { item -> !onlyFavorites || item.isFavorite }
      }

      val industryTerms = toSearchCriteria().effectiveIndustryTerms().map { it.lowercase() }

      return offers.filter { item ->
        val offer = item.offer
        val query = searchQuery.trim().lowercase()
        val matchesQuery =
          query.isEmpty() ||
            offer.title.lowercase().contains(query) ||
            offer.description.lowercase().contains(query) ||
            (offer.serviceArea?.lowercase()?.contains(query) == true) ||
            (item.provider?.fullName?.lowercase()?.contains(query) == true)

        val matchesIndustry =
          industryTerms.isEmpty() ||
            industryTerms.any { term ->
              offer.title.lowercase().contains(term) ||
                offer.description.lowercase().contains(term) ||
                (offer.serviceArea?.lowercase()?.contains(term) == true)
            }

        val city = cityFilter.trim().lowercase()
        val matchesCity =
          city.isEmpty() ||
            (offer.city?.lowercase()?.contains(city) == true) ||
            (offer.province?.lowercase()?.contains(city) == true) ||
            (offer.serviceArea?.lowercase()?.contains(city) == true)

        val matchesCategory =
          selectedCategory == null || offer.category == selectedCategory.dbValue

        val matchesMode =
          selectedServiceMode == null || offer.serviceMode == selectedServiceMode.dbValue

        val matchesPricing =
          selectedPricingType == null || offer.pricingType == selectedPricingType.dbValue

        val matchesFav = !onlyFavorites || item.isFavorite

        matchesQuery &&
          matchesIndustry &&
          matchesCity &&
          matchesCategory &&
          matchesMode &&
          matchesPricing &&
          matchesFav
      }
    }
}

class ExploreViewModel(
  private val offerRepository: OfferRepository = AppContainer.offerRepository,
  private val authRepository: AuthRepository = AppContainer.authRepository,
  private val aiRepository: SeventAiRepository = AppContainer.aiRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(ExploreUiState())
  val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

  private var postgrestSearchJob: Job? = null

  fun loadOffers() {
    val currentUserId = authRepository.currentUserId()
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, errorMessage = null) }
      offerRepository
        .getActiveOffersWithProviders(currentUserId)
        .onSuccess { list ->
          _uiState.update {
            it.copy(
              offers = list,
              isLoading = false,
              errorMessage = null,
            )
          }
          val activePlan = _uiState.value.activeAiPlan
          if (activePlan != null) {
            offerRepository.queryOffersWithNlPlan(activePlan, currentUserId).onSuccess { aiList ->
              _uiState.update { it.copy(aiOffersResult = aiList) }
            }
          } else if (_uiState.value.toSearchCriteria().hasServerFilters) {
            executePostgrestSearch(debounceMs = 0L, forceFetch = true)
          }
        }
        .onFailure { error ->
          _uiState.update {
            it.copy(
              isLoading = false,
              errorMessage = SupabaseErrorMapper.toUserMessage(error, "Gagal memuat penawaran."),
            )
          }
        }
    }
  }

  fun executePostgrestSearch(
    debounceMs: Long = 0L,
    forceFetch: Boolean = false,
  ) {
    postgrestSearchJob?.cancel()
    val criteria = _uiState.value.toSearchCriteria()
    if (!criteria.hasServerFilters && !forceFetch) {
      _uiState.update {
        it.copy(
          isPostgrestSearching = false,
          postgrestSearchError = null,
          postgrestSearchResults = null,
        )
      }
      return
    }

    val currentUserId = authRepository.currentUserId()
    postgrestSearchJob = viewModelScope.launch {
      if (debounceMs > 0L) {
        delay(debounceMs)
      }
      _uiState.update { it.copy(isPostgrestSearching = true, postgrestSearchError = null) }
      offerRepository
        .searchOffersByCategoryOrIndustry(criteria, currentUserId)
        .onSuccess { results ->
          _uiState.update {
            it.copy(
              isPostgrestSearching = false,
              postgrestSearchError = null,
              postgrestSearchResults = results,
            )
          }
        }
        .onFailure { error ->
          if (error is CancellationException) throw error
          _uiState.update {
            it.copy(
              isPostgrestSearching = false,
              postgrestSearchError =
                SupabaseErrorMapper.toUserMessage(
                  error,
                  "Gagal mencari penawaran di server. Coba lagi.",
                ),
            )
          }
        }
    }
  }

  fun updateNlQueryInput(text: String) {
    _uiState.update { it.copy(nlQueryInput = text, aiSearchError = null) }
  }

  fun runAiNlSearch(overrideQuery: String? = null) {
    val prompt = (overrideQuery ?: _uiState.value.nlQueryInput).trim()
    if (prompt.isEmpty()) {
      _uiState.update { it.copy(aiSearchError = "Tulis kebutuhan mitra yang ingin dicari.") }
      return
    }
    if (overrideQuery != null) {
      _uiState.update { it.copy(nlQueryInput = overrideQuery) }
    }
    postgrestSearchJob?.cancel()
    val currentUserId = authRepository.currentUserId()
    viewModelScope.launch {
      _uiState.update { it.copy(isAiSearching = true, aiSearchError = null) }
      try {
        val plan = aiRepository.parseNaturalLanguageSearch(prompt).getOrThrow()
        val queryResult = offerRepository.queryOffersWithNlPlan(plan, currentUserId).getOrThrow()
        _uiState.update {
          it.copy(
            isAiSearching = false,
            aiSearchError = null,
            activeAiPlan = plan,
            aiOffersResult = queryResult,
            postgrestSearchResults = null,
            postgrestSearchError = null,
            searchQuery = plan.keywords,
            industryQuery = "",
            selectedIndustryId = null,
            cityFilter = plan.cityOrProvince,
            selectedCategory = plan.category,
            selectedServiceMode = plan.serviceMode,
            selectedPricingType = plan.pricingType,
            onlyFavorites = plan.onlyFavorites,
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isAiSearching = false,
            aiSearchError =
              SupabaseErrorMapper.toUserMessage(
                e,
                e.localizedMessage ?: "Pencarian AI gagal dijalankan. Coba lagi.",
              ),
          )
        }
      }
    }
  }

  fun clearAiSearch() {
    postgrestSearchJob?.cancel()
    _uiState.update {
      it.copy(
        nlQueryInput = "",
        aiSearchError = null,
        activeAiPlan = null,
        aiOffersResult = null,
        searchQuery = "",
        industryQuery = "",
        selectedIndustryId = null,
        cityFilter = "",
        selectedCategory = null,
        selectedServiceMode = null,
        selectedPricingType = null,
        onlyFavorites = false,
        isPostgrestSearching = false,
        postgrestSearchError = null,
        postgrestSearchResults = null,
      )
    }
  }

  fun updateSearchQuery(query: String) {
    _uiState.update {
      it.copy(
        searchQuery = query,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 350L)
  }

  fun updateIndustryQuery(industry: String) {
    _uiState.update {
      it.copy(
        industryQuery = industry,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 350L)
  }

  fun selectIndustryPreset(preset: IndustryPreset) {
    _uiState.update { state ->
      val nextId = if (state.selectedIndustryId == preset.id) null else preset.id
      state.copy(
        selectedIndustryId = nextId,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 0L)
  }

  fun updateCityFilter(city: String) {
    _uiState.update {
      it.copy(
        cityFilter = city,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 350L)
  }

  fun selectCityChip(city: String) {
    _uiState.update { state ->
      val next = if (state.cityFilter.equals(city, ignoreCase = true)) "" else city
      state.copy(
        cityFilter = next,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 0L)
  }

  fun selectCategory(category: OfferCategory?) {
    _uiState.update { state ->
      val nextCategory =
        when {
          category == null -> null
          state.selectedCategory == category -> null
          else -> category
        }
      state.copy(
        selectedCategory = nextCategory,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 0L)
  }

  fun setCategoryDirect(category: OfferCategory?) {
    _uiState.update {
      it.copy(
        selectedCategory = category,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 0L)
  }

  fun selectServiceMode(mode: ServiceMode?) {
    _uiState.update { state ->
      state.copy(
        selectedServiceMode = if (state.selectedServiceMode == mode) null else mode,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 0L)
  }

  fun selectPricingType(pricing: PricingType?) {
    _uiState.update { state ->
      state.copy(
        selectedPricingType = if (state.selectedPricingType == pricing) null else pricing,
        activeAiPlan = null,
        aiOffersResult = null,
        postgrestSearchError = null,
      )
    }
    executePostgrestSearch(debounceMs = 0L)
  }

  fun toggleOnlyFavorites() {
    _uiState.update { it.copy(onlyFavorites = !it.onlyFavorites) }
  }

  fun clearFilters() {
    clearAiSearch()
  }

  fun toggleFavorite(offerId: String) {
    val userId = authRepository.currentUserId() ?: return
    val current =
      _uiState.value.offers.firstOrNull { it.offer.id == offerId }
        ?: _uiState.value.postgrestSearchResults?.firstOrNull { it.offer.id == offerId }
        ?: _uiState.value.aiOffersResult?.firstOrNull { it.offer.id == offerId }
        ?: return
    val currentlyFav = current.isFavorite

    _uiState.update { state ->
      state.copy(
        offers =
          state.offers.map { item ->
            if (item.offer.id == offerId) item.copy(isFavorite = !currentlyFav) else item
          },
        postgrestSearchResults =
          state.postgrestSearchResults?.map { item ->
            if (item.offer.id == offerId) item.copy(isFavorite = !currentlyFav) else item
          },
        aiOffersResult =
          state.aiOffersResult?.map { item ->
            if (item.offer.id == offerId) item.copy(isFavorite = !currentlyFav) else item
          },
      )
    }
    viewModelScope.launch {
      offerRepository.toggleFavorite(userId, offerId, currentlyFav).onFailure { error ->
        _uiState.update { state ->
          state.copy(
            offers =
              state.offers.map { item ->
                if (item.offer.id == offerId) item.copy(isFavorite = currentlyFav) else item
              },
            postgrestSearchResults =
              state.postgrestSearchResults?.map { item ->
                if (item.offer.id == offerId) item.copy(isFavorite = currentlyFav) else item
              },
            aiOffersResult =
              state.aiOffersResult?.map { item ->
                if (item.offer.id == offerId) item.copy(isFavorite = currentlyFav) else item
              },
            actionError = SupabaseErrorMapper.toUserMessage(error, "Gagal memperbarui favorit."),
          )
        }
      }
    }
  }

  fun clearActionError() {
    _uiState.update { it.copy(actionError = null) }
  }
}
