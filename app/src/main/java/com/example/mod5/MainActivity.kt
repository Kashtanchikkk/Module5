package com.example.mod5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mod5.ui.theme.Mod5Theme
object NavStates {
    const val LIST = "list"
    const val NEW_ENTRY = "new_entry"
    const val EDIT_ENTRY = "edit_entry/{fileName}"

    fun editEntry(fileName: String) = "edit_entry/$fileName"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Mod5Theme {
                EntriesApplication()
            }
        }
    }
}

@Composable
fun EntriesApplication(viewModel: EntriesViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = NavStates.LIST) {
        composable(NavStates.LIST) {
            EntriesListScreen(
                viewModel = viewModel,
                onNewEntry = { navController.navigate(NavStates.NEW_ENTRY) },
                onOpenEntry = { entry ->
                    navController.navigate(NavStates.editEntry(entry.fileName))
                }
            )
        }
        composable(NavStates.NEW_ENTRY) {
            EntryEditorScreen(
                entry = null,
                onSave = { title, text ->
                    viewModel.saveEntry(title, text)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavStates.EDIT_ENTRY) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName") ?: return@composable
            val entries by viewModel.entries.collectAsState()
            val entry = entries.find { it.fileName == fileName }

            if (entry != null) {
                EntryEditorScreen(
                    entry = entry,
                    onSave = { title, text ->
                        viewModel.updateEntry(entry, title, text)
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EntriesListScreenPreview() {
    val fakeEntries = listOf(
        Entry(
            fileName = "1.txt",
            title = "test",
            text = "123456",
            timestamp = System.currentTimeMillis()
        ),
        Entry(
            fileName = "2.txt",
            title = "Без заголовка",
            text = "",
            timestamp = System.currentTimeMillis() - 100000
        ),
        Entry(
            fileName = "3.txt",
            title = "Длинный заголовок записи",
            text = "Какой-то длинный текст заметки для превью",
            timestamp = System.currentTimeMillis() - 200000
        ),
    )
    MaterialTheme {
        LazyColumn {
            items(fakeEntries) { entry ->
                EntryItem(entry = entry, onClick = {}, onLongClick = {})
            }
        }
    }
}

@Composable
fun EntriesListScreen(
    viewModel: EntriesViewModel,
    onNewEntry: () -> Unit,
    onOpenEntry: (Entry) -> Unit
) {
    val entries by viewModel.entries.collectAsState()
    var menuOpenFor by remember { mutableStateOf<String?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNewEntry) {
                Icon(Icons.Default.Add, contentDescription = "Новая запись")
            }
        },

        ) { paddingValues ->
        if (entries.isEmpty()) {
            EmptyEntriesState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            LazyColumn(
                contentPadding = paddingValues,
                modifier = Modifier.fillMaxSize()
            ) {
                items(entries, key = { it.fileName }) { entry ->
                    Box {
                        EntryItem(
                            entry = entry,
                            onClick = { onOpenEntry(entry) },
                            onLongClick = { menuOpenFor = entry.fileName }
                        )
                        DropdownMenu(
                            expanded = menuOpenFor == entry.fileName,
                            onDismissRequest = { menuOpenFor = null }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                onClick = {
                                    viewModel.deleteEntry(entry)
                                    menuOpenFor = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EntryItemPreview() {
    val entry = Entry(
        fileName = "1.txt",
        title = "Пример записи",
        text = "Бла бла бла!",
        timestamp = System.currentTimeMillis()
    )
    MaterialTheme {
        EntryItem(entry = entry, onClick = {}, onLongClick = {})
    }
}

@Composable
fun EntryItem(entry: Entry, onClick: () -> Unit, onLongClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = entry.title.ifBlank { "Без заголовка" },
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.preview.ifEmpty { "Пустая запись" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = entry.dateFormatted,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun EmptyEntriesState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "У вас пока нет записей",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Нажмите +, чтобы создать первую",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun EntryEditorScreen(
    entry: Entry?,
    onSave: (title: String, text: String) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf(entry?.title ?: "") }
    var text by remember { mutableStateOf(entry?.text ?: "") }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Заголовок (необязательно)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Текст записи") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                minLines = 6
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Назад")
                }
                Button(
                    onClick = { onSave(title, text) },
                    enabled = text.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Сохранить")
                }
            }
        }
    }
}