package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountType
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.InfoBannerCard
import com.example.ui.components.LabeledTextField
import com.example.ui.components.SeventPrimaryButton
import com.example.ui.theme.AppBackground
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandBlueBorder
import com.example.ui.theme.BrandBlueSoft
import com.example.ui.theme.DesignRadius
import com.example.ui.theme.DesignSpacing
import com.example.ui.theme.StatusWarning
import com.example.ui.theme.StatusWarningBg
import com.example.ui.theme.StatusWarningBorder
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AuthUiState

@Composable
fun LoginScreen(
  uiState: AuthUiState,
  onLogin: (email: String, password: String) -> Unit,
  onNavigateToRegister: () -> Unit,
  onClearMessages: () -> Unit,
) {
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }
  val focusManager = LocalFocusManager.current

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = Modifier
      .fillMaxSize()
      .background(AppBackground)
      .safeDrawingPadding()
      .imePadding(),
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = DesignSpacing.Xl, vertical = DesignSpacing.Xxl),
    ) {
      Spacer(modifier = Modifier.height(DesignSpacing.Sm))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
      ) {
        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BrandBlueBorder),
          modifier = Modifier.size(54.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.sevent_logo),
            contentDescription = "Logo Mitraku",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxSize()
              .padding(DesignSpacing.Sm),
          )
        }
        Column {
          Text(
            text = "Mitraku",
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
          )
          Text(
            text = "Kemitraan UMKM Indonesia",
            style = MaterialTheme.typography.bodyMedium,
            color = BrandBlue,
          )
        }
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Lg))

      Text(
        text = "Temukan mitra promosi, bahan baku, kemasan, distribusi, dan dukungan usaha dalam satu tempat.",
        style = MaterialTheme.typography.bodyLarge,
        color = TextSecondary,
      )

      if (!uiState.isSupabaseConfigured) {
        Spacer(modifier = Modifier.height(DesignSpacing.Lg))
        InfoBannerCard(
          message =
            "Konfigurasi Supabase belum lengkap. Isi SUPABASE_ANON_KEY di panel Secrets AI Studio agar autentikasi dan data terhubung.",
          color = StatusWarningBg,
          textColor = StatusWarning,
          borderColor = StatusWarningBorder,
        )
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Xxl))

      Surface(
        shape = RoundedCornerShape(DesignRadius.Card),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(DesignSpacing.Xl)) {
          Text(
            text = "Masuk ke akun",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          Spacer(modifier = Modifier.height(DesignSpacing.Lg))

          if (uiState.infoMessage != null) {
            InfoBannerCard(message = uiState.infoMessage)
            Spacer(modifier = Modifier.height(DesignSpacing.Md))
          }

          if (uiState.authError != null) {
            ErrorBannerCard(message = uiState.authError)
            Spacer(modifier = Modifier.height(DesignSpacing.Md))
          }

          LabeledTextField(
            label = "Email",
            value = email,
            onValueChange = {
              email = it
              if (uiState.authError != null) onClearMessages()
            },
            placeholder = "nama@usaha.id",
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Email,
              imeAction = ImeAction.Next,
            ),
            testTag = "login_email_input",
          )

          Spacer(modifier = Modifier.height(DesignSpacing.Lg))

          LabeledTextField(
            label = "Kata sandi",
            value = password,
            onValueChange = {
              password = it
              if (uiState.authError != null) onClearMessages()
            },
            placeholder = "Masukkan kata sandi",
            visualTransformation =
              if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
              onDone = {
                focusManager.clearFocus()
                onLogin(email, password)
              },
            ),
            trailingIcon = {
              IconButton(
                onClick = { showPassword = !showPassword },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector =
                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                  contentDescription =
                    if (showPassword) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                  tint = TextMuted,
                  modifier = Modifier.size(18.dp),
                )
              }
            },
            testTag = "login_password_input",
          )

          Spacer(modifier = Modifier.height(DesignSpacing.Xl))

          SeventPrimaryButton(
            text = if (uiState.isSubmitting) "Memproses" else "Masuk",
            onClick = {
              focusManager.clearFocus()
              onLogin(email, password)
            },
            isLoading = uiState.isSubmitting,
            enabled = uiState.isSupabaseConfigured,
            modifier = Modifier.fillMaxWidth(),
            testTag = "login_submit_button",
          )
        }
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Lg))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Belum punya akun?",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted,
        )
        TextButton(
          onClick = {
            onClearMessages()
            onNavigateToRegister()
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("go_to_register_button"),
        ) {
          Text(
            text = "Daftar",
            style = MaterialTheme.typography.labelLarge,
            color = BrandBlue,
          )
        }
      }
    }
  }
}

