package com.example.demo.controller;

import com.example.demo.entity.*;
import com.example.demo.repository.ActivityParticipantRepository;
import com.example.demo.repository.ActivityRepository;
import com.example.demo.service.SplitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outings/{outingId}/activities")
public class ActivityController {

    private final SplitService splitService;
    private final ActivityRepository activityRepository;
    private final ActivityParticipantRepository activityParticipantRepository;

    public ActivityController(
            SplitService splitService,
            ActivityRepository activityRepository,
            ActivityParticipantRepository activityParticipantRepository) {
        this.splitService = splitService;
        this.activityRepository = activityRepository;
        this.activityParticipantRepository = activityParticipantRepository;
    }

    public record CreateActivityRequest(
            String activityName,
            BigDecimal totalCost,
            Long paidById,
            SplitType splitType,
            BigDecimal splitPercentage,
            List<SplitService.ParticipantSplitInput> splits
    ) {}

    public record ParticipantShareDto(
            Long participantId,
            String participantName,
            CustomInputType inputType,
            BigDecimal inputValue,
            BigDecimal shareAmount
    ) {}

    public record ActivityDetailResponse(
            Long activityId,
            Long outingId,
            String activityName,
            BigDecimal totalCost,
            Long paidById,
            String paidByName,
            SplitType splitType,
            BigDecimal splitPercentage,
            List<ParticipantShareDto> shares
    ) {}

    @PostMapping
    public ResponseEntity<ActivityDetailResponse> createActivity(
            @PathVariable Long outingId,
            @RequestBody CreateActivityRequest req) {

        Activity saved = splitService.createActivityWithSplit(
                outingId,
                req.activityName(),
                req.totalCost(),
                req.paidById(),
                req.splitType(),
                req.splitPercentage(),
                req.splits()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDetailResponse(saved));
    }

    @GetMapping
    public List<ActivityDetailResponse> getActivities(@PathVariable Long outingId) {
        return activityRepository.findByOuting_OutingId(outingId).stream()
                .map(this::toDetailResponse)
                .toList();
    }

    private ActivityDetailResponse toDetailResponse(Activity activity) {
        List<ActivityParticipant> aps = activityParticipantRepository.findById_ActivityId(activity.getActivityId());
        List<ParticipantShareDto> shareDtos = aps.stream()
                .map(ap -> new ParticipantShareDto(
                        ap.getParticipant().getParticipantId(),
                        ap.getParticipant().getParticipantName(),
                        ap.getInputType(),
                        ap.getInputValue(),
                        ap.getShareAmount()
                ))
                .toList();

        return new ActivityDetailResponse(
                activity.getActivityId(),
                activity.getOuting().getOutingId(),
                activity.getActivityName(),
                activity.getTotalCost(),
                activity.getPaidBy().getParticipantId(),
                activity.getPaidBy().getParticipantName(),
                activity.getSplitType(),
                activity.getSplitPercentage(),
                shareDtos
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}