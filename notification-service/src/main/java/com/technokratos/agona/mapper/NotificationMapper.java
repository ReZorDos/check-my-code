package com.technokratos.agona.mapper;

import com.technokratos.agona.api.dto.NotificationResponseDto;
import com.technokratos.agona.model.Notification;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationResponseDto toDto(Notification notification);
    List<NotificationResponseDto> toDtoList(List<Notification> notifications);
}