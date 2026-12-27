package com.github.dann41.keycloak;

import org.keycloak.Config;
import org.keycloak.events.Event;
import org.keycloak.events.EventType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Decides which user events are published, based on their type.
 */
public class EventFilter {

    static final String ALLOWED_EVENTS = "allowedEvents";
    static final String DENIED_EVENTS = "deniedEvents";

    private static final Logger LOG = LoggerFactory.getLogger(EventFilter.class);

    private final Set<String> allowedEvents;
    private final Set<String> deniedEvents;

    public EventFilter(Config.Scope scope) {
        this.allowedEvents = parse(scope, ALLOWED_EVENTS);
        this.deniedEvents = parse(scope, DENIED_EVENTS);
    }

    public boolean accepts(Event event) {
        String type = event.getType() == null ? "" : event.getType().name();
        return (allowedEvents.isEmpty() || allowedEvents.contains(type)) && !deniedEvents.contains(type);
    }

    public String getAllowedEvents() {
        return String.join(",", allowedEvents);
    }

    public String getDeniedEvents() {
        return String.join(",", deniedEvents);
    }

    private static Set<String> parse(Config.Scope scope, String property) {
        Set<String> types = Arrays.stream(scope.get(property, "").split(","))
                .map(type -> type.trim().toUpperCase(Locale.ROOT))
                .filter(type -> !type.isEmpty())
                .collect(Collectors.toCollection(TreeSet::new));

        Set<String> knownTypes = Arrays.stream(EventType.values()).map(Enum::name).collect(Collectors.toSet());
        types.stream()
                .filter(type -> !knownTypes.contains(type))
                .forEach(type -> LOG.warn("Unknown event type {} in property {}", type, property));

        return types;
    }
}
