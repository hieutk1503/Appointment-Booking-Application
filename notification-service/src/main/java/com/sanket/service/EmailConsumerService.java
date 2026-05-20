package com.sanket.service;

import com.sanket.dto.NotificationEvent;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import io.vertx.core.json.JsonObject;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.jboss.logging.Logger;

/**
 * RabbitMQ consumer that listens to notification events
 * and sends emails via Quarkus Mailer.
 */
@ApplicationScoped
public class EmailConsumerService {

    private static final Logger LOG = Logger.getLogger(EmailConsumerService.class);

    @Inject
    Mailer mailer;

    @Incoming("notification-events")
    public void consume(JsonObject json) {
        try {
            NotificationEvent event = json.mapTo(NotificationEvent.class);

            LOG.infof("Received notification event [%s] for %s", event.getType(), event.getToEmail());

            if (event.getToEmail() == null || event.getToEmail().isBlank()) {
                LOG.warn("No email address provided. Skipping.");
                return;
            }

            mailer.send(
                    Mail.withText(event.getToEmail(), event.getSubject(), event.getBody())
            );

            LOG.infof("Email sent to %s: %s", event.getToEmail(), event.getSubject());

        } catch (Exception e) {
            LOG.errorf("Failed to process notification event: %s", e.getMessage());
        }
    }
}
