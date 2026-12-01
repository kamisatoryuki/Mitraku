package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.AccountType
import com.example.data.model.BusinessDto
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.data.model.PartnerOfferDto
import com.example.ui.components.AvatarBadge
import com.example.ui.components.CategoryPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.ImagePickerSection
import com.example.ui.components.LabeledTextField
import com.example.ui.components.LoadingSkeletonList
import com.example.ui.components.SeventBackTopBar
import com.example.ui.components.SeventMainTopBar
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.components.SeventSecondaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.ProfileUiState

@Composable
fun ProfileScreen(
  uiState: ProfileUiState,
  userEmail: String?,
  onRefresh: () -> Unit,
  onEditProfile: () -> Unit,
  onCreateBusiness: () -> Unit,
  onEditBusiness: (String) -> Unit,
  onCreateOffer: () -> Unit,
  onEditOffer: (String) -> Unit,
  onToggleOfferActive: (String, Boolean) -> Unit,
  onSignOut: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showSignOutConfirm by remember { mutableStateOf(false) }

  if (showSignOutConfirm) {
    AlertDialog(
      onDismissRequest = { showSignOutConfirm = false },
      title = { Text("Keluar dari akun?", style = MaterialTheme.typography.titleMedium) },
      text = {
        Text(
          "Anda perlu masuk kembali untuk mengakses usaha, penawaran, dan pengajuan kerja sama.",
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showSignOutConfirm = false
            onSignOut()
          },
          modifier = Modifier.testTag("confirm_sign_out_button"),
        ) {
          Text("Keluar", color = StatusDanger)
        }
      },
      dismissButton = {
        TextButton(onClick = { showSignOutConfirm = false }) {
          Text("Batal", color = TextSecondary)
        }
      },
      containerColor = SurfaceCard,
    )
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(AppBackground),
  ) {
    SeventMainTopBar(
      title = "Profil",
      actions = {
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("profile_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = "Muat ulang profil",
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
    )

    LazyColumn(
      contentPadding = PaddingValues(bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(DesignSpacing.Lg),
      modifier = Modifier.fillMaxSize(),
    ) {
      if (uiState.errorMessage != null) {
        item {
          Box(modifier = Modifier.padding(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Sm)) {
            ErrorBannerCard(
              message = uiState.errorMessage,
              onRetry = onRefresh,
            )
          }
        }
      }

      if (uiState.isLoading && uiState.profile == null) {
        item {
          Box(modifier = Modifier.padding(horizontal = DesignSpacing.Lg)) {
            LoadingSkeletonList(count = 2)
          }
        }
      } else {
        // Full-width crisp profile header sheet instead of boxed card
        item {
          val profile = uiState.profile
          val displayName = profile?.fullName?.takeIf { it.isNotBlank() } ?: "Pengguna Mitraku"
          val accountType = AccountType.fromDb(profile?.accountType)

          Surface(
            color = SurfaceCard,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column {
              Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  AvatarBadge(
                    name = displayName,
                    sizeDp = 52,
                    imageUrl = profile?.avatarUrl,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = displayName,
                      style = MaterialTheme.typography.titleMedium,
                      color = TextPrimary,
                    )
                    if (!userEmail.isNullOrBlank()) {
                      Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                      )
                    }
                    Spacer(modifier = Modifier.height(DesignSpacing.Sm))
                    Surface(
                      shape = RoundedCornerShape(DesignRadius.Chip),
                      color = BrandBlueSoft,
                      border = BorderStroke(1.dp, BrandBlueBorder),
                    ) {
                      Text(
                        text = accountType.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrandBlue,
                        modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Xs),
                      )
                    }
                  }
                  IconButton(
                    onClick = onEditProfile,
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .testTag("edit_profile_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Edit,
                      contentDescription = "Edit profil",
                      tint = BrandBlue,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }

                if (profile?.city != null || profile?.province != null) {
                  Spacer(modifier = Modifier.height(DesignSpacing.Md))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      contentAlignment = Alignment.CenterStart,
                      modifier = Modifier.width(24.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    Text(
                      text = Formatters.formatLocation(profile.city, profile.province),
                      style = MaterialTheme.typography.bodyMedium,
                      color = TextSecondary,
                    )
                  }
                }

                if (!profile?.bio.isNullOrBlank()) {
                  Spacer(modifier = Modifier.height(DesignSpacing.Sm))
                  Text(
                    text = profile!!.bio!!,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                  )
                }
              }
              HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
            }
          }
        }
      }

      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignSpacing.Lg),
        ) {
          Text(
            text = "Usaha Saya",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          TextButton(
            onClick = onCreateBusiness,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("profile_add_business_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Add,
              contentDescription = null,
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(DesignSpacing.Xs))
            Text("Tambah usaha", color = BrandBlue)
          }
        }
      }

      if (uiState.myBusinesses.isEmpty()) {
        item {
          Box(modifier = Modifier.padding(horizontal = DesignSpacing.Lg)) {
            EmptyStateCard(
              icon = Icons.Outlined.Storefront,
              title = "Belum ada profil usaha",
              description =
                "Tambahkan profil UMKM Anda agar dapat memilih usaha saat mengajukan kerja sama",
              actionLabel = "Tambah profil usaha",
              onAction = onCreateBusiness,
            )
          }
        }
      } else {
        // Grouped list container with hairline dividers instead of separate repetitive cards
        item {
          Surface(
            shape = RoundedCornerShape(DesignRadius.Card),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = DesignSpacing.Lg),
          ) {
            Column {
              uiState.myBusinesses.forEachIndexed { index, biz ->
                OwnedBusinessRow(
                  business = biz,
                  onClick = { onEditBusiness(biz.id) },
                )
                if (index < uiState.myBusinesses.lastIndex) {
                  HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
                }
              }
            }
          }
        }
      }

      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = DesignSpacing.Lg),
        ) {
          Text(
            text = "Penawaran Saya",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          TextButton(
            onClick = onCreateOffer,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("profile_add_offer_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Add,
              contentDescription = null,
              tint = BrandBlue,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(DesignSpacing.Xs))
            Text("Buat penawaran", color = BrandBlue)
          }
        }
      }

      if (uiState.myOffers.isEmpty()) {
        item {
          Box(modifier = Modifier.padding(horizontal = DesignSpacing.Lg)) {
            EmptyStateCard(
              icon = Icons.Outlined.WorkOutline,
              title = "Belum ada penawaran",
              description =
                "Publikasikan layanan, stand promosi, kemasan, atau pasokan yang Anda tawarkan",
              actionLabel = "Buat penawaran",
              onAction = onCreateOffer,
            )
          }
        }
      } else {
        items(
          items = uiState.myOffers,
          key = { "offer_${it.id}" },
        ) { offer ->
          Box(modifier = Modifier.padding(horizontal = DesignSpacing.Lg)) {
            OwnedOfferCard(
              offer = offer,
              onEdit = { onEditOffer(offer.id) },
              onToggleActive = { next -> onToggleOfferActive(offer.id, next) },
            )
          }
        }
      }

      item {
        Column(modifier = Modifier.padding(horizontal = DesignSpacing.Lg)) {
          Spacer(modifier = Modifier.height(DesignSpacing.Xs))
          SeventSecondaryButton(
            text = "Keluar dari akun",
            onClick = { showSignOutConfirm = true },
            isDestructive = true,
            modifier = Modifier.fillMaxWidth(),
            testTag = "profile_sign_out_button",
          )
          Spacer(modifier = Modifier.height(DesignSpacing.Lg))
        }
      }
    }
  }
}