@Composable
fun RegisterScreen(
  uiState: AuthUiState,
  onRegister: (fullName: String, email: String, password: String, accountType: AccountType) -> Unit,
  onBackToLogin: () -> Unit,
  onClearMessages: () -> Unit,
) {
  var fullName by rememberSaveable { mutableStateOf("") }
  var email by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }
  var selectedType by rememberSaveable { mutableStateOf(AccountType.BOTH.dbValue) }
  val focusManager = LocalFocusManager.current

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = Modifier
      .fillMaxSize()
      .background(AppBackground)
      .safeDrawingPadding()
      .imePadding(),
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 520.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = DesignSpacing.Xl, vertical = DesignSpacing.Xl),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DesignSpacing.Md),
      ) {
        Surface(
          shape = RoundedCornerShape(DesignRadius.Card),
          color = SurfaceCard,
          border = BorderStroke(1.dp, BrandBlueBorder),
          modifier = Modifier.size(48.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.sevent_logo),
            contentDescription = "Logo Mitraku",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxSize()
              .padding(DesignSpacing.Sm),
          )
        }
        Column {
          Text(
            text = "Buat akun Mitraku",
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          Text(
            text = "Satu akun untuk pemilik UMKM dan penyedia mitra",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Lg))

      Surface(
        shape = RoundedCornerShape(DesignRadius.Card),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(DesignSpacing.Xl)) {
          if (uiState.authError != null) {
            ErrorBannerCard(message = uiState.authError)
            Spacer(modifier = Modifier.height(DesignSpacing.Md))
          }

          LabeledTextField(
            label = "Nama lengkap / nama penyedia",
            value = fullName,
            onValueChange = {
              fullName = it
              if (uiState.authError != null) onClearMessages()
            },
            placeholder = "Contoh: Sari Dewi atau Penyedia Stand Kota",
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            testTag = "register_name_input",
          )

          Spacer(modifier = Modifier.height(DesignSpacing.Lg))

          LabeledTextField(
            label = "Email",
            value = email,
            onValueChange = {
              email = it
              if (uiState.authError != null) onClearMessages()
            },
            placeholder = "nama@usaha.id",
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Email,
              imeAction = ImeAction.Next,
            ),
            testTag = "register_email_input",
          )

          Spacer(modifier = Modifier.height(DesignSpacing.Lg))

          LabeledTextField(
            label = "Kata sandi",
            value = password,
            onValueChange = {
              password = it
              if (uiState.authError != null) onClearMessages()
            },
            placeholder = "Minimal 6 karakter",
            helperText = "Minimal 6 karakter",
            visualTransformation =
              if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            trailingIcon = {
              IconButton(
                onClick = { showPassword = !showPassword },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Icon(
                  imageVector =
                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                  contentDescription =
                    if (showPassword) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                  tint = TextMuted,
                  modifier = Modifier.size(18.dp),
                )
              }
            },
            testTag = "register_password_input",
          )

          Spacer(modifier = Modifier.height(DesignSpacing.Lg))

          Text(
            text = "Peran utama di Mitraku",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
          )
          Spacer(modifier = Modifier.height(DesignSpacing.Sm))

          Column(verticalArrangement = Arrangement.spacedBy(DesignSpacing.Sm)) {
            AccountType.entries.forEach { type ->
              val isSelected = selectedType == type.dbValue
              val desc = when (type) {
                AccountType.UMKM_OWNER -> "Mencari mitra dan mengajukan kerja sama untuk usaha"
                AccountType.PARTNER -> "Menawarkan ruang promosi, bahan baku, atau layanan"
                AccountType.BOTH -> "Mengajukan kerja sama sekaligus memasang penawaran"
              }
              Surface(
                shape = RoundedCornerShape(DesignRadius.Control),
                color = if (isSelected) BrandBlueSoft else AppBackground,
                border = BorderStroke(1.dp, if (isSelected) BrandBlueBorder else BorderSubtle),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(DesignRadius.Control))
                  .clickable { selectedType = type.dbValue }
                  .testTag("account_type_${type.dbValue}"),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = DesignSpacing.Md, vertical = DesignSpacing.Md),
                ) {
                  RadioButton(
                    selected = isSelected,
                    onClick = { selectedType = type.dbValue },
                    colors = RadioButtonDefaults.colors(selectedColor = BrandBlue),
                  )
                  Column(modifier = Modifier.padding(start = DesignSpacing.Xs)) {
                    Text(
                      text = type.label,
                      style = MaterialTheme.typography.titleSmall,
                      color = TextPrimary,
                    )
                    Text(
                      text = desc,
                      style = MaterialTheme.typography.bodySmall,
                      color = TextSecondary,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(DesignSpacing.Xl))

          SeventPrimaryButton(
            text = if (uiState.isSubmitting) "Mendaftarkan" else "Daftar",
            onClick = {
              focusManager.clearFocus()
              onRegister(
                fullName,
                email,
                password,
                AccountType.fromDb(selectedType),
              )
            },
            isLoading = uiState.isSubmitting,
            enabled = uiState.isSupabaseConfigured,
            modifier = Modifier.fillMaxWidth(),
            testTag = "register_submit_button",
          )
        }
      }

      Spacer(modifier = Modifier.height(DesignSpacing.Md))

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "Sudah punya akun?",
          style = MaterialTheme.typography.bodyMedium,
          color = TextMuted,
        )
        TextButton(
          onClick = {
            onClearMessages()
            onBackToLogin()
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("go_to_login_button"),
        ) {
          Text(
            text = "Masuk",
            style = MaterialTheme.typography.labelLarge,
            color = BrandBlue,
          )
        }
      }
    }
  }
}
