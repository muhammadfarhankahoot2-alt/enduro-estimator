package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.PlaylistAddCheck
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.CategoryWithClasses
import com.example.data.model.MixedBuilderItem
import com.example.ui.EstimatorUiState
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EnduroThemeTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.util.QuoteFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MixedBuilderCard(
  state: EstimatorUiState,
  strings: AppStrings,
  onAddRow: () -> Unit,
  onFillRandomSample: () -> Unit,
  onApplyToCard: () -> Unit,
  onCategoryChange: (itemId: Long, catId: String) -> Unit,
  onClassChange: (itemId: Long, classId: String) -> Unit,
  onCountChange: (itemId: Long, value: String) -> Unit,
  onFtChange: (itemId: Long, value: String) -> Unit,
  onDeductChange: (itemId: Long, value: String) -> Unit,
  onRemoveRow: (itemId: Long) -> Unit,
  modifier: Modifier = Modifier
) {
  val extra = EnduroThemeTokens.colors
  val accentColor = MaterialTheme.colorScheme.primary
  val lang = state.settings.lang

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("mixed_builder_card"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.border),
    tonalElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Title
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Rounded.DashboardCustomize,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp)
        )
        Text(
          text = strings.mixedTitle,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      // Action buttons (wraps cleanly on compact screens)
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = onAddRow,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, extra.border),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("mixed_add_row_button")
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = strings.mixedAddRowBtn.removePrefix("+ ").trim(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1
          )
        }

        Button(
          onClick = onFillRandomSample,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("mixed_random_sample_button")
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = strings.mixedRandomSampleBtn,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Button(
          onClick = onApplyToCard,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = accentColor,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("mixed_apply_to_card_button")
        ) {
          Icon(Icons.Rounded.PlaylistAddCheck, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = strings.mixedApplyBtn,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      // Dynamic Rows (no per sq.ft rates displayed!)
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        state.mixedItems.forEach { row ->
          val rowAmt = state.mixedRowTotalPkr(row)
          MixedBuilderRowCard(
            row = row,
            rowAmountPkr = rowAmt,
            categories = state.categories,
            lang = lang,
            strings = strings,
            onCategoryChange = { onCategoryChange(row.id, it) },
            onClassChange = { onClassChange(row.id, it) },
            onCountChange = { onCountChange(row.id, it) },
            onFtChange = { onFtChange(row.id, it) },
            onDeductChange = { onDeductChange(row.id, it) },
            onRemove = { onRemoveRow(row.id) }
          )
        }
      }

      // Summary Estimate Box (Total Area + Total PKR, active supply mode pill)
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
          .testTag("mixed_summary_box")
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
          ) {
            Text(
              text = strings.mixedTotalAreaLabel,
              style = MaterialTheme.typography.bodySmall,
              color = extra.muted
            )
            Text(
              text = "${String.format(Locale.US, "%.2f", state.mixedTotalAreaSqFt)} ${strings.ftUnit}",
              style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
              ),
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.testTag("mixed_total_ft_text")
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Text(
            text = QuoteFormatter.formatPkr(state.mixedTotalPkr),
            style = MaterialTheme.typography.headlineSmall.copy(
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.Black,
              fontSize = 24.sp,
              fontFeatureSettings = "tnum"
            ),
            color = accentColor,
            modifier = Modifier.testTag("mixed_total_amount_text")
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MixedBuilderRowCard(
  row: MixedBuilderItem,
  rowAmountPkr: Long,
  categories: List<CategoryWithClasses>,
  lang: AppLang,
  strings: AppStrings,
  onCategoryChange: (String) -> Unit,
  onClassChange: (String) -> Unit,
  onCountChange: (String) -> Unit,
  onFtChange: (String) -> Unit,
  onDeductChange: (String) -> Unit,
  onRemove: () -> Unit
) {
  val extra = EnduroThemeTokens.colors
  val activeCat = categories.firstOrNull { it.id == row.catId } ?: categories.firstOrNull()
  val activeCls = activeCat?.classes?.firstOrNull { it.id == row.classId } ?: activeCat?.classes?.firstOrNull()
  var catExpanded by remember { mutableStateOf(false) }
  var clsExpanded by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = extra.surface2,
    border = BorderStroke(1.dp, extra.border),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("mixed_row_${row.id}")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      // Row Header: Category + Class selectors
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val catPicker: @Composable (Modifier) -> Unit = { mod ->
          ExposedDropdownMenuBox(
            expanded = catExpanded,
            onExpandedChange = { if (categories.isNotEmpty()) catExpanded = it },
            modifier = mod
          ) {
            OutlinedTextField(
              value = activeCat?.displayName(lang).orEmpty(),
              onValueChange = {},
              readOnly = true,
              singleLine = true,
              label = { Text(strings.selectCategory, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
              colors = enduroFieldColors(),
              shape = RoundedCornerShape(10.dp),
              textStyle = MaterialTheme.typography.bodySmall,
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
              expanded = catExpanded,
              onDismissRequest = { catExpanded = false }
            ) {
              categories.forEach { cat ->
                DropdownMenuItem(
                  text = { Text(cat.displayName(lang)) },
                  onClick = {
                    onCategoryChange(cat.id)
                    catExpanded = false
                  }
                )
              }
            }
          }
        }

        val clsPicker: @Composable (Modifier) -> Unit = { mod ->
          ExposedDropdownMenuBox(
            expanded = clsExpanded,
            onExpandedChange = { if (activeCat?.classes?.isNotEmpty() == true) clsExpanded = it },
            modifier = mod
          ) {
            OutlinedTextField(
              value = activeCls?.displayName(lang) ?: strings.noClassesInCategory,
              onValueChange = {},
              readOnly = true,
              singleLine = true,
              label = { Text(strings.classLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
              trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = clsExpanded) },
              colors = enduroFieldColors(),
              shape = RoundedCornerShape(10.dp),
              textStyle = MaterialTheme.typography.bodySmall,
              modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
              expanded = clsExpanded,
              onDismissRequest = { clsExpanded = false }
            ) {
              activeCat?.classes?.forEach { cls ->
                DropdownMenuItem(
                  text = { Text(cls.displayName(lang)) },
                  onClick = {
                    onClassChange(cls.id)
                    clsExpanded = false
                  }
                )
              }
            }
          }
        }

        if (maxWidth >= 320.dp) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            catPicker(Modifier.weight(1f))
            clsPicker(Modifier.weight(1f))
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            catPicker(Modifier.fillMaxWidth())
            clsPicker(Modifier.fillMaxWidth())
          }
        }
      }

      // Numeric Inputs: Count, Ft per Item, Deduct
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = row.countInput,
          onValueChange = onCountChange,
          singleLine = true,
          label = { Text(strings.mixedCountLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next
          ),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(10.dp),
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = OutfitFontFamily,
            fontFeatureSettings = "tnum"
          ),
          modifier = Modifier.weight(0.85f)
        )
        OutlinedTextField(
          value = row.ftInput,
          onValueChange = onFtChange,
          singleLine = true,
          label = { Text(strings.mixedFtPerUnitLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Next
          ),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(10.dp),
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = OutfitFontFamily,
            fontFeatureSettings = "tnum"
          ),
          modifier = Modifier.weight(1.15f)
        )
        OutlinedTextField(
          value = row.deductInput,
          onValueChange = onDeductChange,
          singleLine = true,
          label = { Text(strings.mixedDeductLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done
          ),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(10.dp),
          textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontFamily = OutfitFontFamily,
            fontFeatureSettings = "tnum"
          ),
          modifier = Modifier.weight(1f)
        )
      }

      // Row Result + Delete button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${String.format(Locale.US, "%.2f", row.rowNetFt)} ${strings.ftUnit} → ${QuoteFormatter.formatPkr(rowAmountPkr)}",
          style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum"
          ),
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.weight(1f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
          onClick = onRemove,
          shape = RoundedCornerShape(10.dp),
          color = extra.danger,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("mixed_delete_row_${row.id}")
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.deleteBtn,
              tint = Color.White,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}
