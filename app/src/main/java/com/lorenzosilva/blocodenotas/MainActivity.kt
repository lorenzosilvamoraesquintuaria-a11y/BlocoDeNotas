package com.lorenzosilva.blocodenotas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lorenzosilva.blocodenotas.data.Note
import kotlinx.coroutines.delay

private val Accent = Color(0xFF6558D3)
private val SoftAccent = Color(0xFFECEAFF)

class MainActivity : ComponentActivity() {
    private val viewModel: NotesViewModel by viewModels {
        val repository = (application as NotesApplication).repository
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                NotesViewModel(repository) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NotesApp(viewModel) }
    }
}

@Composable
private fun NotesApp(viewModel: NotesViewModel) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Note?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }
    var darkMode by remember { mutableStateOf(false) }
    var favoritesOnly by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme(
            primary = Color(0xFFB8AEFF),
            background = Color(0xFF11121A),
            surface = Color(0xFF1B1D29)
        ) else lightColorScheme(
            primary = Accent,
            background = Color(0xFFF8F8FC),
            surface = Color.White
        )
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { editing = null; showEditor = true },
                    containerColor = Accent,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Criar nova nota")
                }
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "SUAS IDEIAS",
                            color = Accent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Minhas notas",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = { darkMode = !darkMode },
                        modifier = Modifier.semantics {
                            contentDescription =
                                if (darkMode) "Ativar tema claro" else "Ativar tema escuro"
                        }
                    ) {
                        Text(if (darkMode) "☀" else "☾", style = MaterialTheme.typography.titleLarge)
                    }
                }

                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Pesquisar notas",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                                .semantics { contentDescription = "Pesquisar notas" },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(
                                        "Buscar nas suas notas...",
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                inner()
                            }
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${notes.size} ${if (notes.size == 1) "nota salva" else "notas salvas"}",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text("Favoritas") },
                        leadingIcon = {
                            Icon(
                                if (favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))
                val filtered = notes.filter {
                    (!favoritesOnly || it.isFavorite) &&
                        (it.title.contains(query, true) || it.content.contains(query, true))
                }

                if (filtered.isEmpty()) {
                    EmptyState(query.isNotBlank(), favoritesOnly, notes.isEmpty())
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                onOpen = { editing = note; showEditor = true },
                                onFavorite = {
                                    viewModel.save(note.copy(isFavorite = !note.isFavorite))
                                },
                                onDelete = { pendingDelete = note }
                            )
                        }
                        item { Spacer(Modifier.height(88.dp)) }
                    }
                }
            }
        }

        if (showEditor) {
            NoteEditorDialog(
                note = editing,
                onDismiss = { showEditor = false },
                onAutoSave = { note, onSaved -> viewModel.save(note, onSaved) },
                onSave = { title, content ->
                    if (title.isNotBlank() || content.isNotBlank() || editing != null) {
                        viewModel.save(
                            (editing ?: Note(title = "", content = "")).copy(
                                title = title.trim().ifBlank { "Sem título" },
                                content = content
                            )
                        )
                    }
                    showEditor = false
                }
            )
        }

        pendingDelete?.let { note ->
            AlertDialog(
                onDismissRequest = { pendingDelete = null },
                title = { Text("Excluir nota?") },
                text = { Text("Esta ação não pode ser desfeita.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.delete(note)
                        pendingDelete = null
                    }) { Text("Excluir") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
                }
            )
        }
    }
}

@Composable
private fun NoteCard(
    note: Note,
    onOpen: () -> Unit,
    onFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    note.title.ifBlank { "Sem título" },
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (note.isFavorite)
                            "Remover dos favoritos" else "Adicionar aos favoritos",
                        tint = if (note.isFavorite) Accent
                            else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.DeleteOutline,
                        contentDescription = "Excluir nota",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (note.content.isNotBlank()) {
                Text(
                    note.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    isSearching: Boolean,
    favoritesOnly: Boolean,
    noNotesAtAll: Boolean
) {
    val title = when {
        isSearching -> "Nenhuma nota encontrada"
        favoritesOnly -> "Nenhuma favorita ainda"
        else -> "Tudo começa com uma ideia"
    }
    val message = when {
        isSearching -> "Tente buscar por outro termo."
        favoritesOnly -> "Marque uma nota com a estrela para encontrá-la aqui."
        noNotesAtAll -> "Toque no botão + para criar sua primeira nota."
        else -> "Suas notas aparecerão aqui."
    }

    Box(Modifier.fillMaxWidth().padding(top = 64.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = SoftAccent,
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.EditNote,
                        contentDescription = null,
                        tint = Accent,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(
                message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun NoteEditorDialog(
    note: Note?,
    onDismiss: () -> Unit,
    onAutoSave: (Note, (Long) -> Unit) -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(note?.id) { mutableStateOf(note?.title.orEmpty()) }
    var content by remember(note?.id) { mutableStateOf(note?.content.orEmpty()) }
    var currentId by remember(note?.id) { mutableLongStateOf(note?.id ?: 0L) }
    var saved by remember(note?.id) { mutableStateOf(true) }

    LaunchedEffect(title, content, currentId) {
        if (title.isNotBlank() || content.isNotBlank()) {
            saved = false
            delay(700)
            val draft = Note(
                id = currentId,
                title = title.trim().ifBlank { "Sem título" },
                content = content,
                isFavorite = note?.isFavorite ?: false
            )
            onAutoSave(draft) { id ->
                currentId = id
                saved = true
            }
        }
    }

    AlertDialog(
        onDismissRequest = {
            onSave(title, content)
            onDismiss()
        },
        title = { Text(if (note == null) "Nova nota" else "Editar nota") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it; saved = false },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                        .semantics { contentDescription = "Título da nota" },
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    decorationBox = { inner ->
                        if (title.isEmpty()) {
                            Text("Título", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        inner()
                    }
                )
                HorizontalDivider()
                BasicTextField(
                    value = content,
                    onValueChange = { content = it; saved = false },
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                        .semantics { contentDescription = "Conteúdo da nota" },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    decorationBox = { inner ->
                        if (content.isEmpty()) {
                            Text(
                                "Escreva sua nota aqui...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        inner()
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, content) }) { Text("Concluir") }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (saved) "Salvo" else "Salvando...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(8.dp))
                TextButton(onClick = {
                    onSave(title, content)
                    onDismiss()
                }) { Text("Fechar") }
            }
        }
    )
}
