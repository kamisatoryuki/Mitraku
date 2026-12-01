package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Factory
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Formatters
import com.example.data.model.OfferCategory
import com.example.data.model.OfferWithProvider
import com.example.data.model.RequestStatus
import com.example.data.model.ServiceMode
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MonoPriceStyle
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.StatusDangerBg
import com.example.ui.theme.StatusDangerBorder
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusSuccessBg
import com.example.ui.theme.StatusSuccessBorder
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun categoryIcon(category: OfferCategory): ImageVector = when (category) {
  OfferCategory.PROMOTION -> Icons.Outlined.Campaign
  OfferCategory.RAW_MATERIAL -> Icons.Outlined.Warehouse
  OfferCategory.DISTRIBUTION -> Icons.Outlined.LocalShipping
  OfferCategory.BUSINESS_DEVELOPMENT -> Icons.Outlined.TrendingUp
  OfferCategory.PACKAGING -> Icons.Outlined.Inventory2
  OfferCategory.PRODUCTION -> Icons.Outlined.Factory
  OfferCategory.EQUIPMENT -> Icons.Outlined.Build
  OfferCategory.OTHER -> Icons.Outlined.Category
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeventBackTopBar(
  title: String,
  onBack: () -> Unit,
  actions: @Composable () -> Unit = {},
) {
  Column {
    TopAppBar(
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = {
        IconButton(
          onClick = onBack,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("top_bar_back"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Kembali",
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
      },
      actions = { actions() },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
      ),
    )
    HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeventMainTopBar(
  title: String,
  actions: @Composable () -> Unit = {},
) {
  Column {
    TopAppBar(
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      actions = { actions() },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = SurfaceCard,
        titleContentColor = TextPrimary,
      ),
    )
    HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
  }
}

@Composable
fun SeventPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isLoading: Boolean = false,
  testTag: String? = null,
) {
  val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
  Button(
    onClick = onClick,
    enabled = enabled && !isLoading,
    shape = RoundedCornerShape(DesignRadius.Control),
    colors = ButtonDefaults.buttonColors(
      containerColor = BrandBlue,
      contentColor = SurfaceCard,
      disabledContainerColor = SurfaceElevated,
      disabledContentColor = TextMuted,
    ),
    contentPadding = PaddingValues(horizontal = DesignSpacing.Xl, vertical = DesignSpacing.Md),
    modifier = tagMod.heightIn(min = 48.dp),
  ) {
    if (isLoading) {
      CircularProgressIndicator(
        modifier = Modifier.size(16.dp),
        strokeWidth = 2.dp,
        color = SurfaceCard,
      )
      Spacer(modifier = Modifier.width(DesignSpacing.Sm))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun SeventSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  isDestructive: Boolean = false,
  testTag: String? = null,
) {
  val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    shape = RoundedCornerShape(DesignRadius.Control),
    border = BorderStroke(
      width = 1.dp,
      color = if (isDestructive) StatusDangerBorder else BorderStrong,
    ),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = SurfaceCard,
      contentColor = if (isDestructive) StatusDanger else BrandBlue,
    ),
    contentPadding = PaddingValues(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
    modifier = tagMod.heightIn(min = 48.dp),
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun LabeledTextField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
  helperText: String? = null,
  errorText: String? = null,
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else 5,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  trailingIcon: (@Composable () -> Unit)? = null,
  leadingIcon: (@Composable () -> Unit)? = null,
  testTag: String? = null,
) {
  Column(modifier = modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = TextPrimary,
    )
    Spacer(modifier = Modifier.height(6.dp))
    val fieldMod = (if (testTag != null) Modifier.testTag(testTag) else Modifier).fillMaxWidth()
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      placeholder = {
        Text(
          text = placeholder,
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted,
        )
      },
      singleLine = singleLine,
      minLines = minLines,
      maxLines = maxLines,
      isError = errorText != null,
      keyboardOptions = keyboardOptions,
      keyboardActions = keyboardActions,
      visualTransformation = visualTransformation,
      trailingIcon = trailingIcon,
      leadingIcon = leadingIcon,
      shape = RoundedCornerShape(DesignRadius.Control),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = SurfaceCard,
        unfocusedContainerColor = AppBackground,
        errorContainerColor = SurfaceCard,
        focusedBorderColor = BrandBlue,
        unfocusedBorderColor = BorderStrong,
        errorBorderColor = StatusDanger,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
      ),
      modifier = fieldMod,
    )
    if (errorText != null) {
      Spacer(modifier = Modifier.height(DesignSpacing.Xs))
      Text(
        text = errorText,
        style = MaterialTheme.typography.labelMedium,
        color = StatusDanger,
      )
    } else if (helperText != null) {
      Spacer(modifier = Modifier.height(DesignSpacing.Xs))
      Text(
        text = helperText,
        style = MaterialTheme.typography.labelMedium,
        color = TextMuted,
      )
    }
  }
}

@Composable
fun CategoryPill(category: OfferCategory, modifier: Modifier = Modifier) {
  Surface(
    color = BrandBlueSoft,
    border = BorderStroke(1.dp, BrandBlueBorder),
    shape = RoundedCornerShape(DesignRadius.Chip),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Xs),
    ) {
      Icon(
        imageVector = categoryIcon(category),
        contentDescription = null,
        tint = BrandBlue,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = category.label,
        style = MaterialTheme.typography.labelMedium,
        color = BrandBlue,
      )
    }
  }
}

