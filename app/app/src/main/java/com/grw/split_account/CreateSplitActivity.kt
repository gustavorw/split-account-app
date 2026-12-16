package com.grw.split_account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grw.split_account.ui.splits.CreateSplitEvent
import com.grw.split_account.ui.splits.CreateSplitViewModel
import com.grw.split_account.ui.theme.SplitAccountTheme
import com.grw.split_account.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSplitScreen(
    onBack: () -> Unit,
    onNavigateToPersons: () -> Unit,
    onSplitCreated: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateSplitViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Novo Rateio",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Voltar",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Button(
                        onClick = {
                            viewModel.onEvent(CreateSplitEvent.CreateClick, onSplitCreated)
                        },
                        enabled = uiState.canCreate && !isSubmitting,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Spacing.PageMargin, vertical = Spacing.GutterMd)
                            .defaultMinSize(minHeight = Spacing.MinTouchTarget),
                    ) {
                        Text(
                            text = "Criar Rateio",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = Spacing.PageMargin,
                vertical = Spacing.GutterLg,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterXl),
        ) {
            item {
                OutlinedTextField(
                    value = uiState.splitName,
                    onValueChange = { viewModel.onEvent(CreateSplitEvent.NameChanged(it), {}) },
                    label = { Text("Nome do rateio", style = MaterialTheme.typography.labelLarge) },
                    placeholder = { Text("Ex: Churrasco de Sábado") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small, // 12.dp
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                val totalSelected = uiState.selectedIds.size
                val suffix = if (totalSelected == 1) "selecionado" else "selecionados"
                Text(
                    text = "Selecionar participantes ($totalSelected $suffix)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (uiState.availablePersons.isEmpty()) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.medium, // 16.dp
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.GutterLg),
                            verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm),
                        ) {
                            Text(
                                text = "Nenhuma pessoa cadastrada no aparelho.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            FilledTonalButton(onClick = onNavigateToPersons) {
                                Text("Ir para Cadastro de Pessoas", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            } else {
                items(uiState.availablePersons, key = { it.id }) { person ->
                    val checked = person.id in uiState.selectedIds
                    ParticipantCheckRow(
                        name = person.name,
                        checked = checked,
                        onToggle = { viewModel.onEvent(CreateSplitEvent.ToggleParticipant(person.id), {}) },
                    )
                }
            }
        }
    }
}

@Composable
private fun ParticipantCheckRow(
    name: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    OutlinedCard(
        shape = MaterialTheme.shapes.small, // 12.dp
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (checked) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .padding(horizontal = Spacing.GutterLg, vertical = Spacing.GutterSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.GutterMd),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.outline,
                ),
            )
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateSplitScreenPreview() {
    SplitAccountTheme {
        CreateSplitScreen(
            onBack = {},
            onNavigateToPersons = {},
            onSplitCreated = {},
        )
    }
}
