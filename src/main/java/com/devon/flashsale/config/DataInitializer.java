package com.devon.flashsale.config;

import com.devon.flashsale.entity.Event;
import com.devon.flashsale.repository.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Component that initializes sample data for development and demonstration purposes.
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);
    
    private final EventRepository eventRepository;
    
    /**
     * Constructs a new DataInitializer with the specified EventRepository.
     *
     * @param eventRepository the repository for event operations
     */
    public DataInitializer(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }
    
    /**
     * Initializes sample events if the database is empty.
     * This method runs automatically when the application starts.
     *
     * @param args command line arguments (not used)
     */
    @Override
    public void run(String... args) {
        if (eventRepository.count() == 0) {
            logger.info("Initializing sample data...");
            
            Event flashSaleEvent = new Event(
                "Flash Sale Concert - Taylor Swift",
                1000,
                LocalDateTime.now().plusMinutes(5),
                LocalDateTime.now().plusHours(2)
            );
            
            Event limitedEvent = new Event(
                "Limited VIP Experience",
                50,
                LocalDateTime.now().plusMinutes(1),
                LocalDateTime.now().plusMinutes(30)
            );
            
            eventRepository.save(flashSaleEvent);
            eventRepository.save(limitedEvent);
            
            logger.info("Sample events created:");
            logger.info("Event 1: {} (ID: {})", flashSaleEvent.getName(), flashSaleEvent.getId());
            logger.info("Event 2: {} (ID: {})", limitedEvent.getName(), limitedEvent.getId());
        }
    }
}