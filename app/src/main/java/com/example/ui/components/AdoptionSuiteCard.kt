package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ModeComparison
import com.example.data.model.WarrantyPreset
import com.example.ui.EstimatorUiState
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EnduroThemeTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.util.QuoteFormatter
import com.example.util.QuoteShareHelper
import java.net.URLEncoder
import java.util.Locale

private fun warrantyPresetLabel(preset: WarrantyPreset, strings: AppStrings): String = when (preset) {
  WarrantyPreset.STANDARD -> strings.warrantyOptStandardLabel
  WarrantyPreset.VALIDITY_ADVANCE -> strings.warrantyOptValidityLabel
  WarrantyPreset.FREE_TOUCHUP -> strings.warrantyOptTouchupLabel
  WarrantyPreset.CUSTOM -> strings.warrantyOptCustomLabel
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdoptionSuiteCard(
  state: EstimatorUiState,
  strings: AppStrings,
  onRefreshComparison: () -> Unit,
  onCopyComparisonWhatsApp: () -> Unit,
  onSelectWarrantyPreset: (WarrantyPreset) -> Unit,
  onCustomWarrantyChange: (String) -> Unit,
  onQrFallbackCopy: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  val accentColor = MaterialTheme.colorScheme.primary
  val context = LocalContext.current
  val comparison: ModeComparison = state.modeComparison
  val activeNote = state.activeWarrantyNote(strings)
  var warrantyExpanded by remember { mutableStateOf(false) }

  val owner = listOf(state.settings.masterName.trim(), state.settings.shopName.trim())
    .filter { it.isNotBlank() }
    .joinToString(" | ")
    .ifBlank { strings.brandWordmark }
  val rawPhone = state.settings.masterPhone.trim()
  val cleanPhone = rawPhone.filter { it.isDigit() }
  val qrPayload = if (cleanPhone.isNotEmpty()) {
    val encoded = URLEncoder.encode("Estimate Inquiry - $owner", "UTF-8")
    "https://wa.me/$cleanPhone?text=$encoded"
  } else {
    "ENDURO:$owner"
  }
  val qrMetaText = when {
    rawPhone.isNotBlank() -> "$owner ($rawPhone)"
    owner != strings.brandWordmark -> owner
    else -> "${strings.brandWordmark} • ${strings.qrSubtitleFallback}"
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("adoption_suite_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.border),
    tonalElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Header Title + Actions
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Rounded.Handshake,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp)
        )
        Text(
          text = strings.adoptionTitle,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = onRefreshComparison,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("refresh_compare_button")
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = strings.adoptionRefreshBtn,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1
          )
        }

        OutlinedButton(
          onClick = onCopyComparisonWhatsApp,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, extra.whatsApp.copy(alpha = 0.65f)),
          colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("copy_compare_wa_button")
        ) {
          Icon(
            imageVector = Icons.Rounded.ContentCopy,
            contentDescription = null,
            tint = extra.whatsApp,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = strings.adoptionCopyWaBtn,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1
          )
        }
      }

      // 1. Instant Dual Comparison Cards (Option A vs Option B — no per sq.ft rates shown)
      val formattedFt = String.format(Locale.US, "%.2f", comparison.totalAreaSqFt)
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val sideBySide = maxWidth >= 420.dp
        if (sideBySide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            ComparisonOptionBox(
              title = strings.cmpOptionA,
              amountText = QuoteFormatter.formatPkr(comparison.withMaterialPkr),
              areaText = "${strings.cmpTotalAreaPrefix}: $formattedFt ${strings.ftUnit}",
              modifier = Modifier
                .weight(1f)
                .testTag("compare_option_a_box")
            )
            ComparisonOptionBox(
              title = strings.cmpOptionB,
              amountText = QuoteFormatter.formatPkr(comparison.laborOnlyPkr),
              areaText = "${strings.cmpTotalAreaPrefix}: $formattedFt ${strings.ftUnit}",
              modifier = Modifier
                .weight(1f)
                .testTag("compare_option_b_box")
            )
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ComparisonOptionBox(
              title = strings.cmpOptionA,
              amountText = QuoteFormatter.formatPkr(comparison.withMaterialPkr),
              areaText = "${strings.cmpTotalAreaPrefix}: $formattedFt ${strings.ftUnit}",
              modifier = Modifier
                .fillMaxWidth()
                .testTag("compare_option_a_box")
            )
            ComparisonOptionBox(
              title = strings.cmpOptionB,
              amountText = QuoteFormatter.formatPkr(comparison.laborOnlyPkr),
              areaText = "${strings.cmpTotalAreaPrefix}: $formattedFt ${strings.ftUnit}",
              modifier = Modifier
                .fillMaxWidth()
                .testTag("compare_option_b_box")
            )
          }
        }
      }

      // 2. Touch-up / Warranty Note Picker + 3. Deterministic Demo & Quick Contact QR
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val twoCols = maxWidth >= 540.dp

        val warrantyBlock: @Composable (Modifier) -> Unit = { mod ->
          Column(
            modifier = mod,
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            ExposedDropdownMenuBox(
              expanded = warrantyExpanded,
              onExpandedChange = { warrantyExpanded = it }
            ) {
              OutlinedTextField(
                value = warrantyPresetLabel(state.warrantyPreset, strings),
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                label = {
                  Text(
                    text = strings.warrantySelectLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                },
                leadingIcon = {
                  Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                  )
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = warrantyExpanded) },
                colors = enduroFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                  .testTag("warranty_note_dropdown")
              )
              ExposedDropdownMenu(
                expanded = warrantyExpanded,
                onDismissRequest = { warrantyExpanded = false }
              ) {
                WarrantyPreset.entries.forEach { preset ->
                  DropdownMenuItem(
                    text = {
                      Text(
                        text = warrantyPresetLabel(preset, strings),
                        style = MaterialTheme.typography.bodyMedium
                      )
                    },
                    onClick = {
                      onSelectWarrantyPreset(preset)
                      warrantyExpanded = false
                    }
                  )
                }
              }
            }

            AnimatedVisibility(visible = state.warrantyPreset == WarrantyPreset.CUSTOM) {
              OutlinedTextField(
                value = state.customWarrantyNote,
                onValueChange = onCustomWarrantyChange,
                singleLine = true,
                placeholder = { Text(strings.warrantyCustomPlaceholder, color = extra.muted) },
                colors = enduroFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("custom_warranty_input")
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = extra.surface2,
              border = BorderStroke(1.dp, extra.border),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("active_warranty_preview")
            ) {
              Text(
                text = activeNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              )
            }
          }
        }

        val qrBlock: @Composable (Modifier) -> Unit = { mod ->
          Surface(
            onClick = {
              if (cleanPhone.isNotEmpty()) {
                runCatching {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(qrPayload)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                  }
                  context.startActivity(intent)
                }.onFailure {
                  onQrFallbackCopy(qrPayload)
                }
              } else {
                QuoteShareHelper.copyToClipboard(context, strings.qrTitle, qrPayload)
                onQrFallbackCopy(qrPayload)
              }
            },
            shape = RoundedCornerShape(14.dp),
            color = extra.surface2,
            border = BorderStroke(1.dp, extra.border),
            modifier = mod
              .minimumInteractiveComponentSize()
              .testTag("qr_profile_card")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White,
                modifier = Modifier.size(88.dp)
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                  contentAlignment = Alignment.Center
                ) {
                  DeterministicQrCanvas(
                    payload = qrPayload,
                    modifier = Modifier.fillMaxSize()
                  )
                }
              }

              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
              ) {
                Text(
                  text = strings.qrTitle,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = qrMetaText,
                  style = MaterialTheme.typography.bodySmall,
                  color = extra.muted,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = strings.qrFooterLabel,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = accentColor,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }

        if (twoCols) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            warrantyBlock(Modifier.weight(1.1f))
            qrBlock(Modifier.weight(0.9f))
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            warrantyBlock(Modifier.fillMaxWidth())
            qrBlock(Modifier.fillMaxWidth())
          }
        }
      }
    }
  }
}

