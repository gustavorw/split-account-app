package com.grw.split_account

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grw.split_account.ui.splits.ExpenseItem
import com.grw.split_account.ui.splits.PersonItem
import com.grw.split_account.ui.splits.SplitDetailsUiState
import com.grw.split_account.ui.splits.SplitDetailsViewModel
import com.grw.split_account.ui.theme.MoneyTextStyles
import com.grw.split_account.ui.theme.SplitAccountTheme
import com.grw.split_account.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitDetailsScreen(
    splitId: Long,
    onBack: () -> Unit,
    onNewExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplitDetailsViewModel = viewModel(
        factory = SplitDetailsViewModel.provideFactory(
            LocalContext.current.applicationContext as Application,
            splitId
        )
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    SplitDetailsScreenContent(
        uiState = uiState,
        onBack = onBack,
        onNewExpense = onNewExpense,
        onEditExpense = onEditExpense,
        onDeleteExpense = { viewModel.deleteExpense(it) },
        onDeleteSplit = { viewModel.deleteSplit(onBack) },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitDetailsScreenContent(
    uiState: SplitDetailsUiState,
    onBack: () -> Unit,
    onNewExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onDeleteExpense: (ExpenseItem) -> Unit,
    onDeleteSplit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var confirmDeleteSplit by remember { mutableStateOf(false) }
    var expenseToDelete by remember { mutableStateOf<ExpenseItem?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = uiState.splitName.ifBlank { "Rateio" },
                            style = MaterialTheme.typography.headlineMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Voltar"
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "Mais opções"
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Excluir rateio",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        confirmDeleteSplit = true
                                    }
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewExpense,
                shape = MaterialTheme.shapes.medium,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = "Lançamento",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = Spacing.PageMargin,
                end = Spacing.PageMargin,
                top = Spacing.GutterLg,
                bottom = Spacing.Section * 3
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)
        ) {
            item(key = "summary_card") {
                SplitSummaryCard(
                    uiState = uiState,
                    modifier = Modifier.padding(bottom = Spacing.GutterLg)
                )
            }

            item(key = "expenses_header") {
                val count = uiState.expenses.size
                val countLabel = if (count == 1) "1 item" else "$count itens"

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lançamentos",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.expenses.isEmpty()) {
                item(key = "expenses_empty") {
                    EmptyExpensesState()
                }
            } else {
                items(
                    items = uiState.expenses,
                    key = { it.id }
                ) { expense ->
                    val subtitleParticipants = formatExpenseParticipants(
                        expense = expense,
                        participants = uiState.participants
                    )

                    ExpenseItemCard(
                        title = expense.description,
                        subtitle = "$subtitleParticipants • ${expense.amountCents.formatCurrency()}",
                        onEdit = { onEditExpense(expense.id) },
                        onDelete = { expenseToDelete = expense }
                    )
                }
            }
        }
    }

    expenseToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { expenseToDelete = null },
            title = {
                Text(
                    text = "Excluir lançamento?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Deseja remover \"${target.description}\" (${target.amountCents.formatCurrency()}) deste rateio?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExpense(target)
                        expenseToDelete = null
                    }
                ) {
                    Text(
                        text = "Excluir",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { expenseToDelete = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (confirmDeleteSplit) {
        AlertDialog(
            onDismissRequest = { confirmDeleteSplit = false },
            title = {
                Text(
                    text = "Excluir rateio?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Todos os lançamentos de \"${uiState.splitName}\" serão removidos permanentemente.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteSplit = false
                        onDeleteSplit()
                    }
                ) {
                    Text(
                        text = "Excluir",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteSplit = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun SplitSummaryCard(
    uiState: SplitDetailsUiState,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            modifier = Modifier.padding(Spacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Total do Rateio",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = uiState.totalCents.formatCurrency(),
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)
            ) {
                uiState.participantSummary.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.person.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.padding(horizontal = Spacing.GutterXs))
                        Text(
                            text = item.dueCents.formatCurrency(),
                            style = MoneyTextStyles.MonoMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpenseItemCard(
    title: String,
    subtitle: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = Spacing.GutterLg,
                    end = Spacing.GutterSm,
                    top = Spacing.GutterSm,
                    bottom = Spacing.GutterSm
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Editar $title",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Excluir $title",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyExpensesState(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.GutterXl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)
        ) {
            Icon(
                imageVector = Icons.Outlined.ReceiptLong,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Nenhum lançamento ainda",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Toque em + Lançamento para adicionar a primeira despesa.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatExpenseParticipants(
    expense: ExpenseItem,
    participants: List<PersonItem>
): String {
    if (expense.sharedWithAll) return "Todos"

    val names = participants
        .filter { it.id in expense.participantIds }
        .map { it.name }

    return when {
        names.isEmpty() -> "Sem participantes"
        names.size == 1 -> names.first()
        names.size == 2 -> "${names[0]} e ${names[1]}"
        else -> "${names.first()} +${names.size - 1}"
    }
}

private fun Long.formatCurrency(): String {
    val value = this / 100.0
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(value)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SplitDetailsScreenPreview() {
    val ana = PersonItem(id = 1L, name = "Ana Silva")
    val bruno = PersonItem(id = 2L, name = "Bruno Costa")
    val carlos = PersonItem(id = 3L, name = "Carlos Lima")
    val marina = PersonItem(id = 4L, name = "Marina Souza")

    val sampleUiState = SplitDetailsUiState(
        splitId = 1L,
        splitName = "Churrasco de Sábado",
        participants = listOf(ana, bruno, carlos, marina),
        expenses = listOf(
            ExpenseItem(
                id = 1L,
                description = "Carnes e Bebidas",
                amountCents = 30000L,
                sharedWithAll = true,
                participantIds = emptySet()
            ),
            ExpenseItem(
                id = 2L,
                description = "Sobremesa",
                amountCents = 2000L,
                sharedWithAll = false,
                participantIds = setOf(ana.id)
            )
        )
    )

    SplitAccountTheme {
        SplitDetailsScreenContent(
            uiState = sampleUiState,
            onBack = {},
            onNewExpense = {},
            onEditExpense = {},
            onDeleteExpense = {},
            onDeleteSplit = {}
        )
    }
}
