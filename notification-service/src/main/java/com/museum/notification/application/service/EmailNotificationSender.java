package com.museum.notification.application.service;

import com.museum.notification.config.NotificationProperties;
import com.museum.notification.domain.model.Notification;
import com.museum.notification.domain.model.NotificationChannel;
import com.museum.notification.domain.service.NotificationSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Adapter: turns Spring's JavaMailSender into a uniform NotificationSender. */
@Component
public class EmailNotificationSender implements NotificationSender {

    private final JavaMailSender mailSender;
    private final NotificationProperties props;

    public EmailNotificationSender(JavaMailSender mailSender, NotificationProperties props) {
        this.mailSender = mailSender;
        this.props = props;
    }

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.EMAIL;
    }

    @Override
    public void send(Notification n) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(props.fromEmail());
        message.setTo(n.getRecipientEmail());
        if (n.getSubject() != null) message.setSubject(n.getSubject());
        message.setText(n.getMessage());
        mailSender.send(message);
    }
}
