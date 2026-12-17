# SimpleChat

A small real-time chat application with a Java 11 / Spring Boot backend and a React frontend. Messages are broadcast to everyone connected to the same backend instance. The server keeps the latest 50 messages in memory and sends them to newly connected browsers.

## Requirements

- Java 11 or newer
- Maven 3.6 or newer
- Node.js 18 or newer and npm

## Run locally

1. Start the backend from the project root:

   ```powershell
   mvn spring-boot:run
   ```

   The WebSocket server listens on `ws://localhost:8080/ws`.

2. In a second terminal, start the frontend:

   ```powershell
   cd frontend
   npm install
   npm run dev
   ```

3. Open the Vite URL printed in the terminal (usually `http://localhost:5173`) in multiple browser windows to chat together.

Set or change your nickname in the left-hand composer field; it is included with each message and can be changed at any time. Nicknames are limited to 24 characters and messages to 1,000 characters. Messages are kept in memory, so they are cleared when the backend restarts.
