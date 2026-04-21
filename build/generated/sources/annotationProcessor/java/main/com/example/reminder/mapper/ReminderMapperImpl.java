package com.example.reminder.mapper;

import com.example.reminder.dto.request.CreateReminderRequest;
import com.example.reminder.dto.request.UpdateReminderRequest;
import com.example.reminder.dto.response.ReminderDTO;
import com.example.reminder.entity.Reminder;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-06T09:25:38+0300",
    comments = "version: 1.5.5.Final, compiler: IncrementalProcessingEnvironment from gradle-language-java-9.4.1.jar, environment: Java 21.0.10 (Microsoft)"
)
@Component
public class ReminderMapperImpl implements ReminderMapper {

    @Override
    public ReminderDTO toDto(Reminder reminder) {
        if ( reminder == null ) {
            return null;
        }

        ReminderDTO.ReminderDTOBuilder reminderDTO = ReminderDTO.builder();

        reminderDTO.id( reminder.getId() );
        reminderDTO.title( reminder.getTitle() );
        reminderDTO.description( reminder.getDescription() );
        reminderDTO.remindTime( reminder.getRemindTime() );
        reminderDTO.status( reminder.getStatus() );
        reminderDTO.createdAt( reminder.getCreatedAt() );
        reminderDTO.updatedAt( reminder.getUpdatedAt() );

        return reminderDTO.build();
    }

    @Override
    public Reminder toEntity(CreateReminderRequest request) {
        if ( request == null ) {
            return null;
        }

        Reminder.ReminderBuilder reminder = Reminder.builder();

        reminder.title( request.getTitle() );
        reminder.description( request.getDescription() );
        reminder.remindTime( request.getRemindTime() );

        return reminder.build();
    }

    @Override
    public void updateEntity(Reminder reminder, UpdateReminderRequest request) {
        if ( request == null ) {
            return;
        }

        if ( request.getTitle() != null ) {
            reminder.setTitle( request.getTitle() );
        }
        if ( request.getDescription() != null ) {
            reminder.setDescription( request.getDescription() );
        }
        if ( request.getRemindTime() != null ) {
            reminder.setRemindTime( request.getRemindTime() );
        }
    }
}
