# Leitor QR

Aplicativo Android nativo em Kotlin + Jetpack Compose para ler QR Codes.

## Recursos
- Câmera de leitura própria dentro do aplicativo, com CameraX e ML Kit Barcode Scanning.
- Leitura de QR Codes sem abrir a interface pronta do Google Code Scanner.
- Exibição destacada do domínio quando o conteúdo é um link HTTP ou HTTPS.
- Confirmação antes de abrir qualquer link no navegador, com opção de cancelar.
- Copiar e compartilhar o resultado.
- Histórico em memória das últimas 10 leituras durante a sessão.

## Requisitos
- JDK 17
- Android SDK 35
- Gradle 8.9 ou compatível com Android Gradle Plugin 8.7.3
- Câmera disponível no dispositivo.

## Build
```bash
gradle assembleDebug
```

APK esperado: `app/build/outputs/apk/debug/app-debug.apk`

## Privacidade e segurança
A leitura é processada no aparelho. O app não envia o conteúdo lido a um servidor próprio. O histórico atual é mantido apenas em memória e é apagado ao encerrar o processo.

Links encontrados em QR Codes não são abertos automaticamente. O app mostra o domínio e pede confirmação antes de encaminhar o endereço ao navegador. Essa confirmação ajuda a pessoa a conferir o endereço, mas não garante que o site seja confiável.
