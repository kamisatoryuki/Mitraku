package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.OfferCategory
import com.example.data.model.PricingType
import com.example.data.model.ServiceMode
import com.example.ui.components.AiAssistButton
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.ImagePickerSection
import com.example.ui.components.LabeledTextField
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.SeventBackTopBar
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.OfferFormUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfferFormScreen(
  offerId: String?,
  uiState: OfferFormUiState,
  onBack: () -> Unit,
  onPickPhoto: (Uri, onUploaded: (String) -> Unit) -> Unit,
  onRefineDescriptionWithAi: (
    title: String,
    category: OfferCategory,
    serviceMode: ServiceMode,
    pricingType: PricingType,
    city: String,
    roughNotes: String,
    onStreamingText: (String) -> Unit,
  ) -> Unit,
  onSave: (
    title: String,
    category: OfferCategory,
    description: String,
    serviceArea: String,
    city: String,
    province: String,
    serviceMode: ServiceMode,
    pricingType: PricingType,
    priceInput: String,
    priceUnit: String,
    imageUrl: String,
    isActive: Boolean,
  ) -> Unit,
) {
  val isEditing = offerId != null
  var initialized by rememberSaveable(offerId) { mutableStateOf(false) }

  var title by rememberSaveable(offerId) { mutableStateOf("") }
  var categoryDb by rememberSaveable(offerId) { mutableStateOf(OfferCategory.PROMOTION.dbValue) }
  var description by rememberSaveable(offerId) { mutableStateOf("") }
  var serviceArea by rememberSaveable(offerId) { mutableStateOf("") }
  var city by rememberSaveable(offerId) { mutableStateOf("") }
  var province by rememberSaveable(offerId) { mutableStateOf("") }
  var serviceModeDb by rememberSaveable(offerId) { mutableStateOf(ServiceMode.OFFLINE.dbValue) }
  var pricingTypeDb by rememberSaveable(offerId) { mutableStateOf(PricingType.NEGOTIABLE.dbValue) }
  var priceInput by rememberSaveable(offerId) { mutableStateOf("") }
  var priceUnit by rememberSaveable(offerId) { mutableStateOf("") }
  var imageUrl by rememberSaveable(offerId) { mutableStateOf("") }
  var isActive by rememberSaveable(offerId) { mutableStateOf(true) }

  LaunchedEffect(uiState.existingOffer?.id) {
    val existing = uiState.existingOffer
    if (isEditing && existing != null && !initialized) {
      title = existing.title
      categoryDb = existing.category
      description = existing.description
      serviceArea = existing.serviceArea.orEmpty()
      city = existing.city.orEmpty()
      province = existing.province.orEmpty()
      serviceModeDb = existing.serviceMode
      pricingTypeDb = existing.pricingType
      priceInput = existing.price?.toLong()?.toString().orEmpty()
      priceUnit = existing.priceUnit.orEmpty()
      imageUrl = existing.imageUrl.orEmpty()
      isActive = existing.isActive
      initialized = true
    }
  }

  val focusManager = LocalFocusManager.current
  val selectedPricing = PricingType.fromDb(pricingTypeDb)

  Scaffold(
    containerColor = AppBackground,
    topBar = {
      SeventBackTopBar(
        title = if (isEditing) "Edit Penawaran" else "Buat Penawaran",
        onBack = onBack,
      )
    },
    bottomBar = {
      Surface(color = SurfaceCard) {
        Column {
          HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .navigationBarsPadding()
              .padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
          ) {
            SeventPrimaryButton(
              text =
                when {
                  uiState.isSaving -> "Menyimpan"
                  isEditing -> "Simpan perubahan"
                  else -> "Publikasikan penawaran"
                },
              onClick = {
                focusManager.clearFocus()
                onSave(
                  title,
                  OfferCategory.fromDb(categoryDb),
                  description,
                  serviceArea,
                  city,
                  province,
                  ServiceMode.fromDb(serviceModeDb),
                  selectedPricing,
                  priceInput,
                  priceUnit,
                  imageUrl,
                  isActive,
                )
              },
              isLoading = uiState.isSaving,
              enabled = !uiState.isLoading && !uiState.isUploadingImage,
              modifier = Modifier.fillMaxWidth(),
              testTag = "offer_form_submit_button",
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(DesignSpacing.Lg),
    ) {
      if (uiState.isLoading) {
        LoadingSkeletonList(count = 2)
      } else {
        if (uiState.errorMessage != null) {
          ErrorBannerCard(message = uiState.errorMessage)
        }

        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
            modifier = Modifier.padding(DesignSpacing.Lg),
          ) {
            Text(
              text = "Informasi utama",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )

            LabeledTextField(
              label = "Judul penawaran",
              value = title,
              onValueChange = { title = it },
              placeholder = "Contoh: Stand Promosi Area Kampus",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              testTag = "offer_title_input",
            )

            Column {
              Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Sm))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
              ) {
                OfferCategory.entries.forEach { cat ->
                  val selected = categoryDb == cat.dbValue
                  FilterChip(
                    selected = selected,
                    onClick = { categoryDb = cat.dbValue },
                    label = { Text(cat.label) },
                    shape = RoundedCornerShape(DesignRadius.Chip),
                    border = FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = selected,
                      borderColor = BorderSubtle,
                      selectedBorderColor = BrandBlueBorder,
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = BrandBlueSoft,
                      selectedLabelColor = BrandBlue,
                      containerColor = AppBackground,
                      labelColor = TextSecondary,
                    ),
                    modifier = Modifier.testTag("offer_category_${cat.dbValue}"),
                  )
                }
              }
            }

            LabeledTextField(
              label = "Deskripsi lengkap",
              value = description,
              onValueChange = { description = it },
              placeholder = "Jelaskan fasilitas, kapasitas, syarat, dan manfaat untuk mitra UMKM",
              singleLine = false,
              minLines = 4,
              maxLines = 8,
              testTag = "offer_description_input",
            )

            AiAssistButton(
              text =
                if (uiState.isGeneratingAiCopy) "Menyusun deskripsi"
                else "Rapikan deskripsi dengan AI",
              isLoading = uiState.isGeneratingAiCopy,
              onClick = {
                focusManager.clearFocus()
                onRefineDescriptionWithAi(
                  title,
                  OfferCategory.fromDb(categoryDb),
                  ServiceMode.fromDb(serviceModeDb),
                  selectedPricing,
                  city,
                  description,
                ) { streamed ->
                  description = streamed
                }
              },
              modifier = Modifier.fillMaxWidth(),
              testTag = "offer_ai_refine_button",
            )

            if (uiState.aiHelperError != null) {
              ErrorBannerCard(message = uiState.aiHelperError)
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
            ImagePickerSection(
              label = "Foto penawaran (opsional)",
              imageUrl = imageUrl,
              onImageUrlChange = { imageUrl = it },
              isUploading = uiState.isUploadingImage,
              onPhotoPicked = { uri ->
                onPickPhoto(uri) { uploadedUrl -> imageUrl = uploadedUrl }
              },
              helperText = "Pilih foto tempat, produk, atau portofolio layanan Anda",
              testTagPrefix = "offer_image",
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
            modifier = Modifier.padding(DesignSpacing.Lg),
          ) {
            Text(
              text = "Lokasi dan mode layanan",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )

            Column {
              Text(
                text = "Mode layanan",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
              )
              Spacer(modifier = Modifier.height(DesignSpacing.Sm))
              Row(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
                ServiceMode.entries.forEach { mode ->
                  val selected = serviceModeDb == mode.dbValue
                  FilterChip(
                    selected = selected,
                    onClick = { serviceModeDb = mode.dbValue },
                    label = { Text(mode.label) },
                    shape = RoundedCornerShape(DesignRadius.Chip),
                    border = FilterChipDefaults.filterChipBorder(
                      enabled = true,
                      selected = selected,
                      borderColor = BorderSubtle,
                      selectedBorderColor = BrandBlueBorder,
                    ),
                    colors = FilterChipDefaults.filterChipColors(
                      selectedContainerColor = BrandBlueSoft,
                      selectedLabelColor = BrandBlue,
                      containerColor = AppBackground,
                      labelColor = TextSecondary,
                    ),
                    modifier = Modifier.testTag("offer_mode_${mode.dbValue}"),
                  )
                }
              }
            }

            LabeledTextField(
              label = "Area jangkauan (opsional)",
              value = serviceArea,
              onValueChange = { serviceArea = it },
              placeholder = "Contoh: Area Tembalang & Sekitarnya",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              testTag = "offer_area_input",
            )

            Row(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md)) {
              LabeledTextField(
                label = "Kota / Kabupaten",
                value = city,
                onValueChange = { city = it },
                placeholder = "Semarang",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f),
                testTag = "offer_city_input",
              )
              LabeledTextField(
                label = "Provinsi",
                value = province,
                onValueChange = { province = it },
                placeholder = "Jawa Tengah",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f),
                testTag = "offer_province_input",
              )
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BorderSubtle),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
            modifier = Modifier.padding(DesignSpacing.Lg),
          ) {
            Text(
              text = "Skema harga",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )

            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
              verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
            ) {
              PricingType.entries.forEach { pricing ->
                val selected = pricingTypeDb == pricing.dbValue
                FilterChip(
                  selected = selected,
                  onClick = { pricingTypeDb = pricing.dbValue },
                  label = { Text(pricing.label) },
                  shape = RoundedCornerShape(DesignRadius.Chip),
                  border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected,
                    borderColor = BorderSubtle,
                    selectedBorderColor = BrandBlueBorder,
                  ),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandBlueSoft,
                    selectedLabelColor = BrandBlue,
                    containerColor = AppBackground,
                    labelColor = TextSecondary,
                  ),
                  modifier = Modifier.testTag("offer_pricing_${pricing.dbValue}"),
                )
              }
            }

            if (selectedPricing == PricingType.FIXED) {
              LabeledTextField(
                label = "Nominal biaya (Rp)",
                value = priceInput,
                onValueChange = { input ->
                  priceInput = input.filter { it.isDigit() }
                },
                placeholder = "Contoh: 250000",
                keyboardOptions = KeyboardOptions(
                  keyboardType = KeyboardType.Number,
                  imeAction = ImeAction.Next,
                ),
                testTag = "offer_price_input",
              )

              LabeledTextField(
                label = "Satuan harga (opsional)",
                value = priceUnit,
                onValueChange = { priceUnit = it },
                placeholder = "Contoh: per hari, per paket, per kg",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                testTag = "offer_price_unit_input",
              )
            } else {
              LabeledTextField(
                label = "Catatan satuan (opsional)",
                value = priceUnit,
                onValueChange = { priceUnit = it },
                placeholder = "Contoh: bagi hasil / sesuai kesepakatan",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                testTag = "offer_price_unit_input",
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Penawaran aktif",
                  style = MaterialTheme.typography.titleSmall,
                  color = TextPrimary,
                )
                Text(
                  text = "Tampil di halaman Jelajah saat aktif",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMuted,
                )
              }
              Switch(
                checked = isActive,
                onCheckedChange = { isActive = it },
                colors = SwitchDefaults.colors(
                  checkedTrackColor = BrandBlue,
                  checkedThumbColor = SurfaceCard,
                  uncheckedTrackColor = SurfaceElevated,
                  uncheckedThumbColor = TextMuted,
                ),
                modifier = Modifier.testTag("offer_active_switch"),
              )
            }
          }
        }
      }
    }
  }
}
