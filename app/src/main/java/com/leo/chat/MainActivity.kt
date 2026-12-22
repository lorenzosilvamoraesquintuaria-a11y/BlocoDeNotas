package com.leo.chat
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

private data class ChatMessage(val text: String, val fromUser: Boolean)

class MainActivity : ComponentActivity() {
    private var speaker: TextToSpeech? = null
    private var ttsReady = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        speaker = TextToSpeech(this) { result ->
            ttsReady = result == TextToSpeech.SUCCESS
            if (ttsReady) speaker?.language = Locale("pt", "BR")
        }
        setContent { LeoApp(
            onSpeak = { text -> if (ttsReady) speaker?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "leo_reply") },
            apiUrl = BuildConfig.LEO_API_URL
        ) }
    }
    override fun onDestroy() {
        speaker?.stop()
        speaker?.shutdown()
        speaker = null
        super.onDestroy()
    }
}

@Composable
private fun LeoApp(onSpeak: (String) -> Unit, apiUrl: String) {
    val messages = remember { mutableStateListOf(ChatMessage("Olá! Eu sou o LEO. Você pode escrever ou falar comigo.", false)) }
    var draft by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Pronto") }
    val scope = rememberCoroutineScope()

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) draft = listOf(draft.trim(), spoken).filter { it.isNotBlank() }.joinToString(" ")
        status = if (spoken.isNullOrBlank()) "Não consegui reconhecer a fala." else "Voz reconhecida. Toque em enviar."
    }

    fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Fale com o LEO")
        }
        try { speechLauncher.launch(intent) }
        catch (_: Exception) { status = "Reconhecimento de voz indisponível neste aparelho." }
    }

    fun send() {
        val text = draft.trim()
        if (text.isEmpty() || busy) return
        messages.add(ChatMessage(text, true))
        draft = ""
        if (apiUrl.isBlank()) {
            status = "A conexão com a IA ainda precisa de um servidor. Nenhuma resposta pronta será exibida."
            return
        }
        busy = true
        status = "LEO está pensando..."
        scope.launch {
            val answer = withContext(Dispatchers.IO) {
                try {
                    val connection = URL(apiUrl).openConnection() as HttpURLConnection
                    connection.requestMethod = "POST"
                    connection.connectTimeout = 15000
                    connection.readTimeout = 60000
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    val history = JSONArray()
                    messages.takeLast(20).forEach { item ->
                        history.put(JSONObject().put("role", if (item.fromUser) "user" else "assistant").put("content", item.text))
                    }
                    val payload = JSONObject().put("message", text).put("history", history).toString()
                    connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                    val code = connection.responseCode
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    val body = stream.bufferedReader().use { it.readText() }
                    connection.disconnect()
                    if (code !in 200..299) error("Servidor retornou HTTP $code")
                    JSONObject(body).optString("reply").takeIf { it.isNotBlank() } ?: error("Resposta inválida do servidor")
                } catch (e: Exception) {
                    "Falha na conexão com a IA: \${e.message ?: "erro desconhecido"}"
                }
            }
            messages.add(ChatMessage(answer, false))
            status = if (answer.startsWith("Falha na conexão")) "Falha na conexão" else "Pronto"
            if (!answer.startsWith("Falha na conexão")) onSpeak(answer)
            busy = false
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Color(0xFF101114)) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().background(Color(0xFF17191E)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { status = "Conversa por texto e voz" }) { Icon(Icons.Default.Menu, "Menu", tint = Color.White) }
                    Column(Modifier.weight(1f)) {
                        Text("LEO", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(status, color = Color(0xFF9CA3AF), fontSize = 12.sp)
                    }
                    IconButton(onClick = { messages.clear(); messages.add(ChatMessage("Conversa nova. Como posso ajudar?", false)); status = "Pronto" }) {
                        Icon(Icons.Default.Add, "Nova conversa", tint = Color.White)
                    }
                }
                LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(messages) { message -> MessageBubble(message) { onSpeak(message.text) } }
                }
                Row(Modifier.fillMaxWidth().padding(12.dp).background(Color(0xFF202329), RoundedCornerShape(26.dp)).padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicTextField(
                        value = draft, onValueChange = { draft = it },
                        modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp),
                        decorationBox = { inner -> Box {
                            if (draft.isEmpty()) Text("Escreva ou fale com o LEO...", color = Color(0xFF8B9099), fontSize = 14.sp)
                            inner()
                        } }
                    )
                    IconButton(onClick = { listen() }, enabled = !busy) { Icon(Icons.Default.Mic, "Falar", tint = Color(0xFFB9B2FF)) }
                    IconButton(onClick = { send() }, enabled = !busy && draft.isNotBlank(), modifier = Modifier.size(42.dp).background(Color(0xFF6D5DFB), CircleShape)) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Enviar", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, onRead: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Box(Modifier.fillMaxWidth(0.88f).background(if (message.fromUser) Color(0xFF5144C8) else Color(0xFF202329), RoundedCornerShape(18.dp)).padding(15.dp)) {
            Column {
                Text(message.text, color = Color.White, fontSize = 15.sp, lineHeight = 21.sp)
                if (!message.fromUser) IconButton(onClick = onRead, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.VolumeUp, "Ouvir resposta", tint = Color(0xFFB9B2FF))
                }
            }
        }
    }
}
