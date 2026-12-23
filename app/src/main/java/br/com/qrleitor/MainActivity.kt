package br.com.qrleitor

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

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

@Composable
private fun QRLeitorScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = LocalClipboardManager.current
    var result by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Pronto para fazer a leitura.") }
    var scanning by remember { mutableStateOf(false) }
    var showOpenConfirmation by remember { mutableStateOf(false) }
    val history = remember { mutableStateListOf<String>() }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) scanning = true else status = "A permissão da câmera é necessária para ler QR Codes."
    }

    val parsedUri = remember(result) {
        result?.let { raw ->
            runCatching {
                val uri = Uri.parse(raw.trim())
                if ((uri.scheme.equals("https", true) || uri.scheme.equals("http", true)) && !uri.host.isNullOrBlank()) uri else null
            }.getOrNull()
        }
    }

    fun acceptScan(value: String) {
        result = value
        status = "Leitura concluída."
        scanning = false
        if (history.firstOrNull() != value) {
            history.remove(value)
            history.add(0, value)
            while (history.size > 10) history.removeAt(history.lastIndex)
        }
    }

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = Canvas) {
            if (scanning) {
                CameraScanner(
                    onDetected = { acceptScan(it) },
                    onClose = { scanning = false; status = "Leitura encerrada." }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Spacer(Modifier.height(8.dp))
                    Image(
                        painter = painterResource(id = R.drawable.app_logo_image),
                        contentDescription = "Logo do Leitor QR",
                        modifier = Modifier.size(112.dp).align(Alignment.CenterHorizontally)
                    )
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
                            Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Accent, modifier = Modifier.size(52.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("Leitor de QR Code", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text(status, color = Muted, fontSize = 13.sp)
                            Spacer(Modifier.height(18.dp))
                            Button(
                                onClick = {
                                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                        scanning = true
                                    } else permissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Accent)
                            ) {
                                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                                Spacer(Modifier.size(9.dp))
                                Text("Escanear QR Code", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    result?.let { value ->
                        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (parsedUri != null) "LINK ENCONTRADO" else "RESULTADO DA LEITURA", color = Accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                if (parsedUri != null) {
                                    Text(parsedUri.host ?: value, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                    Text(value, color = Muted, fontSize = 13.sp)
                                    Text("Confira o endereço antes de continuar. O QR Code pode levar a uma página falsa.", color = Muted, fontSize = 13.sp)
                                    Button(
                                        onClick = { showOpenConfirmation = true },
                                        modifier = Modifier.fillMaxWidth().height(54.dp),
                                        shape = RoundedCornerShape(15.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Accent)
                                    ) { Text("Abrir no navegador", fontSize = 16.sp) }
                                } else {
                                    Text(value, color = Ink, fontSize = 15.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = { clipboard.setText(AnnotatedString(value)) }) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                                        Spacer(Modifier.size(6.dp)); Text("Copiar")
                                    }
                                    OutlinedButton(onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, value) }
                                        context.startActivity(Intent.createChooser(send, "Compartilhar resultado"))
                                    }) {
                                        Icon(Icons.Default.Share, contentDescription = null)
                                        Spacer(Modifier.size(6.dp)); Text("Enviar")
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
                                TextButton(onClick = { history.clear() }) { Text("Limpar", color = Accent) }
                            }
                            history.forEach { item ->
                                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(item, color = Ink, maxLines = 2, modifier = Modifier.weight(1f), fontSize = 13.sp)
                                        OutlinedButton(onClick = { result = item; status = "Resultado recuperado do histórico." }) { Text("Ver") }
                                    }
                                }
                            }
                        }
                    }
                    Text("Confira sempre o endereço antes de abrir um link.", color = Muted, fontSize = 12.sp)
                }
            }
        }
    }

    if (showOpenConfirmation && parsedUri != null) {
        AlertDialog(
            onDismissRequest = { showOpenConfirmation = false },
            title = { Text("Tem certeza de que deseja abrir?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Confira o endereço abaixo. Se você não reconhecer o site ou não esperava esse link, não continue.")
                    Text(parsedUri.host ?: "", color = Accent, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("O leitor não consegue garantir que um site é seguro.", color = Muted, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showOpenConfirmation = false
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, parsedUri)) }
                        .onFailure { status = "Não foi possível abrir este link." }
                }) { Text("Conferi, abrir") }
            },
            dismissButton = { TextButton(onClick = { showOpenConfirmation = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun CameraScanner(onDetected: (String) -> Unit, onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val executor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember { BarcodeScanning.getClient() }
    val delivered = remember { AtomicBoolean(false) }
    val disposed = remember { AtomicBoolean(false) }
    val previewView = remember(context) { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    var cameraError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner, context) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var cameraProvider: ProcessCameraProvider? = null
        var previewUseCase: Preview? = null
        var analysisUseCase: ImageAnalysis? = null

        val listener = Runnable {
            if (disposed.get()) return@Runnable
            try {
                val provider = cameraProviderFuture.get()
                if (disposed.get()) return@Runnable

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage == null || delivered.get() || disposed.get()) {
                        imageProxy.close()
                    } else {
                        try {
                            val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                            scanner.process(input)
                                .addOnSuccessListener { codes ->
                                    val value = codes.firstOrNull { it.format == Barcode.FORMAT_QR_CODE }
                                        ?.rawValue?.trim()
                                    if (!value.isNullOrEmpty() && delivered.compareAndSet(false, true) && !disposed.get()) {
                                        onDetected(value)
                                    }
                                }
                                .addOnCompleteListener { imageProxy.close() }
                        } catch (_: Exception) {
                            imageProxy.close()
                        }
                    }
                }

                provider.unbindAll()
                provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
                cameraProvider = provider
                previewUseCase = preview
                analysisUseCase = analysis
                cameraError = null
            } catch (_: Exception) {
                cameraError = "Não foi possível iniciar a câmera. Verifique a permissão e tente novamente."
            }
        }

        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed.set(true)
            analysisUseCase?.clearAnalyzer()
            runCatching {
                val provider = cameraProvider
                val preview = previewUseCase
                val analysis = analysisUseCase
                if (provider != null && preview != null && analysis != null) {
                    provider.unbind(preview, analysis)
                }
            }
            scanner.close()
            executor.shutdownNow()
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Row(Modifier.fillMaxWidth().background(Accent).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("Fechar", color = Color.White) }
            Spacer(Modifier.weight(1f))
            Text("Aponte para o QR Code", color = Color.White, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                cameraError?.let {
                    Text(it, color = Color.White, fontWeight = FontWeight.Medium)
                } ?: run {
                    Text("Posicione o código dentro da área", color = Color.White, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(18.dp))
                    Box(Modifier.size(250.dp).background(Color.Transparent, RoundedCornerShape(24.dp)))
                }
            }
        }
        Text(
            "A leitura é feita no aparelho. Não abra links sem conferir o endereço.",
            color = Color.White,
            modifier = Modifier.fillMaxWidth().background(Accent).padding(16.dp),
            fontSize = 13.sp
        )
    }
}
