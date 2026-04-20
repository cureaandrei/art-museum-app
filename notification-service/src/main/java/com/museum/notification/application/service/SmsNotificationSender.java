package com.museum.notification.application.service;

import com.museum.notification.config.TwilioProperties;
import com.museum.notification.domain.model.Notification;
import com.museum.notification.domain.model.NotificationChannel;
import com.museum.notification.domain.service.NotificationSender;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Adapter: turns the Twilio static SDK into a uniform NotificationSender. */
@Component
public class SmsNotificationSender implements NotificationSender {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationSender.class);

    private final TwilioProperties props;

    public SmsNotificationSender(TwilioProperties props) {
        this.props = props;
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.SMS;
    }

    @Override
    public void send(Notification n) {
        if (!props.enabled()) {
            // Log-only mode for local dev when Twilio creds aren't set.
            log.info("[SMS-NOOP] to={} body=\"{}\"", n.getRecipientPhone(), n.getMessage());
            return;
        }
        Message.creator(
                new PhoneNumber(n.getRecipientPhone()),
                new PhoneNumber(props.fromNumber()),
                n.getMessage()
        ).create();
    }
}
