package com.grw.split_account

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.grw.split_account.data.local.entity.PersonEntity
import com.grw.split_account.ui.components.HomeMenuCard
import com.grw.split_account.ui.register.RegisterViewModel
import com.grw.split_account.ui.theme.SplitAccountTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SplitAccountTheme(darkTheme = false) {
                val navController: NavHostController = rememberNavController()
                NavHost(navController, startDestination = "home") {
                    composable("home") {
                        HomeScreen(
                            onOpenRegister = { navController.navigate("register") },
                            onSplitsClick = { navController.navigate("splits") },
                        )
                    }
                    composable("register") {
                        RegisterScreen(onBack = { navController.popBackStack() })
                    }
                    composable("splits") {
                        SplitScreen(
                            onBack = { navController.popBackStack() },
                            onNewSplit = { navController.navigate("create_split") },
                            onSplitClick = { splitId -> navController.navigate("split_details/$splitId") },
                        )
                    }
                    composable("create_split") {
                        CreateSplitScreen(
                            onBack = { navController.popBackStack() },
                            onNavigateToPersons = { navController.navigate("register") },
                            onSplitCreated = { navController.popBackStack() },
                        )
                    }
                    composable("split_details/{splitId}") { backStackEntry ->
                        val splitId = backStackEntry.arguments?.getString("splitId")?.toLongOrNull() ?: 0L
                        SplitDetailsScreen(
                            splitId = splitId,
                            onBack = { navController.popBackStack() },
                            onNewExpense = { navController.navigate("create_expense/$splitId") },
                            onEditExpense = { expenseId -> navController.navigate("create_expense/$splitId?expenseId=$expenseId") },
                        )
                    }
                    composable(
                        route = "create_expense/{splitId}?expenseId={expenseId}",
                        arguments = listOf(
                            navArgument("splitId") { type = NavType.LongType },
                            navArgument("expenseId") { type = NavType.LongType; defaultValue = -1L }
                        )
                    ) { backStackEntry ->
                        val splitId = backStackEntry.arguments?.getLong("splitId") ?: 0L
                        val rawExpenseId = backStackEntry.arguments?.getLong("expenseId") ?: -1L
                        val expenseId = if (rawExpenseId > 0L) rawExpenseId else null
                        CreateExpenseScreen(
                            splitId = splitId,
                            expenseId = expenseId,
                            onBack = { navController.popBackStack() },
                            onExpenseSaved = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onOpenRegister: () -> Unit,
    onSplitsClick: () -> Unit,
) {
    Scaffold(
        containerColor = colorScheme.surface,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Rateio Fácil",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = colorScheme.surface,
                    titleContentColor = colorScheme.onSurface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                HomeMenuCard(
                    title = "Pessoas",
                    subtitle = "Cadastre e gerencie participantes",
                    icon = Icons.Outlined.Group,
                    iconContainerColor = colorScheme.primaryContainer,
                    iconTint = colorScheme.onPrimaryContainer,
                    onClick = onOpenRegister,
                )
                HomeMenuCard(
                    title = "Rateios",
                    subtitle = "Crie rateios e divida despesas",
                    icon = Icons.Outlined.ReceiptLong,
                    iconContainerColor = colorScheme.secondaryContainer,
                    iconTint = colorScheme.onSecondaryContainer,
                    onClick = onSplitsClick,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    registerViewModel: RegisterViewModel = viewModel(),
) {
    val persons by registerViewModel.persons.collectAsState(initial = emptyList())
    var personName by remember { mutableStateOf("") }
    var editingPerson by remember { mutableStateOf<PersonEntity?>(null) }
    var editPersonName by remember { mutableStateOf("") }

    fun dismissEditDialog() {
        editingPerson = null
        editPersonName = ""
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = null)
                    }
                },
                title = { Text("Pessoas") },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    placeholder = { Text("Nome da pessoa") },
                    modifier = Modifier
                        .weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorScheme.primary,
                        unfocusedBorderColor = colorScheme.outline,
                        focusedContainerColor = colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = colorScheme.surfaceContainerLowest,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    ),
                    singleLine = true,
                )
                Button(
                    modifier = Modifier.height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary,
                    ),
                    enabled = personName.isNotBlank(),
                    onClick = {
                        registerViewModel.addPerson(personName)
                        personName = ""
                    },
                ) {
                    Text(
                        text = "Cadastrar",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
            if (persons.isEmpty()) {
                Text(
                    text = "Nenhuma pessoa cadastrada ainda.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(persons, key = { it.id }) { person ->
                        val isEditing = editingPerson?.id == person.id
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isEditing) {
                                    colorScheme.primaryContainer.copy(alpha = 0.3f)
                                } else {
                                    colorScheme.surfaceContainerLowest
                                },
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isEditing) colorScheme.primary
                                else colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(40.dp),
                                    shape = CircleShape,
                                    color = colorScheme.primaryContainer,
                                    contentColor = colorScheme.onPrimaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = person.name.firstOrNull()?.uppercase() ?: "?",
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                    }
                                }
                                Text(
                                    text = person.name,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = {
                                        editingPerson = person
                                        editPersonName = person.name
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = "Editar ${person.name}",
                                        tint = if (isEditing) colorScheme.primary
                                        else colorScheme.onSurfaceVariant,
                                    )
                                }
                                IconButton(
                                    modifier = Modifier.size(40.dp),
                                    onClick = {
                                        registerViewModel.deletePerson(person)
                                        if (editingPerson?.id == person.id) dismissEditDialog()
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = "Excluir ${person.name}",
                                        tint = colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingPerson != null) {
        Dialog(onDismissRequest = { dismissEditDialog() }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp),
                shape = RoundedCornerShape(28.dp),
                color = colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, colorScheme.outlineVariant),
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "Editar pessoa",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colorScheme.onSurface,
                    )
                    OutlinedTextField(
                        value = editPersonName,
                        onValueChange = { editPersonName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nome da pessoa") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = colorScheme.outline,
                            focusedContainerColor = colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = colorScheme.surfaceContainerLowest,
                        ),
                        singleLine = true,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            modifier = Modifier.heightIn(min = 48.dp),
                            onClick = { dismissEditDialog() },
                        ) {
                            Text(
                                text = "Cancelar",
                                color = colorScheme.primary,
                            )
                        }
                        Button(
                            modifier = Modifier.height(48.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorScheme.primary,
                                contentColor = colorScheme.onPrimary,
                            ),
                            enabled = editPersonName.isNotBlank(),
                            onClick = {
                                editingPerson?.let { person ->
                                    registerViewModel.updatePerson(person, editPersonName)
                                }
                                dismissEditDialog()
                            },
                        ) {
                            Text("Salvar", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
