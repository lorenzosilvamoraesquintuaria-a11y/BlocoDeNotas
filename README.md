# LEO

Aplicativo Android nativo de chatbot, desenvolvido em Kotlin e Jetpack Compose.

## Estado atual

- Estrutura Android inicial criada.
- Interface inicial de conversa implementada.
- Campo de mensagem e botão de envio funcionais na interface.
- Integração com um modelo de IA ainda não configurada. As respostas atuais são apenas de demonstração.

## Próximas etapas

1. Validar a compilação Android pelo GitHub Actions.
2. Definir e integrar um provedor de IA por meio de um backend seguro.
3. Implementar histórico persistente de conversas.
4. Adicionar estados de carregamento, erros e controle de contexto.
5. Testar em dispositivos Android.

## Segurança

Chaves de API não devem ser armazenadas no aplicativo Android nem enviadas ao repositório. A integração de IA deverá passar por um backend e usar segredos protegidos.
