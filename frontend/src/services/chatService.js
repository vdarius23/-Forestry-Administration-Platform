import api from "./api";

export async function getChatMessages(limit = 40) {
  const response = await api.get("/chat/messages", {
    params: { limit },
  });
  return response.data;
}

export async function postChatMessage(payload) {
  const response = await api.post("/chat/messages", payload);
  return response.data;
}

export async function getChatPresence() {
  const response = await api.get("/chat/presence");
  return response.data;
}
