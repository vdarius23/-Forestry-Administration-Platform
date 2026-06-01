import { useEffect, useMemo, useState } from "react";
import Alert from "react-bootstrap/Alert";
import Button from "react-bootstrap/Button";
import Card from "react-bootstrap/Card";
import Form from "react-bootstrap/Form";
import Spinner from "react-bootstrap/Spinner";
import { getChatMessages, getChatPresence, postChatMessage } from "../services/chatService";
import { subscribeToChatRealtime } from "../services/chatRealtimeService";
import { formatDateTime } from "../utils/format";

function mergeMessages(current, incoming) {
  const next = [...current];
  incoming.forEach((message) => {
    if (!next.some((item) => item.id === message.id)) {
      next.push(message);
    }
  });
  return next.sort(
    (left, right) => new Date(left.createdAt) - new Date(right.createdAt),
  );
}

function ChatPage() {
  const [messages, setMessages] = useState([]);
  const [presence, setPresence] = useState({
    activeCount: 0,
    activeUsers: [],
    storageMode: "",
  });
  const [draft, setDraft] = useState("");
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");

  async function loadChat() {
    setLoading(true);
    try {
      const [messageData, presenceData] = await Promise.all([
        getChatMessages(60),
        getChatPresence(),
      ]);
      setMessages(messageData);
      setPresence(presenceData);
      setError("");
    } catch (requestError) {
      setError(
        requestError.response?.data?.message ||
          "The global chat room could not be loaded.",
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadChat();
  }, []);

  useEffect(() => {
    const interval = window.setInterval(() => {
      getChatPresence().then(setPresence).catch(() => {});
    }, 15000);
    return () => window.clearInterval(interval);
  }, []);

  useEffect(
    () =>
      subscribeToChatRealtime((message) => {
        setMessages((current) => mergeMessages(current, [message]));
        getChatPresence().then(setPresence).catch(() => {});
      }),
    [],
  );

  const storageBadge = useMemo(() => {
    if (presence.storageMode === "REDIS") {
      return "Redis-backed presence";
    }
    if (presence.storageMode === "IN_MEMORY_FALLBACK") {
      return "In-memory fallback";
    }
    return "Loading storage mode";
  }, [presence.storageMode]);

  async function handleSubmit(event) {
    event.preventDefault();
    if (!draft.trim()) {
      return;
    }

    setSubmitting(true);
    setError("");
    try {
      const message = await postChatMessage({ content: draft.trim() });
      setMessages((current) => mergeMessages(current, [message]));
      setDraft("");
      setPresence(await getChatPresence());
    } catch (requestError) {
      setError(
        requestError.response?.data?.message ||
          "The chat message could not be posted.",
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <>
      <section className="page-intro">
        <div>
          <div className="eyebrow-text">Silver chat room</div>
          <h1 className="page-heading">Global real-time chat</h1>
          <p className="page-copy">
            Two logged-in users can open this page from different clients, post
            messages through the final secure platform, and receive live updates
            through WebSockets.
          </p>
        </div>
      </section>

      {error ? <Alert variant="danger">{error}</Alert> : null}

      <Card className="surface-card mb-4">
        <Card.Body className="d-flex flex-wrap justify-content-between gap-3">
          <div>
            <div className="section-title mb-1">Room status</div>
            <div className="muted-copy">{storageBadge}</div>
          </div>
          <div>
            <div className="section-title mb-1">Active users</div>
            <div className="muted-copy">
              {presence.activeCount} active:{" "}
              {presence.activeUsers.length
                ? presence.activeUsers.join(", ")
                : "no presence recorded yet"}
            </div>
          </div>
        </Card.Body>
      </Card>

      <Card className="surface-card mb-4">
        <Card.Body>
          <Form onSubmit={handleSubmit}>
            <Form.Group className="mb-3">
              <Form.Label htmlFor="chat-content">Send a message</Form.Label>
              <Form.Control
                id="chat-content"
                as="textarea"
                rows={3}
                value={draft}
                onChange={(event) => setDraft(event.target.value)}
                placeholder="Type a message for the global forestry coordination room..."
              />
            </Form.Group>
            <Button type="submit" variant="success" disabled={submitting}>
              {submitting ? "Sending..." : "Send message"}
            </Button>
          </Form>
        </Card.Body>
      </Card>

      <Card className="surface-card">
        <Card.Body>
          <h4 className="section-title mb-3">Recent messages</h4>
          {loading ? (
            <div className="loading-state">
              <Spinner animation="border" variant="success" />
            </div>
          ) : messages.length ? (
            <div className="d-grid gap-3">
              {messages.map((message) => (
                <div key={message.id} className="border rounded-3 p-3">
                  <div className="d-flex justify-content-between gap-3 mb-2">
                    <strong>{message.senderName}</strong>
                    <span className="muted-copy">
                      {formatDateTime(message.createdAt)}
                    </span>
                  </div>
                  <div>{message.content}</div>
                  <div className="muted-copy mt-2">
                    Storage: {message.storageMode || "unknown"}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <p className="muted-copy mb-0">
              No messages have been posted yet.
            </p>
          )}
        </Card.Body>
      </Card>
    </>
  );
}

export default ChatPage;
