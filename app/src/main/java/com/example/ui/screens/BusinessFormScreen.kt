package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.ImagePickerSection
import com.example.ui.components.LabeledTextField
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.SeventBackTopBar
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.BusinessFormUiState

@Composable
fun BusinessFormScreen(
  businessId: String?,
  uiState: BusinessFormUiState,
  onBack: () -> Unit,
  onPickLogo: (Uri, onUploaded: (String) -> Unit) -> Unit,
  onSave: (
    name: String,
    category: String,
    description: String,
    address: String,
    city: String,
    province: String,
    logoUrl: String,
    isActive: Boolean,
  ) -> Unit,
) {
  val isEditing = businessId != null
  var initialized by rememberSaveable(businessId) { mutableStateOf(false) }

  var name by rememberSaveable(businessId) { mutableStateOf("") }
  var category by rememberSaveable(businessId) { mutableStateOf("") }
  var description by rememberSaveable(businessId) { mutableStateOf("") }
  var address by rememberSaveable(businessId) { mutableStateOf("") }
  var city by rememberSaveable(businessId) { mutableStateOf("") }
  var province by rememberSaveable(businessId) { mutableStateOf("") }
  var logoUrl by rememberSaveable(businessId) { mutableStateOf("") }
  var isActive by rememberSaveable(businessId) { mutableStateOf(true) }

  LaunchedEffect(uiState.existingBusiness?.id) {
    val existing = uiState.existingBusiness
    if (isEditing && existing != null && !initialized) {
      name = existing.name
      category = existing.category
      description = existing.description.orEmpty()
      address = existing.address.orEmpty()
      city = existing.city
      province = existing.province
      logoUrl = existing.logoUrl.orEmpty()
      isActive = existing.isActive
      initialized = true
    }
  }

  val focusManager = LocalFocusManager.current

  Scaffold(
    containerColor = AppBackground,
    topBar = {
      SeventBackTopBar(
        title = if (isEditing) "Edit Profil Usaha" else "Tambah Profil Usaha",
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
              text = if (uiState.isSaving) "Menyimpan" else "Simpan profil usaha",
              onClick = {
                focusManager.clearFocus()
                onSave(name, category, description, address, city, province, logoUrl, isActive)
              },
              isLoading = uiState.isSaving,
              enabled = !uiState.isLoading && !uiState.isUploadingLogo,
              modifier = Modifier.fillMaxWidth(),
              testTag = "business_form_submit_button",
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
              text = "Identitas usaha UMKM",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )

            LabeledTextField(
              label = "Nama usaha",
              value = name,
              onValueChange = { name = it },
              placeholder = "Contoh: Roti Pagi",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              testTag = "business_name_input",
            )

            LabeledTextField(
              label = "Bidang / kategori usaha",
              value = category,
              onValueChange = { category = it },
              placeholder = "Contoh: Kuliner & Bakery, Fashion, Kerajinan",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              testTag = "business_category_input",
            )

            LabeledTextField(
              label = "Deskripsi usaha (opsional)",
              value = description,
              onValueChange = { description = it },
              placeholder = "Ceritakan produk unggulan dan kebutuhan usaha Anda",
              singleLine = false,
              minLines = 3,
              maxLines = 6,
              testTag = "business_description_input",
            )

            ImagePickerSection(
              label = "Logo atau foto usaha (opsional)",
              imageUrl = logoUrl,
              onImageUrlChange = { logoUrl = it },
              isUploading = uiState.isUploadingLogo,
              onPhotoPicked = { uri ->
                onPickLogo(uri) { uploadedUrl -> logoUrl = uploadedUrl }
              },
              testTagPrefix = "business_logo",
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
              text = "Lokasi usaha",
              style = MaterialTheme.typography.titleSmall,
              color = TextPrimary,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md)) {
              LabeledTextField(
                label = "Kota / Kabupaten",
                value = city,
                onValueChange = { city = it },
                placeholder = "Semarang",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f),
                testTag = "business_city_input",
              )
              LabeledTextField(
                label = "Provinsi",
                value = province,
                onValueChange = { province = it },
                placeholder = "Jawa Tengah",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.weight(1f),
                testTag = "business_province_input",
              )
            }

            LabeledTextField(
              label = "Alamat (opsional)",
              value = address,
              onValueChange = { address = it },
              placeholder = "Jalan, nomor, atau kecamatan",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
              testTag = "business_address_input",
            )

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Usaha aktif",
                  style = MaterialTheme.typography.titleSmall,
                  color = TextPrimary,
                )
                Text(
                  text = "Dapat dipilih saat mengajukan kerja sama",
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
                modifier = Modifier.testTag("business_active_switch"),
              )
            }
          }
        }
      }
    }
  }
}
