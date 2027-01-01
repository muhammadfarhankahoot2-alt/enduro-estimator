package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLang
import com.example.data.model.CategoryWithClasses
import com.example.data.model.RateClassItem
import com.example.ui.i18n.AppStrings
import com.example.ui.theme.EnduroThemeTokens
import com.example.ui.theme.OutfitFontFamily
import com.example.util.QuoteFormatter

@Composable
fun AdminAuthDialog(
  strings: AppStrings,
  hasError: Boolean,
  onSubmit: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val extra = EnduroThemeTokens.colors
  var passcode by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .widthIn(max = 460.dp)
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = extra.accentSoft,
            modifier = Modifier.size(42.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.authTitle,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = strings.authSubtitle,
              style = MaterialTheme.typography.bodySmall,
              color = extra.muted
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(12.dp),
          color = extra.surface2,
          border = BorderStroke(1.dp, extra.border),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = strings.authHintLabel,
            style = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = OutfitFontFamily,
              fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
          )
        }

        OutlinedTextField(
          value = passcode,
          onValueChange = { passcode = it },
          singleLine = true,
          label = { Text(strings.passcodeLabel) },
          isError = hasError,
          supportingText = if (hasError) {
            { Text(strings.wrongCode, color = extra.danger) }
          } else {
            null
          },
          visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          trailingIcon = {
            IconButton(onClick = { passwordVisible = !passwordVisible }) {
              Icon(
                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription = strings.passcodeLabel,
                modifier = Modifier.size(20.dp)
              )
            }
          },
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_passcode_input")
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, extra.border),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("admin_auth_cancel_button")
          ) {
            Text(strings.cancelBtn)
          }
          Button(
            onClick = { onSubmit(passcode) },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("admin_auth_unlock_button")
          ) {
            Text(strings.unlockBtn, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelOverlay(
  visible: Boolean,
  lang: AppLang,
  categories: List<CategoryWithClasses>,
  strings: AppStrings,
  onAddCategory: (ur: String, en: String) -> Unit,
  onDeleteCategory: (String) -> Unit,
  onAddClass: (categoryId: String, ur: String, en: String, materialRate: String, laborRate: String) -> Unit,
  onUpdateClass: (classId: String, ur: String, en: String, materialRate: String, laborRate: String) -> Unit,
  onDeleteClass: (String) -> Unit,
  onClose: () -> Unit
) {
  if (!visible) return

  BackHandler { onClose() }

  val extra = EnduroThemeTokens.colors
  var newCatUr by remember { mutableStateOf("") }
  var newCatEn by remember { mutableStateOf("") }

  var selectedCatId by remember(categories) {
    mutableStateOf(categories.firstOrNull()?.id.orEmpty())
  }
  LaunchedEffect(categories) {
    if (categories.none { it.id == selectedCatId }) {
      selectedCatId = categories.firstOrNull()?.id.orEmpty()
    }
  }
  var catDropdownExpanded by remember { mutableStateOf(false) }
  var newClassUr by remember { mutableStateOf("") }
  var newClassEn by remember { mutableStateOf("") }
  var newClassMaterialRate by remember { mutableStateOf("") }
  var newClassLaborRate by remember { mutableStateOf("") }

  var editingClass by remember { mutableStateOf<RateClassItem?>(null) }
  var pendingDeleteCatId by remember { mutableStateOf<String?>(null) }

  AnimatedVisibility(
    visible = true,
    enter = fadeIn() + slideInVertically { it / 6 },
    exit = fadeOut() + slideOutVertically { it / 6 }
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 820.dp)
          .align(Alignment.TopCenter)
      ) {
        // Top Bar
        Surface(
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, extra.border),
          shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
          tonalElevation = 3.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = extra.accentSoft,
              modifier = Modifier.size(40.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.AdminPanelSettings,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.adminTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = strings.adminSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extra.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier.testTag("admin_close_button")
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = strings.cancelBtn,
                tint = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        // Streamlined Dual-Rate Admin Content
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          // 1. Add New Category
          item {
            AdminSectionCard(title = strings.addCategoryTitle) {
              OutlinedTextField(
                value = newCatUr,
                onValueChange = { newCatUr = it },
                placeholder = { Text(strings.catUrPlaceholder, color = extra.muted) },
                singleLine = true,
                colors = enduroFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("admin_new_cat_ur_input")
              )
              Spacer(modifier = Modifier.height(8.dp))
              OutlinedTextField(
                value = newCatEn,
                onValueChange = { newCatEn = it },
                placeholder = { Text(strings.catEnPlaceholder, color = extra.muted) },
                singleLine = true,
                colors = enduroFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("admin_new_cat_en_input")
              )
              Spacer(modifier = Modifier.height(10.dp))
              Button(
                onClick = {
                  onAddCategory(newCatUr, newCatEn)
                  newCatUr = ""
                  newCatEn = ""
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("admin_add_category_button")
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.saveCategoryBtn, fontWeight = FontWeight.Bold)
              }
            }
          }

          // 2. Add Work / Class & Set Both Dual Rates
          item {
            AdminSectionCard(title = strings.addClassTitle) {
              val selectedCategory = categories.firstOrNull { it.id == selectedCatId }
              ExposedDropdownMenuBox(
                expanded = catDropdownExpanded,
                onExpandedChange = { if (categories.isNotEmpty()) catDropdownExpanded = it }
              ) {
                OutlinedTextField(
                  value = selectedCategory?.displayName(lang).orEmpty(),
                  onValueChange = {},
                  readOnly = true,
                  singleLine = true,
                  label = { Text(strings.thCategory) },
                  trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catDropdownExpanded) },
                  colors = enduroFieldColors(),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .testTag("admin_category_select")
                )
                ExposedDropdownMenu(
                  expanded = catDropdownExpanded,
                  onDismissRequest = { catDropdownExpanded = false }
                ) {
                  categories.forEach { cat ->
                    DropdownMenuItem(
                      text = { Text(cat.displayName(lang)) },
                      onClick = {
                        selectedCatId = cat.id
                        catDropdownExpanded = false
                      }
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              OutlinedTextField(
                value = newClassUr,
                onValueChange = { newClassUr = it },
                placeholder = { Text(strings.classUrPlaceholder, color = extra.muted) },
                singleLine = true,
                colors = enduroFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("admin_new_class_ur_input")
              )
              Spacer(modifier = Modifier.height(8.dp))
              OutlinedTextField(
                value = newClassEn,
                onValueChange = { newClassEn = it },
                placeholder = { Text(strings.classEnPlaceholder, color = extra.muted) },
                singleLine = true,
                colors = enduroFieldColors(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("admin_new_class_en_input")
              )
              Spacer(modifier = Modifier.height(8.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                OutlinedTextField(
                  value = newClassMaterialRate,
                  onValueChange = { newClassMaterialRate = it.filter { c -> c.isDigit() || c == '.' } },
                  label = {
                    Text(
                      text = strings.materialRateShort,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  },
                  placeholder = { Text(strings.materialRatePlaceholder, color = extra.muted) },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  colors = enduroFieldColors(),
                  shape = RoundedCornerShape(12.dp),
                  textStyle = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontFeatureSettings = "tnum"
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("admin_new_class_material_rate_input")
                )
                OutlinedTextField(
                  value = newClassLaborRate,
                  onValueChange = { newClassLaborRate = it.filter { c -> c.isDigit() || c == '.' } },
                  label = {
                    Text(
                      text = strings.laborRateShort,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  },
                  placeholder = { Text(strings.laborRatePlaceholder, color = extra.muted) },
                  singleLine = true,
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                  colors = enduroFieldColors(),
                  shape = RoundedCornerShape(12.dp),
                  textStyle = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = OutfitFontFamily,
                    fontFeatureSettings = "tnum"
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("admin_new_class_labor_rate_input")
                )
              }
              Spacer(modifier = Modifier.height(10.dp))
              Button(
                onClick = {
                  onAddClass(selectedCatId, newClassUr, newClassEn, newClassMaterialRate, newClassLaborRate)
                  newClassUr = ""
                  newClassEn = ""
                  newClassMaterialRate = ""
                  newClassLaborRate = ""
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .minimumInteractiveComponentSize()
                  .testTag("admin_add_class_button")
              ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(strings.saveClassBtn, fontWeight = FontWeight.Bold)
              }
            }
          }

          // 3. Manage Existing Categories & Dual Rates
          item {
            Text(
              text = strings.manageRatesTitle,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onBackground,
              modifier = Modifier.padding(top = 4.dp)
            )
          }

          items(categories, key = { it.id }) { category ->
            AdminCategoryRateCard(
              category = category,
              lang = lang,
              strings = strings,
              onEditClass = { editingClass = it },
              onDeleteClass = onDeleteClass,
              onDeleteCategory = { pendingDeleteCatId = category.id }
            )
          }
        }
      }
    }
  }

  editingClass?.let { cls ->
    EditRateClassDialog(
      item = cls,
      strings = strings,
      onSave = { ur, en, matRate, labRate ->
        onUpdateClass(cls.id, ur, en, matRate, labRate)
        editingClass = null
      },
      onDismiss = { editingClass = null }
    )
  }

  pendingDeleteCatId?.let { catId ->
    AlertDialog(
      onDismissRequest = { pendingDeleteCatId = null },
      title = { Text(strings.deleteCategoryConfirmTitle) },
      text = { Text(strings.deleteCategoryConfirmBody) },
      confirmButton = {
        TextButton(
          onClick = {
            onDeleteCategory(catId)
            pendingDeleteCatId = null
          },
          colors = ButtonDefaults.textButtonColors(contentColor = extra.danger)
        ) {
          Text(strings.deleteBtn)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteCatId = null }) {
          Text(strings.cancelBtn)
        }
      }
    )
  }
}

@Composable
private fun AdminSectionCard(
  title: String,
  content: @Composable () -> Unit
) {
  val extra = EnduroThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.border),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary
      )
      Spacer(modifier = Modifier.height(10.dp))
      content()
    }
  }
}

@Composable
private fun AdminCategoryRateCard(
  category: CategoryWithClasses,
  lang: AppLang,
  strings: AppStrings,
  onEditClass: (RateClassItem) -> Unit,
  onDeleteClass: (String) -> Unit,
  onDeleteCategory: () -> Unit
) {
  val extra = EnduroThemeTokens.colors
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, extra.border),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = category.displayName(lang),
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (lang == AppLang.UR) category.en else category.ur,
            style = MaterialTheme.typography.labelSmall,
            color = extra.muted
          )
        }
        IconButton(onClick = onDeleteCategory) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = strings.deleteBtn,
            tint = extra.danger,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      if (category.classes.isEmpty()) {
        Text(
          text = strings.noClassesInCategory,
          style = MaterialTheme.typography.bodySmall,
          color = extra.muted,
          modifier = Modifier.padding(vertical = 8.dp)
        )
      } else {
        Spacer(modifier = Modifier.height(6.dp))
        category.classes.forEachIndexed { idx, cls ->
          if (idx > 0) {
            HorizontalDivider(color = extra.border, modifier = Modifier.padding(vertical = 2.dp))
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = cls.displayName(lang),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "${strings.materialRateShort}: ${QuoteFormatter.formatPkr(cls.materialRate)} • ${strings.laborRateShort}: ${QuoteFormatter.formatPkr(cls.laborRate)}",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = OutfitFontFamily,
                  fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
            }
            IconButton(onClick = { onEditClass(cls) }) {
              Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = strings.editRateBtn,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
              )
            }
            IconButton(onClick = { onDeleteClass(cls.id) }) {
              Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = strings.deleteBtn,
                tint = extra.danger,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EditRateClassDialog(
  item: RateClassItem,
  strings: AppStrings,
  onSave: (ur: String, en: String, materialRate: String, laborRate: String) -> Unit,
  onDismiss: () -> Unit
) {
  var ur by remember(item) { mutableStateOf(item.ur) }
  var en by remember(item) { mutableStateOf(item.en) }
  var materialRate by remember(item) { mutableStateOf(QuoteFormatter.formatDim(item.materialRate)) }
  var laborRate by remember(item) { mutableStateOf(QuoteFormatter.formatDim(item.laborRate)) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(strings.editRateBtn) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = ur,
          onValueChange = { ur = it },
          label = { Text(strings.classUrPlaceholder) },
          singleLine = true,
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = en,
          onValueChange = { en = it },
          label = { Text(strings.classEnPlaceholder) },
          singleLine = true,
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
          value = materialRate,
          onValueChange = { materialRate = it.filter { c -> c.isDigit() || c == '.' } },
          label = { Text(strings.materialRatePlaceholder) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_class_material_rate_input")
        )
        OutlinedTextField(
          value = laborRate,
          onValueChange = { laborRate = it.filter { c -> c.isDigit() || c == '.' } },
          label = { Text(strings.laborRatePlaceholder) },
          singleLine = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          colors = enduroFieldColors(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("edit_class_labor_rate_input")
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = { onSave(ur, en, materialRate, laborRate) },
        modifier = Modifier.testTag("edit_class_save_button")
      ) {
        Text(strings.saveBtn, fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(strings.cancelBtn)
      }
    }
  )
}
