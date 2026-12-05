package cp.campus.campustech.config;

import cp.campus.campustech.repository.EnrollmentRepository;
import cp.campus.campustech.repository.WorkshopRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Function;

/**
 * Gives the workshop catalog the seats left in a workshop: maximum capacity minus its enrollments.
 */
@Configuration
public class AvailableSpotsConfig {

    @Bean
    public Function<Long, Integer> availableSpotsProvider(WorkshopRepository workshopRepository,
                                                          EnrollmentRepository enrollmentRepository) {
        return workshopId -> workshopRepository.findById(workshopId)
                .map(workshop -> Math.max(0,
                        workshop.getMaxCapacity() - (int) enrollmentRepository.countByWorkshopId(workshopId)))
                .orElse(0);
    }
}
