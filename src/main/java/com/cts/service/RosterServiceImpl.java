package com.cts.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.cts.entity.Provider;
import com.cts.entity.Roster;
import com.cts.repository.ProviderRepository;
import com.cts.repository.RosterRepository;

@Service
public class RosterServiceImpl implements RosterService {

    @Autowired
    private RosterRepository rosterRepository;
    @Autowired
    private ProviderRepository providerRepository;
    

    
    @Override
    public Roster saveOrUpdateRoster(Roster roster) {

        Long providerId = roster.getProvider().getProviderId();

        Provider provider = providerRepository.findById(providerId)
            .orElseThrow(() ->
                new RuntimeException("Provider not found with id: " + providerId)
            );

        roster.setProvider(provider);
        return rosterRepository.save(roster);
    }   


    @Override
    public List<Roster> getAllRosters() {
        return rosterRepository.findAll();
    }


    @Override
    public List<Roster> getRostersByProviderId(Long providerId) {

        return rosterRepository.findAll().stream()
            .filter(roster -> roster.getProvider().getProviderId().equals(providerId))
            .toList();
    }

    @Override
    public boolean deleteRosterById(Long rosterId) {
    Roster roster = rosterRepository.findByRosterId(rosterId);
        if(roster == null){
            return false;
        }
        rosterRepository.delete(roster);
        return true;
    }
}