@Composable
fun RequestStatusBadge(status: RequestStatus, modifier: Modifier = Modifier) {
  val (bg, fg, border, icon) = when (status) {
    RequestStatus.PENDING -> QuadStatus(StatusWarningBg, StatusWarning, StatusWarningBorder, Icons.Outlined.Schedule)
    RequestStatus.ACCEPTED -> QuadStatus(StatusSuccessBg, StatusSuccess, StatusSuccessBorder, Icons.Outlined.CheckCircle)
    RequestStatus.COMPLETED -> QuadStatus(BrandBlueSoft, BrandBlue, BrandBlueBorder, Icons.Outlined.CheckCircle)
    RequestStatus.REJECTED -> QuadStatus(StatusDangerBg, StatusDanger, StatusDangerBorder, Icons.Outlined.ErrorOutline)
    RequestStatus.CANCELLED -> QuadStatus(SurfaceElevated, TextMuted, BorderSubtle, Icons.Outlined.ErrorOutline)
  }
  Surface(
    color = bg,
    border = BorderStroke(1.dp, border),
    shape = RoundedCornerShape(DesignRadius.Chip),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = DesignSpacing.Sm, vertical = DesignSpacing.Xs),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(14.dp),
      )
      Spacer(modifier = Modifier.width(DesignSpacing.Xs))
      Text(
        text = status.label,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = fg,
      )
    }
  }
}

private data class QuadStatus(
  val bg: Color,
  val fg: Color,
  val border: Color,
  val icon: ImageVector,
)

@Composable
fun OfferCard(
  item: OfferWithProvider,
  onClick: () -> Unit,
  onToggleFavorite: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val offer = item.offer
  val category = OfferCategory.fromDb(offer.category)
  val mode = ServiceMode.fromDb(offer.serviceMode)
  val locationText = Formatters.formatLocation(offer.city, offer.province)
  val priceText = Formatters.formatOfferPrice(offer)
  val providerName = item.provider?.fullName ?: "Penyedia Mitra"

  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(DesignRadius.Card))
      .clickable(onClick = onClick)
      .testTag("offer_card_${offer.id}"),
  ) {
    Column {
      if (!offer.imageUrl.isNullOrBlank()) {
        AsyncImage(
          model = offer.imageUrl,
          contentDescription = offer.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(144.dp)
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
          CategoryPill(category = category)
          if (onToggleFavorite != null) {
            IconButton(
              onClick = onToggleFavorite,
              modifier = Modifier
                .size(48.dp)
                .testTag("favorite_button_${offer.id}"),
            ) {
              Icon(
                imageVector = if (item.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (item.isFavorite) "Hapus dari tersimpan" else "Simpan penawaran",
                tint = if (item.isFavorite) BrandBlue else TextMuted,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(DesignSpacing.Sm))

        Text(
          text = offer.title,
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(DesignSpacing.Sm))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.width(22.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Storefront,
              contentDescription = null,
              tint = TextMuted,
              modifier = Modifier.size(15.dp),
            )
          }
          Text(
            text = providerName,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(DesignSpacing.Xs))

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            contentAlignment = Alignment.CenterStart,
            modifier = Modifier.width(22.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = TextMuted,
              modifier = Modifier.size(15.dp),
            )
          }
          Text(
            text = "$locationText · ${mode.label}",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Spacer(modifier = Modifier.height(DesignSpacing.Md))
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
        Spacer(modifier = Modifier.height(DesignSpacing.Md))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = priceText,
            style = MonoPriceStyle,
            color = BrandBlue,
          )
          Text(
            text = "Lihat detail",
            style = MaterialTheme.typography.labelMedium,
            color = BrandBlue,
          )
        }
      }
    }
  }
}

