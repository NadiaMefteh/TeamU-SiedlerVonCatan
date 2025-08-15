package de.uniks.stp25.network.ws;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.util.Constants;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableEmitter;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;

@Singleton
public class EventListener {
    private final TokenStorage tokenStorage;
    private final ObjectMapper mapper;
    private final HashMap<String, Integer> patternToHandlerCount = new HashMap<>();
    private ClientEndpoint clientEndpoint;

    @Inject
    public EventListener(TokenStorage tokenStorage, ObjectMapper mapper) {
        this.tokenStorage = tokenStorage;
        this.mapper = mapper;
    }

    private void ensureOpen() {
        // Check if the connection is already open.
        if (clientEndpoint != null && clientEndpoint.isOpen()) {
            return;
        }

        // Try to open the connection.
        final URI endpointURI;
        try {
            endpointURI = new URI(Constants.WS_URL + "/events?authToken=" + tokenStorage.getToken());
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        clientEndpoint = new ClientEndpoint(endpointURI);
        clientEndpoint.open();
    }

    public <T> Observable<Event<T>> listen(String pattern, Class<T> type) {
        return Observable.create(emitter -> {
            this.ensureOpen();
            send(Map.of("event", "subscribe", "data", pattern));
            final Consumer<String> handler = createPatternHandler(mapper, pattern, type, emitter);
            clientEndpoint.addMessageHandler(handler);
            patternToHandlerCount.put(pattern, patternToHandlerCount.getOrDefault(pattern, 0) + 1);
            emitter.setCancellable(() -> removeEventHandler(pattern, handler));
        });
    }

    public static <T> Consumer<String> createPatternHandler(ObjectMapper mapper, String pattern, Class<T> type, ObservableEmitter<Event<T>> emitter) {
        final Pattern regex = Pattern.compile(pattern.replace(".", "\\.").replace("*", "[^.]*"));
        return eventString -> {
            try {
                final JsonNode node = mapper.readTree(eventString);
                final String event = node.get("event").asText();

                // Check if the event matches the pattern.
                if (!regex.matcher(event).matches()) {
                    return;
                }
                final T data = mapper.treeToValue(node.get("data"), type);
                emitter.onNext(new Event<>(event, data));
            } catch (JsonProcessingException e) {
                System.err.println("WS CreatePattern: " + eventString);
            }
        };
    }

    public void removeEventHandler(String pattern, Consumer<String> handler) {
        if (clientEndpoint == null) {
            return;
        }
        final int subscriberCount = patternToHandlerCount.getOrDefault(pattern, 0) - 1;
        // Only unsubscribe if there are no more handlers for the pattern.
        if (subscriberCount <= 0) {
            send(Map.of("event", "unsubscribe", "data", pattern));
        }
        clientEndpoint.removeMessageHandler(handler);
        if (!clientEndpoint.hasMassageHandlers()) {
            close();
        }
    }

    public void send(Object message) {
        ensureOpen();
        try {
            final String msg = mapper.writeValueAsString(message);
            clientEndpoint.sendMessage(msg);
        } catch (JsonProcessingException e) {
            System.err.println("WS send: " + e.getMessage());
        }
    }

    private void close() {
        if (clientEndpoint != null) {
            System.out.println("Closing WebSocket client");
            clientEndpoint.close();
            clientEndpoint = null;
        }
    }
}
