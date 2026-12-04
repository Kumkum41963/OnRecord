package com.example.demo.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.util.Objects;

// For the table - ActivityParticipant, we needed two PK both a_id and p_id because a participant depend on an activity and an activity depends on a participant, so we needed a composite key to represent this relationship. This class represents the composite key for the ActivityParticipant entity.
// Take it like a class for showing composite keys in Java
// CK - PK made of one or two or more columns

@Embeddable
public class ActivityParticipantId implements Serializable {

    @Column(name = "activity_id")
    private Long activityId;

    @Column(name = "participant_id")
    private Long participantId;

    // Default constructor required by JPA
    public ActivityParticipantId() {
    }

    // Parameterized constructor
    public ActivityParticipantId(Long activityId, Long participantId) {
        this.activityId = activityId;
        this.participantId = participantId;
    }

    // Getters and Setters
    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Long getParticipantId() {
        return participantId;
    }

    public void setParticipantId(Long participantId) {
        this.participantId = participantId;
    }

    // equals() and hashCode() for composite key identity
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ActivityParticipantId)) return false;

        ActivityParticipantId that = (ActivityParticipantId) o;

        return Objects.equals(activityId, that.activityId)
                && Objects.equals(participantId, that.participantId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(activityId, participantId);
    }
}
