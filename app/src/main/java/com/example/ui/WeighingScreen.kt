package com.example.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.BuildConfig
import com.example.R
import com.example.data.AppDatabase
import com.example.data.SupplierWithWeighings
import com.example.data.WeighingRepository
import com.example.model.AppTab
import com.example.model.WeightUnit
import com.example.model.WeighingUiState
import com.example.ui.components.BreakdownCard
import com.example.ui.components.GrossWeightCard
import com.example.ui.components.HistoryPane
import com.example.ui.components.ScaleDisplayCard
import com.example.ui.components.SupplierNameDialog
import com.example.ui.components.SupplierSelectorCard
import com.example.ui.components.SuppliersListPane
import com.example.ui.components.TareSectionCard
import com.example.ui.components.UnicodeReportDialog
import com.example.ui.theme.BoxTareAccent
import com.example.ui.theme.PackagingTareAccent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeighingScreen() {
  val viewModel: WeighingViewModel = viewModel(
    factory = viewModelFactory {
      initializer {
        val app = checkNotNull(this[APPLICATION_KEY])
        val dao = AppDatabase.getInstance(app).weighingDao()
        WeighingViewModel(WeighingRepository(dao))
      }
    }
  )

  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val suppliers by viewModel.suppliers.collectAsStateWithLifecycle()
  val allWeighings by viewModel.allWeighings.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current

  var showCreateSupplierDialog by remember { mutableStateOf(false) }
  var showPickSupplierToSaveDialog by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }

  val copiedMsg = stringResource(R.string.msg_copied_clipboard)
  val reportCopiedMsg = stringResource(R.string.msg_report_copied)
  val totalSavedCount = remember(suppliers) { suppliers.sumOf { it.weighings.size } }

  if (uiState.activeTab != AppTab.CALCULATOR) {
    BackHandler {
      viewModel.onTabSelected(AppTab.CALCULATOR)
    }
  }

  val copyTextToClipboard: (String, String) -> Unit = { text, message ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Peso Líquido", text))
    scope.launch {
      snackbarHostState.currentSnackbarData?.dismiss()
      snackbarHostState.showSnackbar(message)
    }
  }

  val shareText: (String) -> Unit = { text ->
    val baseIntent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    val whatsappPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
    var launched = false
    for (pkg in whatsappPackages) {
      try {
        val waIntent = Intent(baseIntent).setPackage(pkg)
        context.startActivity(waIntent)
        launched = true
        break
      } catch (_: ActivityNotFoundException) {
        // Try next package or fallback chooser
      }
    }
    if (!launched) {
      context.startActivity(Intent.createChooser(baseIntent, "Compartilhar relatório"))
    }
  }

  val onCopySingleSummary: () -> Unit = {
    val selectedName = suppliers.firstOrNull { it.supplier.id == uiState.selectedSupplierId }?.supplier?.name
    copyTextToClipboard(viewModel.buildSingleSummaryText(selectedName), copiedMsg)
  }

  val onSaveWeighingClicked: () -> Unit = {
    focusManager.clearFocus()
    val selectedId = uiState.selectedSupplierId
    if (selectedId != null && suppliers.any { it.supplier.id == selectedId }) {
      viewModel.saveCurrentWeighingToSupplier(explicitSupplierId = selectedId) { supplierName ->
        scope.launch {
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(context.getString(R.string.msg_saved_for_supplier, supplierName))
        }
      }
    } else {
      showPickSupplierToSaveDialog = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 720.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
          ),
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Scale,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
              )
              Column {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = stringResource(R.string.screen_subtitle),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          },
          actions = {
            if (uiState.activeTab == AppTab.CALCULATOR) {
              TextButton(
                onClick = {
                  focusManager.clearFocus()
                  viewModel.clearAllInputs()
                },
                enabled = uiState.hasAnyInput,
                modifier = Modifier.testTag("clear_all_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.action_clear_all))
              }
            }
            IconButton(
              onClick = { showAboutDialog = true },
              modifier = Modifier.testTag("about_app_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = stringResource(R.string.cd_about_app),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          },
        )
      },
      bottomBar = {
        if (!isWideScreen) {
          NavigationBar {
            NavigationBarItem(
              selected = uiState.activeTab == AppTab.CALCULATOR,
              onClick = { viewModel.onTabSelected(AppTab.CALCULATOR) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.CALCULATOR) Icons.Rounded.Scale else Icons.Outlined.Scale,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_calculator)) },
              modifier = Modifier.testTag("nav_calculator_tab"),
            )
            NavigationBarItem(
              selected = uiState.activeTab == AppTab.HISTORY,
              onClick = { viewModel.onTabSelected(AppTab.HISTORY) },
              icon = {
                BadgedBox(
                  badge = {
                    if (totalSavedCount > 0) {
                      Badge { Text(totalSavedCount.toString()) }
                    }
                  },
                ) {
                  Icon(
                    imageVector = if (uiState.activeTab == AppTab.HISTORY) Icons.Rounded.History else Icons.Outlined.History,
                    contentDescription = null,
                  )
                }
              },
              label = { Text(stringResource(R.string.nav_history)) },
              modifier = Modifier.testTag("nav_history_tab"),
            )
            NavigationBarItem(
              selected = uiState.activeTab == AppTab.SUPPLIERS,
              onClick = { viewModel.onTabSelected(AppTab.SUPPLIERS) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.SUPPLIERS) Icons.Rounded.Business else Icons.Outlined.Business,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_suppliers)) },
              modifier = Modifier.testTag("nav_suppliers_tab"),
            )
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .imePadding(),
      ) {
        if (isWideScreen) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight(),
            containerColor = MaterialTheme.colorScheme.background,
          ) {
            NavigationRailItem(
              selected = uiState.activeTab == AppTab.CALCULATOR,
              onClick = { viewModel.onTabSelected(AppTab.CALCULATOR) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.CALCULATOR) Icons.Rounded.Scale else Icons.Outlined.Scale,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_calculator)) },
            )
            NavigationRailItem(
              selected = uiState.activeTab == AppTab.HISTORY,
              onClick = { viewModel.onTabSelected(AppTab.HISTORY) },
              icon = {
                BadgedBox(
                  badge = {
                    if (totalSavedCount > 0) {
                      Badge { Text(totalSavedCount.toString()) }
                    }
                  },
                ) {
                  Icon(
                    imageVector = if (uiState.activeTab == AppTab.HISTORY) Icons.Rounded.History else Icons.Outlined.History,
                    contentDescription = null,
                  )
                }
              },
              label = { Text(stringResource(R.string.nav_history)) },
            )
            NavigationRailItem(
              selected = uiState.activeTab == AppTab.SUPPLIERS,
              onClick = { viewModel.onTabSelected(AppTab.SUPPLIERS) },
              icon = {
                Icon(
                  imageVector = if (uiState.activeTab == AppTab.SUPPLIERS) Icons.Rounded.Business else Icons.Outlined.Business,
                  contentDescription = null,
                )
              },
              label = { Text(stringResource(R.string.nav_suppliers)) },
            )
          }
        }

        when (uiState.activeTab) {
          AppTab.CALCULATOR -> {
            if (isWideScreen) {
              ExpandedCalculatorLayout(
                uiState = uiState,
                suppliers = suppliers,
                viewModel = viewModel,
                onCopySummary = onCopySingleSummary,
                onSaveToSupplier = onSaveWeighingClicked,
                onCreateSupplierClick = { showCreateSupplierDialog = true },
              )
            } else {
              CompactCalculatorLayout(
                uiState = uiState,
                suppliers = suppliers,
                viewModel = viewModel,
                onCopySummary = onCopySingleSummary,
                onSaveToSupplier = onSaveWeighingClicked,
                onCreateSupplierClick = { showCreateSupplierDialog = true },
              )
            }
          }

          AppTab.HISTORY -> {
            HistoryPane(
              allWeighings = allWeighings,
              suppliers = suppliers,
              totalDatabaseCount = totalSavedCount,
              searchQuery = uiState.historySearchQuery,
              selectedSupplierFilterId = uiState.historySupplierFilterId,
              selectedDatePreset = uiState.historyDatePreset,
              customDateUtcMillis = uiState.historyCustomDateUtcMillis,
              customDateLabel = uiState.historyCustomDateLabel,
              onSearchChanged = viewModel::onHistorySearchChanged,
              onSupplierFilterChanged = viewModel::onHistorySupplierFilterChanged,
              onDatePresetSelected = viewModel::onHistoryDatePresetSelected,
              onCustomDateSelected = viewModel::onHistoryCustomDateSelected,
              onGenerateReport = viewModel::openUnicodeReport,
              onCopyWeighing = { item ->
                copyTextToClipboard(viewModel.buildSavedWeighingWhatsAppText(item), copiedMsg)
              },
              onDeleteWeighing = viewModel::deleteWeighing,
              modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
              footer = { DeveloperFooter() },
            )
          }

          AppTab.SUPPLIERS -> {
            SuppliersListPane(
              suppliers = suppliers,
              onAddNewSupplierClick = { showCreateSupplierDialog = true },
              onGenerateReport = viewModel::openUnicodeReport,
              onDeleteWeighing = viewModel::deleteWeighing,
              onClearSupplierWeighings = viewModel::clearSupplierWeighings,
              onDeleteSupplier = viewModel::deleteSupplier,
              modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
              footer = { DeveloperFooter() },
            )
          }
        }
      }
    }
  }

  if (showCreateSupplierDialog) {
    SupplierNameDialog(
      title = stringResource(R.string.action_new_supplier),
      confirmLabel = stringResource(R.string.action_save),
      existingSuppliers = emptyList(),
      showExistingPicker = false,
      onDismiss = { showCreateSupplierDialog = false },
      onSelectExisting = {},
      onConfirmNewName = { newName ->
        viewModel.createSupplier(newName)
        showCreateSupplierDialog = false
      },
    )
  }

  if (showPickSupplierToSaveDialog) {
    SupplierNameDialog(
      title = "Salvar pesagem para fornecedor",
      confirmLabel = "Criar e salvar",
      existingSuppliers = suppliers,
      showExistingPicker = true,
      onDismiss = { showPickSupplierToSaveDialog = false },
      onSelectExisting = { supplierId ->
        showPickSupplierToSaveDialog = false
        viewModel.saveCurrentWeighingToSupplier(explicitSupplierId = supplierId) { supplierName ->
          scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(context.getString(R.string.msg_saved_for_supplier, supplierName))
          }
        }
      },
      onConfirmNewName = { newName ->
        showPickSupplierToSaveDialog = false
        viewModel.saveCurrentWeighingToSupplier(supplierNameIfNew = newName) { supplierName ->
          scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(context.getString(R.string.msg_saved_for_supplier, supplierName))
          }
        }
      },
    )
  }

  val reportSupplier = suppliers.firstOrNull { it.supplier.id == uiState.reportSupplierId }
  if (reportSupplier != null) {
    val reportText = viewModel.buildSupplierUnicodeReport(reportSupplier)
    UnicodeReportDialog(
      supplierName = reportSupplier.supplier.name,
      reportText = reportText,
      reportStyle = uiState.reportStyle,
      onStyleChanged = viewModel::onReportStyleChanged,
      onCopyReport = { text ->
        copyTextToClipboard(text, reportCopiedMsg)
      },
      onShareReport = shareText,
      onDismiss = viewModel::closeUnicodeReport,
    )
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      icon = {
        Icon(
          imageVector = Icons.Rounded.Scale,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
      },
      title = {
        Text(
          text = stringResource(R.string.app_name),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = stringResource(R.string.screen_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "Versão ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.developer_credit),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("about_developer_text"),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = { showAboutDialog = false },
          modifier = Modifier.testTag("about_close_button"),
        ) {
          Text(stringResource(R.string.action_close))
        }
      },
    )
  }
}

