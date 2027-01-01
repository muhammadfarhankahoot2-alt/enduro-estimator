package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MeetingRoom
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.Straighten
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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.CalcMode
import com.example.data.model.CategoryWithClasses
import com.example.data.model.SupplyMode
import com.example.ui.EstimatorUiState
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EnduroThemeTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.util.QuoteFormatter
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorCard(
  state: EstimatorUiState,
  strings: AppStrings,
  onSelectCategory: (String) -> Unit,
  onSetSupplyMode: (SupplyMode) -> Unit,
  onSetCalcMode: (CalcMode) -> Unit,
  onSelectClass: (String) -> Unit,
  onRoomNameChange: (String) -> Unit,
  onLengthFtChange: (String) -> Unit,
  onLengthInChange: (String) -> Unit,
  onWidthFtChange: (String) -> Unit,
  onWidthInChange: (String) -> Unit,
  onDirectSqFtChange: (String) -> Unit,
  onDeductFtChange: (String) -> Unit,
  onCalculateNow: () -> Unit,
  onAddToQuote: () -> Unit,
  onWhatsAppCopy: () -> Unit,
  onShare: () -> Unit,
  onPrintPdf: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  val focusManager = LocalFocusManager.current
  val lang = state.settings.lang
  val activeCategory = state.activeCategory
  val activeClass = state.activeClass
  val estimate = state.estimate
  var classDropdownExpanded by remember { mutableStateOf(false) }

  // Brief scale pulse when user taps Calculate
  var pulsing by remember { mutableStateOf(false) }
  LaunchedEffect(state.calcPulseKey) {
    if (state.calcPulseKey > 0) {
      pulsing = true
      delay(160L)
      pulsing = false
    }
  }
  val priceScale by animateFloatAsState(
    targetValue = if (pulsing) 1.07f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "price_pulse"
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize(),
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
      // Category Tabs
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Rounded.GridView,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = strings.selectCategory,
            style = MaterialTheme.typography.labelMedium,
            color = extra.muted
          )
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          state.categories.forEach { category ->
            CategoryPillTab(
              category = category,
              lang = lang,
              selected = category.id == activeCategory?.id,
              onClick = { onSelectCategory(category.id) }
            )
          }
        }
      }

      // One-Tap Supply Mode Switch (With Material vs Labor Only)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        ModeTogglePill(
          label = strings.supplyWithMaterial,
          selected = state.supplyMode == SupplyMode.WITH_MATERIAL,
          onClick = { onSetSupplyMode(SupplyMode.WITH_MATERIAL) },
          modifier = Modifier
            .weight(1f)
            .testTag("supply_with_material_button")
        )
        ModeTogglePill(
          label = strings.supplyLaborOnly,
          selected = state.supplyMode == SupplyMode.LABOR_ONLY,
          onClick = { onSetSupplyMode(SupplyMode.LABOR_ONLY) },
          modifier = Modifier
            .weight(1f)
            .testTag("supply_labor_only_button")
        )
      }

      // Calculation Mode Switch (Ft + Inch Converter vs Direct Total Ft)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        ModeTogglePill(
          label = strings.modeDims,
          selected = state.calcMode == CalcMode.DIMS,
          onClick = { onSetCalcMode(CalcMode.DIMS) },
          modifier = Modifier
            .weight(1f)
            .testTag("mode_dims_button")
        )
        ModeTogglePill(
          label = strings.modeTotalFt,
          selected = state.calcMode == CalcMode.TOTAL_FT,
          onClick = { onSetCalcMode(CalcMode.TOTAL_FT) },
          modifier = Modifier
            .weight(1f)
            .testTag("mode_total_ft_button")
        )
      }

      // Class / Design Dropdown (No rates exposed on customer screen)
      ExposedDropdownMenuBox(
        expanded = classDropdownExpanded,
        onExpandedChange = {
          if (activeCategory?.classes?.isNotEmpty() == true) {
            classDropdownExpanded = it
          }
        }
      ) {
        val classDisplay = activeClass?.displayName(lang) ?: strings.noClassesInCategory

        OutlinedTextField(
          value = classDisplay,
          onValueChange = {},
          readOnly = true,
          singleLine = true,
          label = { Text(strings.classLabel) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Layers,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
          },
          trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            .testTag("class_dropdown")
        )

        ExposedDropdownMenu(
          expanded = classDropdownExpanded,
          onDismissRequest = { classDropdownExpanded = false }
        ) {
          activeCategory?.classes?.forEach { cls ->
            DropdownMenuItem(
              text = {
                Text(
                  text = cls.displayName(lang),
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (cls.id == activeClass?.id) FontWeight.Bold else FontWeight.Normal
                  ),
                  color = if (cls.id == activeClass?.id) {
                    MaterialTheme.colorScheme.primary
                  } else {
                    MaterialTheme.colorScheme.onSurface
                  },
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              },
              onClick = {
                onSelectClass(cls.id)
                classDropdownExpanded = false
              }
            )
          }
        }
      }

      // Room / Set / Area Name Input
      OutlinedTextField(
        value = state.roomNameInput,
        onValueChange = onRoomNameChange,
        singleLine = true,
        label = { Text(strings.roomNameLabel) },
        placeholder = { Text(strings.roomPlaceholder, color = extra.muted) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.MeetingRoom,
            contentDescription = null,
            tint = extra.muted,
            modifier = Modifier.size(20.dp)
          )
        },
        colors = enduroFieldColors(),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("room_name_input")
      )

      // Feet + Inches Converter Inputs OR Direct Total Ft Input
      if (state.calcMode == CalcMode.DIMS) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
          val fourInRow = maxWidth >= 560.dp
          if (fourInRow) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              NumericDimField(
                value = state.lengthFtInput,
                onValueChange = onLengthFtChange,
                label = strings.lengthFtLabel,
                placeholder = "0",
                imeAction = ImeAction.Next,
                onDone = {},
                modifier = Modifier
                  .weight(1f)
                  .testTag("length_ft_input")
              )
              NumericDimField(
                value = state.lengthInInput,
                onValueChange = onLengthInChange,
                label = strings.lengthInLabel,
                placeholder = "0",
                imeAction = ImeAction.Next,
                onDone = {},
                modifier = Modifier
                  .weight(1f)
                  .testTag("length_in_input")
              )
              NumericDimField(
                value = state.widthFtInput,
                onValueChange = onWidthFtChange,
                label = strings.widthFtLabel,
                placeholder = "0",
                imeAction = ImeAction.Next,
                onDone = {},
                modifier = Modifier
                  .weight(1f)
                  .testTag("width_ft_input")
              )
              NumericDimField(
                value = state.widthInInput,
                onValueChange = onWidthInChange,
                label = strings.widthInLabel,
                placeholder = "0",
                imeAction = ImeAction.Next,
                onDone = {},
                modifier = Modifier
                  .weight(1f)
                  .testTag("width_in_input")
              )
            }
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                NumericDimField(
                  value = state.lengthFtInput,
                  onValueChange = onLengthFtChange,
                  label = strings.lengthFtLabel,
                  placeholder = "0",
                  imeAction = ImeAction.Next,
                  onDone = {},
                  modifier = Modifier
                    .weight(1f)
                    .testTag("length_ft_input")
                )
                NumericDimField(
                  value = state.lengthInInput,
                  onValueChange = onLengthInChange,
                  label = strings.lengthInLabel,
                  placeholder = "0",
                  imeAction = ImeAction.Next,
                  onDone = {},
                  modifier = Modifier
                    .weight(1f)
                    .testTag("length_in_input")
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                NumericDimField(
                  value = state.widthFtInput,
                  onValueChange = onWidthFtChange,
                  label = strings.widthFtLabel,
                  placeholder = "0",
                  imeAction = ImeAction.Next,
                  onDone = {},
                  modifier = Modifier
                    .weight(1f)
                    .testTag("width_ft_input")
                )
                NumericDimField(
                  value = state.widthInInput,
                  onValueChange = onWidthInChange,
                  label = strings.widthInLabel,
                  placeholder = "0",
                  imeAction = ImeAction.Next,
                  onDone = {},
                  modifier = Modifier
                    .weight(1f)
                    .testTag("width_in_input")
                )
              }
            }
          }
        }
      } else {
        OutlinedTextField(
          value = state.directSqFtInput,
          onValueChange = onDirectSqFtChange,
          singleLine = true,
          label = { Text(strings.directFtLabel) },
          placeholder = { Text(strings.directFtPlaceholder, color = extra.muted) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.SquareFoot,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
          },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next
          ),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          textStyle = MaterialTheme.typography.titleMedium.copy(
            fontFamily = OutfitFontFamily,
            fontFeatureSettings = "tnum"
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("direct_sqft_input")
        )
      }

      // Deduction / Minus Ft Input + Read-Only Converted Net Area Preview
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val sideBySide = maxWidth >= 340.dp
        val deductField: @Composable (Modifier) -> Unit = { mod ->
          OutlinedTextField(
            value = state.deductFtInput,
            onValueChange = onDeductFtChange,
            singleLine = true,
            label = {
              Text(
                text = strings.deductFtLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            },
            placeholder = { Text("0", color = extra.muted) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.RemoveCircleOutline,
                contentDescription = null,
                tint = extra.danger,
                modifier = Modifier.size(18.dp)
              )
            },
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Decimal,
              imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
              onDone = {
                focusManager.clearFocus()
                onCalculateNow()
              }
            ),
            colors = enduroFieldColors(),
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.titleMedium.copy(
              fontFamily = OutfitFontFamily,
              fontFeatureSettings = "tnum"
            ),
            modifier = mod.testTag("deduct_ft_input")
          )
        }

        val convertedField: @Composable (Modifier) -> Unit = { mod ->
          OutlinedTextField(
            value = QuoteFormatter.formatConvertedArea(estimate.netAreaSqFt, strings),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = {
              Text(
                text = strings.convertedNetAreaLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Straighten,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
              )
            },
            colors = enduroFieldColors(),
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.titleMedium.copy(
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.Bold,
              fontFeatureSettings = "tnum"
            ),
            modifier = mod.testTag("converted_net_area_field")
          )
        }

        if (sideBySide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            deductField(Modifier.weight(1.08f))
            convertedField(Modifier.weight(0.92f))
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            deductField(Modifier.fillMaxWidth())
            convertedField(Modifier.fillMaxWidth())
          }
        }
      }

      // Live Estimate Output Card with dashed accent border (No rates shown!)
      val accentColor = MaterialTheme.colorScheme.primary
      Box(
        modifier = Modifier
          .fillMaxWidth()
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
            color = accentColor.copy(alpha = 0.78f),
            strokeWidth = 1.5.dp,
            cornerRadius = 16.dp
          )
          .padding(16.dp)
          .testTag("estimate_output_box")
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = extra.accentSoft,
              border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
            ) {
              Text(
                text = "${strings.modeStatusPrefix}: ${strings.supplyLabel(state.supplyMode)}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
            Text(
              text = "${strings.areaLabel}: ${QuoteFormatter.formatArea(estimate.netAreaSqFt)} ${strings.sqFtUnit}",
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
              color = extra.muted
            )
            Text(
              text = QuoteFormatter.formatPkr(estimate.finalPkr),
              style = MaterialTheme.typography.displaySmall.copy(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 32.sp,
                fontFeatureSettings = "tnum"
              ),
              color = accentColor,
              modifier = Modifier
                .scale(priceScale)
                .testTag("price_output")
            )
          }

          // Primary row: Calculate + Add to Quote
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                focusManager.clearFocus()
                onCalculateNow()
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
              ),
              contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
              modifier = Modifier
                .weight(0.95f)
                .minimumInteractiveComponentSize()
                .testTag("calc_now_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.Calculate,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = strings.calcNowBtn,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            Button(
              onClick = {
                focusManager.clearFocus()
                onAddToQuote()
              },
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = MaterialTheme.colorScheme.onPrimary
              ),
              contentPadding = PaddingValues(vertical = 12.dp, horizontal = 10.dp),
              modifier = Modifier
                .weight(1.25f)
                .minimumInteractiveComponentSize()
                .testTag("add_to_quote_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.addToQuote.removePrefix("+ ").trim(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          // Secondary action row: WhatsApp Card Copy, Share, Print / PDF Card
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = onWhatsAppCopy,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, extra.whatsApp.copy(alpha = 0.6f)),
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
              ),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              modifier = Modifier
                .weight(1.25f)
                .minimumInteractiveComponentSize()
                .testTag("copy_wa_single_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                tint = extra.whatsApp,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.waCopy,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            OutlinedButton(
              onClick = onShare,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, extra.border),
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
              ),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              modifier = Modifier
                .weight(0.75f)
                .minimumInteractiveComponentSize()
                .testTag("share_single_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.shareBtn,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }

            OutlinedButton(
              onClick = onPrintPdf,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, extra.border),
              colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
              ),
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
              modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("print_pdf_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.Print,
                contentDescription = null,
                tint = extra.muted,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = strings.printPdf,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun NumericDimField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  imeAction: ImeAction,
  onDone: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    singleLine = true,
    label = {
      Text(
        text = label,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    },
    placeholder = { Text(placeholder, color = extra.muted) },
    keyboardOptions = KeyboardOptions(
      keyboardType = KeyboardType.Decimal,
      imeAction = imeAction
    ),
    keyboardActions = KeyboardActions(onDone = { onDone() }),
    colors = enduroFieldColors(),
    shape = RoundedCornerShape(12.dp),
    textStyle = MaterialTheme.typography.titleMedium.copy(
      fontFamily = OutfitFontFamily,
      fontFeatureSettings = "tnum"
    ),
    modifier = modifier
  )
}

@Composable
private fun ModeTogglePill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else extra.surface2,
    border = BorderStroke(
      width = 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else extra.border
    ),
    modifier = modifier.minimumInteractiveComponentSize()
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun CategoryPillTab(
  category: CategoryWithClasses,
  lang: AppLang,
  selected: Boolean,
  onClick: () -> Unit
) {
  val extra = EnduroThemeTokens.colors
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(999.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else extra.surface2,
    border = BorderStroke(
      width = 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else extra.border
    ),
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .testTag("category_tab_${category.id}")
  ) {
    Text(
      text = category.displayName(lang),
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
      ),
      color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
    )
  }
}

@Composable
fun enduroFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = MaterialTheme.colorScheme.primary,
  unfocusedBorderColor = EnduroThemeTokens.colors.border,
  focusedContainerColor = EnduroThemeTokens.colors.surface2,
  unfocusedContainerColor = EnduroThemeTokens.colors.surface2,
  focusedLabelColor = MaterialTheme.colorScheme.primary,
  unfocusedLabelColor = EnduroThemeTokens.colors.muted,
  focusedTextColor = MaterialTheme.colorScheme.onSurface,
  unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
  cursorColor = MaterialTheme.colorScheme.primary
)
