# LEO

Chatbot Android nativo em Kotlin e Jetpack Compose.

## Recursos implementados
- Entrada de texto.
- Reconhecimento de fala em português do Brasil pelo serviço de voz do Android.
- Leitura em voz alta das respostas com Text-to-Speech.
- Envio das 20 mensagens recentes como contexto ao backend.
- Respostas dinâmicas por API configurável; não há respostas fixas de demonstração.

## Integração de IA
O app espera um endpoint HTTPS configurado em BuildConfig.LEO_API_URL. O endpoint deve aceitar POST JSON com `message` e `history`, e responder `{"reply":"resposta gerada pelo modelo"}`.

O endpoint está vazio por padrão. É necessário configurar um backend que use um modelo generativo. Não coloque chaves de API no aplicativo nem no repositório.