@Composable
private fun CompactCalculatorLayout(
  uiState: WeighingUiState,
  suppliers: List<SupplierWithWeighings>,
  viewModel: WeighingViewModel,
  onCopySummary: () -> Unit,
  onSaveToSupplier: () -> Unit,
  onCreateSupplierClick: () -> Unit,
) {
  val scrollState = rememberScrollState()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .widthIn(max = 600.dp)
      .padding(horizontal = 16.dp),
  ) {
    ScaleDisplayCard(
      calculation = uiState.calculation,
      compactMode = true,
      modifier = Modifier.padding(top = 4.dp, bottom = 10.dp),
    )

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(scrollState),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      SupplierSelectorCard(
        suppliers = suppliers,
        selectedSupplierId = uiState.selectedSupplierId,
        productNameInput = uiState.productNameInput,
        onProductNameChanged = viewModel::onProductNameChanged,
        onSelectSupplier = viewModel::selectSupplier,
        onCreateNewSupplierClick = onCreateSupplierClick,
        onOpenReportForSupplier = viewModel::openUnicodeReport,
      )

      InputsColumnContent(
        uiState = uiState,
        viewModel = viewModel,
      )

      BreakdownCard(
        calculation = uiState.calculation,
        boxTareInput = uiState.boxTareInput,
        boxTareUnit = uiState.boxTareUnit,
        packagingTareInput = uiState.packagingTareInput,
        packagingTareUnit = uiState.packagingTareUnit,
        onCopySummary = onCopySummary,
        onSaveToSupplier = onSaveToSupplier,
      )

      DeveloperFooter()
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun ExpandedCalculatorLayout(
  uiState: WeighingUiState,
  suppliers: List<SupplierWithWeighings>,
  viewModel: WeighingViewModel,
  onCopySummary: () -> Unit,
  onSaveToSupplier: () -> Unit,
  onCreateSupplierClick: () -> Unit,
) {
  val leftScroll = rememberScrollState()
  val rightScroll = rememberScrollState()

  Row(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(leftScroll),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      SupplierSelectorCard(
        suppliers = suppliers,
        selectedSupplierId = uiState.selectedSupplierId,
        productNameInput = uiState.productNameInput,
        onProductNameChanged = viewModel::onProductNameChanged,
        onSelectSupplier = viewModel::selectSupplier,
        onCreateNewSupplierClick = onCreateSupplierClick,
        onOpenReportForSupplier = viewModel::openUnicodeReport,
      )

      InputsColumnContent(
        uiState = uiState,
        viewModel = viewModel,
      )
      Spacer(modifier = Modifier.height(12.dp))
    }

    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rightScroll),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      ScaleDisplayCard(
        calculation = uiState.calculation,
        compactMode = false,
      )

      BreakdownCard(
        calculation = uiState.calculation,
        boxTareInput = uiState.boxTareInput,
        boxTareUnit = uiState.boxTareUnit,
        packagingTareInput = uiState.packagingTareInput,
        packagingTareUnit = uiState.packagingTareUnit,
        onCopySummary = onCopySummary,
        onSaveToSupplier = onSaveToSupplier,
      )

      DeveloperFooter()
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
private fun DeveloperFooter() {
  Text(
    text = stringResource(R.string.developer_credit),
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
    textAlign = TextAlign.Center,
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 8.dp, bottom = 4.dp)
      .testTag("developer_footer_text"),
  )
}

