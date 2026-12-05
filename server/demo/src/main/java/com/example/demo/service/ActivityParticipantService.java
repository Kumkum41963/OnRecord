
package com.example.demo.service;

import com.example.demo.entity.Activity;
import com.example.demo.entity.Participant;
import com.example.demo.entity.ActivityParticipant;
import com.example.demo.entity.CustomInputType;

import java.math.BigDecimal;

public class ActivityParticipantService {

    public ActivityParticipant createActivityParticipant(
            Activity activity,
            Participant participant,
            CustomInputType inputType,
            BigDecimal inputValue,
            BigDecimal shareAmount) {

        // Check whether both belong to the same outing
        if (!activity.getOuting().getOutingId()
                .equals(participant.getOuting().getOutingId())) {

            throw new IllegalArgumentException(
                    "Activity and participant must belong to the same outing"
            );
        }

        // Create the ActivityParticipant object
        ActivityParticipant activityParticipant =
                new ActivityParticipant(
                        activity,
                        participant,
                        inputType,
                        inputValue,
                        shareAmount
                );

        return activityParticipant;
    }
}
