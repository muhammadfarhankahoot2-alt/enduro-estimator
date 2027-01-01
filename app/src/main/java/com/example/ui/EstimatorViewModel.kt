package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AdminAccessConfig
import com.example.data.model.AppLang
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.CalcMode
import com.example.data.model.CardThemeMode
import com.example.data.model.CategoryWithClasses
import com.example.data.model.DefaultSeedData
import com.example.data.model.EstimateResult
import com.example.data.model.MixedBuilderItem
import com.example.data.model.ModeComparison
import com.example.data.model.QuoteItem
import com.example.data.model.RateClassItem
import com.example.data.model.SupplyMode
import com.example.data.model.WarrantyPreset
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.stringsFor
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToLong

data class EstimatorUiState(
  val showSplash: Boolean = true,
  val settings: AppSettings = AppSettings(),
  val cardTheme: CardThemeMode = CardThemeMode.GOLD,
  val supplyMode: SupplyMode = SupplyMode.WITH_MATERIAL,
  val calcMode: CalcMode = CalcMode.DIMS,
  val advanceInput: String = "",
  val categories: List<CategoryWithClasses> = DefaultSeedData.freshCategories(),
  val quoteItems: List<QuoteItem> = emptyList(),
  val activeCategoryId: String = "ceiling",
  val activeClassId: String = "chinioti",
  val roomNameInput: String = "",
  val lengthFtInput: String = "",
  val lengthInInput: String = "",
  val widthFtInput: String = "",
  val widthInInput: String = "",
  val directSqFtInput: String = "",
  val deductFtInput: String = "",
  val calcPulseKey: Int = 0,
  val showAuthDialog: Boolean = false,
  val authError: Boolean = false,
  val showAdminPanel: Boolean = false,
  val mixedItems: List<MixedBuilderItem> = emptyList(),
  val warrantyPreset: WarrantyPreset = WarrantyPreset.STANDARD,
  val customWarrantyNote: String = ""
) {
  val activeCategory: CategoryWithClasses?
    get() = categories.firstOrNull { it.id == activeCategoryId } ?: categories.firstOrNull()

  val activeClass: RateClassItem?
    get() {
      val cat = activeCategory ?: return null
      return cat.classes.firstOrNull { it.id == activeClassId } ?: cat.classes.firstOrNull()
    }

  val parsedLengthFt: Double get() = lengthFtInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val parsedLengthIn: Double get() = lengthInInput.toDoubleOrNull()?.coerceIn(0.0, 11.99) ?: 0.0
  val parsedWidthFt: Double get() = widthFtInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val parsedWidthIn: Double get() = widthInInput.toDoubleOrNull()?.coerceIn(0.0, 11.99) ?: 0.0
  val parsedDirectSqFt: Double get() = directSqFtInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
  val parsedDeductFt: Double get() = deductFtInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

  val estimate: EstimateResult
    get() {
      val gross = if (calcMode == CalcMode.TOTAL_FT) {
        parsedDirectSqFt
      } else {
        val lenTotal = parsedLengthFt + (parsedLengthIn / 12.0)
        val widTotal = parsedWidthFt + (parsedWidthIn / 12.0)
        lenTotal * widTotal
      }
      val deduct = parsedDeductFt
      val net = max(0.0, gross - deduct)
      val rate = activeClass?.activeRate(supplyMode) ?: 0.0
      return EstimateResult(
        grossAreaSqFt = gross,
        deductSqFt = deduct,
        netAreaSqFt = net,
        finalPkr = (net * rate).roundToLong()
      )
    }

  val grandTotalPkr: Long get() = quoteItems.sumOf { it.totalPkr }
  val totalAreaSqFt: Double get() = quoteItems.sumOf { it.areaSqFt }
  val advancePkr: Long get() = (advanceInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0).roundToLong()
  val pendingPkr: Long get() = (grandTotalPkr - advancePkr).coerceAtLeast(0L)

  private fun resolveMixedClass(item: MixedBuilderItem): Pair<CategoryWithClasses, RateClassItem>? {
    val cat = categories.firstOrNull { it.id == item.catId } ?: categories.firstOrNull() ?: return null
    val cls = cat.classes.firstOrNull { it.id == item.classId } ?: cat.classes.firstOrNull() ?: return null
    return cat to cls
  }

  fun mixedRowTotalPkr(item: MixedBuilderItem): Long {
    val (_, cls) = resolveMixedClass(item) ?: return 0L
    val rate = cls.activeRate(supplyMode)
    return (item.rowNetFt * rate).roundToLong()
  }

  val mixedTotalAreaSqFt: Double get() = mixedItems.sumOf { it.rowNetFt }
  val mixedTotalPkr: Long get() = mixedItems.sumOf { mixedRowTotalPkr(it) }

  val modeComparison: ModeComparison
    get() {
      var totalFt = 0.0
      var withMat = 0L
      var laborOnly = 0L
      if (quoteItems.isNotEmpty()) {
        quoteItems.forEach { item ->
          val ft = item.areaSqFt
          totalFt += ft
          val cat = categories.firstOrNull {
            it.ur == item.categoryUr || it.en == item.categoryEn
          }
          val cls = cat?.classes?.firstOrNull {
            it.ur == item.classUr || it.en == item.classEn
          }
          if (cls != null) {
            withMat += (ft * cls.materialRate).roundToLong()
            laborOnly += (ft * cls.laborRate).roundToLong()
          } else {
            withMat += item.totalPkr
            laborOnly += (item.totalPkr * 0.45).roundToLong()
          }
        }
      } else {
        totalFt = estimate.netAreaSqFt
        val cls = activeClass
        if (cls != null) {
          withMat = (totalFt * cls.materialRate).roundToLong()
          laborOnly = (totalFt * cls.laborRate).roundToLong()
        }
      }
      val roundedFt = kotlin.math.round(totalFt * 100.0) / 100.0
      return ModeComparison(
        totalAreaSqFt = roundedFt,
        withMaterialPkr = withMat,
        laborOnlyPkr = laborOnly
      )
    }

  fun activeWarrantyNote(strings: AppStrings): String = when (warrantyPreset) {
    WarrantyPreset.STANDARD -> strings.warrantyOptStandardText
    WarrantyPreset.VALIDITY_ADVANCE -> strings.warrantyOptValidityText
    WarrantyPreset.FREE_TOUCHUP -> strings.warrantyOptTouchupText
    WarrantyPreset.CUSTOM -> customWarrantyNote.trim().ifBlank { strings.warrantyFallbackText }
  }
}

