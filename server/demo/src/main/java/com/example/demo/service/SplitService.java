package com.example.demo.service;

import com.example.demo.entity.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class SplitService {

    private final ActivityRepository activityRepository;
    private final ParticipantRepository participantRepository;
    private final ActivityParticipantRepository activityParticipantRepository;
    private final ActivityParticipantService activityParticipantService;

    public SplitService(
            ActivityRepository activityRepository,
            ParticipantRepository participantRepository,
            ActivityParticipantRepository activityParticipantRepository) {
        this.activityRepository = activityRepository;
        this.participantRepository = participantRepository;
        this.activityParticipantRepository = activityParticipantRepository;
        this.activityParticipantService = new ActivityParticipantService();
    }

    public record ParticipantSplitInput(
            Long participantId,
            CustomInputType inputType,
            BigDecimal inputValue
    ) {}

    public record BalanceSummary(
            Long participantId,
            String participantName,
            BigDecimal paid,
            BigDecimal owed,
            BigDecimal netBalance
    ) {}

    @Transactional
    public Activity createActivityWithSplit(
            Long outingId,
            String activityName,
            BigDecimal totalCost,
            Long paidById,
            SplitType splitType,
            BigDecimal splitPercentage,
            List<ParticipantSplitInput> splitInputs) {

        if (totalCost == null || totalCost.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Total cost must be greater than 0");
        }
        if (splitInputs == null || splitInputs.isEmpty()) {
            throw new IllegalArgumentException("At least one participant must be selected for split");
        }

        Participant payer = participantRepository.findById(paidById)
                .orElseThrow(() -> new IllegalArgumentException("Payer not found: " + paidById));

        if (!payer.getOuting().getOutingId().equals(outingId)) {
            throw new IllegalArgumentException("Payer does not belong to this outing");
        }

        Outing outing = payer.getOuting();

        if (splitType == SplitType.PERCENTAGE) {
            if (splitPercentage == null || splitPercentage.compareTo(BigDecimal.ZERO) <= 0
                    || splitPercentage.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new IllegalArgumentException("splitPercentage must be between 0.01 and 100.00 for PERCENTAGE split");
            }
        } else if ((splitType == SplitType.EQUAL || splitType == SplitType.CUSTOM) && splitPercentage != null) {
            throw new IllegalArgumentException("splitPercentage must be null for EQUAL or CUSTOM split");
        }

        Activity activity = new Activity(activityName, totalCost, splitType, splitPercentage, outing, payer);
        Activity savedActivity = activityRepository.save(activity);

        Map<Long, Participant> participantMap = new LinkedHashMap<>();
        for (ParticipantSplitInput input : splitInputs) {
            Participant p = participantRepository.findById(input.participantId())
                    .orElseThrow(() -> new IllegalArgumentException("Participant not found: " + input.participantId()));
            if (!p.getOuting().getOutingId().equals(outingId)) {
                throw new IllegalArgumentException("Participant " + p.getParticipantId() + " does not belong to outing " + outingId);
            }
            participantMap.put(p.getParticipantId(), p);
        }

        List<Participant> selectedParticipants = new ArrayList<>(participantMap.values());
        Map<Long, BigDecimal> shares = calculateShares(totalCost, splitType, splitPercentage, selectedParticipants, splitInputs);

        for (ParticipantSplitInput input : splitInputs) {
            Participant p = participantMap.get(input.participantId());
            BigDecimal shareAmount = shares.get(p.getParticipantId());

            CustomInputType effectiveInputType = (splitType == SplitType.CUSTOM) ? input.inputType() : null;
            BigDecimal effectiveInputValue = (splitType == SplitType.CUSTOM) ? input.inputValue() : null;

            ActivityParticipant ap = activityParticipantService.createActivityParticipant(
                    savedActivity,
                    p,
                    effectiveInputType,
                    effectiveInputValue,
                    shareAmount
            );
            activityParticipantRepository.save(ap);
        }

        return savedActivity;
    }

    private Map<Long, BigDecimal> calculateShares(
            BigDecimal totalCost,
            SplitType splitType,
            BigDecimal splitPercentage,
            List<Participant> selectedParticipants,
            List<ParticipantSplitInput> splitInputs) {

        Map<Long, BigDecimal> result = new LinkedHashMap<>();
        int count = selectedParticipants.size();

        if (splitType == SplitType.EQUAL) {
            BigDecimal baseShare = totalCost.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
            BigDecimal runningSum = BigDecimal.ZERO;

            for (int i = 0; i < count; i++) {
                Long pid = selectedParticipants.get(i).getParticipantId();
                if (i == count - 1) {
                    result.put(pid, totalCost.subtract(runningSum).setScale(2, RoundingMode.HALF_UP));
                } else {
                    result.put(pid, baseShare);
                    runningSum = runningSum.add(baseShare);
                }
            }
            return result;
        }

        if (splitType == SplitType.PERCENTAGE) {
            BigDecimal perPersonShare = totalCost
                    .multiply(splitPercentage)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            for (Participant p : selectedParticipants) {
                result.put(p.getParticipantId(), perPersonShare);
            }
            return result;
        }

        // SplitType.CUSTOM
        BigDecimal totalCustomShare = BigDecimal.ZERO;
        for (ParticipantSplitInput input : splitInputs) {
            if (input.inputType() == null || input.inputValue() == null) {
                throw new IllegalArgumentException("CUSTOM split requires both inputType and inputValue for each participant");
            }
            BigDecimal share;
            if (input.inputType() == CustomInputType.FIXED) {
                if (input.inputValue().compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("FIXED inputValue cannot be negative");
                }
                share = input.inputValue().setScale(2, RoundingMode.HALF_UP);
            } else if (input.inputType() == CustomInputType.PERCENTAGE) {
                if (input.inputValue().compareTo(BigDecimal.ZERO) < 0
                        || input.inputValue().compareTo(BigDecimal.valueOf(100)) > 0) {
                    throw new IllegalArgumentException("PERCENTAGE inputValue must be between 0 and 100");
                }
                share = totalCost.multiply(input.inputValue())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            } else {
                throw new IllegalArgumentException("Unsupported inputType: " + input.inputType());
            }
            totalCustomShare = totalCustomShare.add(share);
            result.put(input.participantId(), share);
        }

        if (totalCustomShare.compareTo(totalCost) > 0) {
            throw new IllegalArgumentException("Sum of custom shares (" + totalCustomShare + ") exceeds totalCost (" + totalCost + ")");
        }

        return result;
    }

    public List<BalanceSummary> getOutingBalances(Long outingId) {
        List<Participant> participants = participantRepository.findByOuting_OutingId(outingId);
        List<Activity> activities = activityRepository.findByOuting_OutingId(outingId);
        List<ActivityParticipant> aps = activityParticipantRepository.findByOutingId(outingId);

        Map<Long, BigDecimal> paidMap = new HashMap<>();
        for (Participant p : participants) {
            paidMap.put(p.getParticipantId(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        for (Activity a : activities) {
            Long payerId = a.getPaidBy().getParticipantId();
            paidMap.put(payerId, paidMap.getOrDefault(payerId, BigDecimal.ZERO).add(a.getTotalCost()));
        }

        Map<Long, BigDecimal> owedMap = new HashMap<>();
        for (Participant p : participants) {
            owedMap.put(p.getParticipantId(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        for (ActivityParticipant ap : aps) {
            Long pid = ap.getParticipant().getParticipantId();
            owedMap.put(pid, owedMap.getOrDefault(pid, BigDecimal.ZERO).add(ap.getShareAmount()));
        }

        List<BalanceSummary> summaries = new ArrayList<>();
        for (Participant p : participants) {
            BigDecimal paid = paidMap.getOrDefault(p.getParticipantId(), BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            BigDecimal owed = owedMap.getOrDefault(p.getParticipantId(), BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
            BigDecimal net = paid.subtract(owed).setScale(2, RoundingMode.HALF_UP);
            summaries.add(new BalanceSummary(p.getParticipantId(), p.getParticipantName(), paid, owed, net));
        }
        return summaries;
    }
}