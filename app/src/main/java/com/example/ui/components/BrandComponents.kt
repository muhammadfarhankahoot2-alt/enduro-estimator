package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EnduroThemeTokens
import com.example.ui.theme.NotoArabicFontFamily
import com.example.ui.theme.OutfitFontFamily

fun Modifier.dashedBorder(
  color: Color,
  strokeWidth: Dp = 1.5.dp,
  cornerRadius: Dp = 14.dp,
  dashLength: Dp = 7.dp,
  gapLength: Dp = 5.dp
): Modifier = drawWithContent {
  drawContent()
  val stroke = Stroke(
    width = strokeWidth.toPx(),
    pathEffect = PathEffect.dashPathEffect(
      floatArrayOf(dashLength.toPx(), gapLength.toPx()),
      0f
    )
  )
  drawRoundRect(
    color = color,
    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
    style = stroke
  )
}

@Composable
fun EnduroSplashOverlay(
  visible: Boolean,
  strings: AppStrings,
  onTapDismiss: () -> Unit
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn(tween(150)),
    exit = fadeOut(tween(420, easing = FastOutSlowInEasing))
  ) {
    var popped by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { popped = true }
    val badgeScale by animateFloatAsState(
      targetValue = if (popped) 1f else 0.82f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
      label = "splash_badge_scale"
    )
    val bgColor = MaterialTheme.colorScheme.background
    val accentColor = MaterialTheme.colorScheme.primary
    val previewTexture = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_texture) else null
    val previewCrest = if (LocalInspectionMode.current) painterResource(R.drawable.img_enduro_crest) else null

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(bgColor)
        .clickable(onClick = onTapDismiss)
        .testTag("splash_overlay"),
      contentAlignment = Alignment.Center
    ) {
      AsyncImage(
        model = R.drawable.img_hero_texture,
        contentDescription = null,
        placeholder = previewTexture,
        error = previewTexture,
        contentScale = ContentScale.Crop,
        alpha = if (EnduroThemeTokens.colors.isLight) 0.12f else 0.35f,
        modifier = Modifier.fillMaxSize()
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.radialGradient(
              colors = listOf(
                accentColor.copy(alpha = 0.22f),
                bgColor.copy(alpha = 0.65f),
                bgColor.copy(alpha = 0.96f)
              )
            )
          )
      )
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(24.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(2.dp, accentColor),
          shadowElevation = 18.dp,
          modifier = Modifier
            .size(104.dp)
            .scale(badgeScale)
        ) {
          AsyncImage(
            model = R.drawable.img_enduro_crest,
            contentDescription = strings.splashWordmark,
            placeholder = previewCrest,
            error = previewCrest,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(24.dp))
          )
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = strings.splashWordmark,
          fontFamily = if (strings.isRtl) NotoArabicFontFamily else OutfitFontFamily,
          fontWeight = FontWeight.Black,
          fontSize = 30.sp,
          letterSpacing = if (strings.isRtl) 0.sp else 3.sp,
          color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = strings.tagline,
          style = MaterialTheme.typography.titleMedium,
          color = accentColor
        )
      }
    }
  }
}

