import { Client } from "@stomp/stompjs";

const listeners = new Set();
let client = null;

function emit(event) {
  listeners.forEach((listener) => listener(event));
}

function resolveSocketUrl() {
  const apiBase = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";
  const url = new URL(apiBase, window.location.origin);
  const protocol = url.protocol === "https:" ? "wss:" : "ws:";
  return `${protocol}//${url.host}/ws`;
}

export function connectRequestRealtime() {
  if (client?.active) {
    return;
  }

  client = new Client({
    brokerURL: resolveSocketUrl(),
    reconnectDelay: 5000,
    onConnect: () => {
      client.subscribe("/topic/requests", (message) => {
        try {
          emit(JSON.parse(message.body));
        } catch (error) {
          console.error("Failed to parse request realtime message", error);
        }
      });
    },
    onStompError: (frame) => {
      console.error("Request realtime broker error", frame.headers?.message || frame.body);
    },
  });

  client.activate();
}

export function subscribeToRequestRealtime(listener) {
  listeners.add(listener);
  connectRequestRealtime();
  return () => {
    listeners.delete(listener);
  };
}
