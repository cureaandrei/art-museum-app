package com.museum.notification.config;

import com.twilio.Twilio;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TwilioConfig {

    private static final Logger log = LoggerFactory.getLogger(TwilioConfig.class);

    private final TwilioProperties props;

    public TwilioConfig(TwilioProperties props) {
        this.props = props;
    }

    @PostConstruct
    public void init() {
        if (props.enabled() && props.accountSid() != null && !props.accountSid().isBlank()) {
            Twilio.init(props.accountSid(), props.authToken());
            log.info("Twilio SMS sender initialized (from {})", props.fromNumber());
        } else {
            log.warn("Twilio is disabled or not configured — SMS notifications will be no-op");
        }
    }
}
