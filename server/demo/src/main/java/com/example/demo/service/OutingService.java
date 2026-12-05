package com.example.demo.service;

import com.example.demo.entity.Outing;
import com.example.demo.entity.Participant;
import com.example.demo.repository.OutingRepository;
import com.example.demo.repository.ParticipantRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OutingService {

    private final OutingRepository outingRepository;
    private final ParticipantRepository participantRepository;

    public OutingService(OutingRepository outingRepository, ParticipantRepository participantRepository) {
        this.outingRepository = outingRepository;
        this.participantRepository = participantRepository;
    }

    public Outing createOuting(String outingName) {
        Outing outing = new Outing(outingName);
        return outingRepository.save(outing);
    }

    public List<Outing> getAllOutings() {
        return outingRepository.findAll();
    }

    public Outing getOutingById(Long outingId) {
        return outingRepository.findById(outingId)
                .orElseThrow(() -> new IllegalArgumentException("Outing not found with id: " + outingId));
    }

    public Participant addParticipant(Long outingId, String participantName) {
        Outing outing = getOutingById(outingId);
        Participant participant = new Participant(participantName, outing);
        return participantRepository.save(participant);
    }

    public List<Participant> getParticipants(Long outingId) {
        return participantRepository.findByOuting_OutingId(outingId);
    }
}