@Composable
fun AvatarBadge(
  name: String,
  sizeDp: Int = 44,
  imageUrl: String? = null,
) {
  val initials = name
    .trim()
    .split(Regex("\\s+"))
    .filter { it.isNotEmpty() }
    .take(2)
    .joinToString("") { it.first().uppercaseChar().toString() }
    .ifEmpty { "M" }
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .size(sizeDp.dp)
      .clip(CircleShape)
      .background(BrandBlueSoft)
      .border(1.dp, BrandBlueBorder, CircleShape),
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
      color = BrandBlue,
    )
    if (!imageUrl.isNullOrBlank()) {
      AsyncImage(
        model = imageUrl,
        contentDescription = name,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxSize()
          .clip(CircleShape),
      )
    }
  }
}

@Composable
fun AiAssistButton(
  text: String,
  isLoading: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  testTag: String? = null,
) {
  val tagMod = if (testTag != null) modifier.testTag(testTag) else modifier
  OutlinedButton(
    onClick = onClick,
    enabled = !isLoading,
    shape = RoundedCornerShape(DesignRadius.Control),
    border = BorderStroke(1.dp, BrandBlueBorder),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = BrandBlueSoft,
      contentColor = BrandBlue,
    ),
    contentPadding = PaddingValues(horizontal = DesignSpacing.Lg, vertical = DesignSpacing.Md),
    modifier = tagMod.heightIn(min = 48.dp),
  ) {
    if (isLoading) {
      CircularProgressIndicator(
        modifier = Modifier.size(16.dp),
        strokeWidth = 2.dp,
        color = BrandBlue,
      )
      Spacer(modifier = Modifier.width(DesignSpacing.Sm))
    } else {
      Icon(
        imageVector = Icons.Outlined.EditNote,
        contentDescription = null,
        tint = BrandBlue,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(DesignSpacing.Sm))
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
fun ImagePickerSection(
  label: String,
  imageUrl: String,
  onImageUrlChange: (String) -> Unit,
  isUploading: Boolean,
  onPhotoPicked: (android.net.Uri) -> Unit,
  modifier: Modifier = Modifier,
  helperText: String? = null,
  testTagPrefix: String = "image_picker",
) {
  val pickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri ->
      if (uri != null) {
        onPhotoPicked(uri)
      }
    },
  )

  Column(
    verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
    modifier = modifier.fillMaxWidth(),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = TextPrimary,
    )

    if (imageUrl.isNotBlank()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(148.dp)
          .clip(RoundedCornerShape(DesignRadius.Control))
          .background(SurfaceElevated)
          .border(1.dp, BorderSubtle, RoundedCornerShape(DesignRadius.Control)),
      ) {
        AsyncImage(
          model = imageUrl,
          contentDescription = label,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
    } else {
      Surface(
        shape = RoundedCornerShape(DesignRadius.Control),
        color = AppBackground,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
          .fillMaxWidth()
          .height(84.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.fillMaxSize().padding(DesignSpacing.Md),
        ) {
          Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(DesignSpacing.Sm))
          Text(
            text = "Belum ada gambar dipilih",
            style = MaterialTheme.typography.bodyMedium,
            color = TextMuted,
          )
        }
      }
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Sm),
      modifier = Modifier.fillMaxWidth(),
    ) {
      OutlinedButton(
        onClick = {
          pickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
          )
        },
        enabled = !isUploading,
        shape = RoundedCornerShape(DesignRadius.Control),
        border = BorderStroke(1.dp, BorderStrong),
        colors = ButtonDefaults.outlinedButtonColors(
          containerColor = SurfaceCard,
          contentColor = BrandBlue,
        ),
        modifier = Modifier
          .weight(1f)
          .heightIn(min = 48.dp)
          .testTag("${testTagPrefix}_pick_button"),
      ) {
        if (isUploading) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = BrandBlue,
          )
          Spacer(modifier = Modifier.width(DesignSpacing.Sm))
          Text("Mengunggah")
        } else {
          Icon(
            imageVector = Icons.Outlined.PhotoLibrary,
            contentDescription = null,
            tint = BrandBlue,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(DesignSpacing.Sm))
          Text("Pilih dari galeri")
        }
      }

      if (imageUrl.isNotBlank()) {
        TextButton(
          onClick = { onImageUrlChange("") },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("${testTagPrefix}_clear_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = "Hapus gambar",
            tint = StatusDanger,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(DesignSpacing.Xs))
          Text("Hapus", color = StatusDanger)
        }
      }
    }

    LabeledTextField(
      label = "Atau tempel URL gambar (opsional)",
      value = imageUrl,
      onValueChange = onImageUrlChange,
      placeholder = "https://",
      helperText = helperText,
      testTag = "${testTagPrefix}_url_input",
    )
  }
}

