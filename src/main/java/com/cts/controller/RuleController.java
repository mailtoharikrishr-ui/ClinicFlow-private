package com.cts.controller;
import com.cts.entity.BookingRule;
import com.cts.repository.RuleRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/rules")
@CrossOrigin(origins="http://localhost:5173")
public class RuleController {
    
    @Autowired
    private RuleRepository ruleRepository;

    @GetMapping
    public BookingRule getRules()
    {
        return ruleRepository.findById(1L).orElse(new BookingRule());
    }

    @PutMapping("/update")
    public BookingRule updateRules(@RequestBody BookingRule updatedRules) {
        updatedRules.setId(1L);
        return ruleRepository.save(updatedRules);
    }
}
