package de.uniks.stp25.network.ws;

import jakarta.websocket.*;

import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@jakarta.websocket.ClientEndpoint
public class ClientEndpoint {
    private final URI endpointURI;
    private final List<Consumer<String>> messageHandlers = Collections.synchronizedList(new ArrayList<>());

    Session userSession;
    private final ScheduledExecutorService executorService = Executors.newScheduledThreadPool(1);
    private Instant lastPong = Instant.now();

    public ClientEndpoint(URI endpointURI) {
        this.endpointURI = endpointURI;
    }

    @OnOpen
    public void onOpen(Session userSession) {
        this.userSession = userSession;

        // Websocket should ping at least every 60 seconds to keep the connection alive.
        executorService.scheduleAtFixedRate(() -> {
            if (Instant.now().minusSeconds(30).isBefore(lastPong)) {
                return;
            }

            try {
                userSession.getAsyncRemote().sendPing(null);
            } catch (Exception e) {
                System.err.println(e.getMessage());
            }
        }, 30, 30, TimeUnit.SECONDS);
    }

    @OnClose
    public void onClose(Session userSession, CloseReason reason) {
        this.executorService.shutdownNow();
        this.userSession = null;
    }

    @OnMessage
    public void onMessage(String message) {
        this.lastPong = Instant.now();
        for (final Consumer<String> handler : this.messageHandlers) {
            handler.accept(message);
        }
    }

    @OnError
    public void onError(Throwable error) {
        System.err.println("WS onERROR: " + error.getMessage());
    }

    public boolean isOpen() {
        return this.userSession != null && this.userSession.isOpen();
    }

    public void open() {
        // Check if the connection is already open.
        if (isOpen()) {
            return;
        }
        try {
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            container.connectToServer(this, endpointURI);
        } catch (DeploymentException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void close() {
        // Check if the connection is already closed.
        if (this.userSession == null) {
            return;
        }
        try {
            this.userSession.close();
        } catch (Exception e) {
            System.err.println("WS close: " + e.getMessage());
        } finally {
            executorService.shutdownNow();
        }
    }

    public void addMessageHandler(Consumer<String> msgHandler) {
        this.messageHandlers.add(msgHandler);
    }

    public void removeMessageHandler(Consumer<String> msgHandler) {
        this.messageHandlers.remove(msgHandler);
    }

    public boolean hasMassageHandlers() {
        return !this.messageHandlers.isEmpty();
    }

    public void sendMessage(String message) {
        // Check if there is a session to send the message.
        if (this.userSession == null) {
            return;
        }
        this.userSession.getAsyncRemote().sendText(message);
    }
}
