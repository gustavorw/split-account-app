package com.grw.split_account

import android.app.Application
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.ui.splits.CreateExpenseViewModel
import com.grw.split_account.ui.theme.MoneyTextStyles
import com.grw.split_account.ui.theme.SplitAccountTheme
import com.grw.split_account.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpenseScreen(
    splitId: Long,
    expenseId: Long? = null,
    onBack: () -> Unit,
    onExpenseSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreateExpenseViewModel = viewModel(
        factory = CreateExpenseViewModel.provideFactory(
            LocalContext.current.applicationContext as Application,
            splitId,
            expenseId
        )
    )
) {
    val participants by viewModel.participants.collectAsState()
    val description by viewModel.description.collectAsState()
    val amountText by viewModel.amountText.collectAsState()
    val sharedWithAll by viewModel.sharedWithAll.collectAsState()
    val selectedIds by viewModel.selectedIds.collectAsState()
    val isEditing by viewModel.isEditing.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    val amountCents = parseAmountCents(amountText)
    val canSave = description.isNotBlank() &&
            amountCents > 0L &&
            (sharedWithAll || selectedIds.isNotEmpty()) &&
            !isSubmitting

    CreateExpenseContent(
        participants = participants,
        description = description,
        onDescriptionChange = { viewModel.updateDescription(it) },
        amountText = amountText,
        onAmountTextChange = { viewModel.updateAmountText(it) },
        sharedWithAll = sharedWithAll,
        onSharedWithAllChange = { viewModel.updateSharedWithAll(it) },
        selectedIds = selectedIds,
        onToggleParticipant = { viewModel.toggleParticipant(it) },
        canSave = canSave,
        isEditing = isEditing,
        onBack = onBack,
        onSave = {
            viewModel.saveExpense(onSuccess = onExpenseSaved)
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateExpenseContent(
    participants: List<PersonEntity>,
    description: String,
    onDescriptionChange: (String) -> Unit,
    amountText: String,
    onAmountTextChange: (String) -> Unit,
    sharedWithAll: Boolean,
    onSharedWithAllChange: (Boolean) -> Unit,
    selectedIds: Set<Long>,
    onToggleParticipant: (Long) -> Unit,
    canSave: Boolean,
    isEditing: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = if (!isEditing) "Novo Lançamento" else "Editar Lançamento",
                            style = MaterialTheme.typography.headlineMedium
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
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Button(
                        onClick = onSave,
                        enabled = canSave,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = Spacing.PageMargin,
                                vertical = Spacing.GutterMd
                            )
                            .defaultMinSize(minHeight = Spacing.MinTouchTarget)
                    ) {
                        Text(
                            text = if (!isEditing) "Salvar Lançamento" else "Salvar Alterações",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = Spacing.PageMargin,
                vertical = Spacing.GutterLg
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.GutterLg)
        ) {
            item(key = "campo_descricao") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)) {
                    Text(
                        text = "Nome do lançamento",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = onDescriptionChange,
                        placeholder = {
                            Text(
                                text = "Ex: Bebidas, Sobremesa",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge,
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Next
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "campo_valor") {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs)) {
                    Text(
                        text = "Valor",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = onAmountTextChange,
                        placeholder = {
                            Text(
                                text = "0,00",
                                style = MoneyTextStyles.MonoLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        prefix = {
                            Text(
                                text = "R$ ",
                                style = MoneyTextStyles.MonoMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        textStyle = MoneyTextStyles.MonoLarge,
                        shape = MaterialTheme.shapes.extraSmall,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "checkbox_todos") {
                ShareWithAllCard(
                    checked = sharedWithAll,
                    onCheckedChange = onSharedWithAllChange
                )
            }

            item(key = "participantes_condicionais") {
                androidx.compose.animation.AnimatedVisibility(
                    visible = !sharedWithAll,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.GutterSm)) {
                        Text(
                            text = "Quem participa desta despesa",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        participants.forEach { person ->
                            val selected = person.id in selectedIds
                            ParticipantSelectableRow(
                                name = person.name,
                                checked = selected,
                                onToggle = { onToggleParticipant(person.id) }
                            )
                        }

                        Spacer(modifier = Modifier.height(Spacing.GutterSm))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShareWithAllCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (checked) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val borderColor = if (checked) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) },
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Spacing.GutterLg,
                vertical = Spacing.GutterMd
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.GutterMd)
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.outline
                )
            )
            Text(
                text = "Compartilhar igualmente com todos",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ParticipantSelectableRow(
    name: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (checked) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderColor = if (checked) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = Spacing.MinTouchTarget)
            .clip(MaterialTheme.shapes.extraSmall)
            .clickable(role = Role.Checkbox) { onToggle() },
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = Spacing.GutterLg,
                vertical = Spacing.GutterSm
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.GutterMd)
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.outline
                )
            )
            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

private fun parseAmountCents(text: String): Long {
    val normalized = text.trim().replace(".", "").replace(",", ".")
    val value = normalized.toBigDecimalOrNull() ?: return 0L
    return value.movePointRight(2).toLong().coerceAtLeast(0L)
}

private val previewParticipants = listOf(
    PersonEntity(id = 1L, name = "Ana Silva"),
    PersonEntity(id = 2L, name = "Bruno Costa"),
    PersonEntity(id = 3L, name = "Carlos Lima"),
    PersonEntity(id = 4L, name = "Marina Souza")
)

@Preview(name = "Compartilhar com todos", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CreateExpenseAllPreview() {
    SplitAccountTheme {
        CreateExpenseContent(
            participants = previewParticipants,
            description = "Carnes e Bebidas",
            onDescriptionChange = {},
            amountText = "300,00",
            onAmountTextChange = {},
            sharedWithAll = true,
            onSharedWithAllChange = {},
            selectedIds = emptySet(),
            onToggleParticipant = {},
            canSave = true,
            isEditing = false,
            onBack = {},
            onSave = {}
        )
    }
}

@Preview(name = "Seleção de pessoas", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CreateExpensePartialPreview() {
    SplitAccountTheme {
        CreateExpenseContent(
            participants = previewParticipants,
            description = "Sobremesa",
            onDescriptionChange = {},
            amountText = "20,00",
            onAmountTextChange = {},
            sharedWithAll = false,
            onSharedWithAllChange = {},
            selectedIds = setOf(1L),
            onToggleParticipant = {},
            canSave = true,
            isEditing = true,
            onBack = {},
            onSave = {}
        )
    }
}
