export default {
  async fetch(request, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type"
    };
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });
    if (request.method !== "POST") return Response.json({ error: "Use POST." }, { status: 405, headers: cors });
    if (!env.MODEL_API_URL || !env.MODEL_API_KEY || !env.MODEL_NAME) {
      return Response.json({ error: "O servidor ainda não foi configurado." }, { status: 503, headers: cors });
    }
    try {
      const input = await request.json();
      const message = typeof input.message === "string" ? input.message.trim() : "";
      if (!message || message.length > 12000) {
        return Response.json({ error: "Mensagem inválida." }, { status: 400, headers: cors });
      }
      const history = Array.isArray(input.history) ? input.history.slice(-20) : [];
      const messages = [
        { role: "system", content: "Você é LEO, um assistente de IA útil, claro e honesto. Responda em português do Brasil quando o usuário escrever em português. Não invente fatos; admita incertezas." },
        ...history.filter(item =>
          item && ["user", "assistant"].includes(item.role) &&
          typeof item.content === "string"
        ).map(item => ({ role: item.role, content: item.content.slice(0, 12000) })),
        { role: "user", content: message }
      ];
      const upstream = await fetch(env.MODEL_API_URL, {
        method: "POST",
        headers: {
          "Authorization": "Bearer " + env.MODEL_API_KEY,
          "Content-Type": "application/json"
        },
        body: JSON.stringify({
          model: env.MODEL_NAME,
          messages,
          temperature: 0.7
        })
      });
      if (!upstream.ok) {
        return Response.json({ error: "O provedor de IA retornou um erro." }, { status: 502, headers: cors });
      }
      const data = await upstream.json();
      const reply = data?.choices?.[0]?.message?.content;
      if (typeof reply !== "string" || !reply.trim()) {
        return Response.json({ error: "Resposta inválida do provedor." }, { status: 502, headers: cors });
      }
      return Response.json({ reply: reply.trim() }, { headers: cors });
    } catch {
      return Response.json({ error: "Não foi possível processar a solicitação." }, { status: 500, headers: cors });
    }
  }
};
