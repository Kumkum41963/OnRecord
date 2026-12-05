package com.example.demo.controller;

import com.example.demo.entity.Outing;
import com.example.demo.entity.Participant;
import com.example.demo.service.OutingService;
import com.example.demo.service.SplitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outings")
public class OutingController {

    private final OutingService outingService;
    private final SplitService splitService;

    public OutingController(OutingService outingService, SplitService splitService) {
        this.outingService = outingService;
        this.splitService = splitService;
    }

    public record CreateOutingRequest(String outingName) {}
    public record AddParticipantRequest(String participantName) {}

    public record OutingResponse(Long outingId, String outingName) {}
    public record ParticipantResponse(Long participantId, String participantName, Long outingId) {}

    @PostMapping
    public ResponseEntity<OutingResponse> createOuting(@RequestBody CreateOutingRequest req) {
        Outing created = outingService.createOuting(req.outingName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new OutingResponse(created.getOutingId(), created.getOutingName()));
    }

    @GetMapping
    public List<OutingResponse> getAllOutings() {
        return outingService.getAllOutings().stream()
                .map(o -> new OutingResponse(o.getOutingId(), o.getOutingName()))
                .toList();
    }

    @GetMapping("/{outingId}")
    public OutingResponse getOuting(@PathVariable Long outingId) {
        Outing o = outingService.getOutingById(outingId);
        return new OutingResponse(o.getOutingId(), o.getOutingName());
    }

    @PostMapping("/{outingId}/participants")
    public ResponseEntity<ParticipantResponse> addParticipant(
            @PathVariable Long outingId,
            @RequestBody AddParticipantRequest req) {
        Participant p = outingService.addParticipant(outingId, req.participantName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ParticipantResponse(p.getParticipantId(), p.getParticipantName(), outingId));
    }

    @GetMapping("/{outingId}/participants")
    public List<ParticipantResponse> getParticipants(@PathVariable Long outingId) {
        return outingService.getParticipants(outingId).stream()
                .map(p -> new ParticipantResponse(p.getParticipantId(), p.getParticipantName(), outingId))
                .toList();
    }

    @GetMapping("/{outingId}/balances")
    public List<SplitService.BalanceSummary> getBalances(@PathVariable Long outingId) {
        return splitService.getOutingBalances(outingId);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}