package com.github.dann41.keycloak;

import com.github.dann41.kafka.EventProducer;
import org.keycloak.events.Event;
import org.keycloak.events.EventListenerProvider;
import org.keycloak.events.admin.AdminEvent;

public class KeycloakKafkaEventListener implements EventListenerProvider {

    private final EventProducer eventProducer;
    private final EventFilter eventFilter;

    public KeycloakKafkaEventListener(EventProducer eventProducer, EventFilter eventFilter) {
        this.eventProducer = eventProducer;
        this.eventFilter = eventFilter;
    }

    @Override
    public void onEvent(Event event) {
        if (eventFilter.accepts(event)) {
            eventProducer.produce(event);
        }
    }

    @Override
    public void onEvent(AdminEvent adminEvent, boolean b) {
        eventProducer.produce(adminEvent);
    }

    @Override
    public void close() {

    }
}