/**
 * Pure in-memory session ViewModel.
 * Every launch and "New Estimate" starts completely fresh.
 */
class EstimatorViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(createFreshState(showSplash = true))
  val uiState: StateFlow<EstimatorUiState> = _uiState.asStateFlow()

  private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

  private var nextQuoteId = 1L
  private var nextMixedId = 1L
  private var logoTapCount = 0
  private var logoTapResetJob: Job? = null

  init {
    viewModelScope.launch {
      delay(1350L)
      _uiState.update { it.copy(showSplash = false) }
    }
  }

  private fun createFreshState(showSplash: Boolean): EstimatorUiState {
    val cats = DefaultSeedData.freshCategories()
    val firstCat = cats.firstOrNull()
    val firstCls = firstCat?.classes?.firstOrNull()
    return EstimatorUiState(
      showSplash = showSplash,
      settings = AppSettings(
        lang = AppLang.UR,
        theme = AppThemeMode.DARK_GOLD,
        masterName = "",
        shopName = "",
        masterPhone = ""
      ),
      cardTheme = CardThemeMode.GOLD,
      supplyMode = SupplyMode.WITH_MATERIAL,
      calcMode = CalcMode.DIMS,
      advanceInput = "",
      categories = cats,
      quoteItems = emptyList(),
      activeCategoryId = firstCat?.id.orEmpty(),
      activeClassId = firstCls?.id.orEmpty(),
      roomNameInput = "",
      lengthFtInput = "",
      lengthInInput = "",
      widthFtInput = "",
      widthInInput = "",
      directSqFtInput = "",
      deductFtInput = "",
      calcPulseKey = 0,
      showAuthDialog = false,
      authError = false,
      showAdminPanel = false,
      mixedItems = buildRandomSampleItems(cats)
    )
  }

  private fun randOneDecimal(min: Double, max: Double): Double {
    val value = Random.nextDouble(min, max)
    return (value * 10.0).roundToLong() / 10.0
  }

  private fun formatOneDecimal(value: Double): String {
    return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
  }

  private data class MixedPreset(
    val catId: String,
    val classId: String,
    val count: Int,
    val minFt: Double,
    val maxFt: Double,
    val labelUr: String,
    val labelEn: String
  )

  private fun buildRandomSampleItems(categories: List<CategoryWithClasses>): List<MixedBuilderItem> {
    val presets = listOf(
      MixedPreset("ceiling", "fancy", 1, 140.0, 220.0, "فینسی کمرہ", "Fancy Room"),
      MixedPreset("ceiling", "spanish", 2, 160.0, 240.0, "اسپینش کمرہ", "Spanish Room"),
      MixedPreset("ceiling", "chinioti", 3, 180.0, 280.0, "چینیوٹی کمرہ", "Chinioti Room")
    )
    val items = mutableListOf<MixedBuilderItem>()
    presets.forEach { preset ->
      val cat = categories.firstOrNull { it.id == preset.catId } ?: categories.firstOrNull() ?: return@forEach
      val cls = cat.classes.firstOrNull { it.id == preset.classId } ?: cat.classes.firstOrNull() ?: return@forEach
      for (i in 1..preset.count) {
        val ft = randOneDecimal(preset.minFt, preset.maxFt)
        items += MixedBuilderItem(
          id = nextMixedId++,
          catId = cat.id,
          classId = cls.id,
          countInput = "1",
          ftInput = formatOneDecimal(ft),
          deductInput = "0",
          labelUr = "${preset.labelUr} $i",
          labelEn = "${preset.labelEn} $i"
        )
      }
    }
    return items
  }

  private fun currentStrings() = stringsFor(_uiState.value.settings.lang)

  fun emitToast(message: String) {
    _toastEvents.tryEmit(message)
  }

  fun dismissSplashNow() {
    _uiState.update { it.copy(showSplash = false) }
  }

  fun startNewSession() {
    val currentLang = _uiState.value.settings.lang
    val currentTheme = _uiState.value.settings.theme
    nextQuoteId = 1L
    nextMixedId = 1L
    val fresh = createFreshState(showSplash = false)
    _uiState.value = fresh.copy(
      settings = fresh.settings.copy(lang = currentLang, theme = currentTheme)
    )
    emitToast(stringsFor(currentLang).sessionResetDone)
  }

  fun toggleLanguage() {
    _uiState.update { state ->
      val nextLang = if (state.settings.lang == AppLang.UR) AppLang.EN else AppLang.UR
      state.copy(settings = state.settings.copy(lang = nextLang))
    }
  }

  fun setTheme(mode: AppThemeMode) {
    _uiState.update { state ->
      state.copy(settings = state.settings.copy(theme = mode))
    }
  }

  fun setCardTheme(mode: CardThemeMode) {
    _uiState.update { it.copy(cardTheme = mode) }
  }

  fun setSupplyMode(mode: SupplyMode) {
    _uiState.update { it.copy(supplyMode = mode) }
  }

  fun setCalcMode(mode: CalcMode) {
    _uiState.update { it.copy(calcMode = mode) }
  }

  fun updateAdvance(value: String) {
    _uiState.update { it.copy(advanceInput = sanitizeDecimal(value)) }
  }

  fun updateMasterName(value: String) {
    _uiState.update { state -> state.copy(settings = state.settings.copy(masterName = value)) }
  }

  fun updateShopName(value: String) {
    _uiState.update { state -> state.copy(settings = state.settings.copy(shopName = value)) }
  }

  fun updateMasterPhone(value: String) {
    _uiState.update { state -> state.copy(settings = state.settings.copy(masterPhone = value)) }
  }

  fun selectCategory(categoryId: String) {
    _uiState.update { state ->
      val cat = state.categories.firstOrNull { it.id == categoryId }
      state.copy(
        activeCategoryId = categoryId,
        activeClassId = cat?.classes?.firstOrNull()?.id.orEmpty()
      )
    }
  }

  fun selectClass(classId: String) {
    _uiState.update { it.copy(activeClassId = classId) }
  }

  fun updateRoomName(value: String) {
    _uiState.update { it.copy(roomNameInput = value) }
  }

  fun updateLengthFt(value: String) {
    _uiState.update { it.copy(lengthFtInput = sanitizeDecimal(value)) }
  }

  fun updateLengthIn(value: String) {
    _uiState.update { it.copy(lengthInInput = sanitizeInch(value)) }
  }

  fun updateWidthFt(value: String) {
    _uiState.update { it.copy(widthFtInput = sanitizeDecimal(value)) }
  }

  fun updateWidthIn(value: String) {
    _uiState.update { it.copy(widthInInput = sanitizeInch(value)) }
  }

  fun updateDirectSqFt(value: String) {
    _uiState.update { it.copy(directSqFtInput = sanitizeDecimal(value)) }
  }

  fun updateDeductFt(value: String) {
    _uiState.update { it.copy(deductFtInput = sanitizeDecimal(value)) }
  }

  private fun sanitizeDecimal(raw: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    if (firstDot == -1) return filtered.take(8)
    val before = filtered.substring(0, firstDot + 1)
    val after = filtered.substring(firstDot + 1).replace(".", "").take(2)
    return (before + after).take(10)
  }

  private fun sanitizeInch(raw: String): String {
    val cleaned = sanitizeDecimal(raw)
    val num = cleaned.toDoubleOrNull() ?: return cleaned
    return if (num >= 12.0) "11.9" else cleaned
  }

  fun calculateNow() {
    val state = _uiState.value
    val strings = stringsFor(state.settings.lang)
    val est = state.estimate
    if (state.activeClass == null) {
      emitToast(strings.noClassesInCategory)
      return
    }
    if (est.grossAreaSqFt <= 0.0) {
      emitToast(
        if (state.calcMode == CalcMode.TOTAL_FT) strings.invalidDirectFt
        else strings.invalidDimensions
      )
      return
    }
    _uiState.update { it.copy(calcPulseKey = it.calcPulseKey + 1) }
    emitToast(strings.calculatedToast)
  }

  fun addCurrentToQuote() {
    val state = _uiState.value
    val strings = stringsFor(state.settings.lang)
    val category = state.activeCategory
    val rateClass = state.activeClass

    if (category == null || rateClass == null) {
      emitToast(strings.noClassesInCategory)
      return
    }

    val est = state.estimate
    if (est.grossAreaSqFt <= 0.0) {
      emitToast(
        if (state.calcMode == CalcMode.TOTAL_FT) strings.invalidDirectFt
        else strings.invalidDimensions
      )
      return
    }

    val roomNumber = state.quoteItems.size + 1
    val defaultRoomName = if (state.settings.lang == AppLang.UR) {
      "کمرہ $roomNumber"
    } else {
      "Room $roomNumber"
    }
    val roomName = state.roomNameInput.trim().ifBlank { defaultRoomName }

    val newItem = QuoteItem(
      id = nextQuoteId++,
      roomName = roomName,
      categoryEn = category.en,
      categoryUr = category.ur,
      classEn = rateClass.en,
      classUr = rateClass.ur,
      supplyMode = state.supplyMode,
      isDirectFt = state.calcMode == CalcMode.TOTAL_FT,
      lengthFt = if (state.calcMode == CalcMode.DIMS) state.parsedLengthFt else 0.0,
      lengthIn = if (state.calcMode == CalcMode.DIMS) state.parsedLengthIn else 0.0,
      widthFt = if (state.calcMode == CalcMode.DIMS) state.parsedWidthFt else 0.0,
      widthIn = if (state.calcMode == CalcMode.DIMS) state.parsedWidthIn else 0.0,
      deductSqFt = est.deductSqFt,
      areaSqFt = est.netAreaSqFt,
      totalPkr = est.finalPkr,
      createdAt = System.currentTimeMillis()
    )

    _uiState.update { current ->
      current.copy(
        quoteItems = listOf(newItem) + current.quoteItems,
        roomNameInput = "",
        deductFtInput = ""
      )
    }
    emitToast(strings.addedToQuote)
  }

  fun buildFallbackPrintableItem(): QuoteItem? {
    val state = _uiState.value
    val cat = state.activeCategory ?: return null
    val cls = state.activeClass ?: return null
    val strings = stringsFor(state.settings.lang)
    val est = state.estimate
    return QuoteItem(
      id = 0L,
      roomName = state.roomNameInput.trim().ifBlank { strings.roomPlaceholder },
      categoryEn = cat.en,
      categoryUr = cat.ur,
      classEn = cls.en,
      classUr = cls.ur,
      supplyMode = state.supplyMode,
      isDirectFt = state.calcMode == CalcMode.TOTAL_FT,
      lengthFt = if (state.calcMode == CalcMode.DIMS) state.parsedLengthFt else 0.0,
      lengthIn = if (state.calcMode == CalcMode.DIMS) state.parsedLengthIn else 0.0,
      widthFt = if (state.calcMode == CalcMode.DIMS) state.parsedWidthFt else 0.0,
      widthIn = if (state.calcMode == CalcMode.DIMS) state.parsedWidthIn else 0.0,
      deductSqFt = est.deductSqFt,
      areaSqFt = est.netAreaSqFt,
      totalPkr = est.finalPkr
    )
  }

  fun deleteQuoteItem(itemId: Long) {
    _uiState.update { state ->
      state.copy(quoteItems = state.quoteItems.filterNot { it.id == itemId })
    }
  }

  fun clearQuote() {
    _uiState.update { it.copy(quoteItems = emptyList()) }
    emitToast(currentStrings().quoteCleared)
  }

  fun onLogoTapped() {
    logoTapCount += 1
    logoTapResetJob?.cancel()
    if (logoTapCount >= 3) {
      logoTapCount = 0
      _uiState.update { it.copy(showAuthDialog = true, authError = false) }
      return
    }
    logoTapResetJob = viewModelScope.launch {
      delay(1200L)
      logoTapCount = 0
    }
  }

  fun closeAuthDialog() {
    _uiState.update { it.copy(showAuthDialog = false, authError = false) }
  }

  fun submitAdminPasscode(input: String) {
    val trimmed = input.trim()
    if (trimmed == AdminAccessConfig.FINAL_CODE) {
      _uiState.update {
        it.copy(showAuthDialog = false, authError = false, showAdminPanel = true)
      }
      emitToast(currentStrings().adminUnlockedHint)
    } else {
      _uiState.update { it.copy(authError = true) }
      emitToast(currentStrings().wrongCode)
    }
  }

  fun closeAdminPanel() {
    _uiState.update { it.copy(showAdminPanel = false) }
  }

  fun addCategory(ur: String, en: String) {
    val cleanUr = ur.trim()
    val cleanEn = en.trim()
    if (cleanUr.isBlank() && cleanEn.isBlank()) {
      emitToast(currentStrings().invalidCategoryInput)
      return
    }
    val newCat = CategoryWithClasses(
      id = "cat_${UUID.randomUUID().toString().take(8)}",
      ur = cleanUr.ifBlank { cleanEn },
      en = cleanEn.ifBlank { cleanUr },
      classes = emptyList()
    )
    _uiState.update { state ->
      state.copy(
        categories = state.categories + newCat,
        activeCategoryId = newCat.id,
        activeClassId = ""
      )
    }
    emitToast(currentStrings().categoryAdded)
  }

  fun deleteCategory(categoryId: String) {
    _uiState.update { state ->
      val updated = state.categories.filterNot { it.id == categoryId }
      val resolvedCat = if (state.activeCategoryId == categoryId) {
        updated.firstOrNull()
      } else {
        updated.firstOrNull { it.id == state.activeCategoryId }
      }
      state.copy(
        categories = updated,
        activeCategoryId = resolvedCat?.id.orEmpty(),
        activeClassId = resolvedCat?.classes?.firstOrNull()?.id.orEmpty()
      )
    }
    emitToast(currentStrings().categoryDeleted)
  }

  fun addRateClass(
    categoryId: String,
    ur: String,
    en: String,
    materialRateText: String,
    laborRateText: String
  ) {
    val cleanUr = ur.trim()
    val cleanEn = en.trim()
    val matRate = materialRateText.toDoubleOrNull()
    val labRate = laborRateText.toDoubleOrNull()
    if (categoryId.isBlank() || (cleanUr.isBlank() && cleanEn.isBlank()) ||
      matRate == null || matRate < 0.0 || labRate == null || labRate < 0.0
    ) {
      emitToast(currentStrings().invalidClassInput)
      return
    }
    val newCls = RateClassItem(
      id = "cls_${UUID.randomUUID().toString().take(8)}",
      categoryId = categoryId,
      ur = cleanUr.ifBlank { cleanEn },
      en = cleanEn.ifBlank { cleanUr },
      materialRate = matRate,
      laborRate = labRate
    )
    _uiState.update { state ->
      val updatedCats = state.categories.map { cat ->
        if (cat.id == categoryId) cat.copy(classes = cat.classes + newCls) else cat
      }
      state.copy(
        categories = updatedCats,
        activeCategoryId = categoryId,
        activeClassId = newCls.id
      )
    }
    emitToast(currentStrings().classAdded)
  }

  fun updateRateClass(
    classId: String,
    ur: String,
    en: String,
    materialRateText: String,
    laborRateText: String
  ) {
    val cleanUr = ur.trim()
    val cleanEn = en.trim()
    val matRate = materialRateText.toDoubleOrNull()
    val labRate = laborRateText.toDoubleOrNull()
    if ((cleanUr.isBlank() && cleanEn.isBlank()) ||
      matRate == null || matRate < 0.0 || labRate == null || labRate < 0.0
    ) {
      emitToast(currentStrings().invalidClassInput)
      return
    }
    _uiState.update { state ->
      val updatedCats = state.categories.map { cat ->
        cat.copy(
          classes = cat.classes.map { cls ->
            if (cls.id == classId) {
              cls.copy(
                ur = cleanUr.ifBlank { cleanEn },
                en = cleanEn.ifBlank { cleanUr },
                materialRate = matRate,
                laborRate = labRate
              )
            } else {
              cls
            }
          }
        )
      }
      state.copy(categories = updatedCats)
    }
    emitToast(currentStrings().classUpdated)
  }

  fun deleteRateClass(classId: String) {
    _uiState.update { state ->
      val updatedCats = state.categories.map { cat ->
        cat.copy(classes = cat.classes.filterNot { it.id == classId })
      }
      val activeCat = updatedCats.firstOrNull { it.id == state.activeCategoryId }
      val nextClsId = if (state.activeClassId == classId) {
        activeCat?.classes?.firstOrNull()?.id.orEmpty()
      } else {
        state.activeClassId
      }
      state.copy(categories = updatedCats, activeClassId = nextClsId)
    }
    emitToast(currentStrings().classDeleted)
  }

  // --- Mixed Package / Random Design Builder actions ---

  fun addMixedRow() {
    _uiState.update { state ->
      val firstCat = state.categories.firstOrNull() ?: return@update state
      val firstClsId = firstCat.classes.firstOrNull()?.id.orEmpty()
      val newRow = MixedBuilderItem(
        id = nextMixedId++,
        catId = firstCat.id,
        classId = firstClsId,
        countInput = "1",
        ftInput = "180",
        deductInput = "0",
        labelUr = "حصہ",
        labelEn = "Part"
      )
      state.copy(mixedItems = state.mixedItems + newRow)
    }
  }

  fun fillRandomMixedSample() {
    _uiState.update { state ->
      state.copy(mixedItems = buildRandomSampleItems(state.categories))
    }
  }

  fun updateMixedCategory(itemId: Long, catId: String) {
    _uiState.update { state ->
      val nextCat = state.categories.firstOrNull { it.id == catId }
      val nextClassId = nextCat?.classes?.firstOrNull()?.id.orEmpty()
      state.copy(
        mixedItems = state.mixedItems.map { item ->
          if (item.id == itemId) item.copy(catId = catId, classId = nextClassId) else item
        }
      )
    }
  }

  fun updateMixedClass(itemId: Long, classId: String) {
    _uiState.update { state ->
      state.copy(
        mixedItems = state.mixedItems.map { item ->
          if (item.id == itemId) item.copy(classId = classId) else item
        }
      )
    }
  }

  fun updateMixedCount(itemId: Long, value: String) {
    val clean = value.filter { it.isDigit() }.take(4)
    _uiState.update { state ->
      state.copy(
        mixedItems = state.mixedItems.map { item ->
          if (item.id == itemId) item.copy(countInput = clean) else item
        }
      )
    }
  }

  fun updateMixedFt(itemId: Long, value: String) {
    val clean = sanitizeDecimal(value)
    _uiState.update { state ->
      state.copy(
        mixedItems = state.mixedItems.map { item ->
          if (item.id == itemId) item.copy(ftInput = clean) else item
        }
      )
    }
  }

  fun updateMixedDeduct(itemId: Long, value: String) {
    val clean = sanitizeDecimal(value)
    _uiState.update { state ->
      state.copy(
        mixedItems = state.mixedItems.map { item ->
          if (item.id == itemId) item.copy(deductInput = clean) else item
        }
      )
    }
  }

  fun removeMixedRow(itemId: Long) {
    _uiState.update { state ->
      state.copy(mixedItems = state.mixedItems.filterNot { it.id == itemId })
    }
  }

  fun applyMixedToCard() {
    val state = _uiState.value
    val strings = stringsFor(state.settings.lang)
    val lang = state.settings.lang
    val newItems = mutableListOf<QuoteItem>()

    state.mixedItems.forEach { row ->
      val cat = state.categories.firstOrNull { it.id == row.catId } ?: state.categories.firstOrNull() ?: return@forEach
      val cls = cat.classes.firstOrNull { it.id == row.classId } ?: cat.classes.firstOrNull() ?: return@forEach
      val netArea = row.rowNetFt
      if (netArea <= 0.0) return@forEach

      val count = row.parsedCount
      val ftDisplay = formatOneDecimal(row.parsedFt)
      val dimsText = if (row.parsedDeduct > 0.0) {
        "${count}×${ftDisplay} (-${formatOneDecimal(row.parsedDeduct)}) ${strings.ftUnit}"
      } else {
        "${count}×${ftDisplay} ${strings.ftUnit}"
      }
      val rate = cls.activeRate(state.supplyMode)
      val label = row.displayLabel(lang).ifBlank { strings.mixedDefaultLabel }

      newItems += QuoteItem(
        id = nextQuoteId++,
        roomName = "$label ×$count",
        categoryEn = cat.en,
        categoryUr = cat.ur,
        classEn = cls.en,
        classUr = cls.ur,
        supplyMode = state.supplyMode,
        isDirectFt = true,
        lengthFt = 0.0,
        lengthIn = 0.0,
        widthFt = 0.0,
        widthIn = 0.0,
        deductSqFt = row.parsedDeduct * count,
        areaSqFt = netArea,
        totalPkr = (netArea * rate).roundToLong(),
        createdAt = System.currentTimeMillis(),
        customDimsLabel = dimsText
      )
    }

    if (newItems.isEmpty()) {
      emitToast(strings.mixedEmptyToast)
      return
    }

    _uiState.update { current ->
      current.copy(quoteItems = newItems + current.quoteItems)
    }
    emitToast(strings.mixedAppliedToast)
  }

  // --- Adoption & Deal-Closing Suite actions ---

  fun setWarrantyPreset(preset: WarrantyPreset) {
    _uiState.update { it.copy(warrantyPreset = preset) }
  }

  fun updateCustomWarrantyNote(note: String) {
    _uiState.update { it.copy(customWarrantyNote = note) }
  }

  fun notifyComparisonRefreshed() {
    emitToast(currentStrings().adoptionUpdatedToast)
  }
}