@Composable
fun LoadingSkeletonList(count: Int = 3, modifier: Modifier = Modifier) {
  Column(
    verticalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
    modifier = modifier.fillMaxWidth(),
  ) {
    repeat(count) {
      Surface(
        shape = RoundedCornerShape(DesignRadius.Card),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
          Box(
            modifier = Modifier
              .width(96.dp)
              .height(22.dp)
              .clip(RoundedCornerShape(DesignRadius.Chip))
              .background(SurfaceElevated),
          )
          Spacer(modifier = Modifier.height(DesignSpacing.Md))
          Box(
            modifier = Modifier
              .fillMaxWidth(0.78f)
              .height(18.dp)
              .clip(RoundedCornerShape(DesignRadius.Chip))
              .background(SurfaceElevated),
          )
          Spacer(modifier = Modifier.height(DesignSpacing.Sm))
          Box(
            modifier = Modifier
              .fillMaxWidth(0.52f)
              .height(14.dp)
              .clip(RoundedCornerShape(DesignRadius.Chip))
              .background(SurfaceElevated),
          )
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  description: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(DesignRadius.Card),
    color = SurfaceCard,
    border = BorderStroke(1.dp, BorderSubtle),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(DesignSpacing.Xxl),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(DesignRadius.Control))
          .background(BrandBlueSoft)
          .border(1.dp, BrandBlueBorder, RoundedCornerShape(DesignRadius.Control)),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = BrandBlue,
          modifier = Modifier.size(20.dp),
        )
      }
      Spacer(modifier = Modifier.height(DesignSpacing.Md))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = TextPrimary,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(DesignSpacing.Xs))
      Text(
        text = description,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(DesignSpacing.Lg))
        SeventPrimaryButton(
          text = actionLabel,
          onClick = onAction,
          testTag = "empty_state_action",
        )
      }
    }
  }
}

@Composable
fun ErrorBannerCard(
  message: String,
  onRetry: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(DesignRadius.Control),
    color = StatusDangerBg,
    border = BorderStroke(1.dp, StatusDangerBorder),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(DesignSpacing.Lg)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.ErrorOutline,
          contentDescription = null,
          tint = StatusDanger,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(DesignSpacing.Sm))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
          modifier = Modifier.weight(1f),
        )
      }
      if (onRetry != null) {
        Spacer(modifier = Modifier.height(DesignSpacing.Md))
        SeventSecondaryButton(
          text = "Coba lagi",
          onClick = onRetry,
          testTag = "retry_button",
        )
      }
    }
  }
}

@Composable
fun InfoBannerCard(
  message: String,
  color: Color = BrandBlueSoft,
  textColor: Color = BrandBlue,
  borderColor: Color = BrandBlueBorder,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(DesignRadius.Control),
    color = color,
    border = BorderStroke(1.dp, borderColor),
    modifier = modifier.fillMaxWidth(),
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = textColor,
      modifier = Modifier.padding(DesignSpacing.Lg),
    )
  }
}
