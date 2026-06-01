import { Client } from "@stomp/stompjs";

const listeners = new Set();
let client = null;

function emit(message) {
  listeners.forEach((listener) => listener(message));
}

function resolveSocketUrl() {
  const apiBase = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";
  const url = new URL(apiBase, window.location.origin);
  const protocol = url.protocol === "https:" ? "wss:" : "ws:";
  return `${protocol}//${url.host}/ws`;
}

export function connectChatRealtime() {
  if (client?.active) {
    return;
  }

  client = new Client({
    brokerURL: resolveSocketUrl(),
    reconnectDelay: 5000,
    onConnect: () => {
      client.subscribe("/topic/chat", (message) => {
        try {
          emit(JSON.parse(message.body));
        } catch (error) {
          console.error("Failed to parse chat message", error);
        }
      });
    },
    onStompError: (frame) => {
      console.error("Chat broker error", frame.headers?.message || frame.body);
    },
  });

  client.activate();
}

export function subscribeToChatRealtime(listener) {
  listeners.add(listener);
  connectChatRealtime();
  return () => {
    listeners.delete(listener);
  };
}
