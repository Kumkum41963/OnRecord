package com.example.demo.repository;

import com.example.demo.entity.ActivityParticipant;
import com.example.demo.entity.ActivityParticipantId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityParticipantRepository extends JpaRepository<ActivityParticipant, ActivityParticipantId> {
    List<ActivityParticipant> findById_ActivityId(Long activityId);
    List<ActivityParticipant> findByOutingId(Long outingId);
}