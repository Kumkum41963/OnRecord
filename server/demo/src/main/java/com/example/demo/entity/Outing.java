package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "outing")
public class Outing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "outing_id")
    private Long outingId;

    @Column(name = "outing_name", nullable = false, length = 100)
    private String outingName;

    // Constructor
    public Outing() {
    }

    public Outing(String outingName) {
        this.outingName = outingName;
    }

    // Getters and Setters
    public Long getOutingId() {
        return outingId;
    }

    public void setOutingId(Long outingId) {
        this.outingId = outingId;
    }

    public String getOutingName() {
        return outingName;
    }

    public void setOutingName(String outingName) {
        this.outingName = outingName;
    }
}
