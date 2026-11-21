package com.kristinakoneva.nutritective.ui.screens.selectallergens

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.navigation.compose.hiltViewModel
import com.kristinakoneva.nutritective.R
import com.kristinakoneva.nutritective.ui.screens.selectallergens.composables.CommonAllergenSelectionItem
import com.kristinakoneva.nutritective.ui.screens.selectallergens.composables.ManuallyAddedAllergenSelectionItem
import com.kristinakoneva.nutritective.ui.shared.accessibility.moveFocusOnTab
import com.kristinakoneva.nutritective.ui.shared.accessibility.sectionHeading
import com.kristinakoneva.nutritective.ui.shared.accessibility.semanticGrid
import com.kristinakoneva.nutritective.ui.shared.accessibility.semanticSection
import com.kristinakoneva.nutritective.ui.shared.base.BaseScreen
import com.kristinakoneva.nutritective.ui.theme.large_icon_size
import com.kristinakoneva.nutritective.ui.theme.nutritectiveButtonColors
import com.kristinakoneva.nutritective.ui.theme.nutritectiveOutlinedTextFieldColors
import com.kristinakoneva.nutritective.ui.theme.spacing_1
import com.kristinakoneva.nutritective.ui.theme.spacing_2
import com.kristinakoneva.nutritective.ui.theme.spacing_3
import com.kristinakoneva.nutritective.ui.theme.spacing_4
import com.kristinakoneva.nutritective.ui.theme.spacing_6
import com.kristinakoneva.nutritective.ui.theme.spacing_8

@Composable
fun SelectAllergensScreen(
    viewModel: SelectAllergensViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    BaseScreen(viewModel = viewModel, eventHandler = { event ->
        when (event) {
            is SelectAllergensEvent.NavigateToUserSettings -> onNavigateBack()
            is SelectAllergensEvent.NavigateBack -> onNavigateBack()
        }

    }) { state ->
        SelectAllergensScreenContent(
            state,
            onAllergenSelected = viewModel::onAllergenSelected,
            onInputTextChanged = viewModel::onInputTextChanged,
            onAddAllergenClicked = viewModel::onAddAllergenClicked,
            onSaveChangesButtonClicked = viewModel::onSaveChangesButtonClicked,
            onNavigateBack = viewModel::onNavigateBack
        )
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SelectAllergensScreenContent(
    state: SelectAllergensState,
    onAllergenSelected: (String) -> Unit,
    onInputTextChanged: (String) -> Unit,
    onAddAllergenClicked: () -> Unit,
    onSaveChangesButtonClicked: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    // two columns at large text sizes, so allergen names fit without being cut off
    val columnCount = if (LocalDensity.current.fontScale >= LARGE_FONT_SCALE) 2 else 3

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.select_allergens_title),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = stringResource(R.string.cd_navigate_back),
                            modifier = Modifier.size(large_icon_size)
                        )
                    }
                }
            )
        }
    ) { _ ->
        Column(
            modifier = Modifier
                .padding(top = spacing_8)
                .verticalScroll(rememberScrollState())
                .fillMaxSize(),
            horizontalAlignment = Alignment.Start
        ) {
            Column(modifier = Modifier.semanticSection(0f)) {
            Text(
                modifier = Modifier
                    .padding(top = spacing_4)
                    .padding(horizontal = spacing_3)
                    .fillMaxSize()
                    .sectionHeading(),
                text = stringResource(R.string.common_allergens_label),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Start,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = spacing_2)
                    .padding(horizontal = spacing_3)
                    .semanticGrid(
                        rowCount = (state.commonAllergens.size + columnCount - 1) / columnCount,
                        columnCount = columnCount,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                maxItemsInEachRow = columnCount
            ) {
                val itemModifier = Modifier
                    .weight(1f)
                    .padding(spacing_1)
                state.commonAllergens.forEachIndexed { index, allergen ->
                    CommonAllergenSelectionItem(
                        name = stringResource(allergen.labelRes),
                        iconRes = allergen.icon,
                        isSelected = state.selectedAllergens.contains(allergen.key),
                        modifier = itemModifier,
                        onClick = { onAllergenSelected(allergen.key) },
                        gridIndex = index,
                        columnCount = columnCount,
                    )
                }
                // keeps the last row's items as wide as the others
                repeat((columnCount - state.commonAllergens.size % columnCount) % columnCount) {
                    Spacer(modifier = itemModifier)
                }
            }
            }

            if (state.manuallyAddedAllergens.isNotEmpty()) {
                Column(modifier = Modifier.semanticSection(1f)) {
                    Text(
                        modifier = Modifier
                            .padding(top = spacing_4)
                            .padding(horizontal = spacing_3)
                            .fillMaxSize()
                            .sectionHeading(),
                        text = stringResource(R.string.manually_added_allergens_label),
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Start,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing_2)
                            .padding(horizontal = spacing_3)
                            .semanticGrid(
                                rowCount = (state.manuallyAddedAllergens.size + columnCount - 1) / columnCount,
                                columnCount = columnCount,
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        maxItemsInEachRow = columnCount
                    ) {
                        val itemModifier = Modifier
                            .weight(1f)
                            .padding(spacing_1)
                        state.manuallyAddedAllergens.forEachIndexed { index, allergen ->
                            ManuallyAddedAllergenSelectionItem(
                                name = allergen,
                                isSelected = state.selectedAllergens.contains(allergen),
                                modifier = itemModifier,
                                onClick = { onAllergenSelected(allergen) },
                                gridIndex = index,
                                columnCount = columnCount,
                            )
                        }
                        repeat((columnCount - state.manuallyAddedAllergens.size % columnCount) % columnCount) {
                            Spacer(modifier = itemModifier)
                        }
                    }
                }
            }

            Column(modifier = Modifier.semanticSection(2f)) {
                Text(
                    modifier = Modifier
                        .padding(top = spacing_4)
                        .padding(horizontal = spacing_3)
                        .fillMaxSize()
                        .sectionHeading(),
                    text = stringResource(R.string.manually_add_allergens_label),
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Start,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = state.inputText.orEmpty(),
                    textStyle = TextStyle(color = Color.Black),
                    onValueChange = onInputTextChanged,
                    label = { Text(stringResource(R.string.enter_allergen_name_label)) },
                    colors = nutritectiveOutlinedTextFieldColors(),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = spacing_3)
                        .padding(horizontal = spacing_3)
                        .moveFocusOnTab(focusManager),
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        }
                    )
                )
                Button(
                    modifier = Modifier
                        .padding(top = spacing_2)
                        .padding(horizontal = spacing_3),
                    onClick = onAddAllergenClicked
                ) {
                    Text(stringResource(R.string.add_allergen))
                }
            }

            Column(modifier = Modifier.semanticSection(3f)) {
                Button(
                    modifier = Modifier
                        .padding(top = spacing_4)
                        .padding(horizontal = spacing_3)
                        .padding(bottom = spacing_6)
                        .fillMaxWidth(),
                    onClick = onSaveChangesButtonClicked,
                    enabled = state.isSaveChangesButtonEnabled,
                    colors = nutritectiveButtonColors(),
                    contentPadding = PaddingValues(spacing_2)
                ) {
                    Text(stringResource(R.string.save_changes).uppercase())
                }
            }
        }
    }
}

private const val LARGE_FONT_SCALE = 1.5f
