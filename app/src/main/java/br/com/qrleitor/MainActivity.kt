package br.com.qrleitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.Typography
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.mlkit.codescanner.GmsBarcodeScanning
import com.google.android.gms.mlkit.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import android.content.Intent

private val Ink = Color(0xFF17251F)
private val Muted = Color(0xFF66766D)
private val Accent = Color(0xFF174B38)
private val Canvas = Color(0xFFF4F7F3)
private val SoftGreen = Color(0xFFE6EFE8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { QRLeitorScreen() }
    }
}

@androidx.compose.runtime.Composable
private fun QRLeitorScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = LocalClipboardManager.current
    var result by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Pronto para fazer a leitura.") }
    val history = remember { mutableStateListOf<String>() }

    val options = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
    }
    val scanner = remember(context) { GmsBarcodeScanning.getClient(context, options) }

    fun scan() {
        status = "Abrindo leitor..."
        scanner.startScan()
            .addOnSuccessListener { barcode ->
                val value = barcode.rawValue?.trim()
                if (value.isNullOrEmpty()) {
                    status = "O QR Code não contém um texto legível."
                } else {
                    result = value
                    status = "Leitura concluída."
                    if (history.firstOrNull() != value) {
                        history.remove(value)
                        history.add(0, value)
                        while (history.size > 10) history.removeAt(history.lastIndex)
                    }
                }
            }
            .addOnCanceledListener { status = "Leitura cancelada." }
            .addOnFailureListener { error ->
                status = "Não foi possível ler. Verifique o Google Play Services e tente novamente."
            }
    }

    MaterialTheme(typography = Typography(defaultFontFamily = FontFamily.SansSerif)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                Text("LEITOR QR", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text("Leia. Descubra.\nCompartilhe.", color = Ink, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                Text("Aponte a câmera para um QR Code e veja o conteúdo em segundos.", color = Muted, fontSize = 15.sp)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(104.dp).background(SoftGreen, RoundedCornerShape(28.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Accent, modifier = Modifier.size(54.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Leitor de QR Code", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        Text(status, color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { scan() },
                            modifier = Modifier.fillMaxWidth().height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                            Spacer(Modifier.size(9.dp))
                            Text("Escanear QR Code", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (result != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text("RESULTADO DA LEITURA", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(result!!, color = Ink, fontSize = 15.sp)
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { clipboard.setText(AnnotatedString(result!!)) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                                    Spacer(Modifier.size(6.dp))
                                    Text("Copiar")
                                }
                                OutlinedButton(onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, result)
                                    }
                                    context.startActivity(Intent.createChooser(send, "Compartilhar resultado"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Spacer(Modifier.size(6.dp))
                                    Text("Enviar")
                                }
                            }
                        }
                    }
                }
                if (history.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Leituras recentes", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.weight(1f))
                            TextButtonClear(onClick = { history.clear() })
                        }
                        history.forEachIndexed { index, item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item, color = Ink, maxLines = 2, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                    OutlinedButton(onClick = { result = item; status = "Resultado recuperado do histórico." }) {
                                        Text("Ver")
                                    }
                                }
                            }
                        }
                    }
                }
                Text("As leituras ficam nesta tela durante o uso do aplicativo.", color = Muted, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun TextButtonClear(onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text("Limpar", color = Accent)
    }
}
