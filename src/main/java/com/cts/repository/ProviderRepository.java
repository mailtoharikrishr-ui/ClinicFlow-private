
package com.cts.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cts.entity.Provider;

@Repository
public interface ProviderRepository extends JpaRepository<Provider, Long> {
    Provider findByUserId(Long userId);
    
    // Get all providers for a user (in case of duplicates)
    List<Provider> findAllByUserId(Long userId);
    
    // Get the most recent/first provider for a user (ORDER BY ID to get the oldest/first record)
    @Query(value = "SELECT * FROM provider WHERE user_id = :userId ORDER BY provider_id ASC LIMIT 1", nativeQuery = true)
    Provider findFirstByUserId(@Param("userId") Long userId);
}