@Composable
private fun OwnedBusinessRow(
  business: BusinessDto,
  onClick: () -> Unit,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .padding(DesignSpacing.Lg)
      .testTag("owned_business_${business.id}"),
  ) {
    AvatarBadge(
      name = business.name,
      sizeDp = 42,
      imageUrl = business.logoUrl,
    )
    Column(modifier = Modifier.weight(1f)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
      ) {
        Text(
          text = business.name,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
        )
        if (!business.isActive) {
          Surface(shape = RoundedCornerShape(DesignRadius.Chip), color = SurfaceElevated) {
            Text(
              text = "Nonaktif",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
              modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = 2.dp),
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(DesignSpacing.Xs))
      Text(
        text = "${business.category} · ${Formatters.formatLocation(business.city, business.province)}",
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
      )
    }
    Icon(
      imageVector = Icons.Outlined.Edit,
      contentDescription = "Edit usaha",
      tint = BrandBlue,
      modifier = Modifier.size(18.dp),
    )
  }
}

@Composable
private fun OwnedOfferCard(
  offer: PartnerOfferDto,
  onEdit: () -> Unit,
  onToggleActive: (Boolean) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(DesignRadius.Card))
      .clickable(onClick = onEdit)
      .testTag("owned_offer_${offer.id}"),
  ) {
    Column {
      if (!offer.imageUrl.isNullOrBlank()) {
        AsyncImage(
          model = offer.imageUrl,
          contentDescription = offer.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(112.dp)
            .background(SurfaceElevated),
        )
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
      }
      Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          CategoryPill(category = OfferCategory.fromDb(offer.category))
          Text(
            text = Formatters.formatOfferPrice(offer),
            style = MonoPriceStyle,
            color = BrandBlue,
          )
        }
        Spacer(modifier = Modifier.height(DesignSpacing.Sm))
        Text(
          text = offer.title,
          style = MaterialTheme.typography.titleSmall,
          color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(DesignSpacing.Xs))
        Text(
          text = Formatters.formatLocation(offer.city, offer.province),
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
        )
        Spacer(modifier = Modifier.height(DesignSpacing.Md))
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
        Spacer(modifier = Modifier.height(DesignSpacing.Sm))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = if (offer.isActive) "Status: Aktif" else "Status: Nonaktif",
            style = MaterialTheme.typography.labelMedium,
            color = if (offer.isActive) BrandBlue else TextMuted,
          )
          Switch(
            checked = offer.isActive,
            onCheckedChange = onToggleActive,
            colors = SwitchDefaults.colors(
              checkedTrackColor = BrandBlue,
              checkedThumbColor = SurfaceCard,
              uncheckedTrackColor = SurfaceElevated,
              uncheckedThumbColor = TextMuted,
            ),
            modifier = Modifier.testTag("toggle_offer_active_${offer.id}"),
          )
        }
      }
    }
  }
}

