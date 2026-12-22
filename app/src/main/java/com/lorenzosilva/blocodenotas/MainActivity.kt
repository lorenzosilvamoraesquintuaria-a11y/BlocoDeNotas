package com.lorenzosilva.blocodenotas

import android.os.Bundle
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lorenzosilva.blocodenotas.data.Note
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Ink = Color(0xFF17243A)
private val Forest = Color(0xFF2563EB)
private val Sage = Color(0xFFE7EFFF)
private val Paper = Color(0xFFF5F8FF)
private val MutedInk = Color(0xFF64748B)
private val WarmWhite = Color(0xFFFFFFFF)
private val DarkBackground = Color(0xFF101827)
private val DarkSurface = Color(0xFF1C293B)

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
        setContent { NotesApp(viewModel, getSharedPreferences("ui_preferences", MODE_PRIVATE)) }
    }
}

@Composable
private fun NotesApp(viewModel: NotesViewModel, preferences: SharedPreferences) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<Note?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Note?>(null) }
    var darkMode by rememberSaveable { mutableStateOf(preferences.getBoolean("dark_mode", false)) }
    var showWelcome by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1900)
        showWelcome = false
    }
    var favoritesOnly by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val colors = if (darkMode) darkColorScheme(
        primary = Color(0xFF8AB4FF),
        onPrimary = Color(0xFF102544),
        background = DarkBackground,
        surface = DarkSurface,
        onSurface = Color(0xFFEAF1FF),
        onSurfaceVariant = Color(0xFFB5C3D8),
        secondaryContainer = Color(0xFF263A56),
        onSecondaryContainer = Color(0xFFDCE9FF)
    ) else lightColorScheme(
        primary = Forest,
        onPrimary = Color(0xFFFFFFFF),
        background = Paper,
        surface = WarmWhite,
        onSurface = Ink,
        onSurfaceVariant = MutedInk,
        secondaryContainer = Sage,
        onSecondaryContainer = Ink
    )

    MaterialTheme(
        colorScheme = colors,
        typography = Typography().let { type ->
            type.copy(
                displayLarge = type.displayLarge.copy(fontFamily = FontFamily.SansSerif),
                displayMedium = type.displayMedium.copy(fontFamily = FontFamily.SansSerif),
                displaySmall = type.displaySmall.copy(fontFamily = FontFamily.SansSerif),
                headlineLarge = type.headlineLarge.copy(fontFamily = FontFamily.SansSerif, fontSize = 38.sp, lineHeight = 44.sp, fontWeight = FontWeight.ExtraBold),
                headlineMedium = type.headlineMedium.copy(fontFamily = FontFamily.SansSerif, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold),
                headlineSmall = type.headlineSmall.copy(fontFamily = FontFamily.SansSerif),
                titleLarge = type.titleLarge.copy(fontFamily = FontFamily.SansSerif, fontSize = 25.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold),
                titleMedium = type.titleMedium.copy(fontFamily = FontFamily.SansSerif, fontSize = 19.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold),
                titleSmall = type.titleSmall.copy(fontFamily = FontFamily.SansSerif),
                bodyLarge = type.bodyLarge.copy(fontFamily = FontFamily.SansSerif, fontSize = 19.sp, lineHeight = 29.sp),
                bodyMedium = type.bodyMedium.copy(fontFamily = FontFamily.SansSerif, fontSize = 17.sp, lineHeight = 26.sp),
                bodySmall = type.bodySmall.copy(fontFamily = FontFamily.SansSerif, fontSize = 14.sp, lineHeight = 21.sp),
                labelLarge = type.labelLarge.copy(fontFamily = FontFamily.SansSerif),
                labelMedium = type.labelMedium.copy(fontFamily = FontFamily.SansSerif),
                labelSmall = type.labelSmall.copy(fontFamily = FontFamily.SansSerif)
            )
        }
    ) {
        Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { editing = null; showEditor = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(22.dp),
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nova nota", fontWeight = FontWeight.SemiBold) }
                )
            }
        ) { padding ->
            Column(
                Modifier.fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "SEU ESPAÇO, SUAS IDEIAS",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "Suas notas",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.7).sp
                            )
                        )
                        Text(
                            "Ideias, tarefas e lembretes sempre à mão.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(id = R.drawable.logo_original),
                            contentDescription = "Logo do Bloco de Notas",
                            modifier = Modifier.size(66.dp).clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(42.dp),
                            shadowElevation = 1.dp
                        ) {
                            IconButton(
                                onClick = {
                                    darkMode = !darkMode
                                    preferences.edit().putBoolean("dark_mode", darkMode).apply()
                                },
                                modifier = Modifier.semantics {
                                    contentDescription =
                                        if (darkMode) "Ativar tema claro" else "Ativar tema escuro"
                                }
                            ) {
                                Text(
                                    if (darkMode) "☀" else "☾",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 21.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Buscar por título ou conteúdo", fontSize = 16.sp) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Pesquisar")
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpar busca")
                                }
                            }
                        },
                        shape = RoundedCornerShape(17.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent
                        )
                    )
                }

                Spacer(Modifier.height(20.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(horizontal = 21.dp, vertical = 22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "VISÃO GERAL",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.3.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${notes.size} ${if (notes.size == 1) "nota guardada" else "notas guardadas"}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            shape = CircleShape,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(27.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Sua biblioteca",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                    FilterChip(
                        selected = favoritesOnly,
                        onClick = { favoritesOnly = !favoritesOnly },
                        label = { Text("Favoritas") },
                        leadingIcon = {
                            Icon(
                                if (favoritesOnly) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                        },
                        shape = RoundedCornerShape(13.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))
                val normalizedQuery = query.trim()
                val filtered = remember(notes, favoritesOnly, normalizedQuery) {
                    notes.filter { note ->
                        (!favoritesOnly || note.isFavorite) &&
                            (normalizedQuery.isBlank() ||
                                note.title.contains(normalizedQuery, ignoreCase = true) ||
                                note.content.contains(normalizedQuery, ignoreCase = true))
                    }
                }

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        EmptyState(normalizedQuery.isNotBlank(), favoritesOnly, notes.isEmpty())
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(11.dp),
                        contentPadding = PaddingValues(bottom = 100.dp),
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    ) {
                        items(filtered, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                onOpen = { editing = note; showEditor = true },
                                onFavorite = {
                                    viewModel.save(note.copy(isFavorite = !note.isFavorite), onError = {
                                        scope.launch { snackbarHostState.showSnackbar("Não foi possível atualizar a nota.") }
                                    })
                                },
                                onDelete = { pendingDelete = note }
                            )
                        }
                    }
                }
            }
        }

        if (showEditor) {
            NoteEditorDialog(
                note = editing,
                onDismiss = { showEditor = false },
                onAutoSave = { note, onSaved, onError -> viewModel.save(note, onSaved, onError) }
            )
        }

        pendingDelete?.let { note ->
            AlertDialog(
                onDismissRequest = { pendingDelete = null },
                title = { Text("Excluir nota?") },
                text = { Text("Esta ação não pode ser desfeita.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.delete(note, onError = {
                            scope.launch { snackbarHostState.showSnackbar("Não foi possível excluir a nota.") }
                        })
                        pendingDelete = null
                    }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
                },
                shape = RoundedCornerShape(24.dp)
            )
        }

        AnimatedVisibility(
            visible = showWelcome,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(animationSpec = tween(700, easing = FastOutSlowInEasing)) +
                scaleIn(initialScale = 0.985f, animationSpec = spring(dampingRatio = 0.88f, stiffness = 180f)) +
                slideInVertically(initialOffsetY = { it / 35 }, animationSpec = tween(700, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(650, easing = FastOutSlowInEasing)) +
                slideOutVertically(targetOffsetY = { -it / 45 }, animationSpec = tween(650, easing = FastOutSlowInEasing))
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(Modifier.weight(0.7f))
                    Image(
                        painter = painterResource(id = R.drawable.logo_original),
                        contentDescription = "Logo do Bloco de Notas",
                        modifier = Modifier.size(154.dp)
                    )
                    Spacer(Modifier.height(30.dp))
                    Text(
                        "Bem-vindo(a)!",
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(Modifier.height(9.dp))
                    Text(
                        "Suas ideias começam aqui.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(28.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(25.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "ANOTE. ORGANIZE. CRIE.",
                        color = Color(0xFF2563EB),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(34.dp))
                }
            }
        }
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
        modifier = Modifier.fillMaxWidth().animateContentSize(animationSpec = spring(dampingRatio = 0.82f, stiffness = 260f)).clickable(onClick = onOpen),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.width(6.dp).fillMaxHeight()
                    .background(if (note.isFavorite) Color(0xFFE85D75) else MaterialTheme.colorScheme.primary)
            )
            Column(
                Modifier.weight(1f).padding(start = 19.dp, top = 19.dp, bottom = 20.dp, end = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        note.title.ifBlank { "Sem título" },
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onFavorite, modifier = Modifier.size(38.dp)) {
                        Icon(
                            if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (note.isFavorite)
                                "Remover dos favoritos" else "Adicionar aos favoritos",
                            tint = if (note.isFavorite) Color(0xFFE85D75)
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Excluir nota",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (note.content.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        note.content,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 17.sp, lineHeight = 25.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        "Toque para escrever...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
        isSearching -> "Nada encontrado"
        favoritesOnly -> "Sem favoritas por enquanto"
        else -> "Suas ideias começam aqui"
    }
    val message = when {
        isSearching -> "Experimente outro termo de busca."
        favoritesOnly -> "Marque uma nota com o coração para guardá-la aqui."
        noNotesAtAll -> "Crie sua primeira nota e deixe suas ideias organizadas."
        else -> "Suas notas aparecerão aqui."
    }

    Box(
        Modifier.fillMaxWidth().padding(top = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(92.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Default.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(42.dp)
                    )
                }
            }
            Spacer(Modifier.height(19.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(Modifier.height(7.dp))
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
    onAutoSave: (Note, (Long) -> Unit, () -> Unit) -> Unit
) {
    var title by remember(note?.id) { mutableStateOf(note?.title.orEmpty()) }
    var content by remember(note?.id) { mutableStateOf(note?.content.orEmpty()) }
    var currentId by remember(note?.id) { mutableLongStateOf(note?.id ?: 0L) }
    var saved by remember(note?.id) { mutableStateOf(true) }
    var saveInFlight by remember(note?.id) { mutableStateOf(false) }
    var closeAfterSave by remember(note?.id) { mutableStateOf(false) }
    var saveFailed by remember(note?.id) { mutableStateOf(false) }

    fun currentDraft() = Note(
        id = currentId,
        title = title.trim().ifBlank { "Sem título" },
        content = content,
        isFavorite = note?.isFavorite ?: false
    )

    fun finishEditing() {
        if (saveInFlight) {
            closeAfterSave = true
            return
        }
        if (saved || (title.isBlank() && content.isBlank() && note == null)) {
            onDismiss()
            return
        }
        saveInFlight = true
        closeAfterSave = true
        onAutoSave(currentDraft(), { id ->
            currentId = id
            saved = true
            saveInFlight = false
            saveFailed = false
            onDismiss()
        }, {
            saveInFlight = false
            closeAfterSave = false
            saveFailed = true
        })
    }

    LaunchedEffect(title, content) {
        if (title.isNotBlank() || content.isNotBlank()) {
            saved = false
            delay(700)
            if (!saveInFlight && !closeAfterSave) {
                saveInFlight = true
                onAutoSave(currentDraft(), { id ->
                    currentId = id
                    saved = true
                    saveInFlight = false
                    saveFailed = false
                    if (closeAfterSave) onDismiss()
                }, {
                    saveInFlight = false
                    closeAfterSave = false
                    saveFailed = true
                })
            }
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = { finishEditing() },
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(0.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { finishEditing() },
                        enabled = !closeAfterSave
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar editor")
                    }
                    Text(
                        if (note == null) "Nova nota" else "Editar nota",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        if (saveInFlight) "Salvando..." else if (saved) "Salvo" else "Editando",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(Modifier.height(22.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; saved = false; saveFailed = false },
                    modifier = Modifier.fillMaxWidth()
                        .semantics { contentDescription = "Título da nota" },
                    enabled = !saveInFlight,
                    singleLine = true,
                    placeholder = { Text("Título da nota", style = MaterialTheme.typography.titleLarge) },
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.weight(0.42f))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it; saved = false; saveFailed = false },
                    modifier = Modifier.fillMaxWidth()
                        .weight(1.35f)
                        .semantics { contentDescription = "Conteúdo da nota" },
                    enabled = !saveInFlight,
                    placeholder = { Text("Comece a escrever...", style = MaterialTheme.typography.bodyLarge) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = RoundedCornerShape(16.dp)
                )
                if (saveFailed) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Não foi possível salvar. Verifique o armazenamento e tente novamente.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { finishEditing() },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    enabled = !closeAfterSave,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (saveInFlight) "Salvando..." else "Concluir")
                }
            }
        }
    }
}
