package com.devpaul.emergency.ui.details

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.devpaul.core_platform.R as UiTextR
import com.devpaul.core_platform.extension.ResultState
import com.devpaul.core_platform.localization.AppText
import com.devpaul.emergency.domain.entity.GeneralEntity
import com.devpaul.emergency.domain.entity.GeneralEntityItem
import com.devpaul.emergency.ui.details.components.CivilDefenseCard
import com.devpaul.emergency.ui.details.components.GeneralCard
import com.devpaul.emergency.ui.details.components.PoliceCard
import com.devpaul.emergency.ui.details.components.Region
import com.devpaul.emergency.ui.details.components.RegionChooserRow
import com.devpaul.shared.data.skeleton.SkeletonRenderer
import com.devpaul.shared.data.skeleton.SkeletonType
import com.devpaul.shared.domain.normalizeSearch
import com.devpaul.shared.domain.rememberCallActions
import com.devpaul.shared.ui.components.molecules.TopBarPrincipal
import com.devpaul.shared.ui.components.organisms.BaseContentLayout
import com.devpaul.shared.ui.components.organisms.BaseScreenWithState
import org.koin.androidx.compose.koinViewModel

@Composable
fun DetailsScreen(
    navController: NavHostController,
    type: String?,
) {

    val context = LocalContext.current
    val viewModel: DetailsViewModel = koinViewModel()
    val actions = rememberCallActions(
        onDenied = {
            Toast.makeText(context, AppText.get(UiTextR.string.ui_call_permission_denied_137c0), Toast.LENGTH_SHORT).show()
        }
    )

    BaseScreenWithState(
        viewModel = viewModel,
        navController = navController,
        onInit = { _, _ ->
            viewModel.getTypeService(type = type)
        },
        onUiEvent = { event, _ ->
            when (event) {
                is DetailsUiEvent.RequireCallPermission -> {
                    actions.openDialer(event.phone)
                }
            }
        }

    ) { _, uiState, onIntent, _, _ ->
        BaseContentLayout(
            isBodyScrollable = false,
            applyBottomPaddingWhenNoFooter = true,
            header = {
                TopBarPrincipal(
                    style = 2,
                    onStartIconClick = { navController.popBackStack() },
                )
            },
            body = {
                DetailBody(
                    uiState = uiState,
                    onIntent = onIntent,
                )
            }
        )
    }
}

@Composable
fun DetailBody(
    uiState: DetailsUiState,
    onIntent: (DetailsUiIntent) -> Unit
) {
    if (uiState.generalCase) {
        GeneralCase(uiState = uiState, onIntent = onIntent)
        return
    }

    if (uiState.securityCase) {
        SecurityCase(uiState = uiState)
        return
    }

    if (uiState.policeCase) {
        PoliceCase(uiState = uiState, onIntent = onIntent)
        return
    }

    if (uiState.civilCase) {
        CivilDefenseCase(uiState = uiState, onIntent = onIntent)
        return
    }
}

@Composable
fun GeneralCase(
    uiState: DetailsUiState,
    onIntent: (DetailsUiIntent) -> Unit
) {
    when (val state = uiState.general) {
        is ResultState.Loading -> {
            SkeletonRenderer(type = SkeletonType.GENERAL_EMERGENCY)
        }

        is ResultState.Success -> {
            val data = state.response.data

            var query by rememberSaveable { mutableStateOf("") }

            val filtered = remember(query, data) {
                if (query.isBlank()) data
                else {
                    val q = query.normalizeSearch()
                    data.filter { item ->
                        item.key.normalizeSearch().contains(q)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(AppText.get(UiTextR.string.ui_search_by_district_or_address_6ce5b)) },
                    placeholder = { Text(AppText.get(UiTextR.string.ui_e_g_police_fire_department_and_civil_f5508)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { /* opcional: cerrar teclado */ }
                    )
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = AppText.get(UiTextR.string.ui_no_results_found_379d8),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    filtered.forEach { item ->
                        GeneralCard(item = item, onIntent = onIntent)
                    }
                }
            }
        }

        is ResultState.Error -> {
            EmergencyError(error = state.message, onIntent = onIntent)
        }

        else -> Unit
    }
}

@Composable
fun EmergencyError(
    error: String,
    onIntent: (DetailsUiIntent) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Button(
                    onClick = { onIntent(DetailsUiIntent.CallGeneralService) },
                    modifier = Modifier.height(36.dp)
                ) { Text(AppText.get(UiTextR.string.retry)) }
            }
        }
    }
}

