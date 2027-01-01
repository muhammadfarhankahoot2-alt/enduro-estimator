package com.example.data.model

enum class AppLang(val code: String) {
  UR("ur"),
  EN("en")
}

enum class AppThemeMode(val key: String) {
  DARK_GOLD("theme-dark"),
  LIGHT_PRO("theme-light"),
  EMERALD("theme-emerald")
}

enum class CardThemeMode(
  val key: String,
  val startHex: String,
  val midHex: String,
  val endHex: String,
  val accentHex: String
) {
  GOLD("vcard-gold", "#1A1D24", "#2C2414", "#111318", "#D4A843"),
  NAVY("vcard-navy", "#0D1B3E", "#1C3D7A", "#091229", "#78A8FF"),
  EMERALD("vcard-emerald", "#0B2B22", "#175C49", "#071914", "#2EC492"),
  MATTE("vcard-matte", "#1C1E22", "#343842", "#121417", "#D8DEE9")
}

enum class CalcMode {
  DIMS,
  TOTAL_FT
}

enum class SupplyMode {
  WITH_MATERIAL,
  LABOR_ONLY
}

data class RateClassItem(
  val id: String,
  val categoryId: String,
  val ur: String,
  val en: String,
  val materialRate: Double,
  val laborRate: Double
) {
  fun displayName(lang: AppLang): String =
    if (lang == AppLang.UR) ur.ifBlank { en } else en.ifBlank { ur }

  fun activeRate(supplyMode: SupplyMode): Double =
    if (supplyMode == SupplyMode.LABOR_ONLY) laborRate else materialRate
}

data class CategoryWithClasses(
  val id: String,
  val ur: String,
  val en: String,
  val classes: List<RateClassItem> = emptyList()
) {
  fun displayName(lang: AppLang): String =
    if (lang == AppLang.UR) ur.ifBlank { en } else en.ifBlank { ur }
}

data class QuoteItem(
  val id: Long,
  val roomName: String,
  val categoryEn: String,
  val categoryUr: String,
  val classEn: String,
  val classUr: String,
  val supplyMode: SupplyMode,
  val isDirectFt: Boolean,
  val lengthFt: Double,
  val lengthIn: Double,
  val widthFt: Double,
  val widthIn: Double,
  val deductSqFt: Double,
  val areaSqFt: Double,
  val totalPkr: Long,
  val createdAt: Long = System.currentTimeMillis(),
  val customDimsLabel: String? = null
) {
  fun categoryName(lang: AppLang): String =
    if (lang == AppLang.UR) categoryUr.ifBlank { categoryEn } else categoryEn.ifBlank { categoryUr }

  fun className(lang: AppLang): String =
    if (lang == AppLang.UR) classUr.ifBlank { classEn } else classEn.ifBlank { classUr }
}

data class MixedBuilderItem(
  val id: Long,
  val catId: String,
  val classId: String,
  val countInput: String = "1",
  val ftInput: String = "180",
  val deductInput: String = "0",
  val labelUr: String = "حصہ",
  val labelEn: String = "Part"
) {
  val parsedCount: Int get() = (countInput.toIntOrNull() ?: 1).coerceAtLeast(1)
  val parsedFt: Double get() = (ftInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val parsedDeduct: Double get() = (deductInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
  val netUnitFt: Double get() = (parsedFt - parsedDeduct).coerceAtLeast(0.0)
  val rowNetFt: Double get() = kotlin.math.round(netUnitFt * parsedCount * 100.0) / 100.0

  fun displayLabel(lang: AppLang): String =
    if (lang == AppLang.UR) labelUr.ifBlank { labelEn } else labelEn.ifBlank { labelUr }
}

data class AppSettings(
  val lang: AppLang = AppLang.UR,
  val theme: AppThemeMode = AppThemeMode.DARK_GOLD,
  val masterName: String = "",
  val shopName: String = "",
  val masterPhone: String = ""
)

data class EstimateResult(
  val grossAreaSqFt: Double,
  val deductSqFt: Double,
  val netAreaSqFt: Double,
  val finalPkr: Long
)

enum class WarrantyPreset {
  STANDARD,
  VALIDITY_ADVANCE,
  FREE_TOUCHUP,
  CUSTOM
}

data class ModeComparison(
  val totalAreaSqFt: Double,
  val withMaterialPkr: Long,
  val laborOnlyPkr: Long
)

object AdminAccessConfig {
  const val HINT_CODE = "Farhan104@2244104"
  const val FINAL_CODE = "9768104"
}

object DefaultSeedData {
  fun freshCategories(): List<CategoryWithClasses> = listOf(
    CategoryWithClasses(
      id = "ceiling",
      ur = "سیلنگ",
      en = "Ceiling",
      classes = listOf(
        RateClassItem("chinioti", "ceiling", "چینیوٹی", "Chinioti", materialRate = 320.0, laborRate = 140.0),
        RateClassItem("spanish", "ceiling", "اسپینش", "Spanish", materialRate = 260.0, laborRate = 115.0),
        RateClassItem("fancy", "ceiling", "فینسی", "Fancy", materialRate = 220.0, laborRate = 95.0)
      )
    ),
    CategoryWithClasses(
      id = "polish",
      ur = "پالش اور دیوار",
      en = "Polish & Wall",
      classes = listOf(
        RateClassItem("polish_work", "polish", "پالش ورک", "Polish Work", materialRate = 140.0, laborRate = 65.0),
        RateClassItem("wall_masking", "polish", "وال ماسکنگ", "Wall Masking", materialRate = 95.0, laborRate = 45.0),
        RateClassItem("wall_model", "polish", "وال ماڈل", "Wall Model", materialRate = 180.0, laborRate = 80.0),
        RateClassItem("wall_ready", "polish", "دیوار تیار کر کے دینا", "Wall Ready", materialRate = 110.0, laborRate = 50.0),
        RateClassItem("paint_berger", "polish", "پینٹ بیس (برجر مال کے ساتھ)", "Paint Base (Berger)", materialRate = 165.0, laborRate = 70.0),
        RateClassItem("full_polish", "polish", "مکمل پالش ورک", "Full Polish", materialRate = 240.0, laborRate = 105.0)
      )
    ),
    CategoryWithClasses(
      id = "pvc",
      ur = "پی وی سی پینل ورک",
      en = "PVC Panel",
      classes = listOf(
        RateClassItem("pvc_std", "pvc", "سٹینڈرڈ پی وی سی", "Standard PVC", materialRate = 190.0, laborRate = 85.0)
      )
    ),
    CategoryWithClasses(
      id = "electric",
      ur = "الیکٹرک ورک",
      en = "Electric",
      classes = listOf(
        RateClassItem("elec_point", "electric", "وائرنگ / پوائنٹ", "Wiring", materialRate = 120.0, laborRate = 60.0)
      )
    )
  )
}
