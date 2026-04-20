package com.example.reminder.repository;

import com.example.reminder.entity.Reminder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long>, JpaSpecificationExecutor<Reminder> {

    Page<Reminder> findByUserId(Long userId, Pageable pageable);

    Page<Reminder> findByUserIdAndTitleContainingIgnoreCase(Long userId, String title, Pageable pageable);

    List<Reminder> findByRemindTimeBeforeAndStatus(LocalDateTime time, Reminder.ReminderStatus status);

    @Query("SELECT r FROM Reminder r WHERE r.user.id = :userId AND " +
            "(:title IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
            "(:description IS NULL OR LOWER(r.description) LIKE LOWER(CONCAT('%', :description, '%'))) AND " +
            "(:startDate IS NULL OR r.remindTime >= :startDate) AND " +
            "(:endDate IS NULL OR r.remindTime <= :endDate)")
    Page<Reminder> searchReminders(@Param("userId") Long userId,
                                   @Param("title") String title,
                                   @Param("description") String description,
                                   @Param("startDate") LocalDateTime startDate,
                                   @Param("endDate") LocalDateTime endDate,
                                   Pageable pageable);



}