@Composable
fun CivilDefenseCase(
    uiState: DetailsUiState,
    onIntent: (DetailsUiIntent) -> Unit
) {
    when (val state = uiState.civilDefense) {
        is ResultState.Loading -> {
            SkeletonRenderer(type = SkeletonType.CIVIL_DEFENSE_EMERGENCY)
        }

        is ResultState.Success -> {
            val data = state.response.data
            var selected by remember { mutableStateOf(Region.Provincias) }
            var query by rememberSaveable { mutableStateOf("") }

            val filtered = remember(query, data) {
                if (query.isBlank()) data
                else {
                    val q = query.normalizeSearch()
                    data.filter { item ->
                        item.key.normalizeSearch().contains(q)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                RegionChooserRow(
                    selected = selected,
                    onSelect = { region ->
                        selected = region
                        if (region == Region.Lima) {
                            println("⚡ Mostrar solo Lima")
                        } else if (region == Region.Provincias) {
                            println("⚡ Mostrar solo Provincias")
                        }
                    },
                    limaEnabled = false
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(AppText.get(UiTextR.string.ui_search_by_district_or_address_6ce5b)) },
                    placeholder = { Text(AppText.get(UiTextR.string.ui_e_g_police_fire_department_and_civil_f5508)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { /* opcional: cerrar teclado */ }
                    )
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = AppText.get(UiTextR.string.ui_no_results_found_379d8),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    filtered.forEach { item ->
                        CivilDefenseCard(item = item, onIntent = onIntent)
                    }
                }
            }
        }

        is ResultState.Error -> {
            EmergencyError(error = state.message, onIntent = onIntent)
        }

        else -> Unit
    }
}

@Composable
fun SecurityCase(
    uiState: DetailsUiState,
) {
    when (val state = uiState.limaSecurity) {
        is ResultState.Loading -> {
            // Show loading state
        }

        is ResultState.Success -> {
            // Display security case details
        }

        is ResultState.Error -> {
            // Show error message
        }

        else -> Unit
    }
}

@Composable
fun PoliceCase(
    uiState: DetailsUiState,
    onIntent: (DetailsUiIntent) -> Unit
) {
    when (val state = uiState.police) {
        is ResultState.Loading -> {
            SkeletonRenderer(type = SkeletonType.CIVIL_DEFENSE_EMERGENCY)
        }

        is ResultState.Success -> {
            val data = state.response.data

            var query by rememberSaveable { mutableStateOf("") }

            val filtered = remember(query, data) {
                if (query.isBlank()) data
                else {
                    val q = query.normalizeSearch()
                    data.filter { item ->
                        item.district.normalizeSearch().contains(q) ||
                                item.address.normalizeSearch().contains(q)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                RegionChooserRow(
                    selected = uiState.selectedPoliceRegion,
                    onSelect = { region -> onIntent(DetailsUiIntent.ChangePoliceRegion(region)) },
                    limaEnabled = true
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text(AppText.get(UiTextR.string.ui_search_by_district_or_address_6ce5b)) },
                    placeholder = { Text(AppText.get(UiTextR.string.ui_e_g_san_isidro_canaval_y_moreyra_f7d11)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { /* opcional: cerrar teclado */ }
                    )
                )

                if (filtered.isEmpty()) {
                    Text(
                        text = AppText.get(UiTextR.string.ui_no_results_found_379d8),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    filtered.forEach { item ->
                        PoliceCard(item = item, onIntent = onIntent)
                    }
                }
            }
        }

        is ResultState.Error -> {
            EmergencyError(error = state.message, onIntent = onIntent)
        }

        else -> Unit
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EmergencyCardPreview() {
    CivilDefenseCard(
        item = GeneralEntityItem(
            key = AppText.get(UiTextR.string.ui_national_police_0f9a0),
            value = listOf("123456789", "987654321 (Emergencias)", "555-1234 (Oficina)")
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EmergencyErrorPreview() {
    EmergencyError(
        error = AppText.get(UiTextR.string.ui_an_unexpected_error_occurred_7cd6c),
        onIntent = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CivilDefenseCasePreview() {
    val fakeData = listOf(
        GeneralEntityItem(
            key = "Cusco",
            value = listOf("084 240 658", "984 628 573 (Emergencias)")
        ),
        GeneralEntityItem(
            key = "Arequipa",
            value = listOf("054 430 101", "958 534 755 (Central)")
        )
    )

    CivilDefenseCase(
        uiState = DetailsUiState(
            civilDefense = ResultState.Success(
                GeneralEntity(
                    status = 200,
                    data = fakeData,
                )
            )
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GeneralCaseLoadingPreview() {
    CivilDefenseCase(
        uiState = DetailsUiState(
            civilDefense = ResultState.Loading
        ),
        onIntent = {}
    )
}
