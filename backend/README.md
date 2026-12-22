# LEO — backend de IA generativa

Este Worker funciona como ponte segura entre o aplicativo Android e um provedor que ofereça uma API compatível com o formato OpenAI Chat Completions.

## Variáveis de ambiente do Worker

Configure no painel do serviço que hospedar o Worker:

- `MODEL_API_URL`: URL HTTPS do endpoint de chat completions do provedor.
- `MODEL_API_KEY`: chave privada do provedor, cadastrada como secret.
- `MODEL_NAME`: nome exato do modelo disponibilizado pela sua conta.

Não coloque a chave no aplicativo, no Gradle, no GitHub ou em mensagens.

## Contrato

O Android envia:

```json
{"message":"Olá","history":[{"role":"user","content":"Oi"}]}
```

O Worker retorna:

```json
{"reply":"Olá! Como posso ajudar?"}
```

## Publicação

Publique `worker.js` em um serviço de execução de Workers compatível com o padrão Fetch API. Depois configure as três variáveis acima como variáveis/segredos do ambiente e use a URL HTTPS publicada como `LEO_API_URL` na compilação Android.

O código-fonte sozinho não ativa o serviço: é necessário publicar o Worker e configurar um provedor de modelo. A disponibilidade, limites e custos dependem do provedor escolhido.
