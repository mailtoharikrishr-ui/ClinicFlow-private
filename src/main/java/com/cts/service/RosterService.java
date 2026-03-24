package com.cts.service;

import java.util.List;
import com.cts.entity.Roster;

public interface RosterService {

    Roster saveOrUpdateRoster(Roster roster);

    List<Roster> getAllRosters();

    boolean deleteRosterById(Long rosterId);

    List<Roster> getRostersByProviderId(Long providerId);
}
