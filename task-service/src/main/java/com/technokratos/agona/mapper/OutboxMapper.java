package com.technokratos.agona.mapper;

import com.technokratos.agona.events.model.TaskDeadlineExpiredEvent;
import com.technokratos.agona.model.OutboxTaskEvent;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OutboxMapper {

    TaskDeadlineExpiredEvent toTaskDeadlineEvent(OutboxTaskEvent outboxTaskEvent);

}
