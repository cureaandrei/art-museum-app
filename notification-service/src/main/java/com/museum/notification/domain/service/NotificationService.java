package com.museum.notification.domain.service;

import com.museum.notification.application.dto.NotificationDto;
import com.museum.notification.application.dto.NotificationRequestDto;

import java.util.List;
import java.util.UUID;

public interface NotificationService {
    List<NotificationDto> dispatchBulk(List<NotificationRequestDto> requests);
    NotificationDto getById(UUID id);
    List<NotificationDto> listAll();
}
