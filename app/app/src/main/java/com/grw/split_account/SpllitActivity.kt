package com.grw.split_account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import com.grw.split_account.ui.splits.SplitViewModel
import com.grw.split_account.ui.theme.MoneyTextStyles
import com.grw.split_account.ui.theme.SplitAccountTheme
import com.grw.split_account.ui.theme.Spacing
import java.text.NumberFormat
import java.util.Locale

data class SplitItemUi(
    val id: Long,
    val name: String,
    val participantCount: Int,
    val totalCents: Long,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitScreen(
    onBack: () -> Unit,
    onNewSplit: () -> Unit,
    onSplitClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    splitViewModel: SplitViewModel = viewModel(),
) {
    val splits by splitViewModel.splits.collectAsState(initial = emptyList())

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Rateios",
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
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewSplit,
                shape = MaterialTheme.shapes.medium, // 16.dp
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                    )
                },
                text = {
                    Text(
                        text = "Novo Rateio",
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )
        },
    ) { innerPadding ->
        if (splits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(Spacing.PageMargin),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.GutterMd),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Nenhum rateio cadastrado ainda.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilledTonalButton(onClick = onNewSplit) {
                        Text("Criar primeiro rateio", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = Spacing.PageMargin,
                    end = Spacing.PageMargin,
                    top = Spacing.GutterLg,
                    bottom = 96.dp, // espaço livre para o FAB
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.GutterMd),
            ) {
                items(splits, key = { it.id }) { split ->
                    SplitCard(
                        split = split,
                        onClick = { onSplitClick(split.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SplitCard(
    split: SplitItemUi,
    onClick: () -> Unit,
) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium, // 16.dp
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.GutterLg), // 16.dp
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = Spacing.GutterMd),
                verticalArrangement = Arrangement.spacedBy(Spacing.GutterXs),
            ) {
                Text(
                    text = split.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ) {
                    val suffix = if (split.participantCount == 1) "participante" else "participantes"
                    Text(
                        text = "${split.participantCount} $suffix",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(
                            horizontal = Spacing.GutterSm,
                            vertical = Spacing.GutterXs,
                        ),
                    )
                }
            }

            Text(
                text = split.totalCents.formatCurrency(),
                style = MoneyTextStyles.MonoLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

private fun Long.formatCurrency(): String {
    val value = this / 100.0
    return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(value)
}

@Preview(showBackground = true)
@Composable
private fun SplitScreenPreview() {
    SplitAccountTheme {
        SplitScreen(
            onBack = {},
            onNewSplit = {},
            onSplitClick = {},
        )
    }
}
