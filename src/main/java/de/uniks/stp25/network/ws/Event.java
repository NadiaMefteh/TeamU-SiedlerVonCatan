package de.uniks.stp25.network.ws;

public record Event<T>(String event, T data) {
    public String suffix() {
        return event.substring(event.lastIndexOf('.') + 1);
    }
}

