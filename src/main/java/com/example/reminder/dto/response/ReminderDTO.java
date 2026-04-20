package com.example.reminder.dto.response;

import com.example.reminder.entity.Reminder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReminderDTO {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime remindTime;
    private Reminder.ReminderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long userId;
}