@Composable
fun EnduroHeaderBar(
  strings: AppStrings,
  currentTheme: AppThemeMode,
  onLogoClick: () -> Unit,
  onToggleLanguage: () -> Unit,
  onSelectTheme: (AppThemeMode) -> Unit,
  onNewSession: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  var themeMenuExpanded by remember { mutableStateOf(false) }
  val previewCrest = if (LocalInspectionMode.current) painterResource(R.drawable.img_enduro_crest) else null

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.border),
    tonalElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        // Brand trigger (3x tap unlocks Admin Panel)
        Row(
          modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(14.dp))
            .minimumInteractiveComponentSize()
            .clickable(onClick = onLogoClick)
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("logo_admin_trigger"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = extra.surface2,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            modifier = Modifier.size(44.dp)
          ) {
            AsyncImage(
              model = R.drawable.img_enduro_crest,
              contentDescription = strings.title,
              placeholder = previewCrest,
              error = previewCrest,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(11.dp))
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.title,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = strings.tagline,
              style = MaterialTheme.typography.bodySmall,
              color = extra.muted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        // Theme palette icon menu
        Box {
          Surface(
            onClick = { themeMenuExpanded = true },
            shape = RoundedCornerShape(12.dp),
            color = extra.surface2,
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("theme_menu_button")
          ) {
            Box(
              modifier = Modifier.padding(11.dp),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = strings.themeDark,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
            }
          }
          DropdownMenu(
            expanded = themeMenuExpanded,
            onDismissRequest = { themeMenuExpanded = false }
          ) {
            ThemeMenuOption(
              label = strings.themeDark,
              swatchColor = Color(0xFFD4A843),
              selected = currentTheme == AppThemeMode.DARK_GOLD,
              onClick = {
                themeMenuExpanded = false
                onSelectTheme(AppThemeMode.DARK_GOLD)
              }
            )
            ThemeMenuOption(
              label = strings.themeLight,
              swatchColor = Color(0xFF9C6F10),
              selected = currentTheme == AppThemeMode.LIGHT_PRO,
              onClick = {
                themeMenuExpanded = false
                onSelectTheme(AppThemeMode.LIGHT_PRO)
              }
            )
            ThemeMenuOption(
              label = strings.themeEmerald,
              swatchColor = Color(0xFF2EC492),
              selected = currentTheme == AppThemeMode.EMERALD,
              onClick = {
                themeMenuExpanded = false
                onSelectTheme(AppThemeMode.EMERALD)
              }
            )
          }
        }
      }

      // Clean controls row: Language toggle & red New Estimate button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          onClick = onToggleLanguage,
          shape = RoundedCornerShape(11.dp),
          color = extra.surface2,
          border = BorderStroke(1.dp, extra.border),
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("lang_toggle_button")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Language,
              contentDescription = strings.langToggleLabel,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = strings.langToggleLabel,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1
            )
          }
        }

        Button(
          onClick = onNewSession,
          shape = RoundedCornerShape(11.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = extra.danger,
            contentColor = Color.White
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("new_session_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.RestartAlt,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = strings.newSessionBtn,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
  }
}

@Composable
fun ProfileSessionCard(
  settings: AppSettings,
  strings: AppStrings,
  onMasterNameChange: (String) -> Unit,
  onShopNameChange: (String) -> Unit,
  onMasterPhoneChange: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.border),
    tonalElevation = 1.dp
  ) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      val wideProfile = maxWidth >= 600.dp

      val nameField: @Composable (Modifier) -> Unit = { mod ->
        OutlinedTextField(
          value = settings.masterName,
          onValueChange = onMasterNameChange,
          singleLine = true,
          label = { Text(strings.masterNameLabel) },
          placeholder = { Text(strings.masterNamePlaceholder, color = extra.muted) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Person,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          },
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = mod.testTag("session_master_name_input")
        )
      }

      val shopField: @Composable (Modifier) -> Unit = { mod ->
        OutlinedTextField(
          value = settings.shopName,
          onValueChange = onShopNameChange,
          singleLine = true,
          label = { Text(strings.shopNameLabel) },
          placeholder = { Text(strings.shopNamePlaceholder, color = extra.muted) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Storefront,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          },
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = mod.testTag("session_shop_name_input")
        )
      }

      val phoneField: @Composable (Modifier) -> Unit = { mod ->
        OutlinedTextField(
          value = settings.masterPhone,
          onValueChange = onMasterPhoneChange,
          singleLine = true,
          label = { Text(strings.masterPhoneLabel) },
          placeholder = { Text(strings.masterPhonePlaceholder, color = extra.muted) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Phone,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = mod.testTag("session_master_phone_input")
        )
      }

      if (wideProfile) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          nameField(Modifier.weight(1f))
          shopField(Modifier.weight(1f))
          phoneField(Modifier.weight(1f))
        }
      } else {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          nameField(Modifier.fillMaxWidth())
          shopField(Modifier.fillMaxWidth())
          phoneField(Modifier.fillMaxWidth())
        }
      }
    }
  }
}

@Composable
private fun ThemeMenuOption(
  label: String,
  swatchColor: Color,
  selected: Boolean,
  onClick: () -> Unit
) {
  DropdownMenuItem(
    text = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Box(
          modifier = Modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(swatchColor)
        )
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
      }
    },
    trailingIcon = {
      if (selected) {
        Icon(
          imageVector = Icons.Rounded.Check,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp)
        )
      }
    },
    onClick = onClick
  )
}
