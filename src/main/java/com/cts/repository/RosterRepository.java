package com.cts.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.cts.entity.Roster;

public interface RosterRepository extends JpaRepository<Roster, Long> {
    public Roster findByRosterId(Long rosterId);
    
} 
