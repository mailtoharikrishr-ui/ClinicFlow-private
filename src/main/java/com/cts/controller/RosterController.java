package com.cts.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cts.entity.Roster;
import com.cts.service.RosterService;

@RestController
@RequestMapping("/rostering")
public class RosterController {

    @Autowired
    private RosterService rosterService;

    // Create / Update shifts
    @PostMapping("/shifts")
    public ResponseEntity<Roster> createOrUpdateShift(@RequestBody Roster roster) {
        Roster savedRoster = rosterService.saveOrUpdateRoster(roster);
        return new ResponseEntity<>(savedRoster, HttpStatus.CREATED);
    }

    // List provider shifts
    @GetMapping("/shifts/all")
    public ResponseEntity<List<Roster>> getAllShifts() {
        List<Roster> rosters = rosterService.getAllRosters();
        return new ResponseEntity<>(rosters, HttpStatus.OK);
    }

    @GetMapping("/shifts/{providerId}")
    public ResponseEntity<List<Roster>> getShiftsByProviderId(@PathVariable Long providerId) {
        List<Roster> rosters = rosterService.getRostersByProviderId(providerId);
        return new ResponseEntity<>(rosters, HttpStatus.OK);
    }


    @DeleteMapping("/shifts/{rosterId}")
    public ResponseEntity<Void> deleteShift(@PathVariable Long rosterId){
        if(rosterService.deleteRosterById(rosterId)) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}

