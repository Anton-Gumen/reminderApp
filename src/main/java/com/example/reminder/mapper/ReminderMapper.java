package com.example.reminder.mapper;

import com.example.reminder.dto.request.CreateReminderRequest;
import com.example.reminder.dto.request.UpdateReminderRequest;
import com.example.reminder.dto.response.ReminderDTO;
import com.example.reminder.entity.Reminder;
import org.mapstruct.*;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ReminderMapper {

    ReminderDTO toDto(Reminder reminder);

    Reminder toEntity(CreateReminderRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(@MappingTarget Reminder reminder, UpdateReminderRequest request);
}
