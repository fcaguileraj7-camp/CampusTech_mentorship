package cp.campus.campustech.repository;

import cp.campus.campustech.model.Workshop;
import cp.campus.campustech.model.WorkshopStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Long> {

    List<Workshop> findByStatus(WorkshopStatus status);

    List<Workshop> findByCategory(String category);

    List<Workshop> findByStatusAndCategory(WorkshopStatus status, String category);
}
