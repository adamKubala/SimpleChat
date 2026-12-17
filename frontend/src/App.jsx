import { useEffect, useRef, useState } from "react";

const MAX_MESSAGES = 50;
const MAX_MESSAGE_LENGTH = 1000;
const MAX_NICKNAME_LENGTH = 24;

function getWebSocketUrl() {
  const protocol = window.location.protocol === "https:" ? "wss:" : "ws:";
  return `${protocol}//${window.location.host}/ws`;
}

export default function App() {
  const [messages, setMessages] = useState([]);
  const [draft, setDraft] = useState("");
  const [nickname, setNickname] = useState("Guest");
  const [connection, setConnection] = useState("Connecting");
  const [error, setError] = useState("");
  const socketRef = useRef(null);
  const listRef = useRef(null);

  useEffect(() => {
    let reconnectTimer;
    let stopped = false;

    function connect() {
      if (stopped) return;

      const socket = new WebSocket(getWebSocketUrl());
      socketRef.current = socket;
      setConnection("Connecting");

      socket.addEventListener("open", () => {
        setConnection("Connected");
        setError("");
      });

      socket.addEventListener("message", (event) => {
        try {
          const payload = JSON.parse(event.data);
          if (payload.type === "error") {
            setError(payload.message);
            return;
          }
          if (payload.type !== "message" || !payload.id) return;

          setMessages((current) => {
            if (current.some((message) => message.id === payload.id)) return current;
            return [...current, payload].slice(-MAX_MESSAGES);
          });
        } catch {
          setError("Received an invalid message from the chat server.");
        }
      });

      socket.addEventListener("close", () => {
        if (stopped) return;
        setConnection("Reconnecting");
        reconnectTimer = window.setTimeout(connect, 1500);
      });

      socket.addEventListener("error", () => {
        setError("Unable to connect to the chat server.");
      });
    }

    connect();
    return () => {
      stopped = true;
      window.clearTimeout(reconnectTimer);
      socketRef.current?.close();
    };
  }, []);

  useEffect(() => {
    listRef.current?.scrollTo({ top: listRef.current.scrollHeight, behavior: "smooth" });
  }, [messages]);

  function sendMessage(event) {
    event.preventDefault();
    const text = draft.trim();
    const socket = socketRef.current;
    if (!text || socket?.readyState !== WebSocket.OPEN) return;

    socket.send(JSON.stringify({ nickname: nickname.trim(), text }));
    setDraft("");
    setError("");
  }

  return (
    <main className="page">
      <section className="chat" aria-label="SimpleChat room">
        <header className="chat-header">
          <div>
            <p className="eyebrow">PUBLIC ROOM</p>
            <h1>SimpleChat</h1>
          </div>
          <div className="connection">
            <span className={`connection-dot ${connection === "Connected" ? "online" : ""}`} />
            {connection}
          </div>
        </header>

        <div className="messages" ref={listRef} role="log" aria-live="polite">
          {messages.length === 0 ? (
            <div className="empty-state">
              <span className="empty-icon" aria-hidden="true">✦</span>
              <p>No messages yet</p>
              <span>Start the conversation.</span>
            </div>
          ) : (
            messages.map((message) => (
              <article className="message" key={message.id}>
                <div className="avatar" aria-hidden="true">
                  {(message.nickname || "Guest").trim().charAt(0).toUpperCase()}
                </div>
                <div className="message-content">
                  <div className="message-meta">
                    <span className="sender">{message.nickname || "Guest"}</span>
                    <time dateTime={message.timestamp}>
                      {new Date(message.timestamp).toLocaleTimeString([], {
                        hour: "2-digit",
                        minute: "2-digit",
                      })}
                    </time>
                  </div>
                  <p>{message.text}</p>
                </div>
              </article>
            ))
          )}
        </div>

        <form className="composer" onSubmit={sendMessage}>
          {error && <p className="error" role="alert">{error}</p>}
          <div className="composer-field">
            <input
              aria-label="Nickname"
              autoComplete="nickname"
              maxLength={MAX_NICKNAME_LENGTH}
              placeholder="Nickname"
              value={nickname}
              onChange={(event) => setNickname(event.target.value)}
            />
            <input
              aria-label="Chat message"
              autoComplete="off"
              maxLength={MAX_MESSAGE_LENGTH}
              placeholder="Write a message..."
              value={draft}
              onChange={(event) => setDraft(event.target.value)}
            />
            <button
              type="submit"
              aria-label="Send message"
              disabled={!draft.trim() || !nickname.trim() || connection !== "Connected"}
            >
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path d="M22 2 11 13" />
                <path d="m22 2-7 20-4-9-9-4Z" />
              </svg>
            </button>
          </div>
          <p className="hint">Set your nickname and press <kbd>Enter</kbd> to send · Messages are visible to everyone</p>
        </form>
      </section>
    </main>
  );
}
