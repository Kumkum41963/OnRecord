package com.example.demo.repository;

import com.example.demo.entity.Outing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutingRepository extends JpaRepository<Outing, Long> {
}