@Composable
private fun ComparisonOptionBox(
  title: String,
  amountText: String,
  areaText: String,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  val accentColor = MaterialTheme.colorScheme.primary
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(
        Brush.linearGradient(
          colors = listOf(
            extra.surface2,
            accentColor.copy(alpha = if (extra.isLight) 0.08f else 0.11f)
          )
        )
      )
      .dashedBorder(
        color = accentColor.copy(alpha = 0.72f),
        strokeWidth = 1.4.dp,
        cornerRadius = 16.dp
      )
      .padding(14.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
        color = extra.muted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = amountText,
        style = MaterialTheme.typography.headlineSmall.copy(
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Black,
          fontSize = 23.sp,
          fontFeatureSettings = "tnum"
        ),
        color = accentColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = areaText,
        style = MaterialTheme.typography.labelSmall.copy(fontFamily = OutfitFontFamily),
        color = extra.muted,
        maxLines = 1
      )
    }
  }
}

/**
 * Deterministic 21x21 QR-style matrix using FNV-1a hash and standard finder corners.
 */
@Composable
private fun DeterministicQrCanvas(
  payload: String,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val gridSize = 21
    val cellW = size.width / gridSize
    val cellH = size.height / gridSize
    val dark = Color(0xFF111111)
    val light = Color.White

    var hash: UInt = 2166136261u
    for (ch in payload) {
      hash = hash xor ch.code.toUInt()
      hash *= 16777619u
    }

    fun isFinder(r: Int, c: Int): Boolean =
      (r < 7 && c < 7) || (r < 7 && c >= gridSize - 7) || (r >= gridSize - 7 && c < 7)

    fun drawFinder(ox: Int, oy: Int) {
      drawRect(dark, Offset(ox * cellW, oy * cellH), Size(7 * cellW, 7 * cellH))
      drawRect(light, Offset((ox + 1) * cellW, (oy + 1) * cellH), Size(5 * cellW, 5 * cellH))
      drawRect(dark, Offset((ox + 2) * cellW, (oy + 2) * cellH), Size(3 * cellW, 3 * cellH))
    }

    drawRect(light, Offset.Zero, size)
    for (r in 0 until gridSize) {
      for (c in 0 until gridSize) {
        if (isFinder(r, c)) continue
        val shift = (r * gridSize + c) % 24
        val bit = (((hash shr shift).toInt()) xor (r * 31 + c * 17)) and 1
        if (bit == 1) {
          drawRect(dark, Offset(c * cellW, r * cellH), Size(cellW + 0.5f, cellH + 0.5f))
        }
      }
    }
    drawFinder(0, 0)
    drawFinder(gridSize - 7, 0)
    drawFinder(0, gridSize - 7)
  }
}
