package com.github.dann41.keycloak;

import com.github.dann41.kafka.EventProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.Config;
import org.keycloak.events.Event;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class KeycloakKafkaEventListenerTest {

    @Mock
    private EventProducer eventProducer;

    @Mock
    private Config.Scope scope;

    @Test
    public void shouldPublishEverythingByDefault() {
        KeycloakKafkaEventListener listener = listener("", "");

        assertPublished(listener, EventType.LOGIN);
        assertPublished(listener, EventType.LOGOUT);
    }

    @Test
    public void shouldPublishOnlyAllowedEvents() {
        KeycloakKafkaEventListener listener = listener("LOGIN, register", "");

        assertPublished(listener, EventType.LOGIN);
        assertPublished(listener, EventType.REGISTER);
        assertNotPublished(listener, EventType.LOGOUT);
    }

    @Test
    public void shouldNotPublishDeniedEvents() {
        KeycloakKafkaEventListener listener = listener("", "LOGIN,REFRESH_TOKEN");

        assertNotPublished(listener, EventType.LOGIN);
        assertNotPublished(listener, EventType.REFRESH_TOKEN);
        assertPublished(listener, EventType.LOGOUT);
    }

    @Test
    public void shouldGivePrecedenceToDeniedEvents() {
        KeycloakKafkaEventListener listener = listener("LOGIN,LOGOUT", "LOGOUT");

        assertPublished(listener, EventType.LOGIN);
        assertNotPublished(listener, EventType.LOGOUT);
    }

    @Test
    public void shouldNotFilterAdminEvents() {
        AdminEvent event = new AdminEvent();

        listener("LOGIN", "LOGOUT").onEvent(event, false);

        verify(eventProducer).produce(event);
    }

    private KeycloakKafkaEventListener listener(String allowedEvents, String deniedEvents) {
        when(scope.get(EventFilter.ALLOWED_EVENTS, "")).thenReturn(allowedEvents);
        when(scope.get(EventFilter.DENIED_EVENTS, "")).thenReturn(deniedEvents);
        return new KeycloakKafkaEventListener(eventProducer, new EventFilter(scope));
    }

    private void assertPublished(KeycloakKafkaEventListener listener, EventType type) {
        Event event = publish(listener, type);
        verify(eventProducer).produce(event);
    }

    private void assertNotPublished(KeycloakKafkaEventListener listener, EventType type) {
        Event event = publish(listener, type);
        verify(eventProducer, never()).produce(event);
    }

    private Event publish(KeycloakKafkaEventListener listener, EventType type) {
        Event event = new Event();
        event.setType(type);
        listener.onEvent(event);
        return event;
    }
}
