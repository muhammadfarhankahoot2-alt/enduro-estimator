package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.AppSettings
import com.example.data.model.CardThemeMode
import com.example.data.model.QuoteItem
import com.example.data.model.SupplyMode
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EnduroThemeTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.util.QuoteFormatter

private fun parseColorHex(hex: String): Color =
  Color(android.graphics.Color.parseColor(hex))

private fun cardThemeLabel(mode: CardThemeMode, strings: AppStrings): String = when (mode) {
  CardThemeMode.GOLD -> strings.cardThemeGold
  CardThemeMode.NAVY -> strings.cardThemeNavy
  CardThemeMode.EMERALD -> strings.cardThemeEmerald
  CardThemeMode.MATTE -> strings.cardThemeMatte
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardToolbarSection(
  cardTheme: CardThemeMode,
  advanceInput: String,
  strings: AppStrings,
  onSelectCardTheme: (CardThemeMode) -> Unit,
  onAdvanceChange: (String) -> Unit,
  onSharePngCard: () -> Unit,
  onPrintPdf: () -> Unit,
  onCopyText: () -> Unit,
  onClearCard: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  var themeExpanded by remember { mutableStateOf(false) }
  var confirmClearOpen by remember { mutableStateOf(false) }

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
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Card Theme Picker
        ExposedDropdownMenuBox(
          expanded = themeExpanded,
          onExpandedChange = { themeExpanded = it },
          modifier = Modifier.weight(1f)
        ) {
          OutlinedTextField(
            value = cardThemeLabel(cardTheme, strings),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(strings.cardThemeLabel) },
            leadingIcon = {
              Box(
                modifier = Modifier
                  .size(16.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.linearGradient(
                      listOf(parseColorHex(cardTheme.midHex), parseColorHex(cardTheme.accentHex))
                    )
                  )
              )
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = themeExpanded) },
            colors = enduroFieldColors(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
              .testTag("card_theme_dropdown")
          )
          ExposedDropdownMenu(
            expanded = themeExpanded,
            onDismissRequest = { themeExpanded = false }
          ) {
            CardThemeMode.entries.forEach { mode ->
              DropdownMenuItem(
                text = {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                  ) {
                    Box(
                      modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                          Brush.linearGradient(
                            listOf(parseColorHex(mode.midHex), parseColorHex(mode.accentHex))
                          )
                        )
                    )
                    Text(cardThemeLabel(mode, strings))
                  }
                },
                onClick = {
                  onSelectCardTheme(mode)
                  themeExpanded = false
                }
              )
            }
          }
        }

        // Advance Received Input
        OutlinedTextField(
          value = advanceInput,
          onValueChange = onAdvanceChange,
          singleLine = true,
          label = { Text(strings.advanceLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          placeholder = { Text("0", color = extra.muted) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.AccountBalanceWallet,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          textStyle = MaterialTheme.typography.titleSmall.copy(
            fontFamily = OutfitFontFamily,
            fontFeatureSettings = "tnum"
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("advance_input")
        )
      }

      // Action buttons row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onSharePngCard,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp),
          modifier = Modifier
            .weight(1.35f)
            .minimumInteractiveComponentSize()
            .testTag("share_card_png_button")
        ) {
          Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = strings.waCardPngBtn,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        OutlinedButton(
          onClick = onPrintPdf,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, extra.border),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 11.dp),
          modifier = Modifier
            .weight(1f)
            .minimumInteractiveComponentSize()
            .testTag("print_card_pdf_button")
        ) {
          Icon(
            Icons.Rounded.Print,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = strings.printPdf,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Surface(
          onClick = onCopyText,
          shape = RoundedCornerShape(12.dp),
          color = extra.surface2,
          border = BorderStroke(1.dp, extra.whatsApp.copy(alpha = 0.55f)),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("copy_card_text_button")
        ) {
          Box(modifier = Modifier.padding(11.dp), contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = strings.waCopy,
              tint = extra.whatsApp,
              modifier = Modifier.size(19.dp)
            )
          }
        }

        Surface(
          onClick = { confirmClearOpen = true },
          shape = RoundedCornerShape(12.dp),
          color = extra.danger,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("clear_card_button")
        ) {
          Box(modifier = Modifier.padding(11.dp), contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.DeleteSweep,
              contentDescription = strings.clearBtn,
              tint = Color.White,
              modifier = Modifier.size(19.dp)
            )
          }
        }
      }
    }
  }

  if (confirmClearOpen) {
    AlertDialog(
      onDismissRequest = { confirmClearOpen = false },
      title = { Text(strings.clearConfirmTitle) },
      text = { Text(strings.clearConfirmBody) },
      confirmButton = {
        TextButton(
          onClick = {
            confirmClearOpen = false
            onClearCard()
          },
          colors = ButtonDefaults.textButtonColors(contentColor = extra.danger),
          modifier = Modifier.testTag("confirm_clear_card_button")
        ) {
          Text(strings.clearBtn)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmClearOpen = false }) {
          Text(strings.cancelBtn)
        }
      }
    )
  }
}

