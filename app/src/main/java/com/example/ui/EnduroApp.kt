package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AdminAuthDialog
import com.example.ui.components.AdminPanelOverlay
import com.example.ui.components.AdoptionSuiteCard
import com.example.ui.components.CalculatorCard
import com.example.ui.components.CardToolbarSection
import com.example.ui.components.EnduroHeaderBar
import com.example.ui.components.EnduroSplashOverlay
import com.example.ui.components.MixedBuilderCard
import com.example.ui.components.PlasticEstimateCard
import com.example.ui.components.ProfileSessionCard
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.EnduroEstimatorTheme
import com.example.ui.theme.EnduroThemeTokens
import com.example.util.PlasticCardRenderer
import com.example.util.QuoteShareHelper

@Composable
fun EnduroApp(
  viewModel: EstimatorViewModel = viewModel()
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val strings = stringsFor(state.settings.lang)
  val layoutDir = if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  var confirmNewSessionOpen by remember { mutableStateOf(false) }

  LaunchedEffect(Unit) {
    viewModel.toastEvents.collect { msg ->
      snackbarHostState.showSnackbar(msg)
    }
  }

  fun buildCurrentSingleWhatsAppText(): String {
    val lang = state.settings.lang
    val catName = state.activeCategory?.displayName(lang).orEmpty()
    val clsName = state.activeClass?.displayName(lang).orEmpty()
    return QuoteShareHelper.buildSingleItemText(
      roomName = state.roomNameInput.trim().ifBlank { strings.roomPlaceholder },
      categoryName = catName,
      className = clsName,
      supplyMode = state.supplyMode,
      calcMode = state.calcMode,
      lengthFt = state.parsedLengthFt,
      lengthIn = state.parsedLengthIn,
      widthFt = state.parsedWidthFt,
      widthIn = state.parsedWidthIn,
      estimate = state.estimate,
      settings = state.settings,
      strings = strings
    )
  }

  val activeWarrantyNote = state.activeWarrantyNote(strings)

  fun sharePlasticCardPng() {
    PlasticCardRenderer.renderAndSharePng(
      context = context,
      items = state.quoteItems,
      fallbackSingleItem = viewModel.buildFallbackPrintableItem(),
      supplyMode = state.supplyMode,
      cardTheme = state.cardTheme,
      settings = state.settings,
      advancePkr = state.advancePkr,
      strings = strings,
      warrantyNote = activeWarrantyNote,
      onError = { viewModel.emitToast(strings.pngShareError) }
    )
  }

  fun printPlasticCardPdf() {
    QuoteShareHelper.printQuotePdf(
      context = context,
      items = state.quoteItems,
      fallbackSingleItem = viewModel.buildFallbackPrintableItem(),
      supplyMode = state.supplyMode,
      cardTheme = state.cardTheme,
      settings = state.settings,
      advancePkr = state.advancePkr,
      lang = state.settings.lang,
      strings = strings,
      warrantyNote = activeWarrantyNote,
      onError = { viewModel.emitToast(strings.printError) }
    )
  }

  EnduroEstimatorTheme(
    themeMode = state.settings.theme,
    lang = state.settings.lang
  ) {
    val extra = EnduroThemeTokens.colors
    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
      ) {
        Scaffold(
          containerColor = MaterialTheme.colorScheme.background,
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
              Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(999.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = 12.dp)
              )
            }
          }
        ) { innerPadding ->
          BoxWithConstraints(
            modifier = Modifier
              .fillMaxSize()
              .padding(innerPadding)
          ) {
            val isWide = maxWidth >= 840.dp
            val scrollState = rememberScrollState()

            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .widthIn(max = if (isWide) 1120.dp else 640.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
              ) {
                EnduroHeaderBar(
                  strings = strings,
                  currentTheme = state.settings.theme,
                  onLogoClick = { viewModel.onLogoTapped() },
                  onToggleLanguage = { viewModel.toggleLanguage() },
                  onSelectTheme = { viewModel.setTheme(it) },
                  onNewSession = {
                    val hasAnyData = state.quoteItems.isNotEmpty() ||
                      state.settings.masterName.isNotBlank() ||
                      state.settings.shopName.isNotBlank() ||
                      state.settings.masterPhone.isNotBlank() ||
                      state.advanceInput.isNotBlank() ||
                      state.lengthFtInput.isNotBlank() ||
                      state.lengthInInput.isNotBlank() ||
                      state.widthFtInput.isNotBlank() ||
                      state.widthInInput.isNotBlank() ||
                      state.directSqFtInput.isNotBlank() ||
                      state.deductFtInput.isNotBlank()
                    if (hasAnyData) {
                      confirmNewSessionOpen = true
                    } else {
                      viewModel.startNewSession()
                    }
                  }
                )

                ProfileSessionCard(
                  settings = state.settings,
                  strings = strings,
                  onMasterNameChange = viewModel::updateMasterName,
                  onShopNameChange = viewModel::updateShopName,
                  onMasterPhoneChange = viewModel::updateMasterPhone
                )

                val calculatorBlock: @Composable (Modifier) -> Unit = { mod ->
                  CalculatorCard(
                    state = state,
                    strings = strings,
                    onSelectCategory = viewModel::selectCategory,
                    onSetSupplyMode = viewModel::setSupplyMode,
                    onSetCalcMode = viewModel::setCalcMode,
                    onSelectClass = viewModel::selectClass,
                    onRoomNameChange = viewModel::updateRoomName,
                    onLengthFtChange = viewModel::updateLengthFt,
                    onLengthInChange = viewModel::updateLengthIn,
                    onWidthFtChange = viewModel::updateWidthFt,
                    onWidthInChange = viewModel::updateWidthIn,
                    onDirectSqFtChange = viewModel::updateDirectSqFt,
                    onDeductFtChange = viewModel::updateDeductFt,
                    onCalculateNow = viewModel::calculateNow,
                    onAddToQuote = viewModel::addCurrentToQuote,
                    onWhatsAppCopy = {
                      val text = buildCurrentSingleWhatsAppText()
                      QuoteShareHelper.copyToClipboard(context, strings.title, text)
                      viewModel.emitToast(strings.copied)
                    },
                    onShare = {
                      val text = buildCurrentSingleWhatsAppText()
                      QuoteShareHelper.shareText(context, text, strings.shareBtn)
                    },
                    onPrintPdf = { printPlasticCardPdf() },
                    modifier = mod
                  )
                }

                val cardBlock: @Composable (Modifier) -> Unit = { mod ->
                  Column(
                    modifier = mod,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                  ) {
                    CardToolbarSection(
                      cardTheme = state.cardTheme,
                      advanceInput = state.advanceInput,
                      strings = strings,
                      onSelectCardTheme = viewModel::setCardTheme,
                      onAdvanceChange = viewModel::updateAdvance,
                      onSharePngCard = { sharePlasticCardPng() },
                      onPrintPdf = { printPlasticCardPdf() },
                      onCopyText = {
                        if (state.quoteItems.isEmpty()) {
                          val text = buildCurrentSingleWhatsAppText()
                          QuoteShareHelper.copyToClipboard(context, strings.title, text)
                        } else {
                          val text = QuoteShareHelper.buildFullQuoteText(
                            items = state.quoteItems,
                            settings = state.settings,
                            advancePkr = state.advancePkr,
                            lang = state.settings.lang,
                            strings = strings
                          )
                          QuoteShareHelper.copyToClipboard(context, strings.quoteListTitle, text)
                        }
                        viewModel.emitToast(strings.copied)
                      },
                      onClearCard = viewModel::clearQuote
                    )

                    PlasticEstimateCard(
                      supplyMode = state.supplyMode,
                      cardTheme = state.cardTheme,
                      settings = state.settings,
                      items = state.quoteItems,
                      totalAreaSqFt = state.totalAreaSqFt,
                      grandTotalPkr = state.grandTotalPkr,
                      advancePkr = state.advancePkr,
                      pendingPkr = state.pendingPkr,
                      lang = state.settings.lang,
                      strings = strings,
                      warrantyNote = activeWarrantyNote,
                      onDeleteItem = viewModel::deleteQuoteItem
                    )
                  }
                }

                if (isWide) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                  ) {
                    calculatorBlock(Modifier.weight(0.95f))
                    cardBlock(Modifier.weight(1.05f))
                  }
                } else {
                  calculatorBlock(Modifier.fillMaxWidth())
                  cardBlock(Modifier.fillMaxWidth())
                }

                MixedBuilderCard(
                  state = state,
                  strings = strings,
                  onAddRow = viewModel::addMixedRow,
                  onFillRandomSample = viewModel::fillRandomMixedSample,
                  onApplyToCard = viewModel::applyMixedToCard,
                  onCategoryChange = viewModel::updateMixedCategory,
                  onClassChange = viewModel::updateMixedClass,
                  onCountChange = viewModel::updateMixedCount,
                  onFtChange = viewModel::updateMixedFt,
                  onDeductChange = viewModel::updateMixedDeduct,
                  onRemoveRow = viewModel::removeMixedRow
                )

                AdoptionSuiteCard(
                  state = state,
                  strings = strings,
                  onRefreshComparison = viewModel::notifyComparisonRefreshed,
                  onCopyComparisonWhatsApp = {
                    val text = QuoteShareHelper.buildComparisonWhatsAppText(
                      comparison = state.modeComparison,
                      settings = state.settings,
                      warrantyNote = activeWarrantyNote,
                      strings = strings
                    )
                    QuoteShareHelper.copyToClipboard(context, strings.adoptionTitle, text)
                    viewModel.emitToast(strings.adoptionCopiedToast)
                  },
                  onSelectWarrantyPreset = viewModel::setWarrantyPreset,
                  onCustomWarrantyChange = viewModel::updateCustomWarrantyNote,
                  onQrFallbackCopy = {
                    viewModel.emitToast(strings.copied)
                  }
                )

                Spacer(modifier = Modifier.height(24.dp))
              }
            }
          }
        }

        // Confirm New Estimate dialog
        if (confirmNewSessionOpen) {
          AlertDialog(
            onDismissRequest = { confirmNewSessionOpen = false },
            title = { Text(strings.newSessionConfirmTitle) },
            text = { Text(strings.newSessionConfirmBody) },
            confirmButton = {
              TextButton(
                onClick = {
                  confirmNewSessionOpen = false
                  viewModel.startNewSession()
                },
                colors = ButtonDefaults.textButtonColors(contentColor = extra.danger),
                modifier = Modifier.testTag("confirm_new_session_button")
              ) {
                Text(strings.newSessionBtn)
              }
            },
            dismissButton = {
              TextButton(onClick = { confirmNewSessionOpen = false }) {
                Text(strings.cancelBtn)
              }
            }
          )
        }

        // Secret Admin Auth Dialog
        if (state.showAuthDialog) {
          AdminAuthDialog(
            strings = strings,
            hasError = state.authError,
            onSubmit = viewModel::submitAdminPasscode,
            onDismiss = viewModel::closeAuthDialog
          )
        }

        // Streamlined Admin Rate & Quick Work Panel Overlay
        AdminPanelOverlay(
          visible = state.showAdminPanel,
          lang = state.settings.lang,
          categories = state.categories,
          strings = strings,
          onAddCategory = viewModel::addCategory,
          onDeleteCategory = viewModel::deleteCategory,
          onAddClass = viewModel::addRateClass,
          onUpdateClass = viewModel::updateRateClass,
          onDeleteClass = viewModel::deleteRateClass,
          onClose = viewModel::closeAdminPanel
        )

        // Branded Splash Overlay
        EnduroSplashOverlay(
          visible = state.showSplash,
          strings = strings,
          onTapDismiss = viewModel::dismissSplashNow
        )
      }
    }
  }
}
