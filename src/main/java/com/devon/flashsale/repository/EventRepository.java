package com.devon.flashsale.repository;

import com.devon.flashsale.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;

/**
 * Repository interface for Event entity operations.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    
    /**
     * Finds an event by ID with optimistic locking.
     * This method forces a version increment to ensure concurrent access is properly handled.
     *
     * @param id the event ID
     * @return Optional containing the event if found
     */
    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("SELECT e FROM Event e WHERE e.id = :id")
    Optional<Event> findByIdWithLock(@Param("id") Long id);
}