@Composable
fun PlasticEstimateCard(
  supplyMode: SupplyMode,
  cardTheme: CardThemeMode,
  settings: AppSettings,
  items: List<QuoteItem>,
  totalAreaSqFt: Double,
  grandTotalPkr: Long,
  advancePkr: Long,
  pendingPkr: Long,
  lang: AppLang,
  strings: AppStrings,
  warrantyNote: String = "",
  onDeleteItem: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  val startColor = parseColorHex(cardTheme.startHex)
  val midColor = parseColorHex(cardTheme.midHex)
  val endColor = parseColorHex(cardTheme.endHex)
  val accentColor = parseColorHex(cardTheme.accentHex)

  val ownerTitle = listOf(settings.masterName.trim(), settings.shopName.trim())
    .filter { it.isNotBlank() }
    .joinToString(" — ")
    .ifBlank { strings.defaultOwnerFallback }

  val contactLine = if (settings.masterPhone.isNotBlank()) {
    "${strings.contactPrefix}: ${settings.masterPhone.trim()}"
  } else {
    strings.tagline
  }

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("plastic_estimate_card"),
    shape = RoundedCornerShape(24.dp),
    shadowElevation = 14.dp,
    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.26f)),
    color = Color.Transparent
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.linearGradient(
            colorStops = arrayOf(
              0.0f to startColor,
              0.55f to midColor,
              1.0f to endColor
            )
          )
        )
        .drawBehind {
          // Subtle glossy corner sheen matching physical plastic cards
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
              center = Offset(size.width * 0.85f, size.height * 0.08f),
              radius = size.width * 0.55f
            ),
            radius = size.width * 0.55f,
            center = Offset(size.width * 0.85f, size.height * 0.08f)
          )
        }
        .padding(20.dp)
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Card Header (Owner / Shop + PREMIUM Gold Pill)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            Text(
              text = ownerTitle,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = contactLine,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.86f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = Color.White.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
              modifier = Modifier.testTag("card_supply_badge")
            ) {
              Text(
                text = strings.supplyLabel(supplyMode),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
              )
            }
          }

          Spacer(modifier = Modifier.width(10.dp))

          // Metallic Golden PREMIUM Chip
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(999.dp))
              .background(
                Brush.linearGradient(
                  listOf(Color(0xFFF3D27A), Color(0xFFB88424))
                )
              )
              .padding(horizontal = 12.dp, vertical = 5.dp)
          ) {
            Text(
              text = "PREMIUM",
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 11.sp,
              letterSpacing = 1.4.sp,
              color = Color(0xFF14120C)
            )
          }
        }

        // 4 Translucent Stat Boxes (Total Ft, Total Amount, Advance, Pending)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val fourColumns = maxWidth >= 560.dp
          if (fourColumns) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              PlasticStatTile(
                label = strings.cardTotalFtLabel,
                value = "${QuoteFormatter.formatArea(totalAreaSqFt)} ${strings.sqFtUnit}",
                valueColor = Color.White,
                modifier = Modifier.weight(1f)
              )
              PlasticStatTile(
                label = strings.cardTotalAmtLabel,
                value = QuoteFormatter.formatPkr(grandTotalPkr),
                valueColor = accentColor,
                modifier = Modifier.weight(1f)
              )
              PlasticStatTile(
                label = strings.cardAdvanceLabel,
                value = QuoteFormatter.formatPkr(advancePkr),
                valueColor = Color.White,
                modifier = Modifier.weight(1f)
              )
              PlasticStatTile(
                label = strings.cardPendingLabel,
                value = QuoteFormatter.formatPkr(pendingPkr),
                valueColor = if (pendingPkr > 0L) accentColor else Color(0xFF6EE7B7),
                modifier = Modifier.weight(1f)
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PlasticStatTile(
                  label = strings.cardTotalFtLabel,
                  value = "${QuoteFormatter.formatArea(totalAreaSqFt)} ${strings.sqFtUnit}",
                  valueColor = Color.White,
                  modifier = Modifier.weight(1f)
                )
                PlasticStatTile(
                  label = strings.cardTotalAmtLabel,
                  value = QuoteFormatter.formatPkr(grandTotalPkr),
                  valueColor = accentColor,
                  modifier = Modifier.weight(1f)
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                PlasticStatTile(
                  label = strings.cardAdvanceLabel,
                  value = QuoteFormatter.formatPkr(advancePkr),
                  valueColor = Color.White,
                  modifier = Modifier.weight(1f)
                )
                PlasticStatTile(
                  label = strings.cardPendingLabel,
                  value = QuoteFormatter.formatPkr(pendingPkr),
                  valueColor = if (pendingPkr > 0L) accentColor else Color(0xFF6EE7B7),
                  modifier = Modifier.weight(1f)
                )
              }
            }
          }
        }

        // Itemized Work Table Inside Plastic Card
        if (items.isEmpty()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.White.copy(alpha = 0.06f))
              .padding(vertical = 22.dp, horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(
              imageVector = Icons.Rounded.Style,
              contentDescription = null,
              tint = accentColor,
              modifier = Modifier.size(28.dp)
            )
            Text(
              text = strings.emptyQuoteTitle,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = Color.White,
              textAlign = TextAlign.Center
            )
            Text(
              text = strings.emptyQuoteHint,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.78f),
              textAlign = TextAlign.Center
            )
          }
        } else {
          Column(modifier = Modifier.fillMaxWidth()) {
            // Table Headers
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = strings.thArea,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.75f),
                modifier = Modifier.weight(1f)
              )
              Text(
                text = strings.thEstimate,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White.copy(alpha = 0.75f)
              )
              Spacer(modifier = Modifier.width(44.dp))
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

            items.forEachIndexed { idx, item ->
              if (idx > 0) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 8.dp)
                  .testTag("quote_item_card_${item.id}"),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.roomName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "${item.categoryName(lang)} • ${item.className(lang)} • ${strings.supplyLabel(item.supplyMode)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = QuoteFormatter.formatSizeLabel(item, strings),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OutfitFontFamily),
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                  text = QuoteFormatter.formatPkr(item.totalPkr),
                  style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum"
                  ),
                  color = accentColor
                )

                IconButton(
                  onClick = { onDeleteItem(item.id) },
                  modifier = Modifier.testTag("delete_quote_item_${item.id}")
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.deleteBtn,
                    tint = Color(0xFFFF8A8A),
                    modifier = Modifier.size(19.dp)
                  )
                }
              }
            }
          }
        }

        // Warranty / Touch-up Note Banner
        if (warrantyNote.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color.White.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("card_warranty_note")
          ) {
            Text(
              text = warrantyNote,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.92f),
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
          }
        }

        // Dashed Footer Divider
        Spacer(
          modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .drawBehind {
              drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 2f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
              )
            }
        )

        // Card Footer: Date & Source
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = QuoteFormatter.formatDate(),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = OutfitFontFamily),
            color = Color.White.copy(alpha = 0.8f)
          )
          Text(
            text = strings.cardSourceLabel,
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.SemiBold
            ),
            color = Color.White.copy(alpha = 0.85f)
          )
        }
      }
    }
  }
}

@Composable
private fun PlasticStatTile(
  label: String,
  value: String,
  valueColor: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(13.dp),
    color = Color.White.copy(alpha = 0.09f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White.copy(alpha = 0.8f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall.copy(
          fontFamily = OutfitFontFamily,
          fontWeight = FontWeight.Black,
          fontFeatureSettings = "tnum"
        ),
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}
