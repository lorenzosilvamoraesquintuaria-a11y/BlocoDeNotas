# Bloco de Notas

Aplicativo Android de anotações rápidas, com foco em simplicidade, acessibilidade e funcionamento offline.

## Direitos autorais

Copyright © 2026 Lzin. Todos os direitos reservados sobre o código-fonte original,
o design, os materiais visuais originais e a documentação deste projeto, salvo
quando houver indicação expressa de outro titular. Consulte o arquivo
[LICENSE](LICENSE). Bibliotecas e componentes de terceiros mantêm suas próprias
licenças e avisos de direitos autorais.

## Recursos
- Criar, editar e excluir notas.
- Pesquisar por título e conteúdo.
- Favoritar notas.
- Persistência local com Room (SQLite).
- Interface Material 3 adaptável.
- Confirmação antes de excluir.

## Stack
Kotlin, Jetpack Compose, Material 3, ViewModel, StateFlow e Room.

## Requisitos
- Android Studio compatível com Android Gradle Plugin 8.9.2.
- JDK 17, Android SDK 35 e Gradle 8.11.1.

## Executar
Abra a pasta no Android Studio, aguarde a sincronização do Gradle e execute a configuração `app` em um emulador ou dispositivo.

Com Android SDK e Gradle 8.11.1 instalados:
```bash
gradle :app:assembleDebug
```
O APK de debug é gerado em `app/build/outputs/apk/debug/app-debug.apk`.

O repositório ainda não inclui Gradle Wrapper. O build local deve ser executado pelo Android Studio ou com Gradle 8.11.1 instalado. No GitHub Actions, o workflow compila o APK de debug e publica o artefato `bloco-de-notas-debug`. Os testes instrumentados permanecem no projeto, mas não são executados automaticamente pelo workflow.

## Privacidade
As notas são armazenadas no banco privado local do aplicativo. A primeira versão não exige conta, não envia notas para servidores e não solicita permissões de câmera, microfone ou localização.

## Estado
Implementação inicial. Compilação e testes precisam ser executados em ambiente Android antes de considerar o app validado.

### Logo original

O aplicativo utiliza o arquivo original da logo fornecida pelo proprietário do projeto (`app/src/main/res/drawable-nodpi/logo_original.webp`) no ícone e na tela de boas-vindas.
