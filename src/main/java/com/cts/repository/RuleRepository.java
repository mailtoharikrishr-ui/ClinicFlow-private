package com.cts.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import com.cts.entity.BookingRule;
public interface RuleRepository extends JpaRepository<BookingRule,Long> {
    
}