@Composable
private fun InputsColumnContent(
  uiState: WeighingUiState,
  viewModel: WeighingViewModel,
) {
  val calc = uiState.calculation

  GrossWeightCard(
    grossWeightInput = uiState.grossWeightInput,
    onGrossWeightChanged = viewModel::onGrossWeightChanged,
    onClearGross = viewModel::clearGrossOnly,
  )

  TareSectionCard(
    title = stringResource(R.string.section_boxes_title),
    icon = Icons.Rounded.Inventory2,
    accentColor = BoxTareAccent,
    tareInput = uiState.boxTareInput,
    tareHint = if (uiState.boxTareUnit == WeightUnit.KG) stringResource(R.string.hint_box_tare) else "Ex: 1500",
    tareLabel = stringResource(R.string.label_box_tare),
    tareUnit = uiState.boxTareUnit,
    countInput = uiState.boxCountInput,
    countLabel = stringResource(R.string.label_box_qty),
    totalSectionTareKg = calc.totalBoxTareKg,
    tareTestTag = "box_tare_input",
    countTestTag = "box_count_input",
    unitTagPrefix = "box",
    isLastInputSection = false,
    onTareChanged = viewModel::onBoxTareChanged,
    onUnitChanged = viewModel::onBoxTareUnitChanged,
    onCountChanged = viewModel::onBoxCountChanged,
    onStepCount = viewModel::stepBoxCount,
  )

  TareSectionCard(
    title = stringResource(R.string.section_packaging_title),
    icon = Icons.Rounded.Layers,
    accentColor = PackagingTareAccent,
    tareInput = uiState.packagingTareInput,
    tareHint = if (uiState.packagingTareUnit == WeightUnit.GRAMS) stringResource(R.string.hint_packaging_tare) else "Ex: 0,025",
    tareLabel = stringResource(R.string.label_packaging_tare),
    tareUnit = uiState.packagingTareUnit,
    countInput = uiState.packagingCountInput,
    countLabel = stringResource(R.string.label_packaging_qty),
    totalSectionTareKg = calc.totalPackagingTareKg,
    tareTestTag = "packaging_tare_input",
    countTestTag = "packaging_count_input",
    unitTagPrefix = "packaging",
    isLastInputSection = true,
    onTareChanged = viewModel::onPackagingTareChanged,
    onUnitChanged = viewModel::onPackagingTareUnitChanged,
    onCountChanged = viewModel::onPackagingCountChanged,
    onStepCount = viewModel::stepPackagingCount,
  )
}
