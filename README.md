# Leitor QR

Aplicativo Android nativo em Kotlin + Jetpack Compose para ler QR Codes.

## Recursos
- Leitura de QR Code pelo Google Code Scanner (interface de câmera fornecida pelo Google Play Services).
- Exibição do conteúdo lido.
- Copiar e compartilhar o resultado.
- Histórico em memória das últimas 10 leituras durante a sessão.

## Requisitos
- JDK 17
- Android SDK 35
- Gradle 8.9 ou compatível com Android Gradle Plugin 8.7.3
- Dispositivo com Google Play Services para a experiência do scanner.

O app não declara permissão de câmera porque o Google Code Scanner gerencia a experiência de captura por meio do Google Play Services. Em dispositivos sem suporte/serviço atualizado, a leitura pode não iniciar.

## Build
```bash
gradle assembleDebug
```

APK esperado: `app/build/outputs/apk/debug/app-debug.apk`

## Privacidade
O app não envia o conteúdo lido a um servidor próprio. O histórico atual é mantido apenas em memória e é apagado ao encerrar o processo.