@Composable
fun ProfileEditScreen(
  uiState: ProfileUiState,
  onBack: () -> Unit,
  onPickAvatar: (Uri, onUploaded: (String) -> Unit) -> Unit,
  onSave: (
    fullName: String,
    accountType: String,
    bio: String,
    city: String,
    province: String,
    avatarUrl: String,
  ) -> Unit,
) {
  var initialized by rememberSaveable { mutableStateOf(false) }
  var fullName by rememberSaveable { mutableStateOf("") }
  var accountTypeDb by rememberSaveable { mutableStateOf(AccountType.BOTH.dbValue) }
  var bio by rememberSaveable { mutableStateOf("") }
  var city by rememberSaveable { mutableStateOf("") }
  var province by rememberSaveable { mutableStateOf("") }
  var avatarUrl by rememberSaveable { mutableStateOf("") }

  LaunchedEffect(uiState.profile?.id) {
    val profile = uiState.profile
    if (profile != null && !initialized) {
      fullName = profile.fullName
      accountTypeDb = profile.accountType
      bio = profile.bio.orEmpty()
      city = profile.city.orEmpty()
      province = profile.province.orEmpty()
      avatarUrl = profile.avatarUrl.orEmpty()
      initialized = true
    }
  }

  val focusManager = LocalFocusManager.current

  Scaffold(
    containerColor = AppBackground,
    topBar = {
      SeventBackTopBar(
        title = "Edit Profil",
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
              text = if (uiState.isSaving) "Menyimpan" else "Simpan perubahan",
              onClick = {
                focusManager.clearFocus()
                onSave(fullName, accountTypeDb, bio, city, province, avatarUrl)
              },
              isLoading = uiState.isSaving,
              enabled = !uiState.isUploadingAvatar,
              modifier = Modifier.fillMaxWidth(),
              testTag = "profile_edit_save_button",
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
          ImagePickerSection(
            label = "Foto profil (opsional)",
            imageUrl = avatarUrl,
            onImageUrlChange = { avatarUrl = it },
            isUploading = uiState.isUploadingAvatar,
            onPhotoPicked = { uri ->
              onPickAvatar(uri) { uploadedUrl -> avatarUrl = uploadedUrl }
            },
            testTagPrefix = "profile_avatar",
          )

          LabeledTextField(
            label = "Nama lengkap",
            value = fullName,
            onValueChange = { fullName = it },
            placeholder = "Nama Anda atau nama penyedia",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            testTag = "profile_edit_name_input",
          )

          Row(horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md)) {
            LabeledTextField(
              label = "Kota / Kabupaten",
              value = city,
              onValueChange = { city = it },
              placeholder = "Semarang",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              modifier = Modifier.weight(1f),
              testTag = "profile_edit_city_input",
            )
            LabeledTextField(
              label = "Provinsi",
              value = province,
              onValueChange = { province = it },
              placeholder = "Jawa Tengah",
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
              modifier = Modifier.weight(1f),
              testTag = "profile_edit_province_input",
            )
          }

          LabeledTextField(
            label = "Bio singkat",
            value = bio,
            onValueChange = { bio = it },
            placeholder = "Ceritakan latar belakang usaha atau layanan Anda",
            singleLine = false,
            minLines = 3,
            maxLines = 5,
            testTag = "profile_edit_bio_input",
          )

          Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
            Text(
              text = "Peran di aplikasi",
              style = MaterialTheme.typography.labelMedium,
              color = TextPrimary,
            )
            AccountType.entries.forEach { type ->
              val selected = accountTypeDb == type.dbValue
              Surface(
                shape = RoundedCornerShape(DesignRadius.Control),
                color = if (selected) BrandBlueSoft else AppBackground,
                border = BorderStroke(1.dp, if (selected) BrandBlueBorder else BorderSubtle),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(DesignRadius.Control))
                  .clickable { accountTypeDb = type.dbValue },
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Sm),
                ) {
                  RadioButton(
                    selected = selected,
                    onClick = { accountTypeDb = type.dbValue },
                    colors = RadioButtonDefaults.colors(selectedColor = BrandBlue),
                  )
                  Text(
                    text = type.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}
