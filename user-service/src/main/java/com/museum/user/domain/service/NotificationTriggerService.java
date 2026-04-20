package com.museum.user.domain.service;

import com.museum.user.domain.model.User;

/**
 * Observer pattern: invoked by UserService when user credentials change,
 * fans out a notification request (EMAIL + SMS) to the Notification Service.
 */
public interface NotificationTriggerService {
    void notifyCredentialsChanged(User user);
}
