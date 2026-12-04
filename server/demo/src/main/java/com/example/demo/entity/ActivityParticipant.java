package com.example.demo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "activity_participants")
public class ActivityParticipant {

    @EmbeddedId
    private ActivityParticipantId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("activityId")
    @JoinColumns({
        @JoinColumn(name = "activity_id", referencedColumnName = "activity_id"),
        @JoinColumn(name = "outing_id", referencedColumnName = "outing_id")
    })
    private Activity activity;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("participantId")
    @JoinColumns({
        @JoinColumn(name = "participant_id", referencedColumnName = "participant_id"),
        @JoinColumn(name = "outing_id", referencedColumnName = "outing_id")
    })
    private Participant participant;

    @Enumerated(EnumType.STRING)
    @Column(name = "input_type", length = 10)
    private CustomInputType inputType;

    @Column(name = "input_value", precision = 10, scale = 2)
    private BigDecimal inputValue;

    @Column(name = "share_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal shareAmount;

    public ActivityParticipant() {
    }

    public ActivityParticipant(Activity activity, Participant participant,
                               CustomInputType inputType, BigDecimal inputValue,
                               BigDecimal shareAmount) {
        this.activity = activity;
        this.participant = participant;
        this.inputType = inputType;
        this.inputValue = inputValue;
        this.shareAmount = shareAmount;
    }

    public ActivityParticipantId getId() {
        return id;
    }

    public void setId(ActivityParticipantId id) {
        this.id = id;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public Participant getParticipant() {
        return participant;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public CustomInputType getInputType() {
        return inputType;
    }

    public void setInputType(CustomInputType inputType) {
        this.inputType = inputType;
    }

    public BigDecimal getInputValue() {
        return inputValue;
    }

    public void setInputValue(BigDecimal inputValue) {
        this.inputValue = inputValue;
    }

    public BigDecimal getShareAmount() {
        return shareAmount;
    }

    public void setShareAmount(BigDecimal shareAmount) {
        this.shareAmount = shareAmount;
    